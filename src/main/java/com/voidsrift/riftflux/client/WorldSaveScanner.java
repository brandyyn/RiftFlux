package com.voidsrift.riftflux.client;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.client.AnvilConverterException;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.storage.SaveFormatComparator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.EOFException;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.zip.DataFormatException;
import java.util.zip.Inflater;

/**
 * Builds the vanilla Anvil world list without materialising each level.dat as NBT.
 *
 * Modded level.dat files carry large FML registry and player tags. Vanilla getSaveList inflates and
 * parses all of them into tag objects, which with hundreds of worlds produces enough garbage for GC
 * pauses to freeze the client thread even though the scan runs on a worker. This scanner inflates each
 * file into a reused buffer, reads only the fields SaveFormatComparator needs from the root "Data"
 * compound, skips every other tag without allocating it and stops once Data ends.
 *
 * Results are cached per world by level.dat size and modification time while the player stays in the
 * menus. Scan buffers, inflaters and worker threads exist only during a scan, and {@link #release()}
 * drops the cache when a world is joined, so nothing is retained in game.
 *
 * Called only from the world-selection loader thread; WorldSelectionCache serialises loaders and joins
 * the loader before releasing.
 */
final class WorldSaveScanner {
    private static final Logger LOGGER = LogManager.getLogger("RiftFlux");
    private static final int ANVIL_VERSION = 19133;
    private static final int MCREGION_VERSION = 19132;
    private static final int MAX_WORKERS = 4;
    private static final int WORLDS_PER_EXTRA_WORKER = 16;

    private static final byte TAG_END = 0;
    private static final byte TAG_BYTE = 1;
    private static final byte TAG_SHORT = 2;
    private static final byte TAG_INT = 3;
    private static final byte TAG_LONG = 4;
    private static final byte TAG_FLOAT = 5;
    private static final byte TAG_DOUBLE = 6;
    private static final byte TAG_BYTE_ARRAY = 7;
    private static final byte TAG_STRING = 8;
    private static final byte TAG_LIST = 9;
    private static final byte TAG_COMPOUND = 10;
    private static final byte TAG_INT_ARRAY = 11;

    private static final byte[] NAME_DATA = ascii("Data");
    private static final byte[] NAME_LEVEL_NAME = ascii("LevelName");
    private static final byte[] NAME_VERSION = ascii("version");
    private static final byte[] NAME_LAST_PLAYED = ascii("LastPlayed");
    private static final byte[] NAME_GAME_TYPE = ascii("GameType");
    private static final byte[] NAME_HARDCORE = ascii("hardcore");
    private static final byte[] NAME_ALLOW_COMMANDS = ascii("allowCommands");

    private static Object2ObjectOpenHashMap<String, CachedWorld> cache;

    private WorldSaveScanner() {
    }

    static List scan(File savesDirectory) throws AnvilConverterException {
        if (savesDirectory == null || !savesDirectory.exists() || !savesDirectory.isDirectory()) {
            throw new AnvilConverterException("Unable to read or access folder where game worlds are saved!");
        }
        File[] files = savesDirectory.listFiles();
        if (files == null) {
            throw new AnvilConverterException("Unable to read or access folder where game worlds are saved!");
        }

        final Object2ObjectOpenHashMap<String, CachedWorld> previous = cache;
        final File[] directories = files;
        final CachedWorld[] results = new CachedWorld[directories.length];
        final AtomicInteger next = new AtomicInteger();
        final Thread loader = Thread.currentThread();

        int workerCount = Math.min(Math.min(MAX_WORKERS, Runtime.getRuntime().availableProcessors() - 1),
                directories.length / WORLDS_PER_EXTRA_WORKER);
        Thread[] workers = new Thread[Math.max(0, workerCount)];
        for (int i = 0; i < workers.length; i++) {
            workers[i] = new Thread(new Runnable() {
                @Override
                public void run() {
                    scanRange(directories, results, next, previous, loader);
                }
            }, "RiftFlux World Selection Scanner " + (i + 1));
            workers[i].setDaemon(true);
            workers[i].setPriority(Thread.NORM_PRIORITY - 1);
            workers[i].start();
        }
        scanRange(directories, results, next, previous, loader);
        joinAll(workers);
        WorldSelectionCache.checkCancelled();

        ArrayList saveList = new ArrayList(directories.length);
        Object2ObjectOpenHashMap<String, CachedWorld> current = new Object2ObjectOpenHashMap<String, CachedWorld>(directories.length);
        for (CachedWorld world : results) {
            if (world == null) {
                continue;
            }
            current.put(world.fileName, world);
            if (world.comparator != null) {
                saveList.add(world.comparator);
            }
        }
        // Rebuilt each scan, which also drops deleted and renamed worlds.
        cache = current;
        return saveList;
    }

    /** Drops the menu cache. Callers must ensure no scan is running. */
    static void release() {
        cache = null;
    }

    private static void scanRange(File[] directories, CachedWorld[] results, AtomicInteger next,
                                  Object2ObjectOpenHashMap<String, CachedWorld> previous, Thread loader) {
        LevelReader reader = new LevelReader();
        try {
            int index;
            while ((index = next.getAndIncrement()) < directories.length) {
                if (loader.isInterrupted()) {
                    return;
                }
                File directory = directories[index];
                if (directory.isDirectory()) {
                    results[index] = scanWorld(directory, previous, reader);
                }
            }
        } finally {
            reader.end();
        }
    }

    private static CachedWorld scanWorld(File directory, Object2ObjectOpenHashMap<String, CachedWorld> previous, LevelReader reader) {
        String fileName = directory.getName();
        File levelDat = new File(directory, "level.dat");
        File levelDatOld = new File(directory, "level.dat_old");
        long levelModified = levelDat.lastModified();
        long levelLength = levelDat.length();
        long oldModified = levelDatOld.lastModified();
        long oldLength = levelDatOld.length();

        CachedWorld cached = previous == null ? null : previous.get(fileName);
        if (cached != null && cached.matches(levelModified, levelLength, oldModified, oldLength)) {
            return cached;
        }
        // lastModified is 0 for missing files, matching vanilla's exists() checks.
        SaveFormatComparator comparator = levelModified == 0L ? null : reader.read(fileName, levelDat);
        if (comparator == null && oldModified != 0L) {
            comparator = reader.read(fileName, levelDatOld);
        }
        return new CachedWorld(fileName, levelModified, levelLength, oldModified, oldLength, comparator);
    }

    private static void joinAll(Thread[] workers) {
        boolean interrupted = false;
        for (Thread worker : workers) {
            while (worker.isAlive()) {
                try {
                    worker.join();
                } catch (InterruptedException ignored) {
                    // Workers observe the loader's interrupt themselves; keep waiting so none outlive the scan.
                    interrupted = true;
                }
            }
        }
        if (interrupted) {
            Thread.currentThread().interrupt();
            throw new CancellationException();
        }
    }

    private static byte[] ascii(String value) {
        return value.getBytes(StandardCharsets.US_ASCII);
    }

    /** Streams one gzip NBT file at a time; buffers and the inflater are reused across files. */
    private static final class LevelReader {
        private final Inflater inflater = new Inflater(true);
        private final byte[] output = new byte[64 * 1024];
        private final byte[] name = new byte[256];
        // Fixed chunks keep allocations small and stop disk reads once Data has been parsed.
        private final byte[] input = new byte[64 * 1024];
        private RandomAccessFile file;
        private int inputPosition;
        private int inputLimit;
        private int position;
        private int limit;

        SaveFormatComparator read(String fileName, File levelFile) {
            try {
                open(levelFile);
                if (readByte() != TAG_COMPOUND) {
                    throw new IOException("Root tag is not a compound");
                }
                skipFully(readUnsignedShort());
                LevelFields fields = new LevelFields();
                byte type;
                while ((type = readByte()) != TAG_END) {
                    if (type == TAG_COMPOUND && readNameEquals(NAME_DATA)) {
                        // Every listed field lives in Data; tags after it (often the FML registry) are never inflated.
                        readData(fields);
                        break;
                    }
                    if (type != TAG_COMPOUND) {
                        skipFully(readUnsignedShort());
                    }
                    skipPayload(type);
                }
                return fields.toComparator(fileName);
            } catch (Exception exception) {
                LOGGER.error("Exception reading " + levelFile, exception);
                return null;
            } finally {
                close();
            }
        }

        private void close() {
            if (file != null) {
                try {
                    file.close();
                } catch (IOException ignored) {
                    // Read-only handle; a close failure cannot affect the parsed result.
                }
                file = null;
            }
        }

        void end() {
            inflater.end();
        }

        private void open(File levelFile) throws IOException {
            file = new RandomAccessFile(levelFile, "r");
            inputPosition = 0;
            inputLimit = 0;
            readGzipHeader();
            inflater.reset();
            inflater.setInput(input, inputPosition, inputLimit - inputPosition);
            position = 0;
            limit = 0;
        }

        private void readGzipHeader() throws IOException {
            if (rawByte() != 0x1F || rawByte() != 0x8B || rawByte() != 8) {
                throw new IOException("Not in GZIP format");
            }
            int flags = rawByte();
            skipRaw(6);
            if ((flags & 4) != 0) {
                skipRaw(rawByte() | rawByte() << 8);
            }
            if ((flags & 8) != 0) {
                while (rawByte() != 0) {
                }
            }
            if ((flags & 16) != 0) {
                while (rawByte() != 0) {
                }
            }
            if ((flags & 2) != 0) {
                skipRaw(2);
            }
        }

        private int rawByte() throws IOException {
            if (inputPosition == inputLimit && !readChunk()) {
                throw new EOFException();
            }
            return input[inputPosition++] & 0xFF;
        }

        private void skipRaw(int count) throws IOException {
            for (int i = 0; i < count; i++) {
                rawByte();
            }
        }

        private boolean readChunk() throws IOException {
            int read = file.read(input, 0, input.length);
            if (read <= 0) {
                return false;
            }
            inputPosition = 0;
            inputLimit = read;
            return true;
        }

        private void fill() throws IOException {
            try {
                int inflated;
                while ((inflated = inflater.inflate(output)) == 0) {
                    if (inflater.needsInput()) {
                        if (!readChunk()) {
                            throw new EOFException();
                        }
                        inflater.setInput(input, 0, inputLimit);
                    } else if (inflater.finished() || inflater.needsDictionary()) {
                        throw new EOFException();
                    }
                }
                position = 0;
                limit = inflated;
            } catch (DataFormatException exception) {
                throw new IOException(exception);
            }
        }

        private byte readByte() throws IOException {
            if (position == limit) {
                fill();
            }
            return output[position++];
        }

        private int readUnsignedShort() throws IOException {
            return (readByte() & 0xFF) << 8 | readByte() & 0xFF;
        }

        private int readInt() throws IOException {
            return (readByte() & 0xFF) << 24 | (readByte() & 0xFF) << 16 | (readByte() & 0xFF) << 8 | readByte() & 0xFF;
        }

        private long readLong() throws IOException {
            return (long)readInt() << 32 | readInt() & 0xFFFFFFFFL;
        }

        private void skipFully(long count) throws IOException {
            if (count < 0L) {
                throw new IOException("Negative NBT length");
            }
            while (count > 0L) {
                if (position == limit) {
                    fill();
                }
                int step = (int)Math.min(count, limit - position);
                position += step;
                count -= step;
            }
        }

        private boolean readNameEquals(byte[] expected) throws IOException {
            int length = readUnsignedShort();
            if (length != expected.length) {
                skipFully(length);
                return false;
            }
            boolean equal = true;
            for (byte b : expected) {
                if (readByte() != b) {
                    equal = false;
                }
            }
            return equal;
        }

        /** Reads a tag name into the scratch buffer, or returns -1 when it is longer than any wanted name. */
        private int readName() throws IOException {
            int length = readUnsignedShort();
            if (length > name.length) {
                skipFully(length);
                return -1;
            }
            for (int i = 0; i < length; i++) {
                name[i] = readByte();
            }
            return length;
        }

        private boolean nameIs(int length, byte[] expected) {
            if (length != expected.length) {
                return false;
            }
            for (int i = 0; i < length; i++) {
                if (name[i] != expected[i]) {
                    return false;
                }
            }
            return true;
        }

        private void readData(LevelFields fields) throws IOException {
            byte type;
            while ((type = readByte()) != TAG_END) {
                int nameLength = readName();
                if (type == TAG_STRING && nameIs(nameLength, NAME_LEVEL_NAME)) {
                    fields.levelName = readModifiedUtf();
                } else if (type >= TAG_BYTE && type <= TAG_DOUBLE && nameLength > 0) {
                    readNumberField(fields, type, nameLength);
                } else {
                    skipPayload(type);
                }
            }
        }

        private void readNumberField(LevelFields fields, byte type, int nameLength) throws IOException {
            if (nameIs(nameLength, NAME_VERSION)) {
                fields.version = (int)readNumber(type);
            } else if (nameIs(nameLength, NAME_LAST_PLAYED)) {
                fields.lastPlayed = readNumber(type);
            } else if (nameIs(nameLength, NAME_GAME_TYPE)) {
                fields.gameType = (int)readNumber(type);
            } else if (nameIs(nameLength, NAME_HARDCORE)) {
                fields.hardcore = (byte)readNumber(type) != 0;
            } else if (nameIs(nameLength, NAME_ALLOW_COMMANDS)) {
                fields.hasAllowCommands = true;
                fields.allowCommands = (byte)readNumber(type) != 0;
            } else {
                skipPayload(type);
            }
        }

        // Matches the narrowing used by NBTTagCompound's numeric getters.
        private long readNumber(byte type) throws IOException {
            switch (type) {
                case TAG_BYTE:
                    return readByte();
                case TAG_SHORT:
                    return (short)readUnsignedShort();
                case TAG_INT:
                    return readInt();
                case TAG_LONG:
                    return readLong();
                case TAG_FLOAT:
                    return (long)Float.intBitsToFloat(readInt());
                default:
                    return (long)Double.longBitsToDouble(readLong());
            }
        }

        /** Decodes the modified UTF-8 written by DataOutput.writeUTF. */
        private String readModifiedUtf() throws IOException {
            int length = readUnsignedShort();
            char[] chars = new char[length];
            int count = 0;
            int remaining = length;
            while (remaining > 0) {
                int a = readByte() & 0xFF;
                remaining--;
                if (a < 0x80) {
                    chars[count++] = (char)a;
                } else if ((a & 0xE0) == 0xC0) {
                    if (remaining < 1) {
                        throw new IOException("Malformed UTF string");
                    }
                    int b = readByte() & 0xFF;
                    remaining--;
                    chars[count++] = (char)((a & 0x1F) << 6 | b & 0x3F);
                } else if ((a & 0xF0) == 0xE0) {
                    if (remaining < 2) {
                        throw new IOException("Malformed UTF string");
                    }
                    int b = readByte() & 0xFF;
                    int c = readByte() & 0xFF;
                    remaining -= 2;
                    chars[count++] = (char)((a & 0x0F) << 12 | (b & 0x3F) << 6 | c & 0x3F);
                } else {
                    throw new IOException("Malformed UTF string");
                }
            }
            return new String(chars, 0, count);
        }

        private void skipPayload(byte type) throws IOException {
            switch (type) {
                case TAG_BYTE:
                    skipFully(1);
                    break;
                case TAG_SHORT:
                    skipFully(2);
                    break;
                case TAG_INT:
                case TAG_FLOAT:
                    skipFully(4);
                    break;
                case TAG_LONG:
                case TAG_DOUBLE:
                    skipFully(8);
                    break;
                case TAG_BYTE_ARRAY:
                    skipFully(readInt());
                    break;
                case TAG_STRING:
                    skipFully(readUnsignedShort());
                    break;
                case TAG_LIST: {
                    byte elementType = readByte();
                    int count = readInt();
                    int elementBytes;
                    switch (elementType) {
                        case TAG_BYTE: elementBytes = 1; break;
                        case TAG_SHORT: elementBytes = 2; break;
                        case TAG_INT:
                        case TAG_FLOAT: elementBytes = 4; break;
                        case TAG_LONG:
                        case TAG_DOUBLE: elementBytes = 8; break;
                        default: elementBytes = 0; break;
                    }
                    if (elementBytes != 0 && count > 0) {
                        skipFully((long) count * elementBytes);
                        break;
                    }
                    for (int i = 0; i < count; i++) {
                        skipPayload(elementType);
                    }
                    break;
                }
                case TAG_COMPOUND: {
                    byte childType;
                    while ((childType = readByte()) != TAG_END) {
                        skipFully(readUnsignedShort());
                        skipPayload(childType);
                    }
                    break;
                }
                case TAG_INT_ARRAY:
                    skipFully(4L * readInt());
                    break;
                default:
                    throw new IOException("Unknown NBT tag type " + type);
            }
        }
    }

    private static final class LevelFields {
        int version;
        String levelName;
        long lastPlayed;
        int gameType;
        boolean hardcore;
        boolean hasAllowCommands;
        boolean allowCommands;

        // Mirrors AnvilSaveConverter.getSaveList and the WorldInfo(NBTTagCompound) defaults it relies on.
        SaveFormatComparator toComparator(String fileName) {
            if (version != MCREGION_VERSION && version != ANVIL_VERSION) {
                return null;
            }
            WorldSettings.GameType type = WorldSettings.GameType.getByID(gameType);
            boolean commands = hasAllowCommands ? allowCommands : type == WorldSettings.GameType.CREATIVE;
            String displayName = levelName == null || levelName.isEmpty() ? fileName : levelName;
            return new SaveFormatComparator(fileName, displayName, lastPlayed, 0L, type,
                    version != ANVIL_VERSION, hardcore, commands);
        }
    }

    private static final class CachedWorld {
        final String fileName;
        final long levelModified;
        final long levelLength;
        final long oldModified;
        final long oldLength;
        final SaveFormatComparator comparator;

        CachedWorld(String fileName, long levelModified, long levelLength, long oldModified, long oldLength,
                    SaveFormatComparator comparator) {
            this.fileName = fileName;
            this.levelModified = levelModified;
            this.levelLength = levelLength;
            this.oldModified = oldModified;
            this.oldLength = oldLength;
            this.comparator = comparator;
        }

        boolean matches(long levelModified, long levelLength, long oldModified, long oldLength) {
            return this.levelModified == levelModified && this.levelLength == levelLength
                    && this.oldModified == oldModified && this.oldLength == oldLength;
        }
    }
}
