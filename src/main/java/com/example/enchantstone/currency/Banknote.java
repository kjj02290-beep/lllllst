package com.example.enchantstone.currency;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import com.example.enchantstone.net.Net;

public class Banknote extends Item {
    public final int value;

    public Banknote(int value) {
        super(new Item.Properties()); // default max stack size is 64
        this.value = value;
    }

    /**
     * Right-click deposits one note into the player's balance.
     * Shift + right-click deposits every note in the held stack at once.
     */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            int count = player.isShiftKeyDown() ? stack.getCount() : 1;
            Currency.deposit(serverPlayer, (long) value * count);
            stack.shrink(count);
            Net.sendBalance(serverPlayer);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
