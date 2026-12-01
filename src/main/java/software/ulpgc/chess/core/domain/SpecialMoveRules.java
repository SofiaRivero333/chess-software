package software.ulpgc.chess.core.domain;

import software.ulpgc.chess.core.model.Board;
import software.ulpgc.chess.core.model.Color;
import software.ulpgc.chess.core.model.Column;
import software.ulpgc.chess.core.model.Move;
import software.ulpgc.chess.core.model.Piece;
import software.ulpgc.chess.core.model.Row;
import software.ulpgc.chess.core.model.Square;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class SpecialMoveRules {

    private final MovementRules movement;
    private final KingSafety kingSafety;

    SpecialMoveRules(MovementRules movement, KingSafety kingSafety) {
        this.movement = movement;
        this.kingSafety = kingSafety;
    }

    boolean allows(Board board, List<Move> history, Move move, Piece piece) {
        if (piece.isPawn()) return allowsEnPassant(board, history, move, piece);
        if (piece.isKing()) return allowsCastle(board, history, move, piece);
        return false;
    }

    boolean validPromotion(Piece piece, Move move) {
        int row = move.to().row().ordinal();
        boolean reachesLastRow = piece.isPawn() && (row == 0 || row == 7);
        if (!reachesLastRow) return move.promotion() == null;
        return move.promotion() != null && move.promotion().color() == piece.color()
                && isPromotionPiece(move.promotion());
    }

    boolean isPromotionPiece(Piece piece) {
        return piece.isQueen() || piece.isRook() || piece.isBishop() || piece.isKnight();
    }

    private boolean allowsEnPassant(Board board, List<Move> history, Move move, Piece pawn) {
        if (history.isEmpty() || board.pieceAt(move.to()) != null
                || !movement.attacksSquare(board, move.from(), move.to(), pawn)) return false;
        int requiredRow = pawn.color() == Color.White ? 4 : 3;
        if (move.from().row().ordinal() != requiredRow) return false;

        Square capturedSquare = new Square(move.to().column(), move.from().row());
        Piece capturedPawn = board.pieceAt(capturedSquare);
        if (capturedPawn == null || !capturedPawn.isPawn()
                || capturedPawn.color() == pawn.color()) return false;

        Move last = history.get(history.size() - 1);
        int enemyInitialRow = capturedPawn.color() == Color.White ? 1 : 6;
        int enemyDirection = capturedPawn.color() == Color.White ? 1 : -1;
        return last.to().equals(capturedSquare)
                && last.from().column() == last.to().column()
                && last.from().row().ordinal() == enemyInitialRow
                && last.to().row().ordinal() - last.from().row().ordinal() == 2 * enemyDirection;
    }

    private boolean allowsCastle(Board board, List<Move> history, Move move, Piece king) {
        int row = king.color() == Color.White ? 0 : 7;
        int destinationColumn = move.to().column().ordinal();
        Square initialKingSquare = new Square(Column.E, Row.values()[row]);
        if (!move.from().equals(initialKingSquare) || move.to().row().ordinal() != row
                || (destinationColumn != 2 && destinationColumn != 6)) return false;

        int rookColumn = destinationColumn == 6 ? 7 : 0;
        Square rookSquare = new Square(Column.values()[rookColumn], Row.values()[row]);
        Piece rook = board.pieceAt(rookSquare);
        if (rook == null || !rook.isRook() || rook.color() != king.color()) return false;

        for (Move previous : history) {
            if (previous.from().equals(move.from())
                    || previous.from().equals(rookSquare)
                    || previous.to().equals(rookSquare)) return false;
        }
        if (!movement.clearPath(board, move.from(), rookSquare)
                || kingSafety.isInCheck(board, king.color())) return false;

        int crossingColumn = destinationColumn == 6 ? 5 : 3;
        Square crossing = new Square(Column.values()[crossingColumn], Row.values()[row]);
        Map<Square, Piece> crossingPieces = new HashMap<>(board.pieces());
        crossingPieces.remove(move.from());
        crossingPieces.put(crossing, king);
        return !kingSafety.isAttacked(new Board(crossingPieces), crossing, king.color().opposite());
    }
}