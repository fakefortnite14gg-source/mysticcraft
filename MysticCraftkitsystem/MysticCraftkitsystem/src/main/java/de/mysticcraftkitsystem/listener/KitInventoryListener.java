package de.mysticcraftkitsystem.listener;

import de.mysticcraftkitsystem.gui.KitEditorHolder;
import de.mysticcraftkitsystem.gui.KitSortGUI;
import de.mysticcraftkitsystem.manager.PlayerKitManager;
import de.mysticcraftkitsystem.util.InventoryUtils;
import de.mysticcraftkitsystem.util.MessageManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

/**
 * Enforces all anti-exploit protections inside the kit sorting GUI:
 * shift-click, hotbar/number-key swaps, double-click, dragging, dropping,
 * offhand-swap and any interaction with the player's real inventory while
 * the GUI is open are all blocked. Only plain, non-shift clicks that move
 * an item between two slots inside the sortable kit-item region are allowed,
 * which prevents kit items from ever leaving the GUI (and therefore prevents
 * duplication or theft of items that have not been officially given via /kit).
 */
public class KitInventoryListener implements Listener {

    private final Plugin plugin;
    private final PlayerKitManager playerKitManager;
    private final MessageManager messageManager;

    public KitInventoryListener(Plugin plugin, PlayerKitManager playerKitManager, MessageManager messageManager) {
        this.plugin = plugin;
        this.playerKitManager = playerKitManager;
        this.messageManager = messageManager;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = false)
    public void onClick(InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof KitEditorHolder holder)) {
            return;
        }

        Player player = (Player) event.getWhoClicked();
        ClickType click = event.getClick();
        InventoryAction action = event.getAction();

        // Block all disallowed click types outright, regardless of which inventory was clicked.
        if (click == ClickType.DOUBLE_CLICK
                || click.isShiftClick()
                || click == ClickType.NUMBER_KEY
                || click == ClickType.SWAP_OFFHAND
                || click == ClickType.DROP
                || click == ClickType.CONTROL_DROP
                || action == InventoryAction.HOTBAR_SWAP
                || action == InventoryAction.HOTBAR_MOVE_AND_READD
                || action == InventoryAction.DROP_ALL_CURSOR
                || action == InventoryAction.DROP_ALL_SLOT
                || action == InventoryAction.DROP_ONE_CURSOR
                || action == InventoryAction.DROP_ONE_SLOT
                || action == InventoryAction.COLLECT_TO_CURSOR) {
            event.setCancelled(true);
            return;
        }

        boolean clickedTop = event.getClickedInventory() != null
                && event.getClickedInventory().equals(event.getView().getTopInventory());

        if (!clickedTop) {
            // Any interaction with the player's real (bottom) inventory while the
            // editor is open is fully blocked, so kit items can never leave the GUI.
            event.setCancelled(true);
            return;
        }

        int slot = event.getSlot();
        if (slot >= 0 && slot < KitSortGUI.ITEM_REGION_SIZE) {
            // Plain click moving/swapping an item within the sortable kit region. Allowed.
            return;
        }

        // Anything else clicked in the top inventory (locked armor/offhand display,
        // filler, or a button) is not a movable slot.
        event.setCancelled(true);

        if (slot == KitSortGUI.SLOT_SAVE) {
            handleSave(player, holder, event);
        } else if (slot == KitSortGUI.SLOT_CANCEL) {
            handleCancel(player, holder);
        } else if (slot == KitSortGUI.SLOT_HELMET || slot == KitSortGUI.SLOT_CHEST
                || slot == KitSortGUI.SLOT_LEGS || slot == KitSortGUI.SLOT_BOOTS) {
            messageManager.send(player, "armor-locked");
        } else if (slot == KitSortGUI.SLOT_OFFHAND) {
            messageManager.send(player, "offhand-locked");
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = false)
    public void onDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof KitEditorHolder) {
            // Dragging is disallowed entirely inside the kit editor GUI.
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (!(event.getInventory().getHolder() instanceof KitEditorHolder holder)) {
            return;
        }
        if (!holder.isActionTaken()) {
            holder.setActionTaken(true);
            if (event.getPlayer() instanceof Player player) {
                messageManager.send(player, "edit-cancelled");
            }
        }
    }

    private void handleSave(Player player, KitEditorHolder holder, InventoryClickEvent event) {
        if (holder.isActionTaken()) {
            return;
        }

        ItemStack[] newItems = new ItemStack[KitSortGUI.ITEM_REGION_SIZE];
        for (int i = 0; i < KitSortGUI.ITEM_REGION_SIZE; i++) {
            ItemStack item = holder.getInventory().getItem(i);
            newItems[i] = item == null ? null : item.clone();
        }

        var existing = playerKitManager.getPlayerKit(holder.getPlayerUuid());
        if (existing == null || !InventoryUtils.sameContents(existing.getItems(), newItems)) {
            // Safety net: the sortable region must always contain exactly the same
            // items as before. If this ever mismatches, reject the save entirely.
            messageManager.send(player, "edit-mismatch");
            holder.setActionTaken(true);
            Bukkit.getScheduler().runTask(plugin, (Runnable) player::closeInventory);
            return;
        }

        playerKitManager.updateLayout(holder.getPlayerUuid(), newItems);
        holder.setActionTaken(true);
        messageManager.send(player, "edit-saved");
        Bukkit.getScheduler().runTask(plugin, (Runnable) player::closeInventory);
    }

    private void handleCancel(Player player, KitEditorHolder holder) {
        if (holder.isActionTaken()) {
            return;
        }
        holder.setActionTaken(true);
        messageManager.send(player, "edit-cancelled");
        Bukkit.getScheduler().runTask(plugin, (Runnable) player::closeInventory);
    }
}
