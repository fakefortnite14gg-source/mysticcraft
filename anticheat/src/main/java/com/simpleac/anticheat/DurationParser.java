package com.simpleac.anticheat;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parst Zeitangaben wie "1d", "2h30m", "45m", "30s" in Millisekunden.
 * Unterstützte Einheiten: s (Sekunden), m (Minuten), h (Stunden), d (Tage), w (Wochen).
 */
public class DurationParser {

    private static final Pattern PART_PATTERN = Pattern.compile("(\\d+)([smhdw])");

    /**
     * @return Dauer in Millisekunden, oder -1 wenn das Format ungültig ist / leer.
     */
    public static long parseToMillis(String input) {
        if (input == null || input.isBlank()) {
            return -1;
        }
        String cleaned = input.toLowerCase().trim();
        Matcher matcher = PART_PATTERN.matcher(cleaned);

        long totalMillis = 0;
        boolean foundAny = false;

        while (matcher.find()) {
            foundAny = true;
            long value = Long.parseLong(matcher.group(1));
            String unit = matcher.group(2);
            totalMillis += switch (unit) {
                case "s" -> value * 1000L;
                case "m" -> value * 60_000L;
                case "h" -> value * 3_600_000L;
                case "d" -> value * 86_400_000L;
                case "w" -> value * 604_800_000L;
                default -> 0L;
            };
        }

        if (!foundAny) {
            return -1;
        }
        return totalMillis;
    }

    /**
     * Formatiert Millisekunden zurück in eine lesbare Form, z.B. "1d 2h 30m".
     */
    public static String formatRemaining(long millis) {
        if (millis <= 0) {
            return "0s";
        }
        long seconds = millis / 1000;
        long days = seconds / 86400;
        seconds %= 86400;
        long hours = seconds / 3600;
        seconds %= 3600;
        long minutes = seconds / 60;
        seconds %= 60;

        StringBuilder sb = new StringBuilder();
        if (days > 0) sb.append(days).append("d ");
        if (hours > 0) sb.append(hours).append("h ");
        if (minutes > 0) sb.append(minutes).append("m ");
        if (days == 0 && hours == 0) sb.append(seconds).append("s");

        return sb.toString().trim();
    }
}
