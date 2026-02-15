package Steering;

import Data.SteeringOutput;
import Data.Vector2;
import Entity.Agent;
import Orchestration.GameConfig;

// Arrive slows as it approaches a target for smooth stopping.
// It scales speed based on distance so the Agent decelerates inside the slow radius,
// and outputs no steering once inside the target radius to avoid jitter.
// Rotation is not handled here; this behavior focuses on linear acceleration.
public class Arrive implements SteeringBehaviour 
{
    private final TargetProvider targetProvider;

    // Constructor sets target provider.
    public Arrive(TargetProvider targetProvider) 
    {
        this.targetProvider = targetProvider;
    }

    // Computes acceleration that eases into the target.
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
        double distance = direction.length();
     
        // If inside target radius, no acceleration needed to prevent jitter.
        if (distance < GameConfig.ARRIVE_TARGET_RADIUS) 
        {
            return new SteeringOutput();
        }

        double targetSpeed;
        
        // If outside slow radius, move at max speed.
        if (distance > GameConfig.ARRIVE_SLOW_RADIUS) 
        {
            targetSpeed = agent.getKinematic().maxSpeed;
        } 
        else 
        {
            // interpolate speed proportional to remaining distance.
            targetSpeed = agent.getKinematic().maxSpeed * (distance / GameConfig.ARRIVE_SLOW_RADIUS);
        }

        // desired velocity = direction normalized * target speed.
        Vector2 targetVelocity = direction.normalize().mul(targetSpeed);
       
        // acceleration = (desired - current) / timeToTarget.
        Vector2 accel = targetVelocity.sub(agent.getKinematic().velocity).div(GameConfig.ARRIVE_TIME_TO_TARGET);

        // Clamp acceleration to max to keep steering stable.
        if (accel.lengthSq() > agent.getKinematic().maxAcceleration * agent.getKinematic().maxAcceleration) 
            {
                accel = accel.normalize().mul(agent.getKinematic().maxAcceleration);
            }

        return new SteeringOutput(accel);
    }
}

