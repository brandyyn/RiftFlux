/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.init.Items
 *  net.minecraft.item.ItemStack
 *  net.minecraft.nbt.NBTBase
 *  net.minecraft.nbt.NBTTagCompound
 *  net.minecraft.nbt.NBTTagList
 *  net.minecraft.nbt.NBTTagString
 *  net.minecraft.util.EnumChatFormatting
 */
package net.nmccoy.legendgear;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.util.StatCollector;

public class Fortunes {
    public List<String> fortunes = new ArrayList<String>();
    public List<String> ritualHints = new ArrayList<String>();
    public Random rand = new Random();

    public Fortunes() {
        this.storeFortunes();
    }

    /** Returns a fortune lang key; the receiving client translates it. */
    public String randomFortune() {
        return this.fortunes.get(this.rand.nextInt(this.fortunes.size()));
    }

    public String randomRitualHint() {
        return this.ritualHints.get(this.rand.nextInt(this.ritualHints.size()));
    }

    public ItemStack makeRitualNotebook() {
        ItemStack book = new ItemStack(Items.written_book);
        if (!book.hasTagCompound()) {
            book.setTagCompound(new NBTTagCompound());
        }
        NBTTagCompound tag = book.getTagCompound();
        // Written books store plain text, so the book is translated with the server's language when created.
        tag.setString("title", StatCollector.translateToLocal("book.legendgear.ritual_primer.title"));
        tag.setString("author", StatCollector.translateToLocal("book.legendgear.ritual_primer.author"));
        NBTTagList pages = new NBTTagList();
        for (String hint : this.ritualHints) {
            String page = StatCollector.translateToLocal(hint + ".title") + "\n\n" + StatCollector.translateToLocal(hint + ".body");
            pages.appendTag((NBTBase)new NBTTagString(page));
        }
        tag.setTag("pages", (NBTBase)pages);
        return book;
    }

    public void storeFortunes() {
        this.fortunes.add("text.legendgear.fortune.don_t_believe_everything_you_eat");
        this.fortunes.add("text.legendgear.fortune.they_say_the_best_defense_is");
        this.fortunes.add("text.legendgear.fortune.emeralds_don_t_grow_on_trees");
        this.fortunes.add("text.legendgear.fortune.health_begets_wealth");
        this.fortunes.add("text.legendgear.fortune.herobrine_isn_t_real");
        this.fortunes.add("text.legendgear.fortune.this_cookie_intentionally_left_blank");
        this.fortunes.add("text.legendgear.fortune.they_say_the_phoenix_likes_sunflowers");
        this.fortunes.add("text.legendgear.fortune.things_that_like_fire_don_t");
        this.fortunes.add("text.legendgear.fortune.wet_things_are_more_conductive");
        this.fortunes.add("text.legendgear.fortune.don_t_get_sloppy_when_working");
        this.fortunes.add("text.legendgear.fortune.the_full_moon_is_magical");
        this.fortunes.add("text.legendgear.fortune.don_t_waste_moonlight_by_sleeping");
        this.fortunes.add("text.legendgear.fortune.nudity_is_magical");
        this.fortunes.add("text.legendgear.fortune.magic_begins_and_ends_with_the");
        this.fortunes.add("text.legendgear.fortune.don_t_bother_with_astrology");
        this.fortunes.add("text.legendgear.fortune.look_up_to_see_something_blue");
        this.fortunes.add("text.legendgear.fortune.the_thing_that_s_about_to");
        this.fortunes.add("text.legendgear.fortune.fortune_cookies_are_magical");
        this.fortunes.add("text.legendgear.fortune.stardust_is_magical");
        this.fortunes.add("text.legendgear.fortune.you_are_magical");
        this.fortunes.add("text.legendgear.fortune.redstone_connects_things_to_other_things");
        this.fortunes.add("text.legendgear.fortune.gold_is_a_very_pure_element");
        this.fortunes.add("text.legendgear.fortune.sometimes_these_things_are_useless");
        this.fortunes.add("text.legendgear.fortune.friendship_is_magical");
        this.fortunes.add("text.legendgear.fortune.the_stars_shine_on_everyone_equally");
        this.fortunes.add("text.legendgear.fortune.lawn_mowing_is_no_way_to");
        this.fortunes.add("text.legendgear.fortune.retracing_your_steps_is_like_not");
        this.fortunes.add("text.legendgear.fortune.take_notes_it_helps");
        this.fortunes.add("text.legendgear.fortune.a_tuning_fork_can_help_when");
        this.fortunes.add("text.legendgear.fortune.if_you_make_a_mistake_try");
        this.fortunes.add("text.legendgear.fortune.remember_to_clean_up_after_yourself");
        this.fortunes.add("text.legendgear.fortune.don_t_take_feathers_for_granted");
        this.fortunes.add("text.legendgear.fortune.don_t_forget_to_sleep_in");
        this.fortunes.add("text.legendgear.fortune.insomnia_is_magical");
        this.fortunes.add("text.legendgear.fortune.you_can_read_a_cookie_but");
        this.fortunes.add("text.legendgear.fortune.eat_more_fortune_cookies");
        this.fortunes.add("text.legendgear.fortune.orientation_doesn_t_matter");
        this.fortunes.add("text.legendgear.fortune.i_ship_jean_steve");
        this.fortunes.add("text.legendgear.fortune.copy_this_fortune_cookie_into_your");
        this.fortunes.add("text.legendgear.fortune.i_see_a_cryptic_foreshadowing_in");
        this.fortunes.add("text.legendgear.fortune.a_shovel_helps_for_digging_up");
        this.fortunes.add("text.legendgear.fortune.you_can_t_see_the_stars");
        this.fortunes.add("text.legendgear.fortune.try_using_pistons");
        this.fortunes.add("text.legendgear.fortune.the_kobolds_love_you");
        this.fortunes.add("text.legendgear.fortune.lapis_lazuli_is_associated_with_enchantment");
        this.fortunes.add("text.legendgear.fortune.a_boomerang_returns_more_than_itself");
        this.fortunes.add("text.legendgear.fortune.the_phoenix_despises_undead");
        this.fortunes.add("text.legendgear.fortune.all_rituals_need_a_focus_even");
        this.fortunes.add("text.legendgear.fortune.diamonds_signify_perfection");
        this.fortunes.add("text.legendgear.fortune.starstone_represents_the_astral_realm");
        this.fortunes.add("text.legendgear.fortune.emeralds_are_related_to_living_beings");
        this.fortunes.add("text.legendgear.fortune.it_is_said_that_the_stars");
        this.fortunes.add("text.legendgear.fortune.offerings_are_rewarded_at_the_whim");
        this.fortunes.add("text.legendgear.fortune.the_phoenix_watches_over_all_the");
        this.fortunes.add("text.legendgear.fortune.casting_a_spell_perfectly_gives_a");
        this.fortunes.add("text.legendgear.fortune.many_spells_are_dangerous_to_use");
        this.fortunes.add("text.legendgear.fortune.the_spirits_lose_interest_if_offerings");
        this.fortunes.add("text.legendgear.fortune.spoiler_alert");
        this.fortunes.add("text.legendgear.fortune.the_sacred_symbols_of_the_phoenix");
        this.fortunes.add("text.legendgear.fortune.staves_can_leak_magic_if_you");
        this.fortunes.add("text.legendgear.fortune.spirits_see_mundane_items_as_a");
        this.fortunes.add("text.legendgear.fortune.there_s_a_way_to_extract");
        this.fortunes.add("text.legendgear.fortune.any_spirit_appreciates_a_gift_of");
        this.fortunes.add("text.legendgear.fortune.a_phoenix_quill_is_needed_for");
        this.fortunes.add("text.legendgear.fortune.starstone_can_power_up_a_sky");
        this.fortunes.add("text.legendgear.fortune.summoning_signifiers_always_include_part_of");
        this.fortunes.add("text.legendgear.fortune.a_summoning_focus_usually_appeals_to");
        this.fortunes.add("text.legendgear.fortune.an_altar_can_make_offerings_both");
        for (String hint : new String[]{"preparation", "basics", "terminology", "summon_horse", "soul_tether", "spirit_offering", "notes"}) {
            this.ritualHints.add("book.legendgear.ritual_primer." + hint);
        }
    }
}

