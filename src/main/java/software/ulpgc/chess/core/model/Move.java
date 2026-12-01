package software.ulpgc.chess.core.model;

public record Move(Square from, Square to, Piece promotion) {

    public Move {
        if (from == null || to == null)
            throw new IllegalArgumentException();
    }

    public Move(Square from, Square to) {
        this(from, to, null);
    }
}