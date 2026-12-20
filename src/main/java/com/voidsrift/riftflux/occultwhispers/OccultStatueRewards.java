package com.voidsrift.riftflux.occultwhispers;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;

import com.voidsrift.riftflux.util.ConfigItemRules;
import cpw.mods.fml.common.registry.GameRegistry;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

final class OccultStatueRewards {
    private static final String KEY = "occultwhispers.StatueRewards";
    private static final Logger LOG = LogManager.getLogger("RiftFlux");
    private static Map<String, OccultStatueRewards> byShrine;
    private final List<Rule> exchanges = new ArrayList<>();
    private final List<Rule> milestones = new ArrayList<>();
    private final List<Rule> counts = new ArrayList<>();

    private OccultStatueRewards() {}

    static void load() {
        Map<String, OccultStatueRewards> parsed = new Object2ObjectOpenHashMap<>();
        for (String raw : OccultWhispersConfig.statueRewardRules) {
            String text = raw.trim();
            if (text.isEmpty() || text.startsWith("#")) continue;
            String[] p = text.split("\\|", -1);
            for (int i = 0; i < p.length; i++) p[i] = p[i].trim();
            if (!addRule(parsed, p)) LOG.warn("{}: invalid rule '{}'", KEY, raw);
        }
        for (OccultStatueRewards rules : parsed.values()) {
            rules.exchanges.sort(Comparator.comparingInt((Rule rule) -> rule.threshold).reversed());
        }
        byShrine = parsed.isEmpty() ? null : parsed;
    }

    private static boolean addRule(Map<String, OccultStatueRewards> parsed, String[] p) {
        boolean exchange = "offering".equals(p[0]);
        boolean milestone = "milestone".equals(p[0]);
        if (p.length != (exchange ? 7 : 5) || (!exchange && !milestone && !"count".equals(p[0]))) return false;
        String shrine = p[1];
        Block block = GameRegistry.findBlock("riftflux", "occultwhispers_" + shrine + "_statue");
        if (!(block instanceof CultStatue) && !"lord".equals(shrine)) return false;
        try {
            int threshold = Integer.parseInt(p[2]);
            if (threshold < 0 || (!exchange && !milestone && threshold == 0)) return false;
            int output = p.length - 2;
            ConfigItemRules reward = ConfigItemRules.parse(new String[]{p[output]}, 0, false, LOG, KEY);
            Item item = reward.size() == 1 ? reward.item(0) : null;
            int amount = Integer.parseInt(p[output + 1]);
            if (item == null || reward.meta(0) < 0 || reward.meta(0) > Short.MAX_VALUE || amount <= 0
                    || amount > item.getItemStackLimit(new ItemStack(item, 1, reward.meta(0)))) return false;
            ConfigItemRules input = exchange ? ConfigItemRules.parse(new String[]{p[3]}, 0, false, LOG, KEY) : null;
            int inputCount = exchange ? Integer.parseInt(p[4]) : 0;
            if (exchange && (input.isEmpty() || inputCount <= 0 || inputCount > 64)) return false;
            OccultStatueRewards rules = parsed.computeIfAbsent(shrine, key -> new OccultStatueRewards());
            List<Rule> list = exchange ? rules.exchanges : milestone ? rules.milestones : rules.counts;
            if (milestone) for (Rule existing : list) if (existing.threshold == threshold) return false;
            list.add(new Rule(threshold, input, inputCount, new ItemStack(item, amount, reward.meta(0))));
            return true;
        } catch (NumberFormatException ignored) {
            return false;
        }
    }

    static OccultStatueRewards forShrine(String shrine) {
        return byShrine == null ? null : byShrine.get(shrine);
    }

    boolean exchange(String shrine, int tier, EntityPlayer player, ItemStack held, OccultWhispersPlayerData data) {
        if (held == null) return false;
        for (Rule rule : exchanges) {
            if (tier >= rule.threshold && held.stackSize >= rule.cost && rule.input.matches(held)) {
                CultStatue.consume(player, held, rule.cost);
                give(player, rule.reward);
                offered(shrine, player, data);
                return true;
            }
        }
        return false;
    }

    void offered(String shrine, EntityPlayer player, OccultWhispersPlayerData data) {
        if (counts.isEmpty()) return;
        NBTTagCompound progress = progress(shrine, data);
        long count = progress.getLong("Offerings") + 1;
        progress.setLong("Offerings", count);
        for (Rule rule : counts) {
            if (count % rule.threshold == 0) give(player, rule.reward);
        }
    }

    void milestones(String shrine, int tier, EntityPlayer player, OccultWhispersPlayerData data) {
        for (Rule rule : milestones) {
            if (tier < rule.threshold) continue;
            NBTTagCompound progress = progress(shrine, data);
            if (!progress.getBoolean(rule.claim)) {
                progress.setBoolean(rule.claim, true);
                give(player, rule.reward);
            }
        }
    }

    private static NBTTagCompound progress(String shrine, OccultWhispersPlayerData data) {
        if (data.statueRewards == null) data.statueRewards = new NBTTagCompound();
        if (data.statueRewards.hasKey(shrine, 10)) return data.statueRewards.getCompoundTag(shrine);
        NBTTagCompound progress = new NBTTagCompound();
        data.statueRewards.setTag(shrine, progress);
        return progress;
    }

    private static void give(EntityPlayer player, ItemStack reward) {
        ItemStack stack = reward.copy();
        if (!player.inventory.addItemStackToInventory(stack)) player.dropPlayerItemWithRandomChoice(stack, false);
    }

    private static final class Rule {
        final int threshold;
        final ConfigItemRules input;
        final int cost;
        final ItemStack reward;
        final String claim;

        Rule(int threshold, ConfigItemRules input, int cost, ItemStack reward) {
            this.threshold = threshold;
            this.input = input;
            this.cost = cost;
            this.reward = reward;
            claim = "Tier" + threshold;
        }
    }
}
