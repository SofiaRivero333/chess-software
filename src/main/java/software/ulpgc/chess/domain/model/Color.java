package software.ulpgc.chess.domain.model;

public enum Color {
    White,
    Black;
    public Color opposite() {
        if (this == White) return Black;
        return White;
    }
}