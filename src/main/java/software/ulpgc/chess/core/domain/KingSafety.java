package software.ulpgc.chess.core.domain;

import software.ulpgc.chess.core.model.Board;
import software.ulpgc.chess.core.model.Color;
import software.ulpgc.chess.core.model.Piece;
import software.ulpgc.chess.core.model.Square;

import java.util.Map;

final class KingSafety {

    private final MovementRules movement;

    KingSafety(MovementRules movement) {
        this.movement = movement;
    }

    boolean isInCheck(Board board, Color color) {
        for (Map.Entry<Square, Piece> entry : board.pieces().entrySet()) {
            if (entry.getValue().isKing() && entry.getValue().color() == color) {
                return isAttacked(board, entry.getKey(), color.opposite());
            }
        }
        throw new IllegalArgumentException();
    }

    boolean isAttacked(Board board, Square target, Color attacker) {
        for (Map.Entry<Square, Piece> entry : board.pieces().entrySet()) {
            Piece piece = entry.getValue();
            if (piece.color() == attacker
                    && movement.attacksSquare(board, entry.getKey(), target, piece)) {
                return true;
            }
        }
        return false;
    }
}