package software.ulpgc.chess.backend.infrastructure.adapters.engine;

import software.ulpgc.chess.core.model.Color;
import software.ulpgc.chess.core.model.Move;
import software.ulpgc.chess.core.model.Piece;
import software.ulpgc.chess.core.model.Square;

final class UciMoveCodec {

    String encode(Move move) {
        String value = coordinate(move.from()) + coordinate(move.to());
        if (move.promotion() == null) return value;

        return value + switch (move.promotion()) {
            case WhiteQueen, BlackQueen -> "q";
            case WhiteRook, BlackRook -> "r";
            case WhiteBishop, BlackBishop -> "b";
            case WhiteKnight, BlackKnight -> "n";
            default -> throw new IllegalArgumentException("Promoción no válida");
        };
    }

    Move decode(String value, Color turn) {
        if (!value.matches("[a-h][1-8][a-h][1-8][qrbn]?")) {
            throw new IllegalStateException("El motor no devolvió una jugada válida: " + value);
        }

        Piece promotion = value.length() == 5
                ? promotion(value.charAt(4), turn) : null;
        return new Move(Square.at(value.substring(0, 2)),
                Square.at(value.substring(2, 4)), promotion);
    }

    private Piece promotion(char symbol, Color turn) {
        boolean white = turn == Color.White;
        return switch (symbol) {
            case 'q' -> white ? Piece.WhiteQueen : Piece.BlackQueen;
            case 'r' -> white ? Piece.WhiteRook : Piece.BlackRook;
            case 'b' -> white ? Piece.WhiteBishop : Piece.BlackBishop;
            case 'n' -> white ? Piece.WhiteKnight : Piece.BlackKnight;
            default -> throw new IllegalArgumentException("Promoción no válida");
        };
    }

    private String coordinate(Square square) {
        return "" + square.column().symbol() + square.row().value();
    }
}