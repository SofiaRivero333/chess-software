package software.ulpgc.chess.core.domain;

import software.ulpgc.chess.core.model.Board;
import software.ulpgc.chess.core.model.Color;
import software.ulpgc.chess.core.model.Move;
import software.ulpgc.chess.core.model.Piece;
import software.ulpgc.chess.core.model.Square;

import java.util.ArrayList;
import java.util.List;

public final class AlgebraicNotation {

    private final ChessRules rules = new ChessRules();

    public List<String> history(List<Move> moves) {
        List<String> notation = new ArrayList<>();
        List<Move> previous = new ArrayList<>();
        Board board = Board.initial();
        Color turn = Color.White;

        for (Move move : moves) {
            Board after = rules.apply(board, turn, previous, move);
            notation.add(describe(board, after, turn, previous, move));
            previous.add(move);
            board = after;
            turn = turn.opposite();
        }

        return List.copyOf(notation);
    }

    public String move(Board board, Color turn, List<Move> history, Move move) {
        return describe(
                board,
                rules.apply(board, turn, history, move),
                turn,
                history,
                move
        );
    }

    private String describe(Board before, Board after, Color turn,
                            List<Move> history, Move move) {
        Piece piece = before.pieceAt(move.from());
        String text;
        int distance = move.to().column().ordinal()
                - move.from().column().ordinal();

        if (piece.isKing() && Math.abs(distance) == 2) {
            text = distance > 0 ? "O-O" : "O-O-O";
        } else {
            boolean capture = before.pieceAt(move.to()) != null
                    || piece.isPawn()
                    && move.from().column() != move.to().column();

            String prefix = piece.isPawn()
                    ? capture ? "" + move.from().column().symbol() : ""
                    : letter(piece)
                    + disambiguation(before, turn, history, move, piece);

            text = prefix + (capture ? "x" : "") + coordinate(move.to());

            if (move.promotion() != null) {
                text += "=" + letter(move.promotion());
            }
        }

        if (rules.isInCheck(after, turn.opposite())) {
            List<Move> completed = new ArrayList<>(history);
            completed.add(move);
            text += rules.isCheckmate(after, turn.opposite(), completed)
                    ? "#" : "+";
        }

        return text;
    }

    private String disambiguation(Board board, Color turn,
                                  List<Move> history, Move move, Piece piece) {
        List<Square> alternatives = board.pieces().entrySet().stream()
                .filter(entry -> entry.getValue() == piece
                        && !entry.getKey().equals(move.from()))
                .map(java.util.Map.Entry::getKey)
                .filter(square -> rules.isLegal(
                        board, turn, history, new Move(square, move.to())))
                .toList();

        if (alternatives.isEmpty()) return "";

        if (alternatives.stream().noneMatch(
                square -> square.column() == move.from().column())) {
            return "" + move.from().column().symbol();
        }

        if (alternatives.stream().noneMatch(
                square -> square.row() == move.from().row())) {
            return "" + move.from().row().value();
        }

        return coordinate(move.from());
    }

    private String letter(Piece piece) {
        if (piece.isKnight()) return "N";
        if (piece.isBishop()) return "B";
        if (piece.isRook()) return "R";
        if (piece.isQueen()) return "Q";
        if (piece.isKing()) return "K";
        return "";
    }

    private String coordinate(Square square) {
        return "" + square.column().symbol() + square.row().value();
    }
}