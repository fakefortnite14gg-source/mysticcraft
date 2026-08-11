package de.mysticcraftkitsystem.model;

import org.bukkit.inventory.ItemStack;

import java.util.Arrays;

/**
 * Represents an admin-defined kit template.
 * <p>
 * Item content (which items exist, how many, which armor, which offhand)
 * is exclusively controlled by an administrator. Players are never allowed
 * to alter the contents of a Kit directly.
 */
public class Kit {

    /**
     * Reserved internal name used to store the ad-hoc "personal" template
     * created via /kitsetmein. This kit is never shown in /kitlist.
     */
    public static final String PERSONAL_TEMPLATE_NAME = "__personal_template__";

    private final String name;
    private ItemStack[] items;
    private ItemStack[] armor;
    private ItemStack offhand;
    private long createdAt;

    public Kit(String name, ItemStack[] items, ItemStack[] armor, ItemStack offhand, long createdAt) {
        this.name = name;
        this.items = items;
        this.armor = armor;
        this.offhand = offhand;
        this.createdAt = createdAt;
    }

    public String getName() {
        return name;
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

    public void setArmor(ItemStack[] armor) {
        this.armor = armor;
    }

    public ItemStack getOffhand() {
        return offhand;
    }

    public void setOffhand(ItemStack offhand) {
        this.offhand = offhand;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public boolean isHidden() {
        return name.equalsIgnoreCase(PERSONAL_TEMPLATE_NAME);
    }

    /**
     * Counts non-empty (non-air, non-null) items in the normal item region.
     */
    public int countNormalItems() {
        int count = 0;
        if (items == null) {
            return 0;
        }
        for (ItemStack item : items) {
            if (item != null && !item.getType().isAir()) {
                count++;
            }
        }
        return count;
    }

    public Kit copy() {
        return new Kit(
                name,
                cloneArray(items),
                cloneArray(armor),
                offhand == null ? null : offhand.clone(),
                createdAt
        );
    }

    public static ItemStack[] cloneArray(ItemStack[] source) {
        if (source == null) {
            return new ItemStack[0];
        }
        ItemStack[] copy = Arrays.copyOf(source, source.length);
        for (int i = 0; i < copy.length; i++) {
            if (copy[i] != null) {
                copy[i] = copy[i].clone();
            }
        }
        return copy;
    }
}
