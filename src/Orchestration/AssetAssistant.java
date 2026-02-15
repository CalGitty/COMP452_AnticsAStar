package Orchestration;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

// AssetAssistant centralizes placeholder creation and image scaling helpers.
// It is used by AssetManager to build sprites consistently.
public final class AssetAssistant
{
    private static final int PLACEHOLDER_MIN_SIZE = 16;
    private static final int PLACEHOLDER_LABEL_OFFSET_X = 3;
    private static final int PLACEHOLDER_LABEL_OFFSET_Y = 4;

    // Construct the asset assistant.
    private AssetAssistant()
    {
    }

    // Create a numbered placeholder frame sized to the Agent radius.
    public static BufferedImage createPlaceholderFrame(int index, double npcRadius)
    {
        int size = Math.max(PLACEHOLDER_MIN_SIZE, (int) Math.round(npcRadius * 2.0));
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = img.createGraphics();
        Style style = new Style();
        Color bg = style.buildPlaceholderColor(index);

        graphics.setColor(bg);
        graphics.fillOval(0, 0, size, size);
        graphics.setColor(Color.BLACK);
        graphics.setFont(style.bodyBoldFont);
        graphics.drawString(Integer.toString(index + 1), size / 2 - PLACEHOLDER_LABEL_OFFSET_X, size / 2 + PLACEHOLDER_LABEL_OFFSET_Y);
        graphics.dispose();

        return img;
    }

    // Scale an image by a uniform factor.
    public static BufferedImage scaleImage(BufferedImage src, double scale)
    {
        // Check to see if src == null || scale <= 0.0.
        if (src == null || scale <= 0.0)
        {
            // Outcome: handle when src == null || scale <= 0.0 is true.
            return src;
        }

        // Check to see if scale > 10.0.
        if (scale > 10.0)
        {
            // Outcome: handle when scale > 10.0 is true.
            System.err.println("AssetAssistant.scaleImage: scale too large (" + scale + "). Skipping scale.");
            return src;
        }

        int w = Math.max(1, (int) Math.round(src.getWidth() * scale));
        int h = Math.max(1, (int) Math.round(src.getHeight() * scale));

        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = out.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        graphics.drawImage(src, 0, 0, w, h, null);
        graphics.dispose();
        return out;
    }

    // Scale an image to a specific width/height.
    public static BufferedImage scaleImageTo(BufferedImage src, int w, int h)
    {
        // Check to see if src == null || w <= 0 || h <= 0.
        if (src == null || w <= 0 || h <= 0)
        {
            // Outcome: handle when src == null || w <= 0 || h <= 0 is true.
            return src;
        }

        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = out.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        graphics.drawImage(src, 0, 0, w, h, null);
        graphics.dispose();
        return out;
    }
}
