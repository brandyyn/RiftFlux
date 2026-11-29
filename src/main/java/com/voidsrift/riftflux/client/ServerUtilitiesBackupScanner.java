package com.voidsrift.riftflux.client;

import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import serverutils.lib.util.compression.ICompress;
import serverutils.task.backup.BackupTask;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * Background replacement for ServerUtilities' GuiRestoreBackup.preProcess, which opens every backup archive on the
 * client thread to read its world name. Results are published here and installed into GuiRestoreBackup's static
 * fields on the client thread by MixinGuiRestoreBackup_AsyncBackupScan. Only loaded when that mixin is enabled.
 */
public final class ServerUtilitiesBackupScanner {
    private static final Object LOCK = new Object();

    private static Thread scanThread;
    private static volatile Result pendingResult;

    private ServerUtilitiesBackupScanner() {
    }

    public static void request() {
        Thread thread;
        synchronized (LOCK) {
            // A running scan publishes its result; GuiRestoreBackup.needsRefresh requests another if the folder changed since.
            if (scanThread != null) {
                return;
            }
            thread = new Thread(new Runnable() {
                @Override
                public void run() {
                    Result result = null;
                    try {
                        result = scan();
                    } finally {
                        synchronized (LOCK) {
                            if (result != null) {
                                pendingResult = result;
                            }
                            scanThread = null;
                        }
                    }
                }
            }, "RiftFlux ServerUtilities Backup Scanner");
            thread.setDaemon(true);
            thread.setPriority(Thread.NORM_PRIORITY - 1);
            scanThread = thread;
        }
        thread.start();
    }

    /** Returns and clears the latest finished scan, or null. Called on the client thread. */
    public static Result consume() {
        // Read every frame while the world list is shown; skip the lock in the common no-result case.
        if (pendingResult == null) {
            return null;
        }
        synchronized (LOCK) {
            Result result = pendingResult;
            pendingResult = null;
            return result;
        }
    }

    // Same contents as GuiRestoreBackup.preProcess: every listed file is recorded, and files whose world name
    // cannot be read are left out of the per-world map.
    private static Result scan() {
        File[] files = BackupTask.BACKUP_FOLDER.listFiles();
        if (files == null) {
            return null;
        }
        ICompress compressor = ICompress.createCompressor();
        ObjectOpenHashSet<File> allFiles = new ObjectOpenHashSet<File>(files.length);
        Object2ObjectOpenHashMap<String, List<File>> worldBackups = new Object2ObjectOpenHashMap<String, List<File>>();
        for (File file : files) {
            allFiles.add(file);
            try {
                String worldName = compressor.getWorldName(file);
                if (worldName != null) {
                    List<File> backups = worldBackups.get(worldName);
                    if (backups == null) {
                        backups = new ObjectArrayList<File>();
                        worldBackups.put(worldName, backups);
                    }
                    backups.add(file);
                }
            } catch (IOException ignored) {
                // preProcess skips unreadable archives the same way.
            }
        }
        return new Result(allFiles, worldBackups);
    }

    public static final class Result {
        public final ObjectOpenHashSet<File> allFiles;
        public final Object2ObjectMap<String, List<File>> worldBackups;

        Result(ObjectOpenHashSet<File> allFiles, Object2ObjectMap<String, List<File>> worldBackups) {
            this.allFiles = allFiles;
            this.worldBackups = worldBackups;
        }
    }
}
