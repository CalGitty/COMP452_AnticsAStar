package Orchestration;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.Map;

import Orchestration.GameConfig;

// FlowWorld wraps a start screen, an optional config screen, and the running World.
public class WorldAdmin implements World, KeyListener
{
    private static final int DEFAULT_TIMER_DELAY_MS = 16;
    private static final double DEFAULT_TIME_STEP = 1.0 / 60.0;
    private static final int DEFAULT_WIDTH = GameConfig.PATHFINDING_MIN_VIEWPORT_WIDTH;
    private static final int DEFAULT_HEIGHT = GameConfig.PATHFINDING_MIN_VIEWPORT_HEIGHT;

    private enum FlowState
    {
        START,
        CONFIG,
        RUNNING
    }

    private final String title;
    private final String header;
    private final String[] startLines;
    private final ConfigScreen configScreen;
    private final WorldFactory worldFactory;
    private final Dimension fallbackSize;
    private final Color fallbackBackground;
    private java.awt.image.BufferedImage[] startSprites;

    private FlowState state = FlowState.START;
    private World activeWorld;
    private OverlayRenderer overlayRenderer;
    private Style uiStyle;

    public WorldAdmin(String title, String header, String[] startLines, ConfigScreen configScreen, WorldFactory worldFactory)
    {
        this(title, header, startLines, configScreen, worldFactory, new Dimension(DEFAULT_WIDTH, DEFAULT_HEIGHT), Color.BLACK);
    }

    public WorldAdmin(
        String title,
        String header,
        String[] startLines,
        ConfigScreen configScreen,
        WorldFactory worldFactory,
        Dimension fallbackSize,
        Color fallbackBackground)
    {
        this.title = title;
        this.header = header;
        this.startLines = startLines == null ? new String[0] : startLines.clone();
        this.configScreen = configScreen;
        this.worldFactory = worldFactory;
        this.fallbackSize = fallbackSize == null ? new Dimension(DEFAULT_WIDTH, DEFAULT_HEIGHT) : new Dimension(fallbackSize);
        this.fallbackBackground = fallbackBackground == null ? Color.BLACK : fallbackBackground;
    }

    // Advance the current flow state each tick.
    @Override
    public void update(double dt)
    {
        if (state == FlowState.CONFIG && configScreen != null)
            {
                configScreen.update(dt);
                if (configScreen.isComplete())
                    {
                        startWorldFromConfig();
                    }
                return;
            }
        if (state == FlowState.RUNNING && activeWorld != null)
            {
                activeWorld.update(dt);
            }
    }

    // Render the active world or the start/config screens.
    @Override
    public void render(Graphics2D g2)
    {
        if (state == FlowState.RUNNING && activeWorld != null)
            {
                activeWorld.render(g2);
                return;
            }

        OverlayRenderer renderer = getOverlayRenderer();
        Dimension size = getPreferredSize();

        if (state == FlowState.CONFIG && configScreen != null)
            {
                configScreen.render(g2, renderer);
                return;
            }

        renderer.drawInstructionOverlay(
            g2,
            size.width,
            size.height,
            title,
            header,
            startLines
        );
        if (startSprites != null && startSprites.length > 0)
            {
                int spriteY = size.height / 2;
                int spriteSize = Math.min(96, size.width / 6);
                renderer.drawSpriteRow(g2, startSprites, spriteY, spriteSize);
            }
    }

    // Return the preferred size for the current flow state.
    @Override
    public Dimension getPreferredSize()
    {
        if (state == FlowState.RUNNING && activeWorld != null)
            {
                return activeWorld.getPreferredSize();
            }
        if (configScreen != null)
            {
                Dimension configSize = configScreen.getPreferredSize();
                if (configSize != null)
                    {
                        return configSize;
                    }
            }
        return new Dimension(fallbackSize);
    }

    // Return the background color for the current flow state.
    @Override
    public Color getBackgroundColor()
    {
        if (state == FlowState.RUNNING && activeWorld != null)
            {
                return activeWorld.getBackgroundColor();
            }
        if (configScreen != null)
            {
                Color color = configScreen.getBackgroundColor();
                if (color != null)
                    {
                        return color;
                    }
            }
        return fallbackBackground;
    }

    // Return the timer delay for the active world, or the default.
    @Override
    public int getTimerDelayMs()
    {
        if (state == FlowState.RUNNING && activeWorld != null)
            {
                return activeWorld.getTimerDelayMs();
            }
        return DEFAULT_TIMER_DELAY_MS;
    }

    // Return the time step for the active world, or the default.
    @Override
    public double getTimeStep()
    {
        if (state == FlowState.RUNNING && activeWorld != null)
            {
                return activeWorld.getTimeStep();
            }
        return DEFAULT_TIME_STEP;
    }

    // Handle key presses to advance flow or forward to the active world.
    @Override
    public void keyPressed(KeyEvent e)
    {
        if (e == null)
            {
                return;
            }
        if (state == FlowState.START)
            {
                if (e.getKeyCode() == KeyEvent.VK_SPACE)
                    {
                        if (configScreen != null)
                            {
                                state = FlowState.CONFIG;
                            }
                        else
                            {
                                startWorldFromConfig();
                            }
                    }
                return;
            }
        if (state == FlowState.CONFIG && configScreen != null)
            {
                configScreen.keyPressed(e);
                if (configScreen.isComplete())
                    {
                        startWorldFromConfig();
                    }
                return;
            }
        if (state == FlowState.RUNNING && activeWorld instanceof KeyListener)
            {
                if (activeWorld instanceof InputHandler)
                    {
                        boolean handled = ((InputHandler) activeWorld).handleInput(e);
                        if (handled)
                            {
                                resetToConfig();
                                return;
                            }
                    }
                ((KeyListener) activeWorld).keyPressed(e);
            }
    }

    // Forward typed keys to the config screen or active world.
    @Override
    public void keyTyped(KeyEvent e)
    {
        if (state == FlowState.CONFIG && configScreen != null)
            {
                configScreen.keyTyped(e);
                return;
            }
        if (state == FlowState.RUNNING && activeWorld instanceof KeyListener)
            {
                ((KeyListener) activeWorld).keyTyped(e);
            }
    }

    // Forward key releases to the active world.
    @Override
    public void keyReleased(KeyEvent e)
    {
        if (state == FlowState.RUNNING && activeWorld instanceof KeyListener)
            {
                ((KeyListener) activeWorld).keyReleased(e);
            }
    }

    // Instantiate the active world using the current config.
    private void startWorldFromConfig()
    {
        if (worldFactory == null)
            {
                return;
            }
        Map<String, Object> config = configScreen == null ? null : configScreen.getConfig();
        activeWorld = worldFactory.create(config);
        state = FlowState.RUNNING;
    }

    // Reset the flow back to the config screen.
    private void resetToConfig()
    {
        if (configScreen == null)
            {
                return;
            }
        configScreen.reset();
        activeWorld = null;
        state = FlowState.CONFIG;
    }

    // Resolve or create the overlay renderer for the current UI style.
    private OverlayRenderer getOverlayRenderer()
    {
        Style desired = null;
        if (configScreen != null)
            {
                desired = configScreen.getUiStyle();
            }
        if (desired == null)
            {
                desired = new Style();
            }
        if (overlayRenderer == null || uiStyle != desired)
            {
                uiStyle = desired;
                overlayRenderer = new OverlayRenderer(uiStyle);
            }
        return overlayRenderer;
    }

    // Set the sprite row used on the start screen.
    public void setStartSprites(java.awt.image.BufferedImage[] sprites)
    {
        if (sprites == null || sprites.length == 0)
            {
                this.startSprites = null;
            }
        else
            {
                this.startSprites = sprites.clone();
            }
    }
}
