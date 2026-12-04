package software.ulpgc.chess.backend.architecture.ports.in;

import software.ulpgc.chess.backend.architecture.model.User;
import software.ulpgc.chess.core.model.Color;
import software.ulpgc.chess.core.model.BotDifficulty;

public interface CreateBotRoomUseCase {

    String createBotRoom(User creator, Color playerColor, BotDifficulty difficulty);
}