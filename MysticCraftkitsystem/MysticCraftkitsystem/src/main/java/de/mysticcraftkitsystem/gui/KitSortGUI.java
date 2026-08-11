package de.mysticcraftkitsystem.gui;

import de.mysticcraftkitsystem.manager.PlayerKitManager;
import de.mysticcraftkitsystem.model.PlayerKit;
import de.mysticcraftkitsystem.util.MessageManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

/**
 * Builds the "Sort Your Kit" GUI shown to a player via /kitedit.
 * <p>
 * Layout (54 slots):
 * <pre>
 * Rows 1-4 (slots 0-35):  the 36 normal kit item slots (sortable)
 * Row 5 (slots 36-44):    filler, with locked armor display (38-41) and offhand display (42)
 * Row 6 (slots 45-53):    filler, with Cancel button (48) and Save button (50)
 * </pre>
 */
public final class KitSortGUI {

    public static final int SIZE = 54;
    public static final int ITEM_REGION_SIZE = 36;

    public static final int SLOT_HELMET = 38;
    public static final int SLOT_CHEST = 39;
    public static final int SLOT_LEGS = 40;
    public static final int SLOT_BOOTS = 41;
    public static final int SLOT_OFFHAND = 42;

    public static final int SLOT_CANCEL = 48;
    public static final int SLOT_SAVE = 50;

    private KitSortGUI() {
    }

    public static boolean open(Player player, PlayerKitManager playerKitManager, MessageManager messageManager) {
        PlayerKit playerKit = playerKitManager.getPlayerKit(player.getUniqueId());
        if (playerKit == null) {
            messageManager.send(player, "edit-no-kit");
            return false;
        }

        KitEditorHolder holder = new KitEditorHolder(player.getUniqueId());
        Inventory inventory = Bukkit.createInventory(holder, SIZE,
                Component.text("Kit Editor - Sort Your Kit", NamedTextColor.LIGHT_PURPLE));
        holder.setInventory(inventory);

        // Normal kit items (sortable region)
        ItemStack[] items = playerKit.getItems();
        for (int i = 0; i < ITEM_REGION_SIZE; i++) {
            ItemStack item = (items != null && i < items.length && items[i] != null) ? items[i].clone() : null;
            inventory.setItem(i, item);
        }

        // Filler row
        ItemStack filler = namedItem(Material.GRAY_STAINED_GLASS_PANE, " ", null);
        for (int slot = 36; slot < 45; slot++) {
            inventory.setItem(slot, filler);
        }
        for (int slot = 45; slot < SIZE; slot++) {
            inventory.setItem(slot, filler);
        }

        // Locked armor display
        ItemStack[] armor = playerKit.getArmor(); // order: [boots, leggings, chestplate, helmet]
        inventory.setItem(SLOT_HELMET, lockedDisplay(armor != null && armor.length > 3 ? armor[3] : null, "Helmet"));
        inventory.setItem(SLOT_CHEST, lockedDisplay(armor != null && armor.length > 2 ? armor[2] : null, "Chestplate"));
        inventory.setItem(SLOT_LEGS, lockedDisplay(armor != null && armor.length > 1 ? armor[1] : null, "Leggings"));
        inventory.setItem(SLOT_BOOTS, lockedDisplay(armor != null && armor.length > 0 ? armor[0] : null, "Boots"));

        // Locked offhand display
        inventory.setItem(SLOT_OFFHAND, lockedDisplay(playerKit.getOffhand(), "Offhand"));

        // Buttons
        inventory.setItem(SLOT_CANCEL, namedItem(Material.BARRIER, "Cancel",
                List.of("Discard your changes.")));
        inventory.setItem(SLOT_SAVE, namedItem(Material.EMERALD, "Save",
                List.of("Save the new order of your kit items.")));

        player.openInventory(inventory);
        return true;
    }

    private static ItemStack lockedDisplay(ItemStack source, String label) {
        if (source == null || source.getType().isAir()) {
            ItemStack placeholder = namedItem(Material.GRAY_STAINED_GLASS_PANE, label + " (Locked)",
                    List.of("This slot is empty and locked."));
            return placeholder;
        }
        ItemStack display = source.clone();
        ItemMeta meta = display.getItemMeta();
        if (meta != null) {
            Component name = Component.text(label + " (Locked)", NamedTextColor.RED)
                    .decoration(TextDecoration.ITALIC, false);
            meta.displayName(name);
            meta.lore(List.of(
                    Component.text("This item is locked by an admin.", NamedTextColor.GRAY)
                            .decoration(TextDecoration.ITALIC, false)
            ));
            display.setItemMeta(meta);
        }
        return display;
    }

    private static ItemStack namedItem(Material material, String name, List<String> loreLines) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(Component.text(name, NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
            if (loreLines != null) {
                meta.lore(loreLines.stream()
                        .map(line -> Component.text(line, NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false))
                        .toList());
            }
            item.setItemMeta(meta);
        }
        return item;
    }
}
