package PathApp;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import Pathfinding.CellType;

// CellVisualRegistry maps cell types to visual representations.
// GridRenderer queries this registry to get sprites or colors per terrain type.
public class CellVisualRegistry

{

    // Registry for explicit CellType instances.
    private final Map<CellType, CellVisual> visuals = new HashMap<>();
    // Registry for CellType classes to support shared visuals.
    private final Map<Class<?>, CellVisual> classVisuals = new HashMap<>();
    private CellVisual defaultVisual;

    // Register a visual for a specific CellType instance.
    public void register(CellType type, CellVisual visual)
    {
        if (type == null || visual == null)
            {

                return;

            }
        visuals.put(type, visual);
    }

    // Register a visual for all instances of a CellType class.
    public void register(Class<? extends CellType> type, CellVisual visual)
    {
        if (type == null || visual == null)
            {
                return;
            }
        classVisuals.put(type, visual);
    }

    // Register a color for a specific CellType instance.
    public void registerColor(CellType type, Color color)
    {
        register(type, CellVisual.ofColor(color));
    }

    // Register a color for all instances of a CellType class.
    public void registerColor(Class<? extends CellType> type, Color color)
    {
        register(type, CellVisual.ofColor(color));
    }

    // Register a sprite for a specific CellType instance.
    public void registerSprite(CellType type, BufferedImage sprite)
    {
        register(type, CellVisual.ofSprite(sprite));
    }

    // Register both a color and sprite for a specific CellType instance.
    public void register(CellType type, Color color, BufferedImage sprite)
    {
        register(type, CellVisual.of(color, sprite));
    }

    // Resolve a visual for the provided cell type.
    // Output: the matching CellVisual or the default visual.
    public CellVisual get(CellType type)
    {
        if (type == null)
            {
                return defaultVisual;
            }

        CellVisual visual = visuals.get(type);

        if (visual != null)
            {
                return visual;
            }
        visual = classVisuals.get(type.getClass());

        if (visual != null)
            {
                return visual;
            }

        return defaultVisual;
    }

    // Set the default visual used when no specific match exists.
    public void setDefaultVisual(CellVisual visual)
    {
        this.defaultVisual = visual;
    }

    // Set the default visual from a color.
    public void setDefaultColor(Color color)
    {
        this.defaultVisual = color == null ? null : CellVisual.ofColor(color);
    }
}


