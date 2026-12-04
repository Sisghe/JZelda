package jzelda.levels;

import java.util.*;

import jzelda.entities.Direction;
import jzelda.model.GameConfig;
import jzelda.resources.ResourceManager;

/** Valida griglia, mappe e reciprocità delle porte senza modificare la sessione attiva. */
final class DungeonValidator {
    private static final int REQUIRED_GRID_ROWS = 3;
    private static final int REQUIRED_GRID_COLUMNS = 4;
    private static final int REQUIRED_ROOM_COUNT = 9;
    private static final int REQUIRED_EMPTY_CELL_COUNT = 3;

    private final ResourceManager resources;
    private final LevelFactory levelFactory;

    DungeonValidator(ResourceManager resources, LevelFactory levelFactory) {
        this.resources = resources;
        this.levelFactory = levelFactory;
    }

    void validate(DungeonLayout layout) {
        validateGrid(layout);

        int declaredRooms = 0;
        int emptyCells = 0;
        for (int row = 0; row < layout.getRows(); row++) {
            for (int column = 0; column < layout.getColumns(); column++) {
                String roomId = layout.getRoomId(row, column).orElse(null);
                if (roomId == null) {
                    emptyCells++;
                    continue;
                }
                declaredRooms++;
                validateRoomTopologyAndExits(layout, roomId, row, column);
            }
        }

        if (declaredRooms != REQUIRED_ROOM_COUNT) {
            throw new IllegalStateException("numero room dichiarate non corretto: attese " + REQUIRED_ROOM_COUNT
                    + ", trovate " + declaredRooms);
        }
        if (emptyCells != REQUIRED_EMPTY_CELL_COUNT) {
            throw new IllegalStateException("numero celle NULL non corretto: attese " + REQUIRED_EMPTY_CELL_COUNT
                    + ", trovate " + emptyCells);
        }

        validateReciprocalRoomExits(layout);
    }

    private void validateGrid(DungeonLayout layout) {
        if (layout.getRows() != REQUIRED_GRID_ROWS || layout.getColumns() != REQUIRED_GRID_COLUMNS) {
            throw new IllegalStateException("griglia non valida: " + layout.getRows() + "x" + layout.getColumns()
                    + ", attesa " + REQUIRED_GRID_ROWS + "x" + REQUIRED_GRID_COLUMNS);
        }
        if (!layout.hasRoom(layout.getStartRow(), layout.getStartColumn())) {
            throw new IllegalStateException(
                    "start cell non valida: (" + layout.getStartRow() + "," + layout.getStartColumn() + ")");
        }
    }

    private void validateRoomTopologyAndExits(DungeonLayout layout, String roomId, int sourceRow, int sourceColumn) {
        List<String> lines = resources.loadMapLinesForRoom(roomId);
        validateMapDimensions(roomId, lines);

        List<String> mapExits = collectExitCoordinates(lines);
        Properties roomProperties = resources.loadLevelPropertiesForRoom(roomId);
        Map<String, Map<String, String>> grouped = ExitPropertiesParser.groupByLocation(roomProperties);
        int logicalExitCount = countLogicalExitGroups(mapExits);

        if (logicalExitCount != grouped.size()) {
            throw new IllegalStateException("room " + roomId + ": mismatch X/properties -> mapExits=" + mapExits.size()
                    + " (logical exits=" + logicalExitCount + "), properties=" + grouped.size());
        }

        for (String location : mapExits) {
            Map<String, String> values = grouped.get(location);
            if (values == null || values.isEmpty()) {
                if (findConfiguredKeyForLocation(location, mapExits, grouped) != null) {
                    continue;
                }
                throw new IllegalStateException("room " + roomId + ": nessuna proprieta per la porta " + location);
            }

            String id = ExitPropertiesParser.required(values, location, roomId, "id");
            Direction direction = ExitPropertiesParser.parseDirection(roomId,
                    ExitPropertiesParser.required(values, location, roomId, "direction"));
            String typeRaw = ExitPropertiesParser.valueOrDefault(values, "type", "ROOM");
            ExitType type = ExitPropertiesParser.parseExitType(roomId, typeRaw);
            validateLockedDoor(lines, location, values, roomId);

            String target = ExitPropertiesParser.valueOrDefault(values, "target", null);
            String targetExit = ExitPropertiesParser.valueOrDefault(values, "targetExit", null);
            if (type == ExitType.ROOM && targetExit != null && !targetExit.isBlank() && target != null && !target.isBlank()) {
                resources.loadMapLinesForRoom(target);
            }

            validateRoomTarget(layout, roomId, id, sourceRow, sourceColumn, direction, type, target, targetExit);
        }
    }

    private void validateMapDimensions(String roomId, List<String> lines) {
        if (lines.size() != GameConfig.MAP_ROWS) {
            throw new IllegalStateException("room " + roomId + " non valida: righe " + lines.size() + " (attese "
                    + GameConfig.MAP_ROWS + ")");
        }
        for (int index = 0; index < lines.size(); index++) {
            if (lines.get(index).length() != GameConfig.MAP_COLUMNS) {
                throw new IllegalStateException("room " + roomId + " non valida: riga " + (index + 1) + " length "
                        + lines.get(index).length() + ", attesa " + GameConfig.MAP_COLUMNS);
            }
        }
    }

    private void validateLockedDoor(List<String> lines, String location, Map<String, String> values, String roomId) {
        if (markerAt(lines, location) != 'D') {
            return;
        }
        if (!Boolean.parseBoolean(ExitPropertiesParser.valueOrDefault(values, "requiresKey", "false"))) {
            throw new IllegalStateException("[ERROR] D marker " + roomId + "@" + location
                    + " richiede requiresKey=true");
        }
        if (ExitPropertiesParser.valueOrDefault(values, "doorStateId", null) == null) {
            throw new IllegalStateException("[ERROR] D marker missing doorStateId: " + roomId + "@" + location);
        }
        if (ExitPropertiesParser.valueOrDefault(values, "visualId", null) == null) {
            throw new IllegalStateException("[ERROR] D marker missing visualId: " + roomId + "@" + location);
        }
    }

    private void validateRoomTarget(DungeonLayout layout, String roomId, String exitId, int sourceRow,
            int sourceColumn, Direction direction, ExitType type, String target, String targetExit) {
        if (type == ExitType.ROOM) {
            Optional<String> implied = layout.getAdjacentRoom(sourceRow, sourceColumn, direction);
            if (target == null || target.isBlank()) {
                if (implied.isEmpty()) {
                    throw new IllegalStateException("room " + roomId + " exit " + exitId + " in direzione "
                            + direction + " non ha stanza adiacente");
                }
            } else if (layout.findRoom(target).isEmpty()) {
                throw new IllegalStateException(
                        "room " + roomId + " exit " + exitId + " points to target inesistente: " + target);
            }
        }

        if (type == ExitType.ROOM && targetExit != null && !targetExit.isBlank()
                && (target == null || target.isBlank())) {
            throw new IllegalStateException(
                    "room " + roomId + " exit " + exitId + " specifica targetExit ma manca target.");
        }
    }

    private void validateReciprocalRoomExits(DungeonLayout layout) {
        Map<String, Level> loadedLevels = new HashMap<>();
        for (String roomId : layout.declaredRooms()) {
            loadedLevels.put(roomId, levelFactory.createLevel(roomId));
        }

        for (Map.Entry<String, Level> sourceEntry : loadedLevels.entrySet()) {
            String sourceRoomId = sourceEntry.getKey();
            for (LevelExit sourceExit : sourceEntry.getValue().getExits()) {
                if (sourceExit.getType() != ExitType.ROOM) {
                    continue;
                }

                String targetRoomId = resolveTargetRoomId(layout, sourceExit, sourceRoomId);
                if (targetRoomId == null || targetRoomId.isBlank()) {
                    throw new IllegalStateException("[ERROR] " + sourceRoomId + " " + sourceExit.getDirection()
                            + " non ha target valido nel dungeon");
                }

                Level targetLevel = loadedLevels.get(targetRoomId);
                if (targetLevel == null) {
                    throw new IllegalStateException("target level mancante: " + sourceRoomId + " -> " + targetRoomId);
                }

                LevelExit reciprocalExit = findReciprocalExit(layout, sourceRoomId, sourceExit, targetRoomId,
                        targetLevel);
                validateReciprocalDoorState(sourceRoomId, targetRoomId, sourceExit, reciprocalExit);
                }
        }
    }

    private LevelExit findReciprocalExit(DungeonLayout layout, String sourceRoomId, LevelExit sourceExit,
            String targetRoomId, Level targetLevel) {
        Direction opposite = sourceExit.getDirection().opposite();
        LevelExit reciprocalExit = targetLevel.getExits().stream().filter(targetExit -> {
            if (targetExit.getType() != ExitType.ROOM || targetExit.getDirection() != opposite) {
                return false;
            }
            return sourceRoomId.equals(resolveTargetRoomId(layout, targetExit, targetRoomId));
        }).findFirst().orElse(null);

        if (reciprocalExit == null) {
            throw new IllegalStateException("[ERROR] " + sourceRoomId + " " + sourceExit.getDirection()
                    + " NON reciproco verso " + targetRoomId + " in direzione opposta " + opposite);
        }
        return reciprocalExit;
    }

    private void validateReciprocalDoorState(String sourceRoomId, String targetRoomId, LevelExit sourceExit,
            LevelExit reciprocalExit) {
        if (sourceExit.isInitiallyLocked() != reciprocalExit.isInitiallyLocked()) {
            throw new IllegalStateException("[ERROR] Locked door marker mismatch between reciprocal exits: "
                    + sourceRoomId + " <-> " + targetRoomId);
        }
        if (sourceExit.isInitiallyLocked() && !sourceExit.getDoorStateId().equals(reciprocalExit.getDoorStateId())) {
            throw new IllegalStateException("[ERROR] Reciprocal D exits use different doorStateId: " + sourceRoomId
                    + " <-> " + targetRoomId);
        }
    }

    private String resolveTargetRoomId(DungeonLayout layout, LevelExit exit, String sourceRoomId) {
        if (exit.getType() != ExitType.ROOM) {
            return null;
        }
        if (exit.getTargetLevelId() != null && !exit.getTargetLevelId().isBlank()) {
            return exit.getTargetLevelId();
        }
        RoomPosition sourcePosition = layout.findRoom(sourceRoomId).orElse(null);
        if (sourcePosition == null) {
            return null;
        }
        return layout.getAdjacentRoom(sourcePosition.row(), sourcePosition.column(), exit.getDirection()).orElse(null);
    }

    private List<String> collectExitCoordinates(List<String> lines) {
        List<String> exits = new ArrayList<>();
        for (int row = 0; row < lines.size(); row++) {
            String line = lines.get(row);
            for (int column = 0; column < line.length(); column++) {
                if (line.charAt(column) == 'X' || line.charAt(column) == 'D') {
                    exits.add(row + "." + column);
                }
            }
        }
        return exits;
    }

    private int countLogicalExitGroups(List<String> mapExits) {
        List<List<String>> groups = clusterAdjacentLocations(mapExits);
        return groups.size();
    }

    private List<List<String>> clusterAdjacentLocations(List<String> locations) {
        List<List<String>> groups = new ArrayList<>();
        List<String> remaining = new ArrayList<>(locations);
        while (!remaining.isEmpty()) {
            List<String> group = new ArrayList<>();
            group.add(remaining.remove(0));
            int index = 0;
            while (index < remaining.size()) {
                String candidate = remaining.get(index);
                if (isAdjacentToAny(group, candidate)) {
                    group.add(candidate);
                    remaining.remove(index);
                    index = 0;
                } else {
                    index++;
                }
            }
            groups.add(group);
        }
        return groups;
    }

    private boolean isAdjacentToAny(List<String> group, String candidate) {
        for (String location : group) {
            if (adjacentCoordinates(location, candidate)) {
                return true;
            }
        }
        return false;
    }

    private boolean adjacentCoordinates(String left, String right) {
        String[] leftParts = left.split("\\.");
        String[] rightParts = right.split("\\.");
        if (leftParts.length != 2 || rightParts.length != 2) {
            return false;
        }
        int leftRow = Integer.parseInt(leftParts[0]);
        int leftColumn = Integer.parseInt(leftParts[1]);
        int rightRow = Integer.parseInt(rightParts[0]);
        int rightColumn = Integer.parseInt(rightParts[1]);
        return (leftRow == rightRow && Math.abs(leftColumn - rightColumn) == 1)
                || (leftColumn == rightColumn && Math.abs(leftRow - rightRow) == 1);
    }

    private char markerAt(List<String> lines, String location) {
        String[] parts = location.split("\\.");
        return lines.get(Integer.parseInt(parts[0])).charAt(Integer.parseInt(parts[1]));
    }

    private String findConfiguredKeyForLocation(String location, List<String> mapExits,
            Map<String, Map<String, String>> groupedProperties) {
        for (List<String> group : clusterAdjacentLocations(mapExits)) {
            if (group.contains(location)) {
                for (String candidate : group) {
                    Map<String, String> values = groupedProperties.get(candidate);
                    if (values != null && !values.isEmpty()) {
                        return candidate;
                    }
                }
                return null;
            }
        }
        return null;
    }
}
