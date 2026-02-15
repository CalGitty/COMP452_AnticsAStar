package Steering;

import Data.SteeringOutput;
import Data.Vector2;
import Entity.Agent;
import Orchestration.GameConfig;
import java.awt.Dimension;

// BoundaryAvoidance pushes agents away from world edges.
public class BoundaryAvoidance implements SteeringBehaviour 
{
    private Dimension bounds;

    // Set the current world bounds used for edge avoidance.
    public void setBounds(Dimension bounds)
    {
        this.bounds = bounds == null ? null : new Dimension(bounds);
    }

    // Compute steering that pushes the Agent inward when it nears the arena edges.
    @Override
    public SteeringOutput getSteering(Agent agent) 
    {
        if (agent == null)
            {
                return new SteeringOutput();
            }
        if (bounds == null)
            {
                return new SteeringOutput();
            }
        double margin = GameConfig.BOUNDARY_AVOID_MARGIN; // Buffer distance from the arena edge.
        
        // Disable avoidance when margin is zero or negative.
        if (margin <= 0.0) 
        {
            return new SteeringOutput();
        }

        // Bounding box limits.
        double width = bounds.width;
        double height = bounds.height;

        // Agent world position and size .
        double r = GameConfig.AGENT_RADIUS;
        double x = agent.getKinematic().state.position.x;
        double y = agent.getKinematic().state.position.y;

        // Offset the Agent bounds for clearance.
        double left = r + margin;
        double right = width - r - margin;
        double top = r + margin;
        double bottom = height - r - margin;

        // Accumulate axis-aligned acceleration away from each boundary.
        double ax = 0.0;
        double ay = 0.0;

        // Push right when inside the left margin.
        // Push left when inside the right margin.

        if (x < left) {ax += (left - x) / margin;} 
        else if (x > right) { ax -= (x - right) / margin;}

        // Push down when inside the top margin.
        // Push up when inside the bottom margin. 

        if (y < top) { ay += (top - y) / margin; }
        else if (y > bottom) {ay -= (y - bottom) / margin;}

        // Combine the axis pushes into a single steering vector.
        Vector2 accel = new Vector2(ax, ay);
        double len = accel.length();
      
        // No steering when there is no boundary.
        if (len == 0.0) 
        {
            return new SteeringOutput();
        }

        // Scale the steering based on proximity and clamp to max acceleration.
        double strength = Math.min(1.0, len);
        accel = accel.normalize().mul(agent.getKinematic().maxAcceleration * strength);
        
        // Return the final steering output.
        return new SteeringOutput(accel);
    }
}

