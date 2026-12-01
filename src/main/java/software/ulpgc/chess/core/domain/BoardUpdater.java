package software.ulpgc.chess.core.domain;

import software.ulpgc.chess.core.model.Board;
import software.ulpgc.chess.core.model.Column;
import software.ulpgc.chess.core.model.Move;
import software.ulpgc.chess.core.model.Piece;
import software.ulpgc.chess.core.model.Row;
import software.ulpgc.chess.core.model.Square;

import java.util.HashMap;
import java.util.Map;

final class BoardUpdater {

    Board apply(Board board, Move move, Piece piece) {
        Map<Square, Piece> updatedPieces = new HashMap<>(board.pieces());
        updatedPieces.remove(move.from());

        if (piece.isPawn() && move.from().column() != move.to().column()
                && board.pieceAt(move.to()) == null) {
            updatedPieces.remove(new Square(move.to().column(), move.from().row()));
        }

        int fromColumn = move.from().column().ordinal();
        int toColumn = move.to().column().ordinal();
        if (piece.isKing() && Math.abs(toColumn - fromColumn) == 2) {
            Row row = move.from().row();
            Square rookFrom = new Square(Column.values()[toColumn == 6 ? 7 : 0], row);
            Square rookTo = new Square(Column.values()[toColumn == 6 ? 5 : 3], row);
            updatedPieces.put(rookTo, updatedPieces.remove(rookFrom));
        }

        Piece movedPiece = move.promotion() == null ? piece : move.promotion();
        updatedPieces.put(move.to(), movedPiece);
        return new Board(updatedPieces);
    }
}