package com.voidsrift.riftflux.client;

import net.minecraft.client.AnvilConverterException;
import net.minecraft.world.chunk.storage.AnvilSaveConverter;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import net.minecraft.world.storage.ISaveFormat;
import net.minecraft.world.storage.SaveFormatComparator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CancellationException;

public final class WorldSelectionCache {
    private static final Logger LOGGER = LogManager.getLogger("RiftFlux");
    private static final Object LOCK = new Object();

    private static List cachedSaveList;
    private static List pendingSaveList;
    private static AnvilConverterException pendingError;
    private static boolean loading;
    private static int generation;
    private static volatile Thread loaderThread;
    private static int loaderGeneration;
    private static ISaveFormat rerunFormat;
    private static File pendingNeiLocalPrune;

    private WorldSelectionCache() {
    }

    public static void preload(ISaveFormat saveFormat) {
        startRefresh(saveFormat);
    }

    public static List getCachedSaveListAndRefresh(ISaveFormat saveFormat) {
        startRefresh(saveFormat);
        synchronized (LOCK) {
            return cachedSaveList == null ? new ArrayList() : new ArrayList(cachedSaveList);
        }
    }

    public static List consumePendingSaveList() {
        synchronized (LOCK) {
            if (pendingSaveList == null) {
                return null;
            }
            List saveList = new ArrayList(pendingSaveList);
            pendingSaveList = null;
            return saveList;
        }
    }

    public static AnvilConverterException consumePendingError() {
        synchronized (LOCK) {
            AnvilConverterException error = pendingError;
            pendingError = null;
            return error;
        }
    }

    public static boolean isLoading() {
        synchronized (LOCK) {
            return loading;
        }
    }

    public static void invalidate() {
        Thread thread;
        synchronized (LOCK) {
            generation++;
            cachedSaveList = null;
            pendingSaveList = null;
            pendingError = null;
            rerunFormat = null;
            pendingNeiLocalPrune = null;
            loading = false;
            thread = loaderThread;
        }
        if (thread != null) {
            thread.interrupt();
        }
    }

    public static void cancelRefresh() {
        invalidate();
    }

    /**
     * Replaces NEI's GuiOpenEvent save-list reload, which runs vanilla getSaveList on the client thread every time the
     * world selection screen opens. NEI only uses the list to delete saves/NEI/local data of worlds that no longer
     * exist; the loader performs that same pruning from its own scan result.
     */
    public static void requestNeiLocalPrune(File neiLocalDirectory, ISaveFormat saveFormat) {
        synchronized (LOCK) {
            pendingNeiLocalPrune = neiLocalDirectory;
        }
        startRefresh(saveFormat);
    }

    public static void cancelRefreshAndWait() {
        Thread thread = loaderThread;
        invalidate();
        boolean interrupted = false;
        while (thread != null && thread.isAlive()) {
            try {
                thread.join();
            } catch (InterruptedException ignored) {
                interrupted = true;
            }
        }
        // The loader has exited, so the scanner cache can be dropped without racing it; nothing stays resident in game.
        WorldSaveScanner.release();
        if (interrupted) {
            Thread.currentThread().interrupt();
        }
    }

    public static void checkCancelled() {
        Thread current = Thread.currentThread();
        if (current == loaderThread && current.isInterrupted()) {
            throw new CancellationException();
        }
    }

    private static void startRefresh(final ISaveFormat saveFormat) {
        final Thread newLoaderThread;
        synchronized (LOCK) {
            if (loaderThread != null) {
                // A loader started before an invalidation (such as a delete) cannot publish; rerun once it exits.
                if (loaderGeneration != generation) {
                    rerunFormat = saveFormat;
                }
                loading = true;
                return;
            }
            loading = true;
            final int refreshGeneration = generation;
            loaderGeneration = refreshGeneration;
            newLoaderThread = new Thread(new Runnable() {
                @Override
                public void run() {
                    List loadedSaveList = null;
                    AnvilConverterException error = null;
                    try {
                        checkCancelled();
                        // Subclasses and replacement formats may change listing rules; keep their own implementation.
                        if (saveFormat.getClass() == AnvilSaveConverter.class) {
                            loadedSaveList = WorldSaveScanner.scan(((AnvilSaveConverter)saveFormat).savesDirectory);
                        } else {
                            loadedSaveList = saveFormat.getSaveList();
                        }
                        checkCancelled();
                        Collections.sort(loadedSaveList);
                    } catch (CancellationException cancelled) {
                        // Lifecycle cancellation is expected; the generation check rejects its results.
                    } catch (AnvilConverterException anvilConverterException) {
                        error = anvilConverterException;
                        LOGGER.warn("Unable to refresh world selection list", anvilConverterException);
                    } catch (Throwable throwable) {
                        String message = throwable.getMessage();
                        error = new AnvilConverterException(message == null ? throwable.getClass().getName() : message);
                        LOGGER.warn("Unexpected failure while refreshing world selection list", throwable);
                    }

                    File pruneDirectory = null;
                    synchronized (LOCK) {
                        if (refreshGeneration == generation) {
                            if (error == null) {
                                cachedSaveList = loadedSaveList;
                                pendingSaveList = loadedSaveList;
                                pendingError = null;
                                pruneDirectory = pendingNeiLocalPrune;
                                pendingNeiLocalPrune = null;
                            } else {
                                pendingError = error;
                            }
                        }
                    }
                    if (pruneDirectory != null) {
                        pruneNeiLocal(pruneDirectory, loadedSaveList, refreshGeneration);
                    }

                    ISaveFormat rerun;
                    synchronized (LOCK) {
                        rerun = rerunFormat;
                        rerunFormat = null;
                        if (loaderThread == Thread.currentThread()) {
                            loaderThread = null;
                            loading = false;
                        }
                    }
                    if (rerun != null) {
                        startRefresh(rerun);
                    }
                }
            }, "RiftFlux World Selection Loader");
            newLoaderThread.setDaemon(true);
            newLoaderThread.setPriority(Thread.NORM_PRIORITY - 1);
            loaderThread = newLoaderThread;
        }
        newLoaderThread.start();
    }

    // Same rule as NEIClientConfig.reloadSaves: delete local NEI data for directories that are not listed worlds.
    private static void pruneNeiLocal(File neiLocalDirectory, List saveList, int refreshGeneration) {
        File[] entries = neiLocalDirectory.listFiles();
        if (entries == null || entries.length == 0) {
            return;
        }
        ObjectOpenHashSet<String> worldNames = new ObjectOpenHashSet<String>(saveList.size());
        for (Object world : saveList) {
            worldNames.add(((SaveFormatComparator)world).getFileName());
        }
        for (File entry : entries) {
            synchronized (LOCK) {
                if (refreshGeneration != generation) {
                    return;
                }
            }
            if (entry.isDirectory() && !worldNames.contains(entry.getName())) {
                try {
                    deleteRecursively(entry.toPath());
                } catch (IOException exception) {
                    LOGGER.warn("Unable to delete stale NEI world data " + entry, exception);
                }
            }
        }
    }

    private static void deleteRecursively(Path root) throws IOException {
        Files.walkFileTree(root, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) throws IOException {
                Files.delete(file);
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult postVisitDirectory(Path directory, IOException exception) throws IOException {
                if (exception != null) {
                    throw exception;
                }
                Files.delete(directory);
                return FileVisitResult.CONTINUE;
            }
        });
    }
}
