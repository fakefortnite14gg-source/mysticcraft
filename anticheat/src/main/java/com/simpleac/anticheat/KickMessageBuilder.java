package com.simpleac.anticheat;

import org.bukkit.ChatColor;

/**
 * Baut die formatierte Kick-Nachricht, analog zur banMessage()-Funktion
 * aus dem Skript-Code des Servers.
 */
public class KickMessageBuilder {

    private final String networkName;
    private final String discord;

    public KickMessageBuilder(String networkName, String discord) {
        this.networkName = networkName;
        this.discord = discord;
    }

    /**
     * @param title  z.B. "Du wurdest gekickt!"
     * @param reason z.B. "Speed-Check (VL: 21.0)"
     * @param staff  z.B. "AntiCheat"
     * @param time   optional, z.B. "Permanent" – leer/null lässt die Zeile weg
     */
    public String build(String title, String reason, String staff, String time) {
        StringBuilder msg = new StringBuilder();

        msg.append(ChatColor.DARK_GRAY).append(ChatColor.STRIKETHROUGH)
                .append("━━━━━━━━━━━━━━━━━━━━\n");
        msg.append(ChatColor.DARK_PURPLE).append("✦ ")
                .append(ChatColor.LIGHT_PURPLE).append(networkName.toUpperCase())
                .append(" ").append(ChatColor.DARK_PURPLE).append("✦\n");
        msg.append(ChatColor.DARK_GRAY).append(ChatColor.STRIKETHROUGH)
                .append("━━━━━━━━━━━━━━━━━━━━\n\n");

        msg.append(ChatColor.RED).append(ChatColor.BOLD).append(title).append("\n\n");

        msg.append(ChatColor.GRAY).append("Reason: ").append(ChatColor.WHITE).append(reason).append("\n");
        msg.append(ChatColor.GRAY).append("Staff: ").append(ChatColor.LIGHT_PURPLE).append(staff).append("\n");

        if (time != null && !time.isEmpty()) {
            msg.append(ChatColor.GRAY).append("Time: ").append(ChatColor.YELLOW).append(time).append("\n");
        }

        msg.append("\n");
        msg.append(ChatColor.GRAY).append("Support:\n");
        msg.append(ChatColor.AQUA).append(discord).append("\n\n");

        msg.append(ChatColor.DARK_GRAY).append(ChatColor.STRIKETHROUGH)
                .append("━━━━━━━━━━━━━━━━━━━━\n");
        msg.append(ChatColor.DARK_PURPLE).append(networkName).append(" Network");

        return msg.toString();
    }
}
