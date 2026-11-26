package software.ulpgc.chess.domain.model;

public record Square(Column column, Row row) {

    public Square {
        if (column == null || row == null)
            throw new IllegalArgumentException();
    }

    public static Square at(String square) {
        if (square == null || square.length() != 2)
            throw new IllegalArgumentException();

        int column = square.charAt(0) - 'a';
        int row = square.charAt(1) - '1';

        if (column < 0 || column > 7 || row < 0 || row > 7)
            throw new IllegalArgumentException();

        return new Square(Column.values()[column], Row.values()[row]);
    }
}