package Orchestration;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;

// World defines the minimal surface for update/render loop worlds.
public interface World
{
    // Advance simulation by dt seconds.
    void update(double dt);

    // Render the world into the supplied graphics context.
    void render(Graphics2D g2);

    // Preferred size used to configure the host panel.
    Dimension getPreferredSize();

    // Background color used by the host panel.
    Color getBackgroundColor();

    // Timer delay in milliseconds for the update loop.
    int getTimerDelayMs();

    // Fixed time step in seconds for simulation updates.
    double getTimeStep();
}
