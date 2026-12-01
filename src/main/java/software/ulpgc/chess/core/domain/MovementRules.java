package software.ulpgc.chess.core.domain;

import software.ulpgc.chess.core.model.Board;
import software.ulpgc.chess.core.model.Color;
import software.ulpgc.chess.core.model.Column;
import software.ulpgc.chess.core.model.Move;
import software.ulpgc.chess.core.model.Piece;
import software.ulpgc.chess.core.model.Row;
import software.ulpgc.chess.core.model.Square;

final class MovementRules {

    boolean allows(Board board, Move move, Piece piece) {
        if (piece.isPawn()) return allowsPawn(board, move, piece);
        return attacksSquare(board, move.from(), move.to(), piece);
    }

    boolean attacksSquare(Board board, Square from, Square to, Piece piece) {
        int dx = to.column().ordinal() - from.column().ordinal();
        int dy = to.row().ordinal() - from.row().ordinal();
        int columns = Math.abs(dx);
        int rows = Math.abs(dy);
        if (columns == 0 && rows == 0) return false;

        if (piece.isPawn()) {
            int direction = piece.color() == Color.White ? 1 : -1;
            return columns == 1 && dy == direction;
        }
        if (piece.isKnight()) {
            return (columns == 1 && rows == 2) || (columns == 2 && rows == 1);
        }
        if (piece.isKing()) return columns <= 1 && rows <= 1;

        boolean straight = columns == 0 || rows == 0;
        boolean diagonal = columns == rows;
        boolean allowedDirection = (piece.isBishop() && diagonal)
                || (piece.isRook() && straight)
                || (piece.isQueen() && (straight || diagonal));
        return allowedDirection && clearPath(board, from, to);
    }

    boolean clearPath(Board board, Square from, Square to) {
        int stepX = Integer.signum(to.column().ordinal() - from.column().ordinal());
        int stepY = Integer.signum(to.row().ordinal() - from.row().ordinal());
        int column = from.column().ordinal() + stepX;
        int row = from.row().ordinal() + stepY;

        while (column != to.column().ordinal() || row != to.row().ordinal()) {
            Square square = new Square(Column.values()[column], Row.values()[row]);
            if (board.pieceAt(square) != null) return false;
            column += stepX;
            row += stepY;
        }
        return true;
    }

    private boolean allowsPawn(Board board, Move move, Piece pawn) {
        int direction = pawn.color() == Color.White ? 1 : -1;
        int initialRow = pawn.color() == Color.White ? 1 : 6;
        int dx = move.to().column().ordinal() - move.from().column().ordinal();
        int dy = move.to().row().ordinal() - move.from().row().ordinal();
        Piece destination = board.pieceAt(move.to());

        if (dx == 0 && destination == null) {
            if (dy == direction) return true;
            if (move.from().row().ordinal() != initialRow || dy != 2 * direction) return false;
            Square crossing = new Square(move.from().column(),
                    Row.values()[move.from().row().ordinal() + direction]);
            return board.pieceAt(crossing) == null;
        }
        return destination != null && attacksSquare(board, move.from(), move.to(), pawn);
    }
}