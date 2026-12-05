package com.example.enchantstone.currency;

import com.example.enchantstone.EnchantStoneMod;
import com.example.enchantstone.net.Net;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.RegistryObject;

import java.util.LinkedHashMap;
import java.util.Map;

/** Balance is stored in the player's persistent NBT (unit: won). */
public final class Currency {
    public static final String BALANCE_TAG = "enchantstone_balance";

    /** Banknote values, largest first so withdrawals use the fewest notes. */
    public static final int UNIT = 500;
    public static final int[] DENOMINATIONS = buildDenominations();

    private static int[] buildDenominations() {
        int[] d = new int[20];
        for (int i = 0; i < d.length; i++) d[i] = 10000 - i * UNIT;
        return d;
    }

    public static final Map<Integer, RegistryObject<Item>> NOTES = new LinkedHashMap<>();

    private Currency() {}

    public static void register() {
        for (int value : DENOMINATIONS) {
            NOTES.put(value, EnchantStoneMod.ITEMS.register("won_" + value, () -> new Banknote(value)));
        }
    }

    public static long getBalance(Player player) {
        return player.getPersistentData().getLong(BALANCE_TAG);
    }

    public static void setBalance(Player player, long value) {
        player.getPersistentData().putLong(BALANCE_TAG, Math.max(0, value));
    }

    public static void deposit(Player player, long value) {
        setBalance(player, getBalance(player) + value);
    }

    /**
     * Takes {@code amount * count} from the balance and gives the notes for {@code count} bundles of {@code amount}.
     * Example: amount 500, count 10 -> ten 500-won notes. Fails (gives nothing) if the balance is not enough.
     */
    public static boolean withdraw(ServerPlayer player, long amount, int count) {
        long total = amount * count;
        if (amount <= 0 || amount % UNIT != 0 || count < 1 || count > 10 || total > getBalance(player)) {
            Net.sendBalance(player);
            return false;
        }
        setBalance(player, getBalance(player) - total);

        long left = amount;
        for (int value : DENOMINATIONS) {
            long perBundle = left / value;
            left -= perBundle * value;
            long notes = perBundle * count;
            while (notes > 0) {
                int stackSize = (int) Math.min(64, notes);
                ItemStack stack = new ItemStack(NOTES.get(value).get(), stackSize);
                if (!player.getInventory().add(stack)) {
                    player.drop(stack, false);
                }
                notes -= stackSize;
            }
        }
        Net.sendBalance(player);
        return true;
    }
}
