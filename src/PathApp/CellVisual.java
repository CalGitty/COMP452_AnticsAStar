package PathApp;
import java.awt.Color;
import java.awt.image.BufferedImage;

// CellVisual holds optional color and sprite data for a cell type.
// GridRenderer uses it to choose between a solid fill or a sprite per terrain.
public class CellVisual

{
    private final Color color;
    private final BufferedImage sprite;

    // Construct a visual definition with optional color and sprite.
    public CellVisual(Color color, BufferedImage sprite)

    {

        this.color = color;

        this.sprite = sprite;

    }

    // Build a visual definition backed only by a color.
    // Output: a CellVisual with a color and no sprite.
    public static CellVisual ofColor(Color color)
    {
       return new CellVisual(color, null);
    }

    // Build a visual definition backed only by a sprite.
    // Output: a CellVisual with a sprite and no color.
    public static CellVisual ofSprite(BufferedImage sprite)
    {
        return new CellVisual(null, sprite);
    }

    // Build a visual definition with both color and sprite.
    // Output: a CellVisual using the provided color and sprite.
    public static CellVisual of(Color color, BufferedImage sprite)

    {
        return new CellVisual(color, sprite);
    }

    // Return the configured color (may be null).
    // Output: the Color for this visual.
    public Color getColor()
    {
        return color;
    }

    // Return the configured sprite (may be null).
    // Output: the BufferedImage sprite for this visual.
    public BufferedImage getSprite()
    {
        return sprite;
    }
}

