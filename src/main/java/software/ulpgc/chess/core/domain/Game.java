package software.ulpgc.chess.core.domain;

import software.ulpgc.chess.core.model.Board;
import software.ulpgc.chess.core.model.Color;
import software.ulpgc.chess.core.model.GameEndReason;
import software.ulpgc.chess.core.model.GameStatus;
import software.ulpgc.chess.core.model.Move;

import java.util.ArrayList;
import java.util.List;

public final class Game {

    private Board board = Board.initial();
    private Color turn = Color.White;
    private final List<Move> moves = new ArrayList<>();
    private final ChessRules rules = new ChessRules();
    private GameStatus status = GameStatus.InProgress;
    private GameEndReason endReason = GameEndReason.None;
    private Color drawOfferedBy;

    public static Game restore(List<Move> moves, GameStatus status,
                               GameEndReason endReason, Color drawOfferedBy) {
        Game game = new Game();
        for (Move move : moves) game.move(move);

        if (status == null || endReason == null || !game.canRestore(status, endReason)) {
            throw new IllegalArgumentException("Estado de partida no válido");
        }
        game.status = status;
        game.endReason = endReason;
        if (drawOfferedBy != null) game.offerDraw(drawOfferedBy);
        return game;
    }

    private boolean canRestore(GameStatus result, GameEndReason reason) {
        if (isFinished()) return status == result && endReason == reason;

        return switch (reason) {
            case None -> result == GameStatus.InProgress;
            case Agreement -> result == GameStatus.Draw && moves.size() >= 2;
            case Resignation ->
                    result == GameStatus.WhiteWon && rules.hasMatingMaterial(board, Color.White)
                            || result == GameStatus.BlackWon && rules.hasMatingMaterial(board, Color.Black);
            case InsufficientMaterial -> result == GameStatus.Draw
                    && (!rules.hasMatingMaterial(board, Color.White)
                    || !rules.hasMatingMaterial(board, Color.Black));
            case Checkmate, Stalemate -> false;
        };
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
        if (moves.size() < 2 || drawOfferedBy != null) {
            throw new IllegalStateException();
        }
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
        if (drawOfferedBy == null || drawOfferedBy == player) {
            throw new IllegalStateException();
        }
    }

    private GameStatus winningStatus(Color color) {
        return color == Color.White ? GameStatus.WhiteWon : GameStatus.BlackWon;
    }

    public Board board() { return board; }
    public Color turn() { return turn; }
    public List<Move> moves() { return List.copyOf(moves); }
    public GameStatus status() { return status; }
    public GameEndReason endReason() { return endReason; }
    public Color drawOfferedBy() { return drawOfferedBy; }
    public boolean isFinished() { return status != GameStatus.InProgress; }
}