package jzelda.levels;

import java.awt.geom.Rectangle2D;
import java.util.*;
import jzelda.entities.Direction;
import jzelda.entities.EntityFactory;
import jzelda.items.ItemFactory;
import jzelda.model.GameConfig;
import jzelda.resources.ResourceManager;

/** Factory delle stanze: legge le mappe e crea nemici, oggetti e caselle di collisione. */
public class LevelFactory {
    private final ResourceManager resources;
    private final EntityFactory entityFactory = new EntityFactory();
    private final ItemFactory itemFactory = new ItemFactory();
    private static final int ENTITY_OFFSET = (GameConfig.TILE_SIZE - 24) / 2;
    private static final int ITEM_DROP_OFFSET = 4;

    /**
     * Crea la factory usando il gestore delle risorse.
     *
     * @param resources gestore delle mappe, configurazioni e immagini
     */
    public LevelFactory(ResourceManager resources) {
        this.resources = resources;
    }

    ResourceManager getResources() {
        return resources;
    }

    /**
     * Carica una stanza dal suo identificativo, per esempio level1_r1_c2.
     *
     * @param roomId identificativo della stanza
     * @return carica una stanza dal suo identificativo, per esempio level1_r1_c2
     * @throws IllegalArgumentException se i dati non rispettano il contratto o l’operazione delegata non riesce
     * @throws IllegalStateException se i dati non rispettano il contratto o l’operazione delegata non riesce
     */
    public Level createLevel(String roomId) {
        String filename = roomId == null ? "" : roomId.trim().toLowerCase(Locale.ROOT);
        if (!filename.matches("^level1_r\\d+_c\\d+$")) {
            throw new IllegalArgumentException("Identificativo stanza non valido: " + roomId);
        }
        int numericLevelId = 1;
        List<String> lines = resources.loadMapLinesForRoom(filename);
        validate(lines, filename);
        TileType[][] tiles = new TileType[GameConfig.MAP_ROWS][GameConfig.MAP_COLUMNS];
        List<jzelda.entities.Enemy> enemies = new ArrayList<>();
        List<ItemDrop> itemDrops = new ArrayList<>();
        List<RupeePickup> rupees = new ArrayList<>();
        List<RoomObject> roomObjects = new ArrayList<>();
        List<LevelExit> configuredExits = new ArrayList<>();
        List<ExitMarker> mapExits = new ArrayList<>();
        double startX = GameConfig.toPlayX(1);
        double startY = GameConfig.toPlayY(1);
        for (int row = 0; row < GameConfig.MAP_ROWS; row++) {
            String line = lines.get(row);
            for (int col = 0; col < GameConfig.MAP_COLUMNS; col++) {
                char c = line.charAt(col);
                int cellX = GameConfig.toPlayX(col);
                int cellY = GameConfig.toPlayY(row);
                double x = cellX + ENTITY_OFFSET;
                double y = cellY + ENTITY_OFFSET;
                tiles[row][col] = TileType.FLOOR;
                switch (c) {
                case '#':
                    tiles[row][col] = TileType.WALL;
                    break;
                case 'X':
                    tiles[row][col] = TileType.EXIT;
                    mapExits.add(
                            new ExitMarker(row, col,
                                    new Rectangle2D.Double(cellX, cellY, GameConfig.TILE_SIZE, GameConfig.TILE_SIZE), false));
                    break;
                case 'D':
                    tiles[row][col] = TileType.DOOR_LOCKED;
                    mapExits.add(
                        new ExitMarker(row, col,
                                    new Rectangle2D.Double(cellX, cellY, GameConfig.TILE_SIZE, GameConfig.TILE_SIZE), true));
                    break;
                case 'P':
                    startX = x;
                    startY = y;
                    break;
                case 'A':
                case 'M':
                    enemies.add(entityFactory.createEnemy(c, x, y));
                    break;
                case 'R':
                    rupees.add(new RupeePickup(cellX + ITEM_DROP_OFFSET, cellY + ITEM_DROP_OFFSET, 1));
                    break;
                case 'N':
                    roomObjects.add(new RoomObject(RoomObject.Type.SHOP_NPC, row, col));
                    tiles[row][col] = TileType.WALL;
                    break;
                case 'F':
                    roomObjects.add(new RoomObject(RoomObject.Type.ETERNAL_FIRE, row, col));
                    tiles[row][col] = TileType.WALL;
                    break;
                case 'C':
                    roomObjects.add(new RoomObject(RoomObject.Type.SHOP_PRICE_SLOT, row, col));
                    break;
                case 'H':
                case 'K':
                case 'S':
                case 'L':
                case 'B':
                case 'T':
                    itemDrops.add(new ItemDrop(itemFactory.createItem(c), cellX + ITEM_DROP_OFFSET, cellY + ITEM_DROP_OFFSET));
                    break;
                default:
                    tiles[row][col] = TileType.FLOOR;
                    break;
                }
            }
        }

        configuredExits = buildConfiguredExits(filename, mapExits, roomId);
        if (configuredExits.isEmpty()) {
            throw new IllegalStateException("Nessuna porta configurata per " + filename);
        }

        return new Level(numericLevelId, "Bosco del Crepuscolo", tiles, enemies, itemDrops,
                rupees, roomObjects, startX, startY, configuredExits);
    }

    private void validate(List<String> lines, String filename) {
        if (lines.size() != GameConfig.MAP_ROWS) {
            throw new IllegalStateException(
                    "Formato mappa non valido per " + filename + ": attese " + GameConfig.MAP_ROWS + " righe, trovate "
                            + lines.size() + ". La mappa deve essere 16x11 (16 caratteri x 11 righe).");
        }
        for (String line : lines) {
            if (line.length() != GameConfig.MAP_COLUMNS) {
                throw new IllegalStateException("Formato mappa non valido per " + filename + ": ogni riga deve avere "
                        + GameConfig.MAP_COLUMNS + " caratteri, trovata riga con " + line.length() + " caratteri. "
                        + "La mappa deve essere 16x11 (16 caratteri x 11 righe).");
            }
        }
    }

    private List<LevelExit> buildConfiguredExits(String filename, List<ExitMarker> mapExits, String roomId) {
        Properties properties = resources.loadLevelPropertiesForRoom(roomId);
        if (properties.isEmpty()) {
            return List.of();
        }

        if (mapExits.isEmpty()) {
            throw new IllegalStateException("Configurazione porte trovata per " + filename
                    + " ma nel file .map non ci sono uscite contrassegnate con X.");
        }

        Map<String, Map<String, String>> grouped = ExitPropertiesParser.groupByLocation(properties);
        List<List<ExitMarker>> exitGroups = clusterAdjacentExitMarkers(mapExits);
        List<LevelExit> exits = new ArrayList<>();
        for (List<ExitMarker> group : exitGroups) {
            ExitMarker representative = group.get(0);
            String key = representative.row + "." + representative.col;
            Map<String, String> values = grouped.get(key);
            if (values == null || values.isEmpty()) {
                String fallbackKey = findConfiguredKeyForGroup(group, grouped);
                if (fallbackKey == null) {
                    throw new IllegalStateException("Punto X a (" + representative.row + "," + representative.col + ") in " + filename
                            + " non ha una configurazione nel properties associato (es. exit." + key + ".id).");
                }
                values = grouped.get(fallbackKey);
                key = fallbackKey;
            }

            String exitId = ExitPropertiesParser.required(values, key, filename, "id");
            String directionRaw = ExitPropertiesParser.required(values, key, filename, "direction");
            Direction direction = ExitPropertiesParser.parseDirection(filename, directionRaw);
            ExitType type = ExitPropertiesParser.parseExitType(filename,
                    ExitPropertiesParser.valueOrDefault(values, "type", "ROOM"));
            String targetLevelId = ExitPropertiesParser.valueOrDefault(values, "target", null);
            String targetExitId = ExitPropertiesParser.valueOrDefault(values, "targetExit", null);
            if (type == ExitType.ROOM && !isBlank(targetLevelId) && isBlank(targetExitId)) {
                targetExitId = null;
            }
            boolean requiresKey = Boolean.parseBoolean(
                    ExitPropertiesParser.valueOrDefault(values, "requiresKey", "false"));
            boolean requiresEnemies = Boolean.parseBoolean(
                    ExitPropertiesParser.valueOrDefault(values, "requiresEnemies", "false"));
            boolean initiallyLocked = group.stream().anyMatch(marker -> marker.initiallyLocked);
            String doorStateId = ExitPropertiesParser.valueOrDefault(values, "doorStateId", null);
            String visualId = ExitPropertiesParser.valueOrDefault(values, "visualId", null);
            if (initiallyLocked && !requiresKey) {
                requiresKey = true;
            }
            if (initiallyLocked && isBlank(doorStateId)) {
                throw new IllegalStateException("Porta D " + key + " in " + filename + " manca doorStateId.");
            }
            if (initiallyLocked && isBlank(visualId)) {
                visualId = defaultVisualId(direction);
            }

            Rectangle2D.Double bounds = unionBounds(group);
            exits.add(new LevelExit(exitId, bounds, direction, targetLevelId, targetExitId, type, requiresKey, requiresEnemies,
                    initiallyLocked, doorStateId, visualId, representative.row, representative.col));
        }
        return exits;
    }

    private String findConfiguredKeyForGroup(List<ExitMarker> group, Map<String, Map<String, String>> grouped) {
        for (ExitMarker marker : group) {
            String key = marker.row + "." + marker.col;
            if (grouped.containsKey(key) && grouped.get(key) != null && !grouped.get(key).isEmpty()) {
                return key;
            }
        }
        return null;
    }

    private List<List<ExitMarker>> clusterAdjacentExitMarkers(List<ExitMarker> mapExits) {
        List<List<ExitMarker>> groups = new ArrayList<>();
        List<ExitMarker> remaining = new ArrayList<>(mapExits);
        while (!remaining.isEmpty()) {
            ExitMarker anchor = remaining.remove(0);
            List<ExitMarker> group = new ArrayList<>();
            group.add(anchor);
            int index = 0;
            while (index < remaining.size()) {
                ExitMarker candidate = remaining.get(index);
                if (isAdjacentToAny(group, candidate)) {
                    group.add(candidate);
                    remaining.remove(index);
                    index = 0;
                    continue;
                }
                index++;
            }
            groups.add(group);
        }
        return groups;
    }

    private boolean isAdjacentToAny(List<ExitMarker> group, ExitMarker candidate) {
        for (ExitMarker marker : group) {
            if (sameExitLine(marker, candidate)) {
                return true;
            }
        }
        return false;
    }

    private boolean sameExitLine(ExitMarker left, ExitMarker right) {
        int rowDelta = Math.abs(left.row - right.row);
        int colDelta = Math.abs(left.col - right.col);
        return (left.row == right.row && colDelta == 1) || (left.col == right.col && rowDelta == 1);
    }

    private Rectangle2D.Double unionBounds(List<ExitMarker> markers) {
        double minX = Double.POSITIVE_INFINITY;
        double minY = Double.POSITIVE_INFINITY;
        double maxX = Double.NEGATIVE_INFINITY;
        double maxY = Double.NEGATIVE_INFINITY;
        for (ExitMarker marker : markers) {
            Rectangle2D.Double bounds = marker.bounds;
            minX = Math.min(minX, bounds.x);
            minY = Math.min(minY, bounds.y);
            maxX = Math.max(maxX, bounds.x + bounds.width);
            maxY = Math.max(maxY, bounds.y + bounds.height);
        }
        return new Rectangle2D.Double(minX, minY, maxX - minX, maxY - minY);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String defaultVisualId(Direction direction) {
        switch (direction) {
        case UP:
            return "north";
        case DOWN:
            return "south";
        case LEFT:
            return "west";
        case RIGHT:
            return "east";
        default:
            return null;
        }
    }

    private static final class ExitMarker {
        private final int row;
        private final int col;
        private final Rectangle2D.Double bounds;
        private final boolean initiallyLocked;

        private ExitMarker(int row, int col, Rectangle2D.Double bounds, boolean initiallyLocked) {
            this.row = row;
            this.col = col;
            this.bounds = bounds;
            this.initiallyLocked = initiallyLocked;
        }
    }

}
