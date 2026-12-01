package software.ulpgc.chess.backend.infrastructure.adapters.persistence;

import software.ulpgc.chess.backend.architecture.model.Room;
import software.ulpgc.chess.backend.architecture.ports.out.RoomRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class InMemoryRoomRepository implements RoomRepository {

    private final Map<String, Room> rooms = new HashMap<>();

    @Override
    public Optional<Room> findByCode(String code) {
        return Optional.ofNullable(rooms.get(code));
    }

    @Override
    public void save(Room room) {
        rooms.put(room.code(), room);
    }
}