package Orchestration;

import java.awt.Graphics2D;

// World defines the minimal surface for update/render loop worlds.
// WorldPanel and WorldAdmin depend on it for timing and drawing.
public interface World
{
    // Advance simulation by dt seconds.
    void update(double dt);

    // Render the world into the supplied graphics context.
    void render(Graphics2D graphics);

    // Timer delay in milliseconds for the update loop.
    int getTimerDelayMs();

    // Fixed time step in seconds for simulation updates.
    double getTimeStep();
}

