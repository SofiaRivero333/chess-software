package software.ulpgc.chess.domain.model;

public enum Piece {

    WhitePawn(Color.White),
    WhiteRook(Color.White),
    WhiteKnight(Color.White),
    WhiteBishop(Color.White),
    WhiteKing(Color.White),
    WhiteQueen(Color.White),

    BlackPawn(Color.Black),
    BlackRook(Color.Black),
    BlackKnight(Color.Black),
    BlackBishop(Color.Black),
    BlackKing(Color.Black),
    BlackQueen(Color.Black);

    private final Color color;

    Piece(Color color) {
        this.color = color;
    }

    public Color color() {
        return color;
    }

    public boolean isPawn() {
        return this == WhitePawn || this == BlackPawn;
    }

    public boolean isRook() {
        return this == WhiteRook || this == BlackRook;
    }

    public boolean isKnight() {
        return this == WhiteKnight || this == BlackKnight;
    }

    public boolean isBishop() {
        return this == WhiteBishop || this == BlackBishop;
    }

    public boolean isKing() {
        return this == WhiteKing || this == BlackKing;
    }

    public boolean isQueen() {
        return this == WhiteQueen || this == BlackQueen;
    }
}