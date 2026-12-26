package com.medsal15.utils;

import javax.annotation.Nullable;

import com.medsal15.ExtraStuck;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.component.ItemAttributeModifiers;

public class ArmorAttributesBuilder {
    private final EquipmentSlotGroup slot;
    private final ResourceLocation prefix;
    private ItemAttributeModifiers.Builder builder;

    public ArmorAttributesBuilder(Holder<ArmorMaterial> material, EquipmentSlotGroup slot, String itemName) {
        this(material, slot, ExtraStuck.modid(itemName));
    }

    public ArmorAttributesBuilder(Holder<ArmorMaterial> material, EquipmentSlotGroup slot, ResourceLocation itemName) {
        this.slot = slot;
        this.prefix = itemName;

        builder = ItemAttributeModifiers.builder();
    }

    public ArmorAttributesBuilder addDefault(Holder<ArmorMaterial> armorMaterial) {
        ArmorItem.Type type = switch (slot) {
            case HEAD -> ArmorItem.Type.HELMET;
            case CHEST -> ArmorItem.Type.CHESTPLATE;
            case LEGS -> ArmorItem.Type.LEGGINGS;
            case FEET -> ArmorItem.Type.BOOTS;
            default -> null;
        };
        return addDefault(armorMaterial, type);
    }

    public ArmorAttributesBuilder addDefault(Holder<ArmorMaterial> armorMaterial, @Nullable ArmorItem.Type type) {
        ArmorMaterial material = armorMaterial.value();

        if (type != null && material.defense().get(type) != 0) {
            addValue(Attributes.ARMOR, material.defense().get(type));
        }
        if (material.toughness() != 0) {
            addValue(Attributes.ARMOR_TOUGHNESS, material.toughness());
        }
        if (material.knockbackResistance() != 0) {
            addValue(Attributes.KNOCKBACK_RESISTANCE, material.knockbackResistance());
        }

        return this;
    }

    public ArmorAttributesBuilder addValue(Holder<Attribute> attribute, double amount) {
        builder = builder.add(attribute,
                new AttributeModifier(
                        prefix.withSuffix(String.format("_add_%s", attribute.getKey().location().getPath())),
                        amount, Operation.ADD_VALUE),
                slot);

        return this;
    }

    public ArmorAttributesBuilder addMultipliedBase(Holder<Attribute> attribute, double amount) {
        builder = builder.add(attribute,
                new AttributeModifier(
                        prefix.withSuffix(String.format("_add_mult_%s", attribute.getKey().location().getPath())),
                        amount, Operation.ADD_MULTIPLIED_BASE),
                slot);

        return this;
    }

    public ArmorAttributesBuilder addMultipliedTotal(Holder<Attribute> attribute, double amount) {
        builder = builder.add(attribute,
                new AttributeModifier(
                        prefix.withSuffix(String.format("_mult_total_%s", attribute.getKey().location().getPath())),
                        amount, Operation.ADD_MULTIPLIED_TOTAL),
                slot);

        return this;
    }

    public ItemAttributeModifiers build() {
        return builder.build();
    }
}
