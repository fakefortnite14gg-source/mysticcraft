package de.mysticcraftkitsystem.util;

import org.bukkit.inventory.ItemStack;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.Base64;

/**
 * Serializes ItemStack arrays and single ItemStacks to and from Base64 strings.
 * <p>
 * This relies on Bukkit's native ConfigurationSerializable mechanism for
 * ItemStack, which preserves all item data including enchantments, lore,
 * custom display names, attribute modifiers, potion data, custom model data
 * and any other ItemMeta.
 */
public final class ItemSerializer {

    private ItemSerializer() {
    }

    public static String itemsToBase64(ItemStack[] items) {
        try {
            ByteArrayOutputStream byteOut = new ByteArrayOutputStream();
            try (BukkitObjectOutputStream dataOut = new BukkitObjectOutputStream(byteOut)) {
                dataOut.writeInt(items.length);
                for (ItemStack item : items) {
                    dataOut.writeObject(item);
                }
            }
            return Base64.getEncoder().encodeToString(byteOut.toByteArray());
        } catch (Exception e) {
            throw new IllegalStateException("Unable to serialize item array.", e);
        }
    }

    public static ItemStack[] itemsFromBase64(String data) {
        if (data == null || data.isEmpty()) {
            return new ItemStack[0];
        }
        try {
            ByteArrayInputStream byteIn = new ByteArrayInputStream(Base64.getDecoder().decode(data));
            try (BukkitObjectInputStream dataIn = new BukkitObjectInputStream(byteIn)) {
                int length = dataIn.readInt();
                ItemStack[] items = new ItemStack[length];
                for (int i = 0; i < length; i++) {
                    items[i] = (ItemStack) dataIn.readObject();
                }
                return items;
            }
        } catch (Exception e) {
            throw new IllegalStateException("Unable to deserialize item array.", e);
        }
    }

    public static String itemToBase64(ItemStack item) {
        return itemsToBase64(new ItemStack[]{item});
    }

    public static ItemStack itemFromBase64(String data) {
        if (data == null || data.isEmpty()) {
            return null;
        }
        ItemStack[] items = itemsFromBase64(data);
        return items.length > 0 ? items[0] : null;
    }
}
