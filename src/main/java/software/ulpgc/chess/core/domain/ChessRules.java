package software.ulpgc.chess.core.domain;

import software.ulpgc.chess.core.model.Board;
import software.ulpgc.chess.core.model.Color;
import software.ulpgc.chess.core.model.Column;
import software.ulpgc.chess.core.model.Move;
import software.ulpgc.chess.core.model.Piece;
import software.ulpgc.chess.core.model.Row;
import software.ulpgc.chess.core.model.Square;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class ChessRules {

    private final MovementRules movement = new MovementRules();
    private final KingSafety kingSafety = new KingSafety(movement);
    private final SpecialMoveRules specialMoves = new SpecialMoveRules(movement, kingSafety);
    private final BoardUpdater updater = new BoardUpdater();
    private final MaterialRules material = new MaterialRules();

    public Board apply(Board board, Color turn, List<Move> history, Move move) {
        if (board == null || turn == null || history == null || move == null
                || move.from().equals(move.to())) {
            throw new IllegalArgumentException();
        }

        Piece piece = board.pieceAt(move.from());
        Piece destination = board.pieceAt(move.to());
        if (piece == null || piece.color() != turn) {
            throw new IllegalArgumentException();
        }
        if (destination != null
                && (destination.color() == turn || destination.isKing())) {
            throw new IllegalArgumentException();
        }
        if (!specialMoves.validPromotion(piece, move)
                || !(movement.allows(board, move, piece)
                || specialMoves.allows(board, history, move, piece))) {
            throw new IllegalArgumentException();
        }

        Board updatedBoard = updater.apply(board, move, piece);
        if (kingSafety.isInCheck(updatedBoard, turn)) {
            throw new IllegalArgumentException();
        }
        return updatedBoard;
    }

    public boolean isLegal(Board board, Color turn, List<Move> history, Move move) {
        try {
            apply(board, turn, history, move);
            return true;
        } catch (IllegalArgumentException error) {
            return false;
        }
    }

    public List<Move> legalMoves(Board board, Color turn, List<Move> history) {
        List<Move> result = new ArrayList<>();
        for (Map.Entry<Square, Piece> entry : board.pieces().entrySet()) {
            if (entry.getValue().color() != turn) continue;

            Square from = entry.getKey();
            Piece piece = entry.getValue();
            for (Column column : Column.values()) {
                for (Row row : Row.values()) {
                    Square to = new Square(column, row);
                    if (piece.isPawn() && (row.ordinal() == 0 || row.ordinal() == 7)) {
                        for (Piece promotion : Piece.values()) {
                            if (promotion.color() == turn && specialMoves.isPromotionPiece(promotion)) {
                                addIfLegal(result, board, turn, history,
                                        new Move(from, to, promotion));
                            }
                        }
                    } else {
                        addIfLegal(result, board, turn, history, new Move(from, to));
                    }
                }
            }
        }
        return List.copyOf(result);
    }

    public boolean isInCheck(Board board, Color color) {
        return kingSafety.isInCheck(board, color);
    }

    public boolean isCheckmate(Board board, Color turn, List<Move> history) {
        return isInCheck(board, turn) && legalMoves(board, turn, history).isEmpty();
    }

    public boolean isStalemate(Board board, Color turn, List<Move> history) {
        return !isInCheck(board, turn) && legalMoves(board, turn, history).isEmpty();
    }

    public boolean hasInsufficientMaterial(Board board) {
        return material.hasInsufficientMaterial(board);
    }

    public boolean hasMatingMaterial(Board board, Color color) {
        return material.hasMatingMaterial(board, color);
    }

    private void addIfLegal(List<Move> result, Board board, Color turn,
                            List<Move> history, Move move) {
        if (isLegal(board, turn, history, move)) result.add(move);
    }
}