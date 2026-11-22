package software.ulpgc.chess.domain.model;

import java.util.ArrayList;
import java.util.List;

public final class Game {

    private Board board;
    private Color turn;
    private final List<Move> moves;
    private final ChessRules rules;

    public Game() {
        board = Board.initial();
        turn = Color.White;
        moves = new ArrayList<>();
        rules = new ChessRules();
    }

    public void move(Move move) {
        Board updatedBoard = rules.apply(board, turn, moves, move);

        board = updatedBoard;
        moves.add(move);

        if (turn == Color.White) {
            turn = Color.Black;
        } else {
            turn = Color.White;
        }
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

    public List<Move> legalMoves() {
        return rules.legalMoves(board, turn, moves);
    }

    public boolean isInCheck() {
        return rules.isInCheck(board, turn);
    }

    public boolean isCheckmate() {
        return rules.isCheckmate(board, turn, moves);
    }

    public boolean isStalemate() {
        return rules.isStalemate(board, turn, moves);
    }
}