package Steering;

import Data.SteeringOutput;
import Data.Vector2;
import Entity.Agent;


// Seek accelerates directly toward a target.
// Intended for use by a chasing actor;
// it will never reach its goal, but it continues to seek. 
// This behaviour computes linear steering only; rotation is not used.
// the  orientation is simply set based on their movement

public class Seek implements SteeringBehaviour 
{
    private final TargetProvider targetProvider;

    public Seek(TargetProvider targetProvider)
    {
        this.targetProvider = targetProvider;
    }

    // Computes linear acceleration toward the target.
    @Override
    public SteeringOutput getSteering(Agent agent) 
    {
        // If no target provider, return zero steering to avoid null access.
        if (targetProvider == null) 
        {
            return new SteeringOutput();
        }
        
        Vector2 target = targetProvider.getTarget(agent);
        
        // If target is missing, return zero steering to avoid invalid math.
        if (target == null) 
        {
            return new SteeringOutput();
        }

        // direction = target - position.
        Vector2 direction = target.sub(agent.getKinematic().state.position);
        
        // No direction means no steering to prevent divide-by-zero.
        if (direction.lengthSq() == 0.0) 
        {
            return new SteeringOutput();
        }

        // accelerate along normalized direction at max acceleration.
        Vector2 accel = direction.normalize().mul(agent.getKinematic().maxAcceleration);

        //Uses overloaded steering output constructor defaults angular to 0.0.
        return new SteeringOutput(accel);
    }
}

