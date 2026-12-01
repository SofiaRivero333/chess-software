package software.ulpgc.chess.backend.infrastructure.adapters.http;

import software.ulpgc.chess.core.model.Move;
import software.ulpgc.chess.core.model.Piece;
import software.ulpgc.chess.core.model.Square;

public record MoveRequest(String from, String to, Piece promotion) {

    public Move toMove() {
        return new Move(
                Square.at(from),
                Square.at(to),
                promotion
        );
    }
}