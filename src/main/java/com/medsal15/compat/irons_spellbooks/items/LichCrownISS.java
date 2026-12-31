package com.medsal15.compat.irons_spellbooks.items;

import com.medsal15.ExtraStuck;

import io.redspace.ironsspellbooks.registries.AttributeRegistry;
import io.redspace.ironsspellbooks.registries.ComponentRegistry;
import io.redspace.ironsspellbooks.item.armor.ExtendedArmorItem;
import io.redspace.ironsspellbooks.item.spell_containers.ImbuedContainer;
import io.redspace.ironsspellbooks.item.weapons.AttributeContainer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class LichCrownISS extends ExtendedArmorItem {
    public LichCrownISS(Properties properties) {
        super(ArmorMaterials.IRON, ArmorItem.Type.HELMET,
                properties.durability(ArmorItem.Type.HELMET.getDurability(23))
                        .component(ComponentRegistry.IMBUED_SPELL_CONTAINER, ImbuedContainer.create(true, 1)),
                new AttributeContainer(Attributes.ARMOR, -.25F, Operation.ADD_MULTIPLIED_BASE),
                new AttributeContainer(AttributeRegistry.MAX_MANA, 200F, Operation.ADD_VALUE),
                new AttributeContainer(AttributeRegistry.SPELL_POWER, .25F, Operation.ADD_MULTIPLIED_BASE));
    }

    @Override
    public GeoArmorRenderer<?> supplyRenderer() {
        return new GeoArmorRenderer<>(new Model());
    }

    public static class Model extends GeoModel<LichCrownISS> {
        @Override
        public ResourceLocation getModelResource(LichCrownISS animatable) {
            return ExtraStuck.modid("geo/lich_crown.geo.json");
        }

        @Override
        public ResourceLocation getTextureResource(LichCrownISS animatable) {
            return ExtraStuck.modid("textures/models/armor/lich_crown.png");
        }

        @Override
        public ResourceLocation getAnimationResource(LichCrownISS animatable) {
            return ExtraStuck.modid("animations/none.animation.json");
        }
    }
}
