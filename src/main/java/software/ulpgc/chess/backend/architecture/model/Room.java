package software.ulpgc.chess.backend.architecture.model;

import software.ulpgc.chess.core.domain.Game;
import software.ulpgc.chess.core.model.Board;
import software.ulpgc.chess.core.model.Color;
import software.ulpgc.chess.core.model.GameEndReason;
import software.ulpgc.chess.core.model.GameStatus;
import software.ulpgc.chess.core.model.Move;

import java.util.List;

public final class Room {

    private final String code;
    private final User white;
    private User black;
    private final Game game;

    private Room(String code, User white, Game game) {
        if (code == null || code.isBlank() || white == null || game == null)
            throw new IllegalArgumentException("Datos de sala incompletos");

        this.code = code;
        this.white = white;
        this.game = game;
    }

    public static Room create(String code, User creator) {
        return new Room(code, creator, new Game());
    }

    public static Room restore(String code, User white, User black, Game game) {
        Room room = new Room(code, white, game);
        if (black != null) {
            room.join(black);
        } else if (!game.moves().isEmpty() || game.isFinished()) {
            throw new IllegalArgumentException("La partida necesita dos jugadores");
        }
        return room;
    }

    public void join(User user) {
        if (user == null || white.id().equals(user.id()))
            throw new IllegalArgumentException("Jugador no válido");
        if (black != null)
            throw new IllegalStateException("La sala está completa");

        black = user;
    }

    public void move(User user, Move move) {
        if (playerColor(user) != game.turn())
            throw new IllegalStateException("No es el turno del jugador");
        game.move(move);
    }

    public void resign(User user) {
        game.resign(playerColor(user));
    }

    public void offerDraw(User user) {
        game.offerDraw(playerColor(user));
    }

    public void acceptDraw(User user) {
        game.acceptDraw(playerColor(user));
    }

    public void rejectDraw(User user) {
        game.rejectDraw(playerColor(user));
    }

    private Color playerColor(User user) {
        if (!isReady())
            throw new IllegalStateException("Falta el segundo jugador");
        if (user == null)
            throw new IllegalArgumentException("Jugador obligatorio");
        if (white.id().equals(user.id())) return Color.White;
        if (black.id().equals(user.id())) return Color.Black;
        throw new IllegalArgumentException("El jugador no pertenece a la sala");
    }

    public String code() {
        return code;
    }

    public User white() {
        return white;
    }

    public User black() {
        return black;
    }

    public boolean isReady() {
        return black != null;
    }

    public Board board() {
        return game.board();
    }

    public Color turn() {
        return game.turn();
    }

    public List<Move> moves() {
        return game.moves();
    }

    public GameStatus status() {
        return game.status();
    }

    public GameEndReason endReason() {
        return game.endReason();
    }

    public Color drawOfferedBy() {
        return game.drawOfferedBy();
    }

    public boolean isFinished() {
        return game.isFinished();
    }


}