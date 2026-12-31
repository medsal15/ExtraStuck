package com.medsal15.compat.irons_spellbooks.items;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;

import io.redspace.ironsspellbooks.compat.Curios;
import io.redspace.ironsspellbooks.item.SpellBook;
import io.redspace.ironsspellbooks.item.spell_containers.SpellbookContainer;
import io.redspace.ironsspellbooks.item.spell_containers.SpellbookSkillContainer;
import io.redspace.ironsspellbooks.item.weapons.AttributeContainer;
import io.redspace.ironsspellbooks.registries.AttributeRegistry;
import io.redspace.ironsspellbooks.registries.ComponentRegistry;
import io.redspace.ironsspellbooks.registries.SpellRegistry;
import io.redspace.skillcasting.container.ISkillContainer;
import io.redspace.skillcasting.skill.SkillData;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;

public class PerfectlyUniqueSpellbook extends SpellBook {
    public PerfectlyUniqueSpellbook(Properties properties) {
        super(properties.stacksTo(1).component(ComponentRegistry.SPELLBOOK_CONTAINER,
                SpellbookSkillContainer.create(0, new SkillData(SpellRegistry.WOLOLO_SPELL, 1, true))));
        withSpellbookAttributes(
                new AttributeContainer(AttributeRegistry.MAX_MANA, 200, AttributeModifier.Operation.ADD_VALUE),
                new AttributeContainer(AttributeRegistry.FIRE_SPELL_POWER, .1,
                        AttributeModifier.Operation.ADD_MULTIPLIED_BASE),
                new AttributeContainer(AttributeRegistry.ICE_SPELL_POWER, .1,
                        AttributeModifier.Operation.ADD_MULTIPLIED_BASE),
                new AttributeContainer(AttributeRegistry.LIGHTNING_SPELL_POWER, .1,
                        AttributeModifier.Operation.ADD_MULTIPLIED_BASE),
                new AttributeContainer(AttributeRegistry.HOLY_SPELL_POWER, .1,
                        AttributeModifier.Operation.ADD_MULTIPLIED_BASE),
                new AttributeContainer(AttributeRegistry.ENDER_SPELL_POWER, .1,
                        AttributeModifier.Operation.ADD_MULTIPLIED_BASE),
                new AttributeContainer(AttributeRegistry.BLOOD_SPELL_POWER, .1,
                        AttributeModifier.Operation.ADD_MULTIPLIED_BASE),
                new AttributeContainer(AttributeRegistry.EVOCATION_SPELL_POWER, .1,
                        AttributeModifier.Operation.ADD_MULTIPLIED_BASE),
                new AttributeContainer(AttributeRegistry.NATURE_SPELL_POWER, .1,
                        AttributeModifier.Operation.ADD_MULTIPLIED_BASE),
                new AttributeContainer(AttributeRegistry.ELDRITCH_SPELL_POWER, .1,
                        AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
    }

    @Override
    public Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(SlotContext slotContext,
            ResourceLocation id, ItemStack stack) {
        Multimap<Holder<Attribute>, AttributeModifier> modifiers = super.getAttributeModifiers(slotContext, id, stack);
        ArrayListMultimap<Holder<Attribute>, AttributeModifier> map = ArrayListMultimap.create(modifiers);

        ISkillContainer container = SpellbookContainer.get(stack);
        double emptySlots = container.getMaxSkillCount() - container.getActiveSkillCount();
        double bonusSpellPower = emptySlots / 10;
        AttributeContainer attribute = new AttributeContainer(AttributeRegistry.SPELL_POWER, bonusSpellPower,
                Operation.ADD_MULTIPLIED_BASE);

        map.put(attribute.attribute(), attribute.createModifier(Curios.SPELLBOOK_SLOT + "_pus"));

        return map;
    }
}
