package software.ulpgc.chess.application.port.in;

import software.ulpgc.chess.domain.model.User;

public interface JoinRoomUseCase {

    void joinRoom(String roomCode, User user);
}
