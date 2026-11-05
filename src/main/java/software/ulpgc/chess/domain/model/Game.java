package software.ulpgc.chess.domain.model;

import java.util.ArrayList;
import java.util.List;

public final class Game {

    private Board board;
    private Color turn;
    private final List<Move> moves;

    public Game() {
        board = Board.initial();
        turn = Color.White;
        moves = new ArrayList<>();
    }

    public void move(Move move) {
        Piece piece = board.pieceAt(move.from());

        if (piece == null) {
            throw new IllegalArgumentException();
        }

        if (piece.color() != turn) {
            throw new IllegalArgumentException();
        }

        board = board.move(move.from(), move.to());
        moves.add(move);
        turn = turn == Color.White ? Color.Black : Color.White;
    }

    public Board board() {
        return board;
    }

    public Color turn() {
        return turn;
    }

    public List<Move> moves() {
        return List.copyOf(moves);
    }
}