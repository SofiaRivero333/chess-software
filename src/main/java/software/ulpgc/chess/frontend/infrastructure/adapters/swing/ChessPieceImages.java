package software.ulpgc.chess.frontend.infrastructure.adapters.swing;

import software.ulpgc.chess.core.model.Color;
import software.ulpgc.chess.core.model.Piece;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.Map;

public final class ChessPieceImages {

    private record Sprite(BufferedImage image, Rectangle bounds) { }

    private final Map<Piece, Sprite> sprites = new EnumMap<>(Piece.class);
    private final int referenceSize;

    public ChessPieceImages() {
        BufferedImage sheet = read();
        int cell = sheet.getWidth() / 6;
        if (sheet.getWidth() % 6 != 0 || sheet.getHeight() != cell * 2) {
            throw new IllegalStateException("La imagen de piezas debe contener seis columnas y dos filas de celdas cuadradas");
        }
        for (Piece piece : Piece.values()) {
            int column = piece.isKing() ? 0 : piece.isQueen() ? 1 : piece.isBishop() ? 2
                    : piece.isKnight() ? 3 : piece.isRook() ? 4 : 5;
            int row = piece.color() == Color.White ? 0 : 1;
            BufferedImage image = sheet.getSubimage(column * cell, row * cell, cell, cell);
            sprites.put(piece, new Sprite(image, bounds(image)));
        }
        referenceSize = sprites.values().stream()
                .mapToInt(sprite -> Math.max(sprite.bounds().width, sprite.bounds().height)).max().orElseThrow();
    }

    public void draw(Graphics2D graphics, Piece piece, int x, int y, int size) {
        Sprite sprite = sprites.get(piece);
        Rectangle bounds = sprite.bounds();
        double scale = size * 0.88 / referenceSize;
        int width = Math.max(1, (int) Math.round(bounds.width * scale));
        int height = Math.max(1, (int) Math.round(bounds.height * scale));
        int left = x + (size - width) / 2;
        int top = y + (int) Math.round(size * 0.94) - height;
        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        graphics.drawImage(sprite.image(), left, top, left + width, top + height,
                bounds.x, bounds.y, bounds.x + bounds.width, bounds.y + bounds.height, null);
    }

    public ImageIcon icon(Piece piece, int size) {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        draw(graphics, piece, 0, 0, size);
        graphics.dispose();
        return new ImageIcon(image);
    }

    private BufferedImage read() {
        try (InputStream input = ChessPieceImages.class.getResourceAsStream("/chess/pieces/flat.png")) {
            if (input == null) throw new IllegalStateException("Falta chess/pieces/flat.png. Copia también src/main/resources.");
            BufferedImage image = ImageIO.read(input);
            if (image == null || !image.getColorModel().hasAlpha()) throw new IOException("Se necesita un PNG transparente");
            return image;
        } catch (IOException error) {
            throw new IllegalStateException("No se pudieron cargar las imágenes de las piezas", error);
        }
    }

    private Rectangle bounds(BufferedImage image) {
        int left = image.getWidth(), top = image.getHeight(), right = -1, bottom = -1;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                if ((image.getRGB(x, y) >>> 24) < 128) continue;
                left = Math.min(left, x);
                top = Math.min(top, y);
                right = Math.max(right, x);
                bottom = Math.max(bottom, y);
            }
        }
        if (right < left) throw new IllegalStateException("La imagen contiene una pieza vacía");
        return new Rectangle(left, top, right - left + 1, bottom - top + 1);
    }
}
