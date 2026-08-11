package de.mysticcraftkitsystem.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Marker holder that identifies a kit-sorting GUI instance and tracks the
 * editing session state for a specific player. Used by the inventory
 * listener to recognize clicks belonging to this GUI without relying on
 * fragile title string comparisons.
 */
public class KitEditorHolder implements InventoryHolder {

    private final UUID playerUuid;
    private Inventory inventory;
    private boolean actionTaken;

    public KitEditorHolder(UUID playerUuid) {
        this.playerUuid = playerUuid;
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    @Override
    public @NotNull Inventory getInventory() {
        return inventory;
    }

    public UUID getPlayerUuid() {
        return playerUuid;
    }

    public boolean isActionTaken() {
        return actionTaken;
    }

    public void setActionTaken(boolean actionTaken) {
        this.actionTaken = actionTaken;
    }
}
