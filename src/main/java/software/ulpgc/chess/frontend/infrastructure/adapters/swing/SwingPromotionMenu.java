package software.ulpgc.chess.frontend.infrastructure.adapters.swing;

import software.ulpgc.chess.core.model.Color;
import software.ulpgc.chess.core.model.Piece;
import software.ulpgc.chess.core.model.Square;

import javax.swing.*;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Rectangle;
import java.util.Objects;
import java.util.function.Consumer;

public final class SwingPromotionMenu extends JPopupMenu {

    private static final ChessPieceImages IMAGES = new ChessPieceImages();
    private static final java.awt.Color SURFACE = new java.awt.Color(250, 250, 245);
    private final Consumer<Piece> onSelected;
    private final Runnable onCancel;
    private boolean resolved;

    public SwingPromotionMenu(Color color, int squareSize, Consumer<Piece> onSelected, Runnable onCancel) {
        this.onSelected = Objects.requireNonNull(onSelected);
        this.onCancel = Objects.requireNonNull(onCancel);
        Objects.requireNonNull(color);
        int size = Math.max(32, squareSize);
        setBackground(SURFACE);
        setBorder(BorderFactory.createLineBorder(new java.awt.Color(160, 160, 150)));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        Piece[] pieces = color == Color.White
                ? new Piece[]{Piece.WhiteQueen, Piece.WhiteKnight, Piece.WhiteRook, Piece.WhiteBishop}
                : new Piece[]{Piece.BlackQueen, Piece.BlackKnight, Piece.BlackRook, Piece.BlackBishop};
        String[] names = {"Dama", "Caballo", "Torre", "Alfil"};
        for (int i = 0; i < pieces.length; i++) addChoice(pieces[i], names[i], size);

        JButton cancel = new JButton("×");
        cancel.setBorderPainted(false);
        cancel.setAlignmentX(0.5f);
        cancel.setHorizontalAlignment(SwingConstants.CENTER);
        cancel.setFont(cancel.getFont().deriveFont(Font.PLAIN, 22f));
        cancel.setBackground(SURFACE);
        cancel.setForeground(java.awt.Color.DARK_GRAY);
        cancel.setPreferredSize(new Dimension(size, 30));
        cancel.setMinimumSize(new Dimension(size, 30));
        cancel.setMaximumSize(new Dimension(size, 30));
        cancel.setToolTipText("Cancelar promoción");
        cancel.getAccessibleContext().setAccessibleName("Cancelar promoción");
        cancel.addActionListener(event -> cancel());
        add(cancel);
        addPopupMenuListener(new PopupMenuListener() {
            @Override public void popupMenuWillBecomeVisible(PopupMenuEvent event) { }
            @Override public void popupMenuWillBecomeInvisible(PopupMenuEvent event) {
                SwingUtilities.invokeLater(SwingPromotionMenu.this::cancel);
            }
            @Override public void popupMenuCanceled(PopupMenuEvent event) {
                SwingUtilities.invokeLater(SwingPromotionMenu.this::cancel);
            }
        });
    }

    public void open(SwingBoard board, Square target) {
        if (resolved) return;
        if (!board.isShowing()) { cancel(); return; }
        Rectangle square = board.squareBounds(target);
        Rectangle area = board.squareBounds(Square.at("a1")).union(board.squareBounds(Square.at("h8")));
        if (square.width == 0) { cancel(); return; }
        Dimension menu = getPreferredSize();
        int x = square.x - menu.width;
        if (x < area.x) x = square.x + square.width;
        x = Math.max(area.x, Math.min(x, area.x + area.width - menu.width));
        int y = Math.max(area.y, Math.min(square.y, area.y + area.height - menu.height));
        show(board, x, y);
    }

    public void cancel() { finish(null); }

    private void addChoice(Piece piece, String name, int size) {
        JMenuItem option = new JMenuItem(IMAGES.icon(piece, Math.max(24, size - 8)));
        option.setPreferredSize(new Dimension(size, size));
        option.setMinimumSize(new Dimension(size, size));
        option.setMaximumSize(new Dimension(size, size));
        option.setAlignmentX(0.5f);
        option.setHorizontalAlignment(SwingConstants.CENTER);
        option.setBackground(SURFACE);
        option.setToolTipText(name);
        option.getAccessibleContext().setAccessibleName(name);
        option.addActionListener(event -> finish(piece));
        add(option);
    }

    private void finish(Piece piece) {
        if (resolved) return;
        resolved = true;
        setVisible(false);
        if (piece == null) onCancel.run();
        else onSelected.accept(piece);
    }
}