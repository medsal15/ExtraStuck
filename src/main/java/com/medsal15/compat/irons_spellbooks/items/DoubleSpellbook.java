package com.medsal15.compat.irons_spellbooks.items;

import javax.annotation.Nonnull;

import org.jetbrains.annotations.Nullable;

import io.redspace.ironsspellbooks.item.SpellBook;
import io.redspace.ironsspellbooks.item.spell_containers.SpellbookContainer;
import io.redspace.ironsspellbooks.item.spell_containers.SpellbookSkillContainer;
import io.redspace.ironsspellbooks.registries.ComponentRegistry;
import net.minecraft.core.Holder;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import top.theillusivec4.curios.api.SlotContext;

/**
 * Assumes the other item can also handle the
 * <code>extrastuck:alt_spell_container</code> component
 */
public class DoubleSpellbook extends SpellBook {
    private final Holder<Item> other;

    public DoubleSpellbook(int slots, Holder<Item> other, Item.Properties properties) {
        super(slots, properties);

        this.other = other;
    }

    // Unbreaks the ability to swap items
    @Override
    public boolean canEquipFromUse(SlotContext slotContext, ItemStack stack) {
        return false;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(@Nonnull Level level, @Nonnull Player player,
            @Nonnull InteractionHand usedHand) {
        ItemStack held = player.getItemInHand(usedHand);

        if (player.isCrouching() && other != null && SpellbookContainer.has(held)) {
            ItemStack swap = new ItemStack(other, held.getCount(), held.getComponentsPatch());

            @Nullable
            SpellbookSkillContainer skills = held.get(ComponentRegistry.SPELLBOOK_CONTAINER);
            @Nullable
            SpellbookSkillContainer otherSkills = held.get(ESISSComponents.ALT_SPELL_CONTAINER);

            int max;
            if (skills != null) {
                max = skills.getMaxSkillCount();
            } else {
                max = 6;
            }

            if (skills != null) {
                swap.set(ESISSComponents.ALT_SPELL_CONTAINER, skills);
            } else {
                swap.set(ESISSComponents.ALT_SPELL_CONTAINER, SpellbookSkillContainer.create(max));
            }
            if (otherSkills != null) {
                swap.set(ComponentRegistry.SPELLBOOK_CONTAINER, otherSkills);
            } else {
                swap.set(ComponentRegistry.SPELLBOOK_CONTAINER, SpellbookSkillContainer.create(max));
            }

            return InteractionResultHolder.success(swap);
        }

        return super.use(level, player, usedHand);
    }
}
