package de.mysticcraftkitsystem.model;

import org.bukkit.inventory.ItemStack;

import java.util.UUID;

/**
 * Represents a single player's personal instance of a kit.
 * <p>
 * The content (item types, amounts, armor, offhand) originates from a
 * {@link Kit} defined by an admin. A player may only rearrange the
 * position of the normal items inside this layout; they may never add,
 * remove, or otherwise alter the items themselves.
 */
public class PlayerKit {

    private final UUID uuid;
    private ItemStack[] items;
    private ItemStack[] armor;
    private ItemStack offhand;
    private String sourceKit;
    private long updatedAt;

    public PlayerKit(UUID uuid, ItemStack[] items, ItemStack[] armor, ItemStack offhand, String sourceKit, long updatedAt) {
        this.uuid = uuid;
        this.items = items;
        this.armor = armor;
        this.offhand = offhand;
        this.sourceKit = sourceKit;
        this.updatedAt = updatedAt;
    }

    public UUID getUuid() {
        return uuid;
    }

    public ItemStack[] getItems() {
        return items;
    }

    public void setItems(ItemStack[] items) {
        this.items = items;
    }

    public ItemStack[] getArmor() {
        return armor;
    }

    public ItemStack getOffhand() {
        return offhand;
    }

    public String getSourceKit() {
        return sourceKit;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }

    public static PlayerKit fromKit(UUID uuid, Kit kit) {
        return new PlayerKit(
                uuid,
                Kit.cloneArray(kit.getItems()),
                Kit.cloneArray(kit.getArmor()),
                kit.getOffhand() == null ? null : kit.getOffhand().clone(),
                kit.getName(),
                System.currentTimeMillis()
        );
    }
}
