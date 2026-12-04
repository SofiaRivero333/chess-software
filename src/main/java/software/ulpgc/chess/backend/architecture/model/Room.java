package software.ulpgc.chess.backend.architecture.model;

import software.ulpgc.chess.core.domain.Game;
import software.ulpgc.chess.core.model.Board;
import software.ulpgc.chess.core.model.BotDifficulty;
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
    private final Color botColor;
    private final BotDifficulty botDifficulty;

    private Room(String code, User white, Game game, Color botColor, BotDifficulty botDifficulty) {
        if (code == null || code.isBlank() || white == null || game == null)
            throw new IllegalArgumentException("Datos de sala incompletos");

        this.code = code;
        this.white = white;
        this.game = game;
        this.botColor = botColor;
        if (botColor == null && botDifficulty != null)
            throw new IllegalArgumentException("La dificultad requiere un bot");
        this.botDifficulty = botColor == null ? null
                : botDifficulty == null ? BotDifficulty.Medium : botDifficulty;
    }

    public static Room create(String code, User creator) {
        return new Room(code, creator, new Game(), null, null);
    }

    public static Room createWithBot(String code, User creator, User bot, Color playerColor, BotDifficulty difficulty) {
        if (playerColor == null) throw new IllegalArgumentException("Color obligatorio");
        if (difficulty == null) throw new IllegalArgumentException("Dificultad obligatoria");

        User white = playerColor == Color.White ? creator : bot;
        User black = playerColor == Color.Black ? creator : bot;
        Room room = new Room(code, white, new Game(), playerColor.opposite(), difficulty);
        room.join(black);
        return room;
    }

    public static Room restore(String code, User white, User black, Game game) {
        return restore(code, white, black, game, null, null);
    }

    public static Room restore(String code, User white, User black, Game game, Color botColor, BotDifficulty difficulty) {
        Room room = new Room(code, white, game, botColor, difficulty);
        if (black != null) {
            room.join(black);
        } else if (botColor != null || !game.moves().isEmpty() || game.isFinished()) {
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

    public void moveBot(Move move) {
        if (botColor == null || game.turn() != botColor)
            throw new IllegalStateException("No es el turno del bot");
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
        Color color;
        if (white.id().equals(user.id())) color = Color.White;
        else if (black.id().equals(user.id())) color = Color.Black;
        else throw new IllegalArgumentException("El jugador no pertenece a la sala");

        if (color == botColor)
            throw new IllegalArgumentException("El bot juega automáticamente");
        return color;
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

    public Color botColor() {
        return botColor;
    }

    public BotDifficulty botDifficulty() {
        return botDifficulty;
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