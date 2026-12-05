package software.ulpgc.chess.frontend.architecture.model;

import software.ulpgc.chess.core.model.Color;

import java.util.Objects;

public record RoomSession(String code, Player player, Color color) {

    public RoomSession {
        Objects.requireNonNull(code);
        Objects.requireNonNull(player);
        Objects.requireNonNull(color);
    }
}