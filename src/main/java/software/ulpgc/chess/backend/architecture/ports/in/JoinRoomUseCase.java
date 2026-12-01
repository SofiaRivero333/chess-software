package software.ulpgc.chess.backend.architecture.ports.in;

import software.ulpgc.chess.backend.architecture.model.User;

public interface JoinRoomUseCase {

    void joinRoom(String roomCode, User user);
}
