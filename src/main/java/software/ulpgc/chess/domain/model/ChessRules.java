package software.ulpgc.chess.domain.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ChessRules {

    public Board apply(Board board, Color turn, List<Move> history, Move move) {
        if (board == null || turn == null || history == null || move == null
                || !isSquare(move.from()) || !isSquare(move.to())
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

        if (!validPromotion(piece, move)
                || !validMovement(board, history, move, piece)) {
            throw new IllegalArgumentException();
        }

        Board updatedBoard = applyMovement(board, move, piece);

        if (isInCheck(updatedBoard, turn)) {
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

                    if (piece.isPawn() && (y(to) == 0 || y(to) == 7)) {
                        for (Piece promotion : Piece.values()) {
                            if (promotion.color() == turn
                                    && promotionPiece(promotion)) {
                                addIfLegal(
                                        result,
                                        board,
                                        turn,
                                        history,
                                        new Move(from, to, promotion)
                                );
                            }
                        }
                    } else {
                        addIfLegal(
                                result,
                                board,
                                turn,
                                history,
                                new Move(from, to)
                        );
                    }
                }
            }
        }

        return List.copyOf(result);
    }

    public boolean isInCheck(Board board, Color color) {
        for (Map.Entry<Square, Piece> entry : board.pieces().entrySet()) {
            if (entry.getValue().isKing()
                    && entry.getValue().color() == color) {
                return isAttacked(board, entry.getKey(), opposite(color));
            }
        }

        throw new IllegalArgumentException();
    }

    public boolean isCheckmate(Board board, Color turn, List<Move> history) {
        return isInCheck(board, turn)
                && legalMoves(board, turn, history).isEmpty();
    }

    public boolean isStalemate(Board board, Color turn, List<Move> history) {
        return !isInCheck(board, turn)
                && legalMoves(board, turn, history).isEmpty();
    }

    private void addIfLegal(
            List<Move> result,
            Board board,
            Color turn,
            List<Move> history,
            Move move
    ) {
        if (isLegal(board, turn, history, move)) {
            result.add(move);
        }
    }

    private boolean validMovement(
            Board board,
            List<Move> history,
            Move move,
            Piece piece
    ) {
        if (piece.isPawn()) {
            return validPawn(board, history, move, piece);
        }

        return attacksSquare(board, move.from(), move.to(), piece)
                || (piece.isKing() && validCastle(board, history, move, piece));
    }

    private boolean validPawn(
            Board board,
            List<Move> history,
            Move move,
            Piece pawn
    ) {
        int direction = direction(pawn.color());
        int initialRow = pawn.color() == Color.White ? 1 : 6;

        int dx = x(move.to()) - x(move.from());
        int dy = y(move.to()) - y(move.from());

        Piece destination = board.pieceAt(move.to());

        if (dx == 0 && destination == null) {
            if (dy == direction) {
                return true;
            }

            return y(move.from()) == initialRow
                    && dy == 2 * direction
                    && board.pieceAt(
                    square(x(move.from()), y(move.from()) + direction)
            ) == null;
        }

        return attacksSquare(board, move.from(), move.to(), pawn)
                && (destination != null
                || validEnPassant(board, history, move, pawn));
    }

    private boolean validEnPassant(
            Board board,
            List<Move> history,
            Move move,
            Piece pawn
    ) {
        if (history.isEmpty() || board.pieceAt(move.to()) != null) {
            return false;
        }

        int requiredRow = pawn.color() == Color.White ? 4 : 3;

        if (y(move.from()) != requiredRow) {
            return false;
        }

        Square capturedSquare = new Square(
                move.to().column(),
                move.from().row()
        );

        Piece capturedPawn = board.pieceAt(capturedSquare);

        if (capturedPawn == null || !capturedPawn.isPawn()
                || capturedPawn.color() == pawn.color()) {
            return false;
        }

        Move last = history.get(history.size() - 1);
        int enemyInitialRow = capturedPawn.color() == Color.White ? 1 : 6;

        return last.to().equals(capturedSquare)
                && last.from().column() == last.to().column()
                && y(last.from()) == enemyInitialRow
                && y(last.to()) - y(last.from())
                == 2 * direction(capturedPawn.color());
    }

    private boolean validCastle(
            Board board,
            List<Move> history,
            Move move,
            Piece king
    ) {
        int row = king.color() == Color.White ? 0 : 7;

        if (!move.from().equals(square(4, row))
                || y(move.to()) != row
                || (x(move.to()) != 2 && x(move.to()) != 6)) {
            return false;
        }

        int rookColumn = x(move.to()) == 6 ? 7 : 0;
        Square rookSquare = square(rookColumn, row);
        Piece rook = board.pieceAt(rookSquare);

        if (rook == null || !rook.isRook()
                || rook.color() != king.color()) {
            return false;
        }

        for (Move previous : history) {
            if (previous.from().equals(move.from())
                    || previous.from().equals(rookSquare)
                    || previous.to().equals(rookSquare)) {
                return false;
            }
        }

        if (!clearPath(board, move.from(), rookSquare)
                || isInCheck(board, king.color())) {
            return false;
        }

        Square crossing = square(x(move.to()) == 6 ? 5 : 3, row);

        Map<Square, Piece> crossingPieces = new HashMap<>(board.pieces());
        crossingPieces.remove(move.from());
        crossingPieces.put(crossing, king);

        return !isAttacked(
                new Board(crossingPieces),
                crossing,
                opposite(king.color())
        );
    }

    private boolean validPromotion(Piece piece, Move move) {
        boolean reachesLastRow = piece.isPawn()
                && (y(move.to()) == 0 || y(move.to()) == 7);

        if (!reachesLastRow) {
            return move.promotion() == null;
        }

        return move.promotion() != null
                && move.promotion().color() == piece.color()
                && promotionPiece(move.promotion());
    }

    private boolean promotionPiece(Piece piece) {
        return piece.isQueen()
                || piece.isRook()
                || piece.isBishop()
                || piece.isKnight();
    }

    private Board applyMovement(Board board, Move move, Piece piece) {
        Map<Square, Piece> updatedPieces = new HashMap<>(board.pieces());
        updatedPieces.remove(move.from());
        if (piece.isPawn()
                && move.from().column() != move.to().column()
                && board.pieceAt(move.to()) == null) {
            updatedPieces.remove(
                    new Square(move.to().column(), move.from().row())
            );
        }

        if (piece.isKing()
                && Math.abs(x(move.to()) - x(move.from())) == 2) {
            int row = y(move.from());

            Square rookFrom = square(x(move.to()) == 6 ? 7 : 0, row);
            Square rookTo = square(x(move.to()) == 6 ? 5 : 3, row);

            updatedPieces.put(rookTo, updatedPieces.remove(rookFrom));
        }

        Piece movedPiece = move.promotion() == null
                ? piece
                : move.promotion();

        updatedPieces.put(move.to(), movedPiece);

        return new Board(updatedPieces);
    }

    private boolean isAttacked(Board board, Square target, Color attacker) {
        for (Map.Entry<Square, Piece> entry : board.pieces().entrySet()) {
            Piece piece = entry.getValue();

            if (piece.color() == attacker
                    && attacksSquare(board, entry.getKey(), target, piece)) {
                return true;
            }
        }

        return false;
    }

    private boolean attacksSquare(
            Board board,
            Square from,
            Square to,
            Piece piece
    ) {
        int columns = Math.abs(x(to) - x(from));
        int rows = Math.abs(y(to) - y(from));

        if (columns == 0 && rows == 0) {
            return false;
        }

        if (piece.isPawn()) {
            return columns == 1
                    && y(to) - y(from) == direction(piece.color());
        }

        if (piece.isKnight()) {
            return (columns == 1 && rows == 2)
                    || (columns == 2 && rows == 1);
        }

        if (piece.isKing()) {
            return columns <= 1 && rows <= 1;
        }

        boolean straight = columns == 0 || rows == 0;
        boolean diagonal = columns == rows;

        boolean allowedDirection = (piece.isBishop() && diagonal)
                || (piece.isRook() && straight)
                || (piece.isQueen() && (straight || diagonal));

        return allowedDirection && clearPath(board, from, to);
    }

    private boolean clearPath(Board board, Square from, Square to) {
        int stepX = Integer.signum(x(to) - x(from));
        int stepY = Integer.signum(y(to) - y(from));

        int column = x(from) + stepX;
        int row = y(from) + stepY;

        while (column != x(to) || row != y(to)) {
            if (board.pieceAt(square(column, row)) != null) {
                return false;
            }

            column += stepX;
            row += stepY;
        }

        return true;
    }

    private boolean isSquare(Square square) {
        return square != null
                && square.column() != null
                && square.row() != null;
    }

    private int x(Square square) {
        return square.column().ordinal();
    }

    private int y(Square square) {
        return square.row().ordinal();
    }

    private Square square(int column, int row) {
        return new Square(
                Column.values()[column],
                Row.values()[row]
        );
    }

    private int direction(Color color) {
        return color == Color.White ? 1 : -1;
    }

    private Color opposite(Color color) {
        return color == Color.White ? Color.Black : Color.White;
    }



}