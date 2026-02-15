package Orchestration;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

// WorldRenderer draws the arena visuals (background + perimeter) and exposes a
// single draw entry point for the WorldPanel render loop.
public class WorldRenderer
{
    private final Style style;

    // Construct the world renderer.
    public WorldRenderer()
    {
        this(null);
    }

    // Construct the world renderer.
    public WorldRenderer(Style style)
    {
        Style activeStyle = style != null ? style : new Style();
        this.style = activeStyle;
    }

    // Draw the background (image or fill) and the arena border each frame.
    public void drawArena(Graphics2D graphics, BufferedImage backgroundImage)
    {
        // Check to see if a background image is available.
        if (backgroundImage != null)
            {
            //  Draw the retrieved image inside the bounds of the world rectangle. 
                graphics.drawImage(backgroundImage, 0, 0, GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT, null);
            }
        // Draw the solid fill backup.
        else
            {
                // Backup color filled in rectangle.
                graphics.setColor(style.arenaBackupColor);
                graphics.fillRect(0, 0, GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);
            }

        // Draw a red border to define the worlds edges.
        graphics.setColor(style.arenaBorderColor);
        graphics.setStroke(style.arenaBorderStroke);
        int inset = style.arenaBorderInset;
        graphics.drawRect(inset, inset, GameConfig.WORLD_WIDTH - inset * 2, GameConfig.WORLD_HEIGHT - inset * 2);
    }
}

