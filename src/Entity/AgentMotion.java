package Entity;

import java.util.ArrayList;
import java.util.List;

import Data.SteeringOutput;
import Data.Vector2;
import Orchestration.GameConfig;
import Steering.Arrive;
import Steering.Facing;
import Steering.TargetProvider;

// AgentMotion updates an agent along a waypoint list using Arrive + Facing.
public class AgentMotion
{
    private final Arrive arrive;
    private final Facing facing;
    private final TargetProvider targetProvider;
    private List<PathNode> path = new ArrayList<>();
    private int index = 0;
    private boolean active = false;

    public AgentMotion()
    {
        this.targetProvider = agent -> getCurrentTarget();
        this.arrive = new Arrive(targetProvider);
        this.facing = new Facing();
    }

    public void setPath(List<PathNode> path)
    {
        if (path == null)
            {
                this.path = new ArrayList<>();
            }
        else
            {
                this.path = new ArrayList<>(path);
            }
        this.index = 0;
        this.active = !this.path.isEmpty();
    }

    public boolean isActive()
    {
        return active;
    }

    public void update(Agent agent, double dt)
    {
        if (!active || agent == null || dt <= 0.0)
            {
                return;
            }
        Vector2 target = getCurrentTarget();
        if (target == null)
            {
                active = false;
                return;
            }
        SteeringOutput steering = arrive.getSteering(agent);
        agent.getKinematic().update(steering, dt);
        facing.faceVelocity(agent, dt);

        double dist = agent.getKinematic().state.position.distance(target);
        if (dist <= GameConfig.ARRIVE_TARGET_RADIUS)
            {
                index++;
                if (index >= path.size())
                    {
                        active = false;
                        agent.getKinematic().velocity = Vector2.zero();
                    }
            }
    }

    private Vector2 getCurrentTarget()
    {
        if (!active || index < 0 || index >= path.size())
            {
                return null;
            }
        return path.get(index).position();
    }
}
