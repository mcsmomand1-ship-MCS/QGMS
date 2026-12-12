package qgms.ui.icons;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.net.URL;
import javax.imageio.ImageIO;
import javax.swing.Icon;

/**
 * Simple replacement for org.kordamp.ikonli.swing.FontIcon.
 * Usage (same as Ikonli):
 *     FontIcon.of(FontAwesomeSolid.HOME, 20, Color.WHITE)
 *     icon.setIconColor(Color.RED);
 * The icon is loaded from qgms/ui/icons/*.png and painted in the given color.
 * If an image is missing, an empty icon is returned (the program does not crash).
 */
public final class FontIcon implements Icon {

    private final BufferedImage source;   // original black icon (may be null)
    private final int size;
    private BufferedImage tinted;         // icon in the current color

    private FontIcon(BufferedImage source, int size, Color color) {
        this.source = source;
        this.size = size;
        setIconColor(color);
    }

    public static FontIcon of(FontAwesomeSolid icon, int size) {
        return of(icon, size, Color.BLACK);
    }

    public static FontIcon of(FontAwesomeSolid icon, int size, Color color) {
        BufferedImage img = null;
        try {
            URL url = FontIcon.class.getResource(icon.fileName());
            if (url != null) {
                img = ImageIO.read(url);
            }
        } catch (Exception e) {
            // missing or broken image: keep the empty icon
        }
        return new FontIcon(img, size, color);
    }

    /** Change the color of the icon. */
    public void setIconColor(Color color) {
        tinted = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        if (source == null) {
            return;
        }
        Graphics2D g = tinted.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(source, 0, 0, size, size, null);
        // keep the icon shape, replace its color
        g.setComposite(AlphaComposite.SrcIn);
        g.setColor(color);
        g.fillRect(0, 0, size, size);
        g.dispose();
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        g.drawImage(tinted, x, y, null);
    }

    @Override
    public int getIconWidth() {
        return size;
    }

    @Override
    public int getIconHeight() {
        return size;
    }
}
