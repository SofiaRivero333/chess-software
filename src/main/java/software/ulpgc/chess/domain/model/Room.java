package software.ulpgc.chess.domain.model;

import java.util.List;

public final class Room {

    private final String code;
    private final User white;
    private User black;
    private final Game game;

    private Room(String code, User white) {
        if (code == null || code.isBlank() || white == null)
            throw new IllegalArgumentException("Datos de sala incompletos");

        this.code = code;
        this.white = white;
        this.game = new Game();
    }

    public static Room create(String code, User creator) {
        return new Room(code, creator);
    }

    public void join(User user) {
        if (user == null || white.id().equals(user.id()))
            throw new IllegalArgumentException("Jugador no válido");
        if (black != null)
            throw new IllegalStateException("La sala está completa");

        black = user;
    }

    public void move(User user, Move move) {
        if (!isReady())
            throw new IllegalStateException("Falta el segundo jugador");
        if (colorOf(user) != game.turn())
            throw new IllegalStateException("No es el turno del jugador");

        game.move(move);
    }

    private Color colorOf(User user) {
        if (user == null)
            throw new IllegalArgumentException("Jugador obligatorio");
        if (white.id().equals(user.id())) return Color.White;
        if (black != null && black.id().equals(user.id())) return Color.Black;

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

    public boolean isCheckmate() {
        return game.isCheckmate();
    }

    public boolean isStalemate() {
        return game.isStalemate();
    }
}