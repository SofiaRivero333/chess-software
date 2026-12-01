package software.ulpgc.chess.backend.architecture.ports.out;

import software.ulpgc.chess.backend.architecture.model.Room;

import java.util.Optional;

public interface RoomRepository {

    Optional<Room> findByCode(String code);

    void save(Room room);
}