package software.ulpgc.chess.backend.architecture.ports.in;

import software.ulpgc.chess.backend.architecture.model.User;

public interface CreateRoomUseCase {

    String createRoom(User creator);
}