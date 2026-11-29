package com.voidsrift.riftflux.morecreeps;

import com.voidsrift.riftflux.morecreeps.entity.EntityTrophy;
import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import com.voidsrift.riftflux.morecreeps.item.ItemAchievementIcon;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.Achievement;
import net.minecraftforge.common.AchievementPage;

/**
 * The 64 achievements of the original 1.2.5 More Creeps page, with the same names, grid layout, icons and chains.
 * Unlocking one spawns the celebration Trophy in front of the player, as 1.2.5 did.
 */
public final class MoreCreepsAchievements {
    public static Achievement frisbee;
    public static Achievement chugCola;
    public static Achievement guineaPigRadio;
    public static Achievement pyramid;
    public static Achievement lolliman;
    public static Achievement snowDevil;
    public static Achievement hunchback;
    public static Achievement camel;
    public static Achievement zebra;
    public static Achievement rockMonster;
    public static Achievement schlump;
    public static Achievement nonSwimmer;
    public static Achievement craftRocket;
    public static Achievement pigTaming;
    public static Achievement pigLevel5;
    public static Achievement pigLevel10;
    public static Achievement pigLevel20;
    public static Achievement pigHotel;
    public static Achievement rocketGiraffe;
    public static Achievement rocketRampage;
    public static Achievement floobKill;
    public static Achievement floobicide;
    public static Achievement gooKill;
    public static Achievement gooKill10;
    public static Achievement gooKill25;
    public static Achievement bumFlower;
    public static Achievement bumPot;
    public static Achievement bumLava;
    public static Achievement bucks100;
    public static Achievement bucks500;
    public static Achievement bucks1000;
    public static Achievement bubble10;
    public static Achievement bubble25;
    public static Achievement bubble50;
    public static Achievement bubble100;
    public static Achievement snow;
    public static Achievement snowTiny;
    public static Achievement snowTall;
    public static Achievement hotdogTaming;
    public static Achievement hotdogLevel5;
    public static Achievement hotdogLevel10;
    public static Achievement hotdogLevel25;
    public static Achievement hotdogHeaven;
    public static Achievement ram128;
    public static Achievement ram512;
    public static Achievement ram1024;
    public static Achievement goToHell;
    public static Achievement falseIdol;
    public static Achievement prisoner1;
    public static Achievement prisoner5;
    public static Achievement prisoner10;
    public static Achievement caveman1;
    public static Achievement caveman10;
    public static Achievement caveman50;
    public static Achievement cavemanIce1;
    public static Achievement cavemanIce5;
    public static Achievement cavemanIce10;
    public static Achievement horse1;
    public static Achievement horse5;
    public static Achievement horse10;
    public static Achievement ponyLevel5;
    public static Achievement ponyLevel10;
    public static Achievement ponyLevel25;
    public static Achievement ponyLevel50;

    /** Counter keys for {@link CreepsPlayerData#incrementCounter(String)} used by the tiered achievements. */
    public static final String COUNT_FLOOB_KILLS = "FloobKills";
    public static final String COUNT_GOO_KILLS = "GooGoatKills";
    public static final String COUNT_ROCKET_KILLS = "RocketKills";
    public static final String COUNT_PRISONERS = "PrisonersFreed";
    public static final String COUNT_CAVEMAN_KILLS = "CavemanKills";
    public static final String COUNT_CAVEMAN_ICE = "CavemenFreed";
    public static final String COUNT_PONIES_RAISED = "PoniesRaised";

    private static final int X = -2;
    private static final int Y = -2;

    private MoreCreepsAchievements() {
    }

    static void register() {
        frisbee = achievement("frisbee", X, Y, new ItemStack(CreepsItems.frisbee), null);
        chugCola = achievement("chugcola", X + 2, Y, new ItemStack(CreepsItems.blorpCola), null);
        guineaPigRadio = achievement("guineapigradio", X + 4, Y, new ItemStack(CreepsItems.guineaPigRadio), null);
        pyramid = achievement("pyramid", X + 6, Y, ItemAchievementIcon.stack(ItemAchievementIcon.PYRAMID), null);
        lolliman = achievement("lolliman", X + 8, Y, new ItemStack(CreepsItems.lolly), null);
        snowDevil = achievement("snowdevil", X + 2, Y + 2, new ItemStack(Blocks.snow), null);
        hunchback = achievement("hunchback", X + 4, Y + 2, new ItemStack(Items.cake), null);
        camel = achievement("camel", X + 6, Y + 2, ItemAchievementIcon.stack(ItemAchievementIcon.CAMEL), null);
        zebra = achievement("zebra", X + 8, Y + 2, ItemAchievementIcon.stack(ItemAchievementIcon.ZEBRA), null);
        rockMonster = achievement("rockmonster", X, Y + 2, ItemAchievementIcon.stack(ItemAchievementIcon.ROCK_MONSTER), null);
        schlump = achievement("schlump", X, Y + 4, new ItemStack(CreepsItems.babyJarFull), null);
        nonSwimmer = achievement("nonswimmer", X + 2, Y + 4, ItemAchievementIcon.stack(ItemAchievementIcon.NON_SWIMMER), null);
        craftRocket = achievement("craftrocket", X + 4, Y + 4, new ItemStack(CreepsItems.rocket), null);
        pigTaming = achievement("pigtaming", X, Y + 6, ItemAchievementIcon.stack(ItemAchievementIcon.PIG), null);
        pigLevel5 = achievement("level5", X + 2, Y + 6, ItemAchievementIcon.stack(ItemAchievementIcon.PIG), pigTaming);
        pigLevel10 = achievement("level10", X + 4, Y + 6, ItemAchievementIcon.stack(ItemAchievementIcon.PIG), pigLevel5);
        pigLevel20 = achievement("level20", X + 6, Y + 6, ItemAchievementIcon.stack(ItemAchievementIcon.PIG), pigLevel10);
        pigHotel = achievement("pighotel", X + 8, Y + 6, ItemAchievementIcon.stack(ItemAchievementIcon.PIG), pigLevel20);
        rocketGiraffe = achievement("rocketgiraffe", X, Y + 8, new ItemStack(CreepsItems.rocket), null);
        rocketRampage = achievement("rocketrampage", X + 2, Y + 8, new ItemStack(CreepsItems.rocket), rocketGiraffe);
        floobKill = achievement("floobkill", X, Y + 10, ItemAchievementIcon.stack(ItemAchievementIcon.FLOOB), null);
        floobicide = achievement("floobicide", X + 2, Y + 10, ItemAchievementIcon.stack(ItemAchievementIcon.FLOOB), floobKill);
        gooKill = achievement("gookill", X, Y + 12, new ItemStack(CreepsItems.gooDonut), null);
        gooKill10 = achievement("gookill10", X + 2, Y + 12, new ItemStack(CreepsItems.gooDonut), gooKill);
        gooKill25 = achievement("gookill25", X + 4, Y + 12, new ItemStack(CreepsItems.gooDonut), gooKill10);
        bumFlower = achievement("bumflower", X, Y + 14, new ItemStack(Blocks.yellow_flower), null);
        bumPot = achievement("bumpot", X + 2, Y + 14, new ItemStack(Items.bucket), bumFlower);
        bumLava = achievement("bumlava", X + 4, Y + 14, new ItemStack(Items.lava_bucket), bumPot);
        bucks100 = achievement("achieve100bucks", X, Y + 16, new ItemStack(CreepsItems.money), null);
        bucks500 = achievement("achieve500bucks", X + 2, Y + 16, new ItemStack(CreepsItems.money), bucks100);
        bucks1000 = achievement("achieve1000bucks", X + 4, Y + 16, new ItemStack(CreepsItems.money), bucks500);
        bubble10 = achievement("achieve10bubble", X, Y + 18, ItemAchievementIcon.stack(ItemAchievementIcon.BUBBLE), null);
        bubble25 = achievement("achieve25bubble", X + 2, Y + 18, ItemAchievementIcon.stack(ItemAchievementIcon.BUBBLE), bubble10);
        bubble50 = achievement("achieve50bubble", X + 4, Y + 18, ItemAchievementIcon.stack(ItemAchievementIcon.BUBBLE), bubble25);
        bubble100 = achievement("achieve100bubble", X + 6, Y + 18, ItemAchievementIcon.stack(ItemAchievementIcon.BUBBLE), bubble50);
        snow = achievement("achievesnow", X, Y + 20, new ItemStack(Items.snowball), null);
        snowTiny = achievement("achievesnowtiny", X + 2, Y + 20, new ItemStack(Items.snowball), null);
        snowTall = achievement("achievesnowtall", X + 4, Y + 20, new ItemStack(Items.snowball), null);
        hotdogTaming = achievement("hotdogtaming", X, Y + 22, ItemAchievementIcon.stack(ItemAchievementIcon.HOTDOG), null);
        hotdogLevel5 = achievement("levelhotdog5", X + 2, Y + 22, ItemAchievementIcon.stack(ItemAchievementIcon.HOTDOG), hotdogTaming);
        hotdogLevel10 = achievement("levelhotdog10", X + 4, Y + 22, ItemAchievementIcon.stack(ItemAchievementIcon.HOTDOG), hotdogLevel5);
        hotdogLevel25 = achievement("levelhotdog25", X + 6, Y + 22, ItemAchievementIcon.stack(ItemAchievementIcon.HOTDOG), hotdogLevel10);
        hotdogHeaven = achievement("hotdogheaven", X + 8, Y + 22, ItemAchievementIcon.stack(ItemAchievementIcon.HOTDOG), hotdogLevel25);
        ram128 = achievement("ram128", X, Y + 24, new ItemStack(CreepsItems.ram16k), null);
        ram512 = achievement("ram512", X + 2, Y + 24, new ItemStack(CreepsItems.ram16k), ram128);
        ram1024 = achievement("ram1024", X + 4, Y + 24, new ItemStack(CreepsItems.ram16k), ram512);
        goToHell = achievement("gotohell", X, Y + 26, ItemAchievementIcon.stack(ItemAchievementIcon.HELL), null);
        falseIdol = achievement("falseidol", X + 2, Y + 26, ItemAchievementIcon.stack(ItemAchievementIcon.HELL), goToHell);
        prisoner1 = achievement("achieveprisoner", X, Y + 28, new ItemStack(Blocks.iron_bars), null);
        prisoner5 = achievement("achieve5prisoner", X + 2, Y + 28, new ItemStack(Blocks.iron_bars), prisoner1);
        prisoner10 = achievement("achieve10prisoner", X + 4, Y + 28, new ItemStack(Blocks.iron_bars), prisoner5);
        caveman1 = achievement("achieve1caveman", X, Y + 30, ItemAchievementIcon.stack(ItemAchievementIcon.CAVEMAN), null);
        caveman10 = achievement("achieve10caveman", X + 2, Y + 30, ItemAchievementIcon.stack(ItemAchievementIcon.CAVEMAN), caveman1);
        caveman50 = achievement("achieve50caveman", X + 4, Y + 30, ItemAchievementIcon.stack(ItemAchievementIcon.CAVEMAN), caveman10);
        cavemanIce1 = achievement("achieve1cavemanice", X + 8, Y + 30, ItemAchievementIcon.stack(ItemAchievementIcon.CAVEMAN), null);
        cavemanIce5 = achievement("achieve5cavemanice", X + 10, Y + 30, ItemAchievementIcon.stack(ItemAchievementIcon.CAVEMAN), cavemanIce1);
        cavemanIce10 = achievement("achieve10cavemanice", X + 12, Y + 30, ItemAchievementIcon.stack(ItemAchievementIcon.CAVEMAN), cavemanIce5);
        horse1 = achievement("achieve1horse", X, Y + 32, ItemAchievementIcon.stack(ItemAchievementIcon.HORSE), null);
        horse5 = achievement("achieve5horse", X + 2, Y + 32, ItemAchievementIcon.stack(ItemAchievementIcon.HORSE), horse1);
        horse10 = achievement("achieve10horse", X + 4, Y + 32, ItemAchievementIcon.stack(ItemAchievementIcon.HORSE), horse5);
        ponyLevel5 = achievement("achieveponylevel5", X + 8, Y + 32, ItemAchievementIcon.stack(ItemAchievementIcon.HORSE), null);
        ponyLevel10 = achievement("achieveponylevel10", X + 10, Y + 32, ItemAchievementIcon.stack(ItemAchievementIcon.HORSE), ponyLevel5);
        ponyLevel25 = achievement("achieveponylevel25", X + 12, Y + 32, ItemAchievementIcon.stack(ItemAchievementIcon.HORSE), ponyLevel10);
        ponyLevel50 = achievement("achieveponylevel50", X + 14, Y + 32, ItemAchievementIcon.stack(ItemAchievementIcon.HORSE), ponyLevel25);

        AchievementPage.registerAchievementPage(new AchievementPage(net.minecraft.util.StatCollector.translateToLocal("achievement.morecreeps.page"),
                frisbee, guineaPigRadio, goToHell, chugCola, pigTaming, pigLevel5, pigLevel10, pigLevel20, rocketGiraffe,
                craftRocket, rocketRampage, pyramid, floobKill, floobicide, gooKill, gooKill10, gooKill25, snowDevil, hunchback,
                rockMonster, bumFlower, bumPot, bumLava, bucks100, bucks500, bucks1000, pigHotel, bubble10, bubble25, bubble50,
                bubble100, snow, snowTiny, snowTall, hotdogLevel5, hotdogLevel10, hotdogLevel25, hotdogHeaven, hotdogTaming,
                ram128, ram512, ram1024, falseIdol, camel, lolliman, zebra, schlump, nonSwimmer, prisoner1, prisoner5,
                prisoner10, caveman1, caveman10, caveman50, horse1, horse5, horse10, cavemanIce1, cavemanIce5, cavemanIce10,
                ponyLevel5, ponyLevel10, ponyLevel25, ponyLevel50));
    }

    private static Achievement achievement(String name, int column, int row, ItemStack icon, Achievement parent) {
        Achievement achievement = new Achievement(
                "achievement." + MoreCreeps.MODID + "." + name,
                MoreCreeps.MODID + "." + name,
                column, row, icon, parent);
        if (parent == null) {
            achievement.initIndependentStat();
        }
        achievement.registerStat();
        return achievement;
    }

    public static boolean hasAchievement(EntityPlayer player, Achievement achievement) {
        return player instanceof EntityPlayerMP
                && ((EntityPlayerMP) player).func_147099_x().hasAchievementUnlocked(achievement);
    }

    /** Grants {@code achievement} once (server side), spawning the Trophy in front of the player like 1.2.5. */
    public static void grant(EntityPlayer player, Achievement achievement) {
        if (!(player instanceof EntityPlayerMP) || achievement == null || hasAchievement(player, achievement)
                || !((EntityPlayerMP) player).func_147099_x().canUnlockAchievement(achievement)) {
            return;
        }

        player.triggerAchievement(achievement);

        if (hasAchievement(player, achievement)) {
            spawnTrophy(player);
        }
    }

    /** Spawns the celebration Trophy in front of {@code player} with the achievement sound (server side). */
    public static void spawnTrophy(EntityPlayer player) {
        EntityTrophy trophy = new EntityTrophy(player.worldObj);
        trophy.positionCorrectlyAround(player);
        trophy.playSound(CreepsSounds.achievementSound, 1.0F, 1.0F);
        player.worldObj.spawnEntityInWorld(trophy);
    }

    /**
     * Adds one to a saved per-player counter and grants each tier whose threshold is reached. {@code tiers} and
     * {@code thresholds} are parallel, lowest tier first.
     */
    public static void progress(EntityPlayer player, String counter, int[] thresholds, Achievement... tiers) {
        if (!(player instanceof EntityPlayerMP)) {
            return;
        }
        int count = CreepsPlayerData.get(player).incrementCounter(counter);
        for (int i = 0; i < tiers.length; i++) {
            if (count >= thresholds[i]) {
                grant(player, tiers[i]);
            }
        }
    }
}
