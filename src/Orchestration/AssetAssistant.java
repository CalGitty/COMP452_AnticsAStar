package Orchestration;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

// AssetAssistant centralizes placeholder creation and image scaling helpers.
public final class AssetAssistant
{
    private static final int PLACEHOLDER_MIN_SIZE = 16;
    private static final int PLACEHOLDER_LABEL_OFFSET_X = 3;
    private static final int PLACEHOLDER_LABEL_OFFSET_Y = 4;

    private AssetAssistant()
    {
    }

    // Create a numbered placeholder frame sized to the Agent radius.
    // Used if the asset manager cannot load sprites on startup.
    public static BufferedImage createPlaceholderFrame(int index, double agentRadius)
    {
        int size = Math.max(PLACEHOLDER_MIN_SIZE, (int) Math.round(agentRadius * 2.0));
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = img.createGraphics();
        Style style = new Style();
        Color bg = style.buildPlaceholderColor(index);

        graphics.setColor(bg); // Distinct fill color per placeholder frame.
        graphics.fillOval(0, 0, size, size); // Match the Agent circle silhouette.
        graphics.setColor(Color.BLACK); // Contrast for frame index label.
        graphics.setFont(style.bodyBoldFont);
        graphics.drawString(Integer.toString(index + 1), size / 2 - PLACEHOLDER_LABEL_OFFSET_X, size / 2 + PLACEHOLDER_LABEL_OFFSET_Y);
        graphics.dispose(); // Release graphics resources.

        return img;
    }

    // Scale an image by a uniform factor.
    public static BufferedImage scaleImage(BufferedImage src, double scale)
    {
        if (src == null || scale <= 0.0)
        {
            return src;
        }

        if (scale > 10.0)
        {
            System.err.println("AssetAssistant.scaleImage: scale too large (" + scale + "). Skipping scale.");
            return src;
        }

        int w = Math.max(1, (int) Math.round(src.getWidth() * scale));
        int h = Math.max(1, (int) Math.round(src.getHeight() * scale));

        // Create a new buffer at the scaled size.
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = out.createGraphics();
        // Use bilinear interpolation for smoother scaling.
        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        graphics.drawImage(src, 0, 0, w, h, null);
        graphics.dispose();
        // Return the scaled image.
        return out;
    }

    // Scale an image to a specific width/height.
    public static BufferedImage scaleImageTo(BufferedImage src, int w, int h)
    {
        if (src == null || w <= 0 || h <= 0)
        {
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

