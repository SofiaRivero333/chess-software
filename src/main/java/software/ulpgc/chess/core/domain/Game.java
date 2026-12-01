package software.ulpgc.chess.core.domain;

import software.ulpgc.chess.core.model.*;

import java.util.ArrayList;
import java.util.List;

public final class Game {

    private Board board;
    private Color turn;
    private final List<Move> moves;
    private final ChessRules rules;
    private GameStatus status;
    private GameEndReason endReason;
    private Color drawOfferedBy;

    public Game() {
        board = Board.initial();
        turn = Color.White;
        moves = new ArrayList<>();
        rules = new ChessRules();
        status = GameStatus.InProgress;
        endReason = GameEndReason.None;
    }

    public void move(Move move) {
        requireInProgress();
        Color movingPlayer = turn;
        board = rules.apply(board, turn, moves, move);
        moves.add(move);

        turn = turn.opposite();

        if (drawOfferedBy != null && drawOfferedBy != movingPlayer) {
            drawOfferedBy = null;
        }
        updateResult();
    }

    public void offerDraw(Color player) {
        requireInProgress();
        requirePlayer(player);
        if (moves.size() < 2 || drawOfferedBy != null)
            throw new IllegalStateException();

        drawOfferedBy = player;
    }

    public void acceptDraw(Color player) {
        requireOpponentOffer(player);
        finish(GameStatus.Draw, GameEndReason.Agreement);
    }

    public void rejectDraw(Color player) {
        requireOpponentOffer(player);
        drawOfferedBy = null;
    }

    public void resign(Color player) {
        requireInProgress();
        requirePlayer(player);
        Color opponent = player.opposite();

        if (rules.hasMatingMaterial(board, opponent)) {
            finish(winningStatus(opponent), GameEndReason.Resignation);
        } else {
            finish(GameStatus.Draw, GameEndReason.InsufficientMaterial);
        }
    }

    private void updateResult() {
        if (rules.isCheckmate(board, turn, moves)) {
            finish(winningStatus(turn.opposite()), GameEndReason.Checkmate);
        } else if (rules.isStalemate(board, turn, moves)) {
            finish(GameStatus.Draw, GameEndReason.Stalemate);
        } else if (rules.hasInsufficientMaterial(board)) {
            finish(GameStatus.Draw, GameEndReason.InsufficientMaterial);
        }
    }

    private void finish(GameStatus result, GameEndReason reason) {
        status = result;
        endReason = reason;
        drawOfferedBy = null;
    }

    private void requireInProgress() {
        if (isFinished()) throw new IllegalStateException();
    }

    private void requirePlayer(Color player) {
        if (player == null) throw new IllegalArgumentException();
    }

    private void requireOpponentOffer(Color player) {
        requireInProgress();
        requirePlayer(player);
        if (drawOfferedBy == null || drawOfferedBy == player)
            throw new IllegalStateException();
    }

    private GameStatus winningStatus(Color color) {
        return color == Color.White ? GameStatus.WhiteWon : GameStatus.BlackWon;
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
        if (isFinished()) return List.of();
        return rules.legalMoves(board, turn, moves);
    }

    public boolean isInCheck() {
        return rules.isInCheck(board, turn);
    }

    public boolean isCheckmate() {
        return endReason == GameEndReason.Checkmate;
    }

    public boolean isStalemate() {
        return endReason == GameEndReason.Stalemate;
    }

    public GameStatus status() {
        return status;
    }

    public GameEndReason endReason() {
        return endReason;
    }

    public Color drawOfferedBy() {
        return drawOfferedBy;
    }

    public boolean isFinished() {
        return status != GameStatus.InProgress;
    }
}