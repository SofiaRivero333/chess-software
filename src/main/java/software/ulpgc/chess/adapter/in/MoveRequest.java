package software.ulpgc.chess.adapter.in;

import software.ulpgc.chess.domain.model.Move;
import software.ulpgc.chess.domain.model.Piece;
import software.ulpgc.chess.domain.model.Square;

public record MoveRequest(String from, String to, Piece promotion) {

    public Move toMove() {
        return new Move(
                Square.at(from),
                Square.at(to),
                promotion
        );
    }
}