package jzelda.levels;

import java.util.*;
import jzelda.entities.Direction;

/** Conserva porte aperte, stanze visitate e sprite runtime per l'intera partita. */
public final class DungeonProgress {
    private final Set<String> openedDoorIds = new HashSet<>();
    private final Set<String> visitedRooms = new HashSet<>();
    private final Map<String, String> roomSpriteStates = new HashMap<>();

    /**
     * Restituisce valore di door open; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato.
     *
     * @param doorStateId identificativo logico condiviso dai due lati della porta
     * @return valore di door open; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
     */
    public boolean isDoorOpen(String doorStateId) {
        return doorStateId != null && openedDoorIds.contains(doorStateId);
    }

    /**
     * Registra l’identificativo non vuoto della porta nell’insieme condiviso delle aperture; ripetere l’operazione non consuma altre chiavi.
     *
     * @param doorStateId identificativo logico condiviso dai due lati della porta
     */
    public void openDoor(String doorStateId) {
        if (doorStateId != null && !doorStateId.trim().isEmpty()) {
            openedDoorIds.add(doorStateId.trim());
        }
    }

    /**
     * Azzera i progressi quando inizia una nuova partita.
     */
    public void reset() {
        openedDoorIds.clear();
        visitedRooms.clear();
        roomSpriteStates.clear();
    }

    /**
     * Normalizza l’identificativo della stanza e lo aggiunge all’insieme delle stanze visitate.
     *
     * @param roomId identificativo della stanza
     */
    public void visitRoom(String roomId) {
        if (roomId != null && !roomId.trim().isEmpty()) {
            visitedRooms.add(roomId.trim().toLowerCase(Locale.ROOT));
        }
    }

    /**
     * Restituisce valore di room visited; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato.
     *
     * @param roomId identificativo della stanza
     * @return valore di room visited; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
     */
    public boolean isRoomVisited(String roomId) {
        return roomId != null && visitedRooms.contains(roomId.trim().toLowerCase(Locale.ROOT));
    }

    /**
     * Restituisce identificativi delle stanze visitate. Non modifica lo stato.
     * @return valore di visited rooms; il tipo e il chiamante ne precisano l’uso. Non modifica lo stato
     */
    public Set<String> getVisitedRooms() {
        return Collections.unmodifiableSet(new HashSet<>(visitedRooms));
    }

    /**
     * Restituisce il nome dello sprite corrente o, in assenza di varianti, l'identificativo della stanza.
     *
     * @param roomId identificativo della stanza
     * @return il nome dello sprite corrente o, in assenza di varianti, l'identificativo della stanza
     */
    public String getRoomSpriteState(String roomId) {
        if (roomId == null || roomId.trim().isEmpty()) {
            return roomId;
        }
        String normalized = roomId.trim().toLowerCase(Locale.ROOT);
        return roomSpriteStates.getOrDefault(normalized, normalized);
    }

    /**
     * Aggiorna insieme le varianti grafiche dei due lati di una porta.
     *
     * @param currentRoomId identificativo della stanza attiva
     * @param currentDirection lato della porta nella stanza corrente
     * @param destinationRoomId identificativo della stanza di destinazione
     * @param destinationDirection lato della porta nella stanza di destinazione
     */
    public void openDoorForRooms(String currentRoomId, Direction currentDirection,
            String destinationRoomId, Direction destinationDirection) {
        if (currentRoomId == null || destinationRoomId == null) {
            return;
        }
        String current = getRoomSpriteState(currentRoomId);
        String destination = getRoomSpriteState(destinationRoomId);
        roomSpriteStates.put(currentRoomId.trim().toLowerCase(Locale.ROOT),
                RoomSpriteResolver.resolveSpriteAfterOpeningDoor(current, currentDirection));
        roomSpriteStates.put(destinationRoomId.trim().toLowerCase(Locale.ROOT),
                RoomSpriteResolver.resolveSpriteAfterOpeningDoor(destination, destinationDirection));
    }

    /**
     * Ricostruisce una variante grafica dalle porte effettivamente aperte.
     *
     * @param roomId identificativo della stanza
     * @param direction direzione cardinale dell’operazione
     */
    public void openRoomDoor(String roomId, Direction direction) {
        roomSpriteStates.put(roomId, RoomSpriteResolver.resolveSpriteAfterOpeningDoor(
                getRoomSpriteState(roomId), direction));
    }

    /**
     * Restituisce copia non modificabile degli identificativi delle porte aperte.
     * @return copia non modificabile degli identificativi delle porte aperte
     */
    public Set<String> getOpenedDoorIds() {
        return Collections.unmodifiableSet(new HashSet<>(openedDoorIds));
    }

    /**
     * Ripristina i progressi già validati dal gestore del dungeon.
     *
     * @param restoredDoors identificativi delle porte aperte da ripristinare, da ripristinare dal salvataggio
     * @param restoredVisited identificativi delle stanze visitate, da ripristinare dal salvataggio
     * @throws IllegalArgumentException se i dati non rispettano il contratto o l’operazione delegata non riesce
     */
    public void restore(Set<String> restoredDoors, Set<String> restoredVisited) {
        if (restoredDoors == null || restoredVisited == null) {
            throw new IllegalArgumentException("Dungeon progress snapshot cannot be null");
        }
        openedDoorIds.clear();
        openedDoorIds.addAll(restoredDoors);
        visitedRooms.clear();
        for (String roomId : restoredVisited) {
            visitRoom(roomId);
        }
        roomSpriteStates.clear();
    }
}
