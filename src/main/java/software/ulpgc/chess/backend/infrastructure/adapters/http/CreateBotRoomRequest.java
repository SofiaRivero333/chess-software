package software.ulpgc.chess.backend.infrastructure.adapters.http;

import software.ulpgc.chess.backend.architecture.model.User;
import software.ulpgc.chess.core.model.Color;

public record CreateBotRoomRequest(User user, Color playerColor) {

    public CreateBotRoomRequest {
        if (user == null || playerColor == null) {
            throw new IllegalArgumentException("Jugador y color obligatorios");
        }
    }
}