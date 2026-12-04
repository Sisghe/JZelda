package jzelda.levels;

import java.util.*;

import jzelda.entities.Direction;

/** Legge le proprietà exit.riga.colonna.campo usate dalla factory e dal validatore. */
final class ExitPropertiesParser {
    private static final String EXIT_PREFIX = "exit.";

    private ExitPropertiesParser() {
    }

    static Map<String, Map<String, String>> groupByLocation(Properties properties) {
        Map<String, Map<String, String>> grouped = new HashMap<>();
        for (String rawKey : properties.stringPropertyNames()) {
            if (!rawKey.startsWith(EXIT_PREFIX)) {
                continue;
            }

            String tail = rawKey.substring(EXIT_PREFIX.length());
            String[] parts = tail.split("\\.", 3);
            if (parts.length != 3) {
                throw new IllegalStateException("Chiave porta non valida: " + rawKey
                        + " (formato atteso: exit.<row>.<col>.<campo>)");
            }

            int row = parseCoordinate(parts[0], rawKey, "riga");
            int column = parseCoordinate(parts[1], rawKey, "colonna");
            String value = properties.getProperty(rawKey);
            grouped.computeIfAbsent(locationKey(row, column), ignored -> new HashMap<>())
                    .put(parts[2], value == null ? "" : value.trim());
        }
        return grouped;
    }

    static String required(Map<String, String> values, String location, String context, String property) {
        String value = valueOrDefault(values, property, null);
        if (value == null) {
            throw new IllegalStateException(
                    "Proprieta mancante per exit " + location + " in " + context + ": " + property);
        }
        return value;
    }

    static String valueOrDefault(Map<String, String> values, String property, String defaultValue) {
        String value = values.get(property);
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        return value.trim();
    }

    static Direction parseDirection(String context, String rawValue) {
        try {
            return Direction.valueOf(rawValue.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new IllegalStateException("Direction non valida in " + context + ": " + rawValue, ex);
        }
    }

    static ExitType parseExitType(String context, String rawValue) {
        try {
            return ExitType.valueOf(rawValue.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new IllegalStateException("Exit type non valido in " + context + ": " + rawValue, ex);
        }
    }

    private static int parseCoordinate(String value, String sourceKey, String label) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            throw new IllegalStateException("Valore non valido per " + label + " in " + sourceKey + ": " + value, ex);
        }
    }

    private static String locationKey(int row, int column) {
        return row + "." + column;
    }
}
