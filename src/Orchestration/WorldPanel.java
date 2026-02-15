package Orchestration;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JPanel;
import javax.swing.Timer;

// WorldPanel hosts the update/render loop for the world admin flow.
// It is the Swing surface that calls update and render each tick.
public class WorldPanel extends JPanel implements ActionListener
{
    private final WorldAdmin worldAdmin;
    private final Timer timer;
    // Construct a panel around the world admin flow.
    public WorldPanel(WorldAdmin worldAdmin)
    {
        this.worldAdmin = worldAdmin;
        this.timer = new Timer(GameConfig.PATHFINDING_TIMER_DELAY_MS, this);

        setPreferredSize(new java.awt.Dimension(GameConfig.PATHFINDING_MIN_VIEWPORT_WIDTH, GameConfig.PATHFINDING_MIN_VIEWPORT_HEIGHT));
        setBackground(new Style().panelBackgroundColor);
        setFocusable(true);
        setFocusTraversalKeysEnabled(false);
        registerInputListeners(worldAdmin);
        timer.start();
    }

    // Register input listeners exposed by the world admin.
    private void registerInputListeners(WorldAdmin worldAdmin)
    {
        addKeyListener(worldAdmin);
    }

    // Run the action performed.
    @Override
    public void actionPerformed(ActionEvent e)
    {
        syncTimerDelay();
        worldAdmin.update(GameConfig.PATHFINDING_TIME_STEP);
        repaint();
    }

    // Run the paint component.
    @Override
    protected void paintComponent(Graphics graphicsContext)
    {
        super.paintComponent(graphicsContext);
        Graphics2D graphics = (Graphics2D) graphicsContext;
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        worldAdmin.render(graphics);
    }

    // Sync the timer delay.
    private void syncTimerDelay()
    {
        int desiredDelay = GameConfig.PATHFINDING_TIMER_DELAY_MS;
        // Check to see if timer.getDelay() != desiredDelay.
        if (timer.getDelay() != desiredDelay)
            {
            // Outcome: handle when timer.getDelay() != desiredDelay is true.
                timer.setDelay(desiredDelay);
                timer.setInitialDelay(desiredDelay);
            }
    }

    // Stop the update/render loop (useful when a window is closing).
    public void stopLoop()
    {
        timer.stop();
    }
}
