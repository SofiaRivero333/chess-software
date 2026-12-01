package software.ulpgc.chess.core.model;

public enum Color {
    White,
    Black;
    public Color opposite() {
        if (this == White) return Black;
        return White;
    }
}