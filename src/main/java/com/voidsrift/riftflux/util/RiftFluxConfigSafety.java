package com.voidsrift.riftflux.util;

import cpw.mods.fml.common.FMLLog;
import net.minecraftforge.common.config.ConfigCategory;
import net.minecraftforge.common.config.Configuration;

import java.io.BufferedWriter;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Protects RiftFlux's shared Forge config from malformed braces and partial writes. */
public final class RiftFluxConfigSafety {
    private static final String LEGACY_LAST_GOOD_SUFFIX = ".lastgood";
    private static final String LEGACY_SAVE_IN_PROGRESS_SUFFIX = ".save-in-progress";

    private RiftFluxConfigSafety() {
    }

    /** Must run before Forge constructs a Configuration for riftflux.cfg. */
    public static synchronized void prepare(File file) {
        if (file == null || !"riftflux.cfg".equalsIgnoreCase(file.getName())) {
            return;
        }

        try {
            prepareAndRead(file);
        } catch (IOException e) {
            throw new IllegalStateException("Could not safely prepare RiftFlux config " + file + ".", e);
        }
    }

    /** Must run before a shared RiftFlux Configuration is reloaded. */
    public static synchronized void prepare(Configuration configuration) {
        if (configuration != null && !configuration.isChild) {
            prepare(configuration.getConfigFile());
        }
    }

    /** Writes a validated candidate atomically; damaged copies are made only after corruption is detected. */
    public static synchronized void save(Configuration configuration) {
        if (configuration == null) {
            return;
        }
        File file = configuration.getConfigFile();
        if (!"riftflux.cfg".equalsIgnoreCase(file.getName()) || configuration.isChild) {
            configuration.save();
            return;
        }

        ConfigCommentWrapper.wrapAll(configuration);
        try {
            prepareAndRead(file);
        } catch (IOException e) {
            throw new IllegalStateException("Could not safely prepare RiftFlux config " + file + ".", e);
        }

        byte[] saved;
        try {
            saved = serialize(configuration);
        } catch (IOException e) {
            throw new IllegalStateException("Could not safely write RiftFlux config " + file + ".", e);
        }
        // Forge does not count comment edits as changes. Compare the written
        // form instead so files with old unwrapped comments are refreshed,
        // while an identical file is still left untouched.
        if (!configuration.hasChanged() && sameAsFile(file, saved)) {
            return;
        }

        if (saved.length > 0 && inspect(decode(saved)).isValid()) {
            try {
                replaceFile(file.toPath(), saved);
            } catch (IOException e) {
                throw new IllegalStateException("Could not safely save RiftFlux config " + file + ".", e);
            }
            return;
        }

        if (saved.length > 0) {
            try {
                preserveDamagedFile(file, saved);
            } catch (IOException e) {
                throw new IllegalStateException("Could not preserve rejected RiftFlux config output for " + file + ".", e);
            }
        }
        FMLLog.severe("[RiftFlux] Rejected malformed config output for %s; the previous config was left untouched.",
                file.getName());
    }

    private static boolean sameAsFile(File file, byte[] candidate) {
        if (!file.isFile()) {
            return false;
        }
        try {
            return java.util.Arrays.equals(Files.readAllBytes(file.toPath()), candidate);
        } catch (IOException e) {
            // An unreadable file cannot be shown identical; write the candidate.
            return false;
        }
    }

    private static byte[] serialize(Configuration configuration) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(output, configuration.defaultEncoding))) {
            writer.write("# Configuration file");
            writer.newLine();
            writer.newLine();

            String version = configuration.getDefinedConfigVersion();
            if (version != null) {
                writer.write("~CONFIG_VERSION: " + version);
                writer.newLine();
                writer.newLine();
            }

            for (String categoryName : configuration.getCategoryNames()) {
                ConfigCategory category = configuration.getCategory(categoryName);
                if (!category.isChild()) {
                    category.write(writer, 0);
                    writer.newLine();
                }
            }
        }
        return output.toByteArray();
    }

    private static byte[] prepareAndRead(File file) throws IOException {
        if (file == null || !"riftflux.cfg".equalsIgnoreCase(file.getName())) {
            return null;
        }

        recoverInterruptedSave(file);
        if (!file.isFile() || file.length() == 0L) {
            return null;
        }

        byte[] contents = Files.readAllBytes(file.toPath());
        Inspection inspection = inspect(decode(contents));
        if (inspection.isValid()) {
            return contents;
        }

        if (!inspection.extraClosingBraces.isEmpty() && !inspection.hasOtherError) {
            byte[] repaired = removeLines(contents, inspection.extraClosingBraces);
            if (inspect(decode(repaired)).isValid()) {
                File backup = preserveDamagedFile(file, contents);
                replaceFile(file.toPath(), repaired);
                FMLLog.warning("[RiftFlux] Removed unmatched closing brace(s) from %s. Original saved as %s.",
                        file.getName(), backup.getName());
                return repaired;
            }
        }

        File backup = preserveDamagedFile(file, contents);
        byte[] lastGood = readLastGood(file);
        if (lastGood != null) {
            replaceFile(file.toPath(), lastGood);
            FMLLog.warning("[RiftFlux] Restored malformed %s from its last known good backup.", file.getName());
            return lastGood;
        }

        throw new IllegalStateException("RiftFlux config is malformed and no valid backup exists. "
                + "The original was preserved as " + backup.getName() + ".");
    }

    private static void recoverInterruptedSave(File file) throws IOException {
        File marker = legacySaveInProgressFile(file);
        if (!marker.isFile()) {
            return;
        }

        byte[] recovery = readLastGood(file);
        if (recovery == null) {
            throw new IllegalStateException("RiftFlux config save was interrupted, but no valid checkpoint exists for "
                    + file + ". The current file was left untouched.");
        }

        byte[] interruptedOutput = readFileIfPresent(file);
        if (interruptedOutput != null && interruptedOutput.length > 0) {
            preserveDamagedFile(file, interruptedOutput);
        }
        replaceFile(file.toPath(), recovery);
        Files.deleteIfExists(marker.toPath());
        FMLLog.warning("[RiftFlux] Restored %s after an interrupted config save.", file.getName());
    }

    private static byte[] readFileIfPresent(File file) {
        if (!file.isFile()) {
            return null;
        }
        try {
            return Files.readAllBytes(file.toPath());
        } catch (IOException e) {
            throw new IllegalStateException("Could not read RiftFlux config " + file + ".", e);
        }
    }

    private static byte[] readLastGood(File file) throws IOException {
        File backup = legacyLastGoodFile(file);
        if (!backup.isFile() || backup.length() == 0L) {
            return null;
        }
        byte[] contents = Files.readAllBytes(backup.toPath());
        return inspect(decode(contents)).isValid() ? contents : null;
    }

    private static File legacyLastGoodFile(File file) {
        return new File(file.getAbsolutePath() + LEGACY_LAST_GOOD_SUFFIX);
    }

    private static File legacySaveInProgressFile(File file) {
        return new File(file.getAbsolutePath() + LEGACY_SAVE_IN_PROGRESS_SUFFIX);
    }

    private static File damagedBackup(File file) {
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss_SSS", Locale.ROOT).format(new Date());
        File backup = new File(file.getAbsolutePath() + ".damaged-" + timestamp + ".bak");
        int suffix = 1;
        while (backup.exists()) {
            backup = new File(file.getAbsolutePath() + ".damaged-" + timestamp + "-" + suffix++ + ".bak");
        }
        return backup;
    }

    private static File preserveDamagedFile(File file, byte[] contents) throws IOException {
        File backup = damagedBackup(file);
        Files.write(backup.toPath(), contents);
        return backup;
    }

    private static void replaceFile(Path destination, byte[] contents) throws IOException {
        Path parent = destination.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Path temporary = Files.createTempFile(parent, destination.getFileName().toString(), ".riftflux-tmp");
        try {
            Files.write(temporary, contents);
            Files.move(temporary, destination, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private static byte[] removeLines(byte[] contents, List<LineSpan> lines) {
        String text = decode(contents);
        StringBuilder result = new StringBuilder(text.length());
        int copiedThrough = 0;
        for (LineSpan line : lines) {
            result.append(text, copiedThrough, line.start);
            copiedThrough = line.end;
        }
        result.append(text, copiedThrough, text.length());
        return encode(result.toString(), contents);
    }

    private static String decode(byte[] contents) {
        if (contents.length >= 2 && (contents[0] & 0xFF) == 0xFF && (contents[1] & 0xFF) == 0xFE) {
            return new String(contents, StandardCharsets.UTF_16LE);
        }
        if (contents.length >= 2 && (contents[0] & 0xFF) == 0xFE && (contents[1] & 0xFF) == 0xFF) {
            return new String(contents, StandardCharsets.UTF_16BE);
        }
        return new String(contents, StandardCharsets.UTF_8);
    }

    private static byte[] encode(String text, byte[] template) {
        if (template.length >= 2 && (template[0] & 0xFF) == 0xFF && (template[1] & 0xFF) == 0xFE) {
            return text.getBytes(StandardCharsets.UTF_16LE);
        }
        if (template.length >= 2 && (template[0] & 0xFF) == 0xFE && (template[1] & 0xFF) == 0xFF) {
            return text.getBytes(StandardCharsets.UTF_16BE);
        }
        return text.getBytes(StandardCharsets.UTF_8);
    }

    private static Inspection inspect(String text) {
        List<LineSpan> extraClosingBraces = new ArrayList<LineSpan>();
        int depth = 0;
        int lineStart = 0;
        boolean inList = false;
        boolean hasOtherError = false;

        while (lineStart < text.length()) {
            int lineEnd = lineStart;
            while (lineEnd < text.length() && text.charAt(lineEnd) != '\r' && text.charAt(lineEnd) != '\n') {
                lineEnd++;
            }
            int nextLine = lineEnd;
            if (nextLine < text.length() && text.charAt(nextLine) == '\r') nextLine++;
            if (nextLine < text.length() && text.charAt(nextLine) == '\n') nextLine++;

            String line = text.substring(lineStart, lineEnd);
            boolean hasBom = lineStart == 0 && line.startsWith("\uFEFF");
            String trimmed = (hasBom ? line.substring(1) : line).trim();
            if (inList) {
                if (trimmed.equals(">")) {
                    inList = false;
                } else if (trimmed.startsWith(">")) {
                    inList = false;
                }
                lineStart = nextLine;
                continue;
            }
            if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                lineStart = nextLine;
                continue;
            }

            boolean quoted = false;
            boolean hasNameChar = false;
            for (int i = hasBom ? 1 : 0; i < line.length(); i++) {
                char c = line.charAt(i);
                if (quoted) {
                    if (c == '"') {
                        quoted = false;
                    } else {
                        hasNameChar = true;
                    }
                    continue;
                }
                if (c == '#') break;
                if (c == '"') {
                    if (!hasNameChar) {
                        quoted = true;
                    }
                    continue;
                }
                if (c == '=') {
                    if (depth == 0 || !hasNameChar) {
                        hasOtherError = true;
                    }
                    break;
                }
                if (c == '<') {
                    if (i == line.length() - 1 && depth > 0 && hasNameChar) {
                        inList = true;
                    } else {
                        hasOtherError = true;
                    }
                    break;
                }
                if (c == '>') {
                    hasOtherError = true;
                    break;
                }
                if (c == '{') {
                    if (!hasNameChar) {
                        hasOtherError = true;
                    }
                    depth++;
                } else if (c == '}') {
                    if (depth == 0) {
                        if ("}".equals(trimmed)) {
                            extraClosingBraces.add(new LineSpan(lineStart, nextLine));
                        } else {
                            hasOtherError = true;
                        }
                    } else {
                        depth--;
                    }
                } else if (c == ':') {
                    if (!hasNameChar) {
                        hasOtherError = true;
                    }
                    hasNameChar = false;
                } else if (c != '~') {
                    if (Character.isLetterOrDigit(c)
                            || Character.isWhitespace(c)
                            || Configuration.ALLOWED_CHARS.indexOf(c) != -1) {
                        if (!Character.isWhitespace(c)) {
                            hasNameChar = true;
                        }
                    } else {
                        hasOtherError = true;
                        break;
                    }
                }
            }
            if (quoted) {
                hasOtherError = true;
            }
            lineStart = nextLine;
        }

        if (depth != 0 || inList) {
            hasOtherError = true;
        }
        return new Inspection(extraClosingBraces, hasOtherError);
    }

    private static final class Inspection {
        private final List<LineSpan> extraClosingBraces;
        private final boolean hasOtherError;

        private Inspection(List<LineSpan> extraClosingBraces, boolean hasOtherError) {
            this.extraClosingBraces = extraClosingBraces;
            this.hasOtherError = hasOtherError;
        }

        private boolean isValid() {
            return extraClosingBraces.isEmpty() && !hasOtherError;
        }
    }

    private static final class LineSpan {
        private final int start;
        private final int end;

        private LineSpan(int start, int end) {
            this.start = start;
            this.end = end;
        }
    }

}
