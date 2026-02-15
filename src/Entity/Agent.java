package Entity;

import Data.Kinematic;
import Data.Vector2;

// Lightweight Agent used for steering-driven movement.
public class Agent extends Actor
{
    private final AgentMotion motion;

    // Construct with a starting position.
    public Agent(Vector2 position)
    {
        super();
        this.kinematic = new Kinematic(position, 0.0);
        this.motion = new AgentMotion();
    }

    // Update agent motion for the frame.
    public void update(double dt)
    {
        motion.update(this, dt);
    }

    public AgentMotion getMotion()
    {
        return motion;
    }
}
