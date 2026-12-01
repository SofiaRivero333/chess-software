package software.ulpgc.chess.backend.architecture.ports.in;

import software.ulpgc.chess.backend.architecture.model.Room;

public interface GetRoomUseCase {

    Room getRoom(String roomCode);
}