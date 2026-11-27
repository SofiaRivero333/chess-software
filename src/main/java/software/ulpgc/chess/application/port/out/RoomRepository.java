package software.ulpgc.chess.application.port.out;

import software.ulpgc.chess.domain.model.Room;

import java.util.Optional;

public interface RoomRepository {

    Optional<Room> findByCode(String code);

    void save(Room room);
}