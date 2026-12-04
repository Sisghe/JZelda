package jzelda.levels;

import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;
import jzelda.entities.Direction;

/** Costruisce il nome dello sprite di una stanza dalle porte aperte. */
public final class RoomSpriteResolver {
    private static final Direction[] CANONICAL_ORDER = {
            Direction.UP, Direction.RIGHT, Direction.DOWN, Direction.LEFT
    };

    private RoomSpriteResolver() {
    }

    /**
     * Aggiunge una direzione aperta al nome dello sprite mantenendo un ordine stabile.
     *
     * @param currentSpriteName nome dello sprite con le porte già aperte
     * @param newlyOpenedDirection lato della porta appena aperta
     * @return aggiunge una direzione aperta al nome dello sprite mantenendo un ordine stabile
     * @throws IllegalArgumentException se i dati non rispettano il contratto o l’operazione delegata non riesce
     */
    public static String resolveSpriteAfterOpeningDoor(String currentSpriteName, Direction newlyOpenedDirection) {
        if (currentSpriteName == null || currentSpriteName.trim().isEmpty()) {
            throw new IllegalArgumentException("Room sprite name cannot be empty");
        }
        String normalized = currentSpriteName.trim().toLowerCase(Locale.ROOT);
        int suffixIndex = normalized.indexOf("_open_");
        String baseRoomId = suffixIndex < 0 ? normalized : normalized.substring(0, suffixIndex);
        EnumSet<Direction> openDirections = extractOpenDirections(normalized, suffixIndex);
        if (newlyOpenedDirection != null && newlyOpenedDirection != Direction.NONE) {
            openDirections.add(newlyOpenedDirection);
        }
        return buildSpriteName(baseRoomId, openDirections);
    }

    /**
     * Legge le direzioni presenti nel suffisso _open_ del nome dello sprite e le raccoglie in un EnumSet, ignorando token non riconosciuti e ripetizioni.
     *
     * @param spriteName nome logico dello sprite di stanza
     * @return legge le direzioni presenti nel suffisso _open_ del nome dello sprite e le raccoglie in un EnumSet, ignorando token non riconosciuti e ripetizioni
     */
    public static EnumSet<Direction> extractOpenDirections(String spriteName) {
        if (spriteName == null) {
            return EnumSet.noneOf(Direction.class);
        }
        String normalized = spriteName.trim().toLowerCase(Locale.ROOT);
        return extractOpenDirections(normalized, normalized.indexOf("_open_"));
    }

    private static EnumSet<Direction> extractOpenDirections(String normalized, int suffixIndex) {
        EnumSet<Direction> directions = EnumSet.noneOf(Direction.class);
        if (suffixIndex < 0) {
            return directions;
        }
        String suffix = normalized.substring(suffixIndex + "_open_".length());
        for (String token : suffix.split("_")) {
            Direction direction = parseDirection(token);
            if (direction != null) {
                directions.add(direction);
            }
        }
        return directions;
    }

    /**
     * Costruisce il nome dello sprite dall'identificativo della stanza e dalle direzioni aperte.
     *
     * @param baseRoomId identificativo della stanza senza suffisso delle porte
     * @param openDirections lati aperti da includere nel nome immagine
     * @return costruisce il nome dello sprite dall'identificativo della stanza e dalle direzioni aperte
     */
    public static String buildSpriteName(String baseRoomId, Set<Direction> openDirections) {
        String base = baseRoomId == null ? "" : baseRoomId.trim().toLowerCase(Locale.ROOT);
        if (openDirections == null || openDirections.isEmpty()) {
            return base;
        }
        StringBuilder result = new StringBuilder(base).append("_open");
        for (Direction direction : CANONICAL_ORDER) {
            if (openDirections.contains(direction)) {
                result.append('_').append(direction.name().toLowerCase(Locale.ROOT));
            }
        }
        return result.toString();
    }

    private static Direction parseDirection(String token) {
        switch (token) {
        case "up":
            return Direction.UP;
        case "right":
            return Direction.RIGHT;
        case "down":
            return Direction.DOWN;
        case "left":
            return Direction.LEFT;
        default:
            return null;
        }
    }
}
