package software.ulpgc.chess.backend.infrastructure.adapters.http;

import software.ulpgc.chess.backend.architecture.model.User;

public record MakeMoveRequest(User user, MoveDto move) {

    public MakeMoveRequest {
        if (user == null || move == null) {
            throw new IllegalArgumentException();
        }
    }
}