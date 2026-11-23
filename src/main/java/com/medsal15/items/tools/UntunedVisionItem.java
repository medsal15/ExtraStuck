package com.medsal15.items.tools;

import java.util.Optional;

import javax.annotation.Nonnull;

import com.medsal15.config.ConfigServer;
import com.medsal15.data.ESLangProvider;
import com.medsal15.items.ESItems;
import com.mraof.minestuck.player.Echeladder;
import com.mraof.minestuck.player.Title;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class UntunedVisionItem extends Item {
    public UntunedVisionItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(@Nonnull Level level, @Nonnull Player player,
            @Nonnull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (ConfigServer.VISION_TUNING.getAsBoolean()) {
            if (player instanceof ServerPlayer serverPlayer) {
                int min = ConfigServer.VISION_RUNG.get();
                Optional<Title> otitle = Title.getTitle(serverPlayer);
                ItemStack result = ItemStack.EMPTY;
                Component message = null;
                if (min >= 0 && Echeladder.get(serverPlayer).getRung() < min) {
                    player.sendSystemMessage(Component.translatable(ESLangProvider.VISION_TUNE_POWERLESS));
                } else if (otitle.isPresent()) {
                    Title title = otitle.get();
                    Holder<Item> item = ESItems.VISIONS.get(title.heroAspect());
                    result = new ItemStack(item, 1, stack.getComponentsPatch());
                    message = Component.translatable(ESLangProvider.VISION_TUNE);
                } else if (!ConfigServer.VISION_TUNING_SAFE.getAsBoolean()) {
                    result = new ItemStack(ESItems.VISION_DULL, 1, stack.getComponentsPatch());
                    message = Component.translatable(ESLangProvider.VISION_TUNE_FAIL);
                }

                if (!result.isEmpty()) {
                    if (message != null)
                        player.sendSystemMessage(message);
                    if (!player.getInventory().add(result)) {
                        player.drop(result, false);
                    }
                    stack.consume(1, serverPlayer);
                    return InteractionResultHolder.success(stack);
                }
            } else {
                return InteractionResultHolder.sidedSuccess(stack, true);
            }
        }
        return super.use(level, player, hand);
    }
}
