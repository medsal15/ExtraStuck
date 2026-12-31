package com.medsal15.compat.irons_spellbooks.items;

import com.medsal15.ExtraStuck;

import io.redspace.ironsspellbooks.registries.AttributeRegistry;
import io.redspace.ironsspellbooks.item.armor.ExtendedArmorItem;
import io.redspace.ironsspellbooks.item.spell_containers.ImbuedContainer;
import io.redspace.ironsspellbooks.item.weapons.AttributeContainer;
import io.redspace.ironsspellbooks.registries.ComponentRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class NetherLichCrownISS extends ExtendedArmorItem {
    public NetherLichCrownISS(Properties properties) {
        super(ArmorMaterials.NETHERITE, ArmorItem.Type.HELMET,
                properties.component(ComponentRegistry.IMBUED_SPELL_CONTAINER, ImbuedContainer.create(true, 1))
                        .durability(ArmorItem.Type.HELMET.getDurability(32)),
                new AttributeContainer(Attributes.ARMOR, -.25F, Operation.ADD_MULTIPLIED_BASE),
                new AttributeContainer(AttributeRegistry.MAX_MANA, 225F, Operation.ADD_VALUE),
                new AttributeContainer(AttributeRegistry.SPELL_POWER, .25F, Operation.ADD_MULTIPLIED_BASE),
                new AttributeContainer(AttributeRegistry.FIRE_MAGIC_RESIST, .15F, Operation.ADD_MULTIPLIED_BASE));
    }

    @Override
    public GeoArmorRenderer<?> supplyRenderer() {
        return new GeoArmorRenderer<>(new Model());
    }

    public static class Model extends GeoModel<NetherLichCrownISS> {
        @Override
        public ResourceLocation getModelResource(NetherLichCrownISS animatable) {
            return ExtraStuck.modid("geo/lich_crown.geo.json");
        }

        @Override
        public ResourceLocation getTextureResource(NetherLichCrownISS animatable) {
            return ExtraStuck.modid("textures/models/armor/nether_lich_crown.png");
        }

        @Override
        public ResourceLocation getAnimationResource(NetherLichCrownISS animatable) {
            return ExtraStuck.modid("animations/none.animation.json");
        }
    }
}
