package Runtime;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JPanel;
import javax.swing.Timer;

import Orchestration.WorldAdmin;

// WorldLoopPanel is the Swing surface that owns the update/render loop.
// It extends JPanel so Swing can provide Graphics2D during paintComponent.
// A Swing Timer advances the world and triggers repaint on the EDT.
public class WorldLoopPanel extends JPanel implements ActionListener
{
    private final WorldAdmin worldAdmin;
    private final Timer timer;
    // Construct a panel around the world admin flow.
    public WorldLoopPanel(WorldAdmin worldAdmin)
    {
        this.worldAdmin = worldAdmin;
        this.timer = new Timer(worldAdmin.getTimerDelayMs(), this);

        setPreferredSize(worldAdmin.getPreferredSize());
        setBackground(worldAdmin.getBackgroundColor());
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
        worldAdmin.update(worldAdmin.getTimeStep());
        repaint();
    }

    // Run the paint component.
    @Override
    protected void paintComponent(Graphics graphicsContext)
    {
        super.paintComponent(graphicsContext);
        Graphics2D graphics = (Graphics2D) graphicsContext;
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        setBackground(worldAdmin.getBackgroundColor());
        worldAdmin.render(graphics);
    }

    // Sync the timer delay.
    private void syncTimerDelay()
    {
        int desiredDelay = worldAdmin.getTimerDelayMs();
        if (timer.getDelay() != desiredDelay)
            {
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

