package com.voidsrift.riftflux.client.pets;

import com.voidsrift.riftflux.pets.PetRosterEntry;
import com.voidsrift.riftflux.pets.PetRosterOrdering;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

public final class ClientPetRoster {
    private static volatile List<PetRosterEntry> pets = Collections.emptyList();
    private static volatile Map<UUID, PetRosterEntry> petsByUuid = Collections.emptyMap();
    private static volatile boolean requiresOcarina = true;
    private static volatile boolean allowRenaming = true;
    private static UUID selectedPetUuid;
    private static UUID previewUuid;
    private static NBTTagCompound previewSnapshot;

    private ClientPetRoster() {
    }

    public static void apply(NBTTagCompound payload) {
        NBTTagList list = payload == null ? null : payload.getTagList("Pets", 10);
        List<PetRosterEntry> updated = new ArrayList<PetRosterEntry>(list == null ? 0 : list.tagCount());
        if (payload != null) {
            requiresOcarina = payload.getBoolean("RequiresOcarina");
            allowRenaming = payload.getBoolean("AllowRenaming");
            for (int i = 0; i < list.tagCount(); ++i) {
                PetRosterEntry entry = PetRosterEntry.readFromNBT(list.getCompoundTagAt(i));
                if (entry != null) {
                    updated.add(entry);
                }
            }
        }
        pets = Collections.unmodifiableList(updated);
        petsByUuid = index(updated);
        previewUuid = null;
        previewSnapshot = null;
        notifyScreen();
    }

    public static void applyEntry(NBTTagCompound tag) {
        PetRosterEntry updatedEntry = tag == null ? null : PetRosterEntry.readFromNBT(tag);
        if (updatedEntry == null) {
            return;
        }
        List<PetRosterEntry> current = pets;
        List<PetRosterEntry> updated = new ArrayList<PetRosterEntry>(current.size() + 1);
        for (int i = 0; i < current.size(); ++i) {
            updated.add(current.get(i));
        }
        boolean replaced = false;
        for (int i = 0; i < updated.size(); ++i) {
            if (updatedEntry.petUuid.equals(updated.get(i).petUuid)) {
                updated.set(i, updatedEntry);
                replaced = true;
                break;
            }
        }
        if (!replaced) {
            updated.add(updatedEntry);
        }
        Collections.sort(updated, PetRosterOrdering.INSTANCE);
        pets = Collections.unmodifiableList(updated);
        petsByUuid = index(updated);
        if (updatedEntry.petUuid.equals(previewUuid)) {
            previewUuid = null;
            previewSnapshot = null;
        }
        notifyScreen();
    }

    public static void applyPreview(UUID petUuid, NBTTagCompound snapshot) {
        previewUuid = petUuid;
        previewSnapshot = snapshot;
        notifyScreen();
    }

    public static NBTTagCompound getPreview(UUID petUuid) {
        return petUuid != null && petUuid.equals(previewUuid) ? previewSnapshot : null;
    }

    private static void notifyScreen() {
        if (Minecraft.getMinecraft().currentScreen instanceof GuiPetRoster) {
            ((GuiPetRoster) Minecraft.getMinecraft().currentScreen).onRosterUpdated();
        }
    }

    private static Map<UUID, PetRosterEntry> index(List<PetRosterEntry> entries) {
        Map<UUID, PetRosterEntry> indexed = new Object2ObjectOpenHashMap<UUID, PetRosterEntry>();
        for (PetRosterEntry entry : entries) {
            indexed.put(entry.petUuid, entry);
        }
        return indexed;
    }

    public static List<PetRosterEntry> getPets() {
        return pets;
    }

    public static PetRosterEntry get(UUID uuid) {
        return uuid == null ? null : petsByUuid.get(uuid);
    }

    public static boolean requiresOcarina() {
        return requiresOcarina;
    }

    public static boolean allowRenaming() {
        return allowRenaming;
    }

    public static UUID getSelectedPetUuid() {
        return selectedPetUuid;
    }

    public static void setSelectedPetUuid(UUID uuid) {
        selectedPetUuid = uuid;
    }

    public static int getTeleportCooldownSeconds(PetRosterEntry entry) {
        if (entry == null || entry.teleportCooldownUntil == Long.MIN_VALUE) {
            return 0;
        }
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft.theWorld == null) {
            return 0;
        }
        long remainingTicks = entry.teleportCooldownUntil - minecraft.theWorld.getTotalWorldTime();
        return remainingTicks <= 0L ? 0 : (int) Math.min(Integer.MAX_VALUE, (remainingTicks + 19L) / 20L);
    }
}
