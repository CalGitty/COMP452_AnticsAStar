package Steering;

import Data.SteeringOutput;
import Data.Vector2;
import Entity.Agent;
import Orchestration.GameConfig;


//The character tries to face the target in each frame, using the face behavior to align to the target. It then adds an extra step: applying full acceleration in the direction of its current orientation.
//We could also implement the behavior by having it seek the target 
// and perform a â€˜look where youâ€™re goingâ€™ behavior to correct its orientation.
//hink of kinematic wander as behaving as a delegated seek behavior. There is a circle around the character on which the target is constrained. Each time the behavior is run, we move the target around the circle a little, by a random amount. The character then seeks the target. Figure 3.13 illustrates this configuration.
//In either case, the orientation of the character is retained between
// calls (so smoothing the changes in orientation). The angles that the edges of the circle subtend to the character determine how fast it will turn. If the target is on one of these extreme points, it will turn quickly. The target will twitch and jitter around the edge of the circle, but the characterâ€™s orientation will change smoothly.


public class Wander implements SteeringBehaviour {
    // Current orientation of the wander target relative to the circle center
    private double wanderOrientation = 0;
    private double wanderRate;
    private double wanderOffset;
    private double wanderRadius;
    private final Facing facing;

    public Wander() {
        this.wanderRate = 0.0;
        this.wanderOffset = 0.0;
        this.wanderRadius = 0.0;
        this.facing = new Facing();
    }

    @Override
    public SteeringOutput getSteering(Agent agent) {
        // Update the wander orientation by a small random amount
        // The random binomial term returns a value between -1 and 1.
        wanderOrientation += (Math.random() - Math.random()) * wanderRate;

        // Calculate the combined target orientation
        double targetOrientation = wanderOrientation + agent.getKinematic().state.rotation;

        //  Calculate the center of the wander circle
        // Offset the circle forward from the Agent's current position/facing
        Vector2 agentFacing = asVector(agent.getKinematic().state.rotation);
        Vector2 circleCenter = agent.getKinematic().state.position.add(
            agentFacing.mul(wanderOffset)
        );

        // Calculate the target location on the edge of the circle
        Vector2 targetPosition = circleCenter.add(
            asVector(targetOrientation).mul(wanderRadius)
        );

        // Seek the calculated target
        Vector2 acceleration = targetPosition.sub(agent.getKinematic().state.position);
        acceleration = acceleration.normalize().mul(agent.getKinematic().maxAcceleration);

        // smoothly turn toward the wander target to avoid snap rotation.
        facing.faceTowards(agent, targetPosition, GameConfig.TIME_STEP);

        return new SteeringOutput(acceleration);
    }

    private Vector2 asVector(double orientation) {
        return new Vector2(Math.cos(orientation), Math.sin(orientation));
    }

    // Updates wander parameters for dynamic tuning.
    public void setParams(double rate, double offset, double radius) {
        this.wanderRate = rate;
        this.wanderOffset = offset;
        this.wanderRadius = radius;
    }
}

