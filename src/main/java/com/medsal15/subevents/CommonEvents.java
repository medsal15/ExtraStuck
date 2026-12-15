package com.medsal15.subevents;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;

import com.medsal15.ESAttachements;
import com.medsal15.ESAttachements.ESGristLayerInfo;
import com.medsal15.ESSounds;
import com.medsal15.ExtraStuck;
import com.medsal15.blockentities.BlasterBlockEntity;
import com.medsal15.blockentities.ChargerBlockEntity;
import com.medsal15.blockentities.ESBlockEntities;
import com.medsal15.blockentities.PrinterBlockEntity;
import com.medsal15.blockentities.ReactorBlockEntity;
import com.medsal15.blockentities.StorageBlockEntity;
import com.medsal15.blockentities.VendingMachineBlockEntity;
import com.medsal15.blockentities.WirelessChargerBlockEntity;
import com.medsal15.blocks.ESBlocks;
import com.medsal15.compat.ESCompatUtils;
import com.medsal15.compat.alchemyexpanded.items.AEESMissingItems;
import com.medsal15.compat.alchemyexpanded.items.guns.GunContainer;
import com.medsal15.compat.create.network.ESCreatePackets;
import com.medsal15.compat.curios.CuriosCapabilities;
import com.medsal15.compat.curios.ESCuriosEventsHandlers;
import com.medsal15.compat.curios.items.ESCuriosUtils;
import com.medsal15.data.ESLangProvider;
import com.medsal15.data.ESLootTableProvider;
import com.medsal15.items.ESEnergyStorage;
import com.medsal15.items.ESItems;
import com.medsal15.items.ESShield;
import com.medsal15.items.components.ESDataComponents;
import com.medsal15.items.components.MoonCakeSliceColor;
import com.medsal15.items.components.PanCakeSliceColor;
import com.medsal15.items.melee.StorageWeapon;
import com.medsal15.mobeffects.ESMobEffects;
import com.medsal15.modus.EnderModus;
import com.medsal15.network.ESPackets.CraftingModusRecipeMenuNext;
import com.medsal15.network.ESPackets.CraftingModusRecipeMenuOpen;
import com.medsal15.network.ESPackets.CraftingModusRecipeMenuQuit;
import com.medsal15.network.ESPackets.CraftingModusRecipeMenuSave;
import com.medsal15.network.ESPackets.CraftingModusRecipeMenuSync;
import com.medsal15.network.ESPackets.GristLayerInfoData;
import com.medsal15.network.ESPackets.GristLayerInfoDelete;
import com.medsal15.network.ESPackets.MastermindAddAttempt;
import com.medsal15.network.ESPackets.MastermindDestroy;
import com.medsal15.network.ESPackets.MastermindDifficulty;
import com.medsal15.network.ESPackets.MastermindReset;
import com.medsal15.network.ESPackets.SyncBoondollarValues;
import com.medsal15.network.ESPackets.ToggleMode;
import com.medsal15.network.ESPackets.VendingMachinePurchase;
import com.medsal15.network.ESPackets.VendingMachineSetCost;
import com.medsal15.utils.ESTags;
import com.mraof.minestuck.api.uranium.UraniumCapabilities;
import com.mraof.minestuck.block.MSBlocks;
import com.mraof.minestuck.inventory.captchalogue.CaptchaDeckHandler;
import com.mraof.minestuck.inventory.captchalogue.Modus;
import com.mraof.minestuck.item.BoondollarsItem;
import com.mraof.minestuck.item.MSItemTypes;
import com.mraof.minestuck.item.MSItems;
import com.mraof.minestuck.item.weapon.MSToolType;
import com.mraof.minestuck.item.weapon.WeaponItem;
import com.mraof.minestuck.network.MSPacket;
import com.mraof.minestuck.player.EnumAspect;
import com.mraof.minestuck.player.Title;
import com.mraof.minestuck.world.lands.GristLayerInfo;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSet;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.EffectCures;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = ExtraStuck.MODID)
public final class CommonEvents {
    @SubscribeEvent
    public static void registerCapabilities(final RegisterCapabilitiesEvent event) {
        event.registerItem(Capabilities.EnergyStorage.ITEM,
                (stack, u) -> new ESEnergyStorage(stack),
                ESItems.FLUX_SHIELD.get(), ESItems.OVERCHARGED_MAGNEFORK.get(), ESItems.UNDERCHARGED_MAGNEFORK.get(),
                ESItems.FIELD_CHARGER.get());

        if (!ESCompatUtils.isLoaded("alchemyexpanded")) {
            event.registerItem(Capabilities.ItemHandler.ITEM,
                    // TODO move to a subclass & method to get
                    (stack, u) -> new GunContainer(1, stack),
                    AEESMissingItems.HANDGUN.get());
        }
        event.registerItem(Capabilities.ItemHandler.ITEM,
                (stack, u) -> new StorageWeapon.Container(stack, 7), ESItems.TOOLBOX.get());

        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ESBlockEntities.PRINTER.get(),
                PrinterBlockEntity::getItemHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ESBlockEntities.CHARGER.get(),
                ChargerBlockEntity::getItemHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ESBlockEntities.WIRELESS_CHARGER.get(),
                WirelessChargerBlockEntity::getItemHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ESBlockEntities.REACTOR.get(),
                ReactorBlockEntity::getItemHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ESBlockEntities.DOWEL_STORAGE.get(),
                StorageBlockEntity::getItemHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ESBlockEntities.CARD_STORAGE.get(),
                StorageBlockEntity::getItemHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ESBlockEntities.SMALL_VENDING_MACHINE.get(),
                VendingMachineBlockEntity::getItemHandler);

        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ESBlockEntities.CHARGER.get(),
                ChargerBlockEntity::getEnergyHandler);
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ESBlockEntities.WIRELESS_CHARGER.get(),
                WirelessChargerBlockEntity::getEnergyHandler);
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ESBlockEntities.REACTOR.get(),
                ReactorBlockEntity::getEnergyHandler);

        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ESBlockEntities.REACTOR.get(),
                ReactorBlockEntity::getFluidHandler);

        event.registerBlockEntity(UraniumCapabilities.BLOCK, ESBlockEntities.REACTOR.get(),
                ReactorBlockEntity::getUraniumHandler);
        event.registerBlockEntity(UraniumCapabilities.BLOCK, ESBlockEntities.PRINTER.get(),
                PrinterBlockEntity::getUraniumHandler);
        event.registerBlockEntity(UraniumCapabilities.BLOCK, ESBlockEntities.CHARGER.get(),
                ChargerBlockEntity::getUraniumHandler);
        event.registerBlockEntity(UraniumCapabilities.BLOCK, ESBlockEntities.WIRELESS_CHARGER.get(),
                WirelessChargerBlockEntity::getUraniumHandler);
        event.registerBlockEntity(UraniumCapabilities.BLOCK, ESBlockEntities.BLASTER.get(),
                BlasterBlockEntity::getUraniumHandler);

        if (ESCompatUtils.isLoaded("curios")) {
            CuriosCapabilities.registerCuriosCapabilities(event);
        }
    }

    @SubscribeEvent
    public static void onShieldBlock(final LivingShieldBlockEvent event) {
        // Ensure we're using a mod shield
        Item item = event.getEntity().getUseItem().getItem();
        if (item instanceof ESShield shield) {
            shield.onShieldBlock(event);
            return;
        }
    }

    private static final List<Predicate<LivingDeathEvent>> preventDeathHandlers = List.of(
            CommonEvents::handleTotemRewind,
            CommonEvents::handleEternalShield,
            CommonEvents::handleAntiDie);
    private static final List<Consumer<LivingDeathEvent>> postDeathHandlers = List.of(
            CommonEvents::dropBoondollars,
            CommonEvents::healAttacker,
            CommonEvents::explodeDead);

    @SubscribeEvent
    public static void onDeath(final LivingDeathEvent event) {
        for (Predicate<LivingDeathEvent> handler : preventDeathHandlers) {
            if (handler.test(event))
                return;
        }

        postDeathHandlers.forEach(handler -> handler.accept(event));
        if (ESCompatUtils.isLoaded("curios")) {
            ESCuriosEventsHandlers.handleGummyRing(event);
        }
    }

    /**
     * Prevents death when holding a Rewinding Totem
     * <p>
     * Has stronger effects than a totem of undying, with a few seconds of Time Stop
     * <p>
     * Time players even get a few more bonuses
     *
     * @return <code>true</code> if the event is cancelled
     */
    private static boolean handleTotemRewind(final LivingDeathEvent event) {
        LivingEntity entity = event.getEntity();

        ItemStack stack;
        if (entity.getMainHandItem().is(ESItems.REWINDING_TOTEM)) {
            stack = entity.getMainHandItem();
        } else if (entity.getOffhandItem().is(ESItems.REWINDING_TOTEM)) {
            stack = entity.getOffhandItem();
        } else {
            // Not holding totem
            return false;
        }

        boolean timePlayer = false;
        if (entity instanceof ServerPlayer serverPlayer) {
            timePlayer = Title.isPlayerOfAspect(serverPlayer, EnumAspect.TIME);
        }

        // Prevent death and consume totem
        entity.level().playSeededSound(null, (int) entity.getX(), (int) entity.getY(), (int) entity.getZ(),
                SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1F, 1F, entity.level().random.nextLong());
        Minecraft minecraft = Minecraft.getInstance();
        GameRenderer renderer = minecraft.gameRenderer;
        renderer.displayItemActivation(stack.copyWithCount(1));
        event.setCanceled(true);
        stack.consume(1, entity);
        entity.setHealth(timePlayer ? 3 : 1);
        entity.removeEffectsCuredBy(EffectCures.PROTECTED_BY_TOTEM);
        entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, timePlayer ? 2000 : 1000, 1));
        entity.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, timePlayer ? 3 : 1));
        entity.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, timePlayer ? 1500 : 1000, 0));
        entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 500, timePlayer ? 1 : 0));
        if (!timePlayer) {
            entity.addEffect(new MobEffectInstance(ESMobEffects.TIME_STOP, 100));
        } else {
            entity.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 100, 2));
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 2));
        }

        return true;
    }

    /**
     * Prevents death when holding an Eternal Shield
     * <p>
     * Has the same effects as a totem of undying
     *
     * @return <code>true</code> if the event is cancelled
     */
    private static boolean handleEternalShield(final LivingDeathEvent event) {
        LivingEntity entity = event.getEntity();

        ItemStack stack;
        if (entity.getMainHandItem().is(ESItems.ETERNAL_SHIELD)) {
            stack = entity.getMainHandItem();
        } else if (entity.getOffhandItem().is(ESItems.ETERNAL_SHIELD)) {
            stack = entity.getOffhandItem();
        } else {
            // Not holding eternal shield
            return false;
        }

        // Prevent death and consume eternal shield
        entity.level().playSeededSound(null, (int) entity.getX(), (int) entity.getY(), (int) entity.getZ(),
                SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1F, 1F, entity.level().random.nextLong());
        Minecraft minecraft = Minecraft.getInstance();
        GameRenderer renderer = minecraft.gameRenderer;
        renderer.displayItemActivation(stack.copyWithCount(1));
        event.setCanceled(true);
        stack.consume(1, entity);
        entity.setHealth(1);
        entity.removeEffectsCuredBy(EffectCures.PROTECTED_BY_TOTEM);
        entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 900, 1));
        entity.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, 1));
        entity.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 800, 0));
        return true;
    }

    /**
     * Prevents death when holding an Anti Die
     * <p>
     * Heals from 1 to 6 (both inclusive) health, cancelling the event
     *
     * @return <code>true</code> if the event is cancelled
     */
    private static boolean handleAntiDie(final LivingDeathEvent event) {
        LivingEntity entity = event.getEntity();

        ItemStack stack;
        if (entity.getMainHandItem().is(ESItems.ANTI_DIE)) {
            stack = entity.getMainHandItem();
        } else if (entity.getOffhandItem().is(ESItems.ANTI_DIE)) {
            stack = entity.getOffhandItem();
        } else {
            // Not holding anti die
            return false;
        }

        // Prevent death and consume anti die
        entity.level().playSeededSound(null, (int) entity.getX(), (int) entity.getY(), (int) entity.getZ(),
                SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1F, 1F, entity.level().random.nextLong());
        Minecraft minecraft = Minecraft.getInstance();
        GameRenderer renderer = minecraft.gameRenderer;
        renderer.displayItemActivation(ESItems.ANTI_DIE.toStack());
        event.setCanceled(true);
        stack.consume(1, entity);
        int health = entity.getRandom().nextInt(5) + 1;
        entity.setHealth(health);
        entity.sendSystemMessage(Component.translatable(ESLangProvider.ANTIDIE_HEAL, health));
        return true;
    }

    /**
     * Drops boondollars based on enemy health, unless it's a player
     * <p>
     * 10% + 10% * Looting level of the time
     * <p>
     * Drops between 0 and (enemy max health / 10)
     */
    private static void dropBoondollars(final LivingDeathEvent event) {
        LivingEntity entity = event.getEntity();
        // Deny players and enemies with too little health
        if (entity instanceof Player || entity.getMaxHealth() < 10)
            return;

        // Check that weapon does drop boondollars
        ItemStack weapon = event.getSource().getWeaponItem();
        if (weapon == null || !weapon.is(ESTags.Items.DROPS_BOONDOLLARS))
            return;

        // Roll the first dice to check if boondollars are dropped
        Level level = entity.level();
        int looting = weapon.getEnchantmentLevel(
                level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.LOOTING));
        float chance = .1F + ((float) looting) / 10;
        if (entity.getRandom().nextFloat() >= chance)
            return;

        // Roll the second dice to get the amount to drop
        float max = entity.getMaxHealth() / 10;
        long amount = (long) (entity.getRandom().nextFloat() * max);
        if (amount <= 0)
            return;

        // Drop boondollars where the entity died
        ItemStack boondollars = MSItems.BOONDOLLARS.toStack();
        boondollars = BoondollarsItem.setCount(boondollars, amount);
        ItemEntity drops = new ItemEntity(level, entity.getX(), entity.getY(), entity.getZ(), boondollars);
        entity.level().addFreshEntity(drops);
    }

    /**
     * Heals 2 health to the attacker if using the Heartstabber
     */
    private static void healAttacker(final LivingDeathEvent event) {
        Entity attacker = event.getSource().getEntity();
        if (!(attacker instanceof LivingEntity livingEntity))
            return;

        ItemStack weapon = event.getSource().getWeaponItem();
        if (weapon == null || !weapon.is(ESItems.HEARTSTABBER))
            return;

        livingEntity.heal(2);
    }

    /**
     * Creates an explosion if using the Explosive Scoop
     */
    private static void explodeDead(final LivingDeathEvent event) {
        ItemStack weapon = event.getSource().getWeaponItem();
        if (weapon == null || !weapon.is(ESItems.EXPLOSIVE_SCOOP))
            return;

        Entity entity = event.getEntity();
        if (!entity.level().isClientSide) {
            Entity attacker = event.getSource().getEntity();
            entity.level().explode(attacker, entity.getX(), entity.getEyeY(), entity.getZ(), 4,
                    Level.ExplosionInteraction.NONE);
        }
    }

    @SubscribeEvent
    public static void registerPayloadHandlers(final RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(ExtraStuck.MODID);

        registrar.playToServer(ToggleMode.ID, ToggleMode.STREAM_CODEC, CommonEvents::exec);
        registrar.playToServer(MastermindAddAttempt.ID, MastermindAddAttempt.STREAM_CODEC, CommonEvents::exec);
        registrar.playToServer(MastermindDestroy.ID, MastermindDestroy.STREAM_CODEC, CommonEvents::exec);
        registrar.playToServer(MastermindReset.ID, MastermindReset.STREAM_CODEC, CommonEvents::exec);
        registrar.playToServer(MastermindDifficulty.ID, MastermindDifficulty.STREAM_CODEC, CommonEvents::exec);
        registrar.playToServer(CraftingModusRecipeMenuOpen.ID, CraftingModusRecipeMenuOpen.STREAM_CODEC,
                CommonEvents::exec);
        registrar.playToServer(CraftingModusRecipeMenuNext.ID, CraftingModusRecipeMenuNext.STREAM_CODEC,
                CommonEvents::exec);
        registrar.playToServer(CraftingModusRecipeMenuSave.ID, CraftingModusRecipeMenuSave.STREAM_CODEC,
                CommonEvents::exec);
        registrar.playToServer(VendingMachineSetCost.ID, VendingMachineSetCost.STREAM_CODEC, CommonEvents::exec);
        registrar.playToServer(VendingMachinePurchase.ID, VendingMachinePurchase.STREAM_CODEC, CommonEvents::exec);

        registrar.playToClient(SyncBoondollarValues.ID, SyncBoondollarValues.STREAM_CODEC, CommonEvents::execClient);
        registrar.playToClient(CraftingModusRecipeMenuSync.ID, CraftingModusRecipeMenuSync.STREAM_CODEC,
                CommonEvents::execClient);
        registrar.playToClient(CraftingModusRecipeMenuQuit.ID, CraftingModusRecipeMenuQuit.STREAM_CODEC,
                CommonEvents::execClient);

        registrar.playToClient(GristLayerInfoDelete.ID, GristLayerInfoDelete.STREAM_CODEC, CommonEvents::execClient);
        registrar.playToClient(GristLayerInfoData.ID, GristLayerInfoData.STREAM_CODEC, CommonEvents::execClient);

        if (ESCompatUtils.isLoaded("create")) {
            ESCreatePackets.registerPayloadHandlers(event);
        }
    }

    public static void exec(MSPacket.PlayToServer packet, IPayloadContext context) {
        packet.execute(context, (ServerPlayer) context.player());
    }

    public static void execClient(MSPacket.PlayToClient packet, IPayloadContext context) {
        packet.execute(context);
    }

    @SubscribeEvent
    public static void onEffectApplicable(final MobEffectEvent.Applicable event) {
        handleCosmicPlagueArmor(event);
        handleSilverWatch(event);
    }

    /**
     * Cancels application for Poison, Cosmic Plague, and Wither with valid Cosmic
     * Plague Armor
     */
    private static void handleCosmicPlagueArmor(final MobEffectEvent.Applicable event) {
        Entity entity = event.getEntity();
        if (!(entity instanceof LivingEntity livingEntity))
            return;

        int count = 0;
        for (ItemStack armorStack : livingEntity.getArmorSlots()) {
            if (armorStack.is(ESTags.Items.COSMIC_PLAGUE_ARMOR)) {
                count++;
            }
        }
        if (ESCompatUtils.isLoaded("curios")) {
            count += ESCuriosUtils.countWornItems(livingEntity, stack -> stack.is(ESTags.Items.COSMIC_PLAGUE_CURIOS));
        }

        if (count <= 0)
            return;

        if (event.getEffectInstance().getEffect().is(ESTags.MobEffects.COSMIC_PLAGUE_IMMUNITY)
                && (count >= 4 || entity.getRandom().nextFloat() * 4 < count)) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        } else if (event.getEffectInstance().getEffect().is(ESTags.MobEffects.COSMIC_PLAGUE_PARTIAL_IMMUNITY)
                && count >= 4
                && entity.getRandom().nextFloat() < .2) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }

    /**
     * Cancels application for silver watch prevented effects
     */
    private static void handleSilverWatch(final MobEffectEvent.Applicable event) {
        Entity entity = event.getEntity();
        if (!(entity instanceof LivingEntity livingEntity)
                || !event.getEffectInstance().getEffect().is(ESTags.MobEffects.SILVER_WATCH_BLOCKS))
            return;

        boolean prevent = livingEntity.getMainHandItem().is(ESItems.SILVER_WATCH)
                || livingEntity.getOffhandItem().is(ESItems.SILVER_WATCH);
        if (ESCompatUtils.isLoaded("curios")
                && ESCuriosUtils.wearsItem(livingEntity, stack -> stack.is(ESItems.SILVER_WATCH))) {
            prevent = true;
        }
        if (prevent) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);

            ItemStack silverWatch = ItemStack.EMPTY;
            if (livingEntity.getMainHandItem().is(ESItems.SILVER_WATCH)) {
                silverWatch = livingEntity.getMainHandItem();
                silverWatch.hurtAndBreak(1, livingEntity, EquipmentSlot.MAINHAND);
            } else if (livingEntity.getOffhandItem().is(ESItems.SILVER_WATCH)) {
                silverWatch = livingEntity.getOffhandItem();
                silverWatch.hurtAndBreak(1, livingEntity, EquipmentSlot.OFFHAND);
            } else if (ESCompatUtils.isLoaded("curios") && livingEntity instanceof ServerPlayer serverPlayer) {
                ESCuriosUtils.hurtAndBreakFirst(serverPlayer, stack -> stack.is(ESItems.SILVER_WATCH), 1);
            }
        }
    }

    @SubscribeEvent
    public static void onRightClickBlock(final PlayerInteractEvent.RightClickBlock event) {
        ItemStack stack = event.getEntity().getItemInHand(event.getHand());

        boolean cake_cuttable = stack.is(ESTags.Items.FD_KNIVES);
        if (stack.getItem() instanceof WeaponItem weaponItem) {
            List<MSToolType> types = weaponItem.getToolTypes();
            if (types != null && types.contains(MSItemTypes.KNIFE_TOOL))
                cake_cuttable = true;
        }
        if (cake_cuttable)
            handleCakeCutting(event);

        handleDeepslateUnreinforcing(event);
    }

    private static final Map<Holder<Block>, Holder<Item>> SUPPORTED_CAKES = Map.ofEntries(
            Map.entry(MSBlocks.APPLE_CAKE, ESItems.APPLE_CAKE_SLICE),
            Map.entry(MSBlocks.BLUE_CAKE, ESItems.BLUE_CAKE_SLICE),
            Map.entry(MSBlocks.COLD_CAKE, ESItems.COLD_CAKE_SLICE),
            Map.entry(MSBlocks.RED_CAKE, ESItems.RED_CAKE_SLICE),
            Map.entry(MSBlocks.HOT_CAKE, ESItems.HOT_CAKE_SLICE),
            Map.entry(MSBlocks.REVERSE_CAKE, ESItems.REVERSE_CAKE_SLICE),
            Map.entry(MSBlocks.FUCHSIA_CAKE, ESItems.FUCHSIA_CAKE_SLICE),
            Map.entry(MSBlocks.NEGATIVE_CAKE, ESItems.NEGATIVE_CAKE_SLICE),
            Map.entry(MSBlocks.CARROT_CAKE, ESItems.CARROT_CAKE_SLICE),
            Map.entry(MSBlocks.CHOCOLATEY_CAKE, ESItems.CHOCOLATEY_CAKE_SLICE),
            Map.entry(ESBlocks.LEMON_CAKE, ESItems.LEMON_CAKE_SLICE));

    /**
     * Handles cake cutting using either items tagged with farmer's delight knives
     * or minestuck weapons that are daggers
     */
    private static void handleCakeCutting(final PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockState state = event.getLevel().getBlockState(pos);

        for (Map.Entry<Holder<Block>, Holder<Item>> entry : SUPPORTED_CAKES.entrySet()) {
            Holder<Block> block = entry.getKey();
            if (state.is(block)) {
                int bites = state.getValue(CakeBlock.BITES);
                if (bites < 6) {
                    level.setBlock(pos, state.setValue(CakeBlock.BITES, bites + 1), 3);
                } else {
                    level.removeBlock(pos, false);
                }

                ItemEntity itemEntity = new ItemEntity(level, pos.getX() + (bites * .1), pos.getY() + .2,
                        pos.getZ() + 0.5,
                        new ItemStack(entry.getValue()));
                itemEntity.setDeltaMovement(-.05, 0, 0);
                level.addFreshEntity(itemEntity);
                level.playSound(null, pos, SoundEvents.WOOL_BREAK, SoundSource.PLAYERS, 0.8F, 0.8F);

                event.setCancellationResult(InteractionResult.SUCCESS);
                event.setCanceled(true);
                break;
            }
        }

        // Special handling for moon cake, as there are 3 colors for the slices
        if (state.is(MSBlocks.MOON_CAKE)) {
            int bites = state.getValue(CakeBlock.BITES);
            ItemStack slice = ESItems.MOON_CAKE_SLICE.toStack();
            if (bites < 6) {
                level.setBlock(pos, state.setValue(CakeBlock.BITES, bites + 1), 3);
                slice.set(ESDataComponents.MOON_CAKE_SLICE_COLOR,
                        bites % 2 == 1 ? MoonCakeSliceColor.DERSE : MoonCakeSliceColor.PROSPIT);
            } else {
                level.removeBlock(pos, false);
            }

            ItemEntity itemEntity = new ItemEntity(level, pos.getX() + (bites * .1), pos.getY() + .2,
                    pos.getZ() + 0.5, slice);
            itemEntity.setDeltaMovement(-.05, 0, 0);
            level.addFreshEntity(itemEntity);
            level.playSound(null, pos, SoundEvents.WOOL_BREAK, SoundSource.PLAYERS, 0.8F, 0.8F);

            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }

        // Special handling for pan cake, as there are 4 colors for the slices
        if (state.is(MSBlocks.PAN_CAKE)) {
            int bites = state.getValue(CakeBlock.BITES);
            ItemStack slice = ESItems.PAN_CAKE_SLICE.toStack();
            if (bites < 6) {
                level.setBlock(pos, state.setValue(CakeBlock.BITES, bites + 1), 3);
                PanCakeSliceColor color = PanCakeSliceColor.TRIPLE;
                switch (bites % 3) {
                    case 0:
                        color = PanCakeSliceColor.MAGENTA;
                        break;
                    case 1:
                        color = PanCakeSliceColor.YELLOW;
                        break;
                    case 2:
                        color = PanCakeSliceColor.CYAN;
                        break;
                }
                slice.set(ESDataComponents.PAN_CAKE_SLICE_COLOR, color);
            } else {
                level.removeBlock(pos, false);
            }

            ItemEntity itemEntity = new ItemEntity(level, pos.getX() + (bites * .1), pos.getY() + .2,
                    pos.getZ() + 0.5, slice);
            itemEntity.setDeltaMovement(-.05, 0, 0);
            level.addFreshEntity(itemEntity);
            level.playSound(null, pos, SoundEvents.WOOL_BREAK, SoundSource.PLAYERS, 0.8F, 0.8F);

            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }
    }

    private static void handleDeepslateUnreinforcing(final PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockState state = event.getLevel().getBlockState(pos);
        Player player = event.getEntity();
        ItemStack stack = event.getItemStack();

        if (player.getCooldowns().isOnCooldown(stack.getItem()))
            return;

        if (state.is(Blocks.REINFORCED_DEEPSLATE) && stack.is(ESTags.Items.CAN_UNREINFORCE_DEEPSLATE)) {
            boolean hasNeededEffect = false;
            for (MobEffectInstance effect : player.getActiveEffects()) {
                if (effect.getEffect().is(ESTags.MobEffects.NEEDED_TO_UNREINFORCE_DEEPSLATE)) {
                    hasNeededEffect = true;
                    break;
                }
            }
            if (!hasNeededEffect) {
                player.displayClientMessage(Component.translatable(ESLangProvider.UNREINFORCE_MISSING_EFFECT), true);
                return;
            }
            stack.hurtAndBreak(55, player, LivingEntity.getSlotForHand(event.getHand()));
            level.setBlock(pos, Blocks.DEEPSLATE.defaultBlockState(), 3);
            level.playSound(player, pos, ESSounds.UNREINFORCE_DEEPSLATE.get(), SoundSource.BLOCKS);
            player.getCooldowns().addCooldown(stack.getItem(), 1200);

            MinecraftServer server = level.getServer();
            if (server != null && level instanceof ServerLevel serverLevel) {
                LootTable table = server.reloadableRegistries()
                        .getLootTable(ESLootTableProvider.TableSubProvider.DEEPSLATE_UNREINFORCING);
                if (table != null) {
                    LootParams.Builder builder = new LootParams.Builder(serverLevel).withLuck(player.getLuck());
                    LootParams params = builder.create(LootContextParamSet.builder().build());
                    ObjectArrayList<ItemStack> rewards = table.getRandomItems(params);
                    for (ItemStack reward : rewards) {
                        if (!player.getInventory().add(reward)) {
                            player.drop(reward, false);
                        }
                    }
                }
            }

            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onDataPackSync(final OnDatapackSyncEvent event) {
        Map<Item, CauldronInteraction> map = CauldronInteraction.WATER.map();
        for (var item : ESItems.ITEMS.getEntries()) {
            if (item.is(ItemTags.DYEABLE)) {
                map.put(item.get(), CauldronInteraction.DYED_ITEM);
            }
        }
    }

    @SubscribeEvent
    public static void registerPlayerTick(final PlayerTickEvent.Pre event) {
        Player player = event.getEntity();

        if (player instanceof ServerPlayer serverPlayer) {
            // Sync GristLayerInfo every 10 seconds
            if (player.getCommandSenderWorld().getGameTime() % 200 == 0) {
                GristLayerInfo info = GristLayerInfo.get(serverPlayer.serverLevel()).orElse(null);
                if (info != null) {
                    ESGristLayerInfo layerInfo = ESGristLayerInfo.fromGristLayerInfo(info, player.getBlockX(),
                            player.getBlockZ());
                    if (player.hasData(ESAttachements.GRIST_LAYER)) {
                        var old = player.getData(ESAttachements.GRIST_LAYER);
                        if (!old.equals(layerInfo)) {
                            player.setData(ESAttachements.GRIST_LAYER, layerInfo);
                            PacketDistributor.sendToPlayer(serverPlayer,
                                    new GristLayerInfoData(layerInfo.any(), layerInfo.common(), layerInfo.uncommon()),
                                    new CustomPacketPayload[0]);
                        }
                    } else {
                        player.setData(ESAttachements.GRIST_LAYER, layerInfo);
                        PacketDistributor.sendToPlayer(serverPlayer,
                                new GristLayerInfoData(layerInfo.any(), layerInfo.common(), layerInfo.uncommon()),
                                new CustomPacketPayload[0]);
                    }
                } else if (player.hasData(ESAttachements.GRIST_LAYER)) {
                    player.removeData(ESAttachements.GRIST_LAYER);
                    PacketDistributor.sendToPlayer(serverPlayer, GristLayerInfoDelete.INSTANCE,
                            new CustomPacketPayload[0]);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onDamageDealtPre(final LivingDamageEvent.Pre event) {
        handleGambersRing(event);
        handleThermalRing(event);
    }

    /**
     * Has a 50% chance to multiply damage by amount of gambler's ring + 1
     * <p>
     * Failure divides it by that amount instead
     * <p>
     * Boosted by attacker's luck
     */
    private static void handleGambersRing(final LivingDamageEvent.Pre event) {
        Entity entity = event.getSource().getEntity();
        if (!(entity instanceof LivingEntity attacker))
            return;

        float gambling = 0;
        if (attacker.getMainHandItem().is(ESItems.GAMBLERS_RING))
            gambling++;
        if (attacker.getOffhandItem().is(ESItems.GAMBLERS_RING))
            gambling++;
        if (ESCompatUtils.isLoaded("curios"))
            gambling += ESCuriosUtils.countWornItems(attacker, stack -> stack.is(ESItems.GAMBLERS_RING));

        if (gambling <= 0)
            return;

        double luck = attacker.getAttributeValue(Attributes.LUCK);
        double chanceBonus = 1;
        double chanceMalus = 1;
        if (luck > 0)
            chanceBonus += luck;
        else
            chanceMalus += luck;
        if (attacker instanceof ServerPlayer player && Title.isPlayerOfAspect(player, EnumAspect.LIGHT))
            chanceBonus *= 2;

        if (attacker.getRandom().nextDouble() > chanceBonus / (chanceBonus + chanceMalus)) {
            event.setNewDamage(event.getNewDamage() * (gambling + 1));
        } else {
            event.setNewDamage(event.getNewDamage() / (gambling + 1));
        }
    }

    private static void handleThermalRing(final LivingDamageEvent.Pre event) {
        Entity entity = event.getSource().getEntity();
        if (!(entity instanceof LivingEntity attacker))
            return;

        boolean thermal = attacker.getMainHandItem().is(ESItems.THERMAL_RING)
                || attacker.getOffhandItem().is(ESItems.THERMAL_RING);
        if (ESCompatUtils.isLoaded("curios"))
            thermal |= ESCuriosUtils.wearsItem(attacker, stack -> stack.is(ESItems.THERMAL_RING));

        if (!thermal)
            return;

        LivingEntity target = event.getEntity();
        float bonus = 1;
        if (target.getTicksFrozen() > 40)
            bonus++;
        if (target.getRemainingFireTicks() > 20)
            bonus++;
        if (bonus == 1)
            return;

        target.setTicksFrozen(0);
        target.extinguishFire();
        event.setNewDamage(event.getNewDamage() * bonus);
    }

    @SubscribeEvent
    public static void onDamageDealtPost(final LivingDamageEvent.Post event) {
        handleFrostRing(event);
        handleFireRing(event);
    }

    private static void handleFrostRing(final LivingDamageEvent.Post event) {
        Entity entity = event.getSource().getEntity();
        if (!(entity instanceof LivingEntity attacker))
            return;

        int freeze = 0;
        if (attacker.getMainHandItem().is(ESItems.FROST_RING))
            freeze++;
        if (attacker.getOffhandItem().is(ESItems.FROST_RING))
            freeze++;
        if (ESCompatUtils.isLoaded("curios"))
            freeze += ESCuriosUtils.countWornItems(attacker, stack -> stack.is(ESItems.FROST_RING));

        if (freeze > 0) {
            LivingEntity target = event.getEntity();
            target.setTicksFrozen(Math.min(400, target.getTicksFrozen() + freeze * 40));
            target.setIsInPowderSnow(true);
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, freeze - 1));
        }
    }

    private static void handleFireRing(final LivingDamageEvent.Post event) {
        Entity entity = event.getSource().getEntity();
        if (!(entity instanceof LivingEntity attacker))
            return;

        int fire = 0;
        if (attacker.getMainHandItem().is(ESItems.FIRE_RING))
            fire++;
        if (attacker.getOffhandItem().is(ESItems.FIRE_RING))
            fire++;
        if (ESCompatUtils.isLoaded("curios"))
            fire += ESCuriosUtils.countWornItems(attacker, stack -> stack.is(ESItems.FIRE_RING));

        if (fire > 0) {
            LivingEntity target = event.getEntity();
            target.igniteForSeconds(fire * 10);
        }
    }

    @SubscribeEvent
    public static void onPlayerLogin(final PlayerLoggedInEvent event) {
        Player player = event.getEntity();
        if (player instanceof ServerPlayer serverPlayer) {
            player.getEnderChestInventory().addListener(container -> {
                Modus modus = CaptchaDeckHandler.getModus(serverPlayer);
                if (modus instanceof EnderModus enderModus) {
                    enderModus.setList(container);
                    enderModus.checkAndResend(serverPlayer);
                }
            });
        }
    }
}
