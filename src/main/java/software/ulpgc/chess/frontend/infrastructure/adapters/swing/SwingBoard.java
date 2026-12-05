package software.ulpgc.chess.frontend.infrastructure.adapters.swing;

import software.ulpgc.chess.core.model.Board;
import software.ulpgc.chess.core.model.Column;
import software.ulpgc.chess.core.model.Move;
import software.ulpgc.chess.core.model.Piece;
import software.ulpgc.chess.core.model.Row;
import software.ulpgc.chess.core.model.Square;

import javax.swing.JPanel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Objects;
import java.util.function.Consumer;

public final class SwingBoard extends JPanel {

    private static final ChessPieceImages PIECES = new ChessPieceImages();
    private Board board = Board.initial();
    private software.ulpgc.chess.core.model.Color orientation = software.ulpgc.chess.core.model.Color.White;
    private LobbyTheme theme = LobbyTheme.Light;
    private Square selected;
    private Square rejected;
    private Move lastMove;
    private Consumer<Square> listener = square -> { };

    public SwingBoard() {
        setPreferredSize(new Dimension(610, 610));
        setMinimumSize(new Dimension(200, 200));
        setEnabled(false);
        getAccessibleContext().setAccessibleName("Tablero de ajedrez");
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                Rectangle area = area();
                if (!isEnabled() || area.width == 0 || !area.contains(event.getPoint())) return;
                int column = (event.getX() - area.x) / (area.width / 8);
                int row = (event.getY() - area.y) / (area.height / 8);
                listener.accept(square(column, row));
            }
        });
    }

    public void onSquare(Consumer<Square> listener) { this.listener = listener; }
    public Square selection() { return selected; }
    public void selection(Square square) { selected = square; rejected = null; repaint(); }
    public void reject(Square square) { rejected = square; repaint(); }
    public void theme(LobbyTheme theme) { this.theme = theme; repaint(); }

    public void orientation(software.ulpgc.chess.core.model.Color color) {
        orientation = color;
        repaint();
    }

    public void position(Board board, Move lastMove) {
        if (!this.board.equals(board) || !Objects.equals(this.lastMove, lastMove)) {
            selected = null;
            rejected = null;
        }
        this.board = board;
        this.lastMove = lastMove;
        repaint();
    }

    public Rectangle squareBounds(Square square) {
        Rectangle area = area();
        int size = area.width / 8;
        boolean white = orientation == software.ulpgc.chess.core.model.Color.White;
        int column = white ? square.column().ordinal() : 7 - square.column().ordinal();
        int row = white ? 7 - square.row().ordinal() : square.row().ordinal();
        return new Rectangle(area.x + column * size, area.y + row * size, size, size);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Rectangle area = area();
        int size = area.width / 8;
        if (size == 0) { g.dispose(); return; }
        for (int row = 0; row < 8; row++) {
            for (int column = 0; column < 8; column++) {
                Square square = square(column, row);
                Rectangle bounds = squareBounds(square);
                int x = bounds.x;
                int y = bounds.y;
                boolean dark = (square.column().ordinal() + square.row().ordinal()) % 2 == 0;
                g.setColor(dark ? new Color(105, 135, 85)
                        : theme == LobbyTheme.Dark ? new Color(190, 201, 168) : new Color(238, 238, 210));
                g.fillRect(x, y, size, size);
                if (lastMove != null && (lastMove.from().equals(square) || lastMove.to().equals(square))) {
                    g.setColor(new Color(250, 220, 40, 100));
                    g.fillRect(x, y, size, size);
                }
                Piece piece = board.pieceAt(square);
                if (piece != null) PIECES.draw(g, piece, x, y, size);
                if (square.equals(selected) || square.equals(rejected)) {
                    g.setColor(square.equals(rejected) ? new Color(210, 45, 45) : new Color(245, 180, 35));
                    g.setStroke(new BasicStroke(4));
                    g.drawRect(x + 2, y + 2, size - 4, size - 4);
                }
            }
        }
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        g.setColor(getForeground());
        for (int i = 0; i < 8; i++) {
            String file = "" + square(i, 7).column().symbol();
            g.drawString(file, area.x + i * size + (size - g.getFontMetrics().stringWidth(file)) / 2,
                    area.y + area.height + 17);
            g.drawString("" + square(0, i).row().value(), area.x - 16, area.y + i * size + size / 2 + 5);
        }
        g.dispose();
    }

    private Rectangle area() {
        int cell = Math.max(0, Math.min(getWidth() - 44, getHeight() - 44) / 8);
        return new Rectangle((getWidth() - cell * 8) / 2, (getHeight() - cell * 8) / 2, cell * 8, cell * 8);
    }

    private Square square(int column, int row) {
        boolean white = orientation == software.ulpgc.chess.core.model.Color.White;
        return new Square(Column.values()[white ? column : 7 - column], Row.values()[white ? 7 - row : row]);
    }

}
