package de.mysticcraftkitsystem.util;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Helper methods for capturing and applying full player inventories
 * (36 main+hotbar slots, 4 armor slots, 1 offhand slot).
 */
public final class InventoryUtils {

    public static final int ITEMS_SIZE = 36;
    public static final int ARMOR_SIZE = 4;

    private InventoryUtils() {
    }

    /**
     * Captures the admin's current inventory contents (normal items, armor, offhand)
     * exactly as they are, preserving all item data.
     */
    public static ItemStack[] captureItems(Player player) {
        ItemStack[] contents = player.getInventory().getContents();
        // getContents() already returns exactly the 36 main+hotbar slots on modern Paper.
        ItemStack[] result = new ItemStack[ITEMS_SIZE];
        for (int i = 0; i < ITEMS_SIZE; i++) {
            ItemStack item = i < contents.length ? contents[i] : null;
            result[i] = item == null ? null : item.clone();
        }
        return result;
    }

    public static ItemStack[] captureArmor(Player player) {
        ItemStack[] armor = player.getInventory().getArmorContents();
        ItemStack[] result = new ItemStack[ARMOR_SIZE];
        for (int i = 0; i < ARMOR_SIZE; i++) {
            ItemStack item = i < armor.length ? armor[i] : null;
            result[i] = item == null ? null : item.clone();
        }
        return result;
    }

    public static ItemStack captureOffhand(Player player) {
        ItemStack offhand = player.getInventory().getItemInOffHand();
        return offhand == null || offhand.getType().isAir() ? null : offhand.clone();
    }

    /**
     * Applies the given kit item layout directly to a player's real inventory,
     * overwriting the main+hotbar slots, armor and offhand.
     */
    public static void applyToPlayer(Player player, ItemStack[] items, ItemStack[] armor, ItemStack offhand) {
        ItemStack[] contents = new ItemStack[ITEMS_SIZE];
        for (int i = 0; i < ITEMS_SIZE; i++) {
            contents[i] = items != null && i < items.length && items[i] != null ? items[i].clone() : null;
        }
        player.getInventory().setContents(contents);

        ItemStack[] armorContents = new ItemStack[ARMOR_SIZE];
        for (int i = 0; i < ARMOR_SIZE; i++) {
            armorContents[i] = armor != null && i < armor.length && armor[i] != null ? armor[i].clone() : null;
        }
        player.getInventory().setArmorContents(armorContents);

        player.getInventory().setItemInOffHand(offhand == null ? null : offhand.clone());
        player.updateInventory();
    }

    /**
     * Builds a multiset signature (item type + amount + meta string) counted per
     * distinct item, used to verify that a rearranged item array still contains
     * exactly the same items as before (no additions, removals or duplications).
     */
    public static Map<String, Integer> signature(ItemStack[] items) {
        Map<String, Integer> counts = new HashMap<>();
        if (items == null) {
            return counts;
        }
        for (ItemStack item : items) {
            if (item == null || item.getType().isAir()) {
                continue;
            }
            String key = item.getType().name() + ":" + item.getAmount() + ":" + (item.hasItemMeta() ? item.getItemMeta().toString() : "none");
            counts.merge(key, 1, Integer::sum);
        }
        return counts;
    }

    public static boolean sameContents(ItemStack[] a, ItemStack[] b) {
        return signature(a).equals(signature(b));
    }

    public static List<ItemStack> nonEmpty(ItemStack[] items) {
        List<ItemStack> list = new ArrayList<>();
        if (items == null) {
            return list;
        }
        for (ItemStack item : items) {
            if (item != null && !item.getType().isAir()) {
                list.add(item);
            }
        }
        return list;
    }
}
