package software.ulpgc.chess.core.domain;

import software.ulpgc.chess.core.model.Board;
import software.ulpgc.chess.core.model.Color;
import software.ulpgc.chess.core.model.Piece;
import software.ulpgc.chess.core.model.Square;

import java.util.Map;

final class MaterialRules {

    boolean hasInsufficientMaterial(Board board) {
        return !hasMatingMaterial(board, Color.White)
                && !hasMatingMaterial(board, Color.Black);
    }

    boolean hasMatingMaterial(Board board, Color color) {
        if (board == null || color == null) throw new IllegalArgumentException();

        int ownMinorPieces = 0;
        boolean ownKnight = false;
        boolean opponentCanBlock = false;
        boolean pawnOrKnight = false;
        boolean sameBishopColor = true;
        int bishopColor = -1;

        for (Map.Entry<Square, Piece> entry : board.pieces().entrySet()) {
            Piece piece = entry.getValue();
            if (piece.color() == color && !piece.isKing()) {
                if (piece.isPawn() || piece.isRook() || piece.isQueen()) return true;
                ownMinorPieces++;
                if (piece.isKnight()) ownKnight = true;
            }

            if (piece.color() != color && !piece.isKing() && !piece.isQueen()) {
                opponentCanBlock = true;
            }
            if (piece.isPawn() || piece.isKnight()) pawnOrKnight = true;
            if (piece.isBishop()) {
                Square square = entry.getKey();
                int squareColor = (square.column().ordinal() + square.row().ordinal()) % 2;
                if (bishopColor == -1) bishopColor = squareColor;
                else if (bishopColor != squareColor) sameBishopColor = false;
            }
        }

        if (ownMinorPieces == 0) return false;
        if (ownKnight) return ownMinorPieces > 1 || opponentCanBlock;
        return !sameBishopColor || pawnOrKnight;
    }
}