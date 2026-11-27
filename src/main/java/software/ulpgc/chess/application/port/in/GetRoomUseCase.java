package software.ulpgc.chess.application.port.in;

import software.ulpgc.chess.domain.model.Room;

public interface GetRoomUseCase {

    Room getRoom(String roomCode);
}