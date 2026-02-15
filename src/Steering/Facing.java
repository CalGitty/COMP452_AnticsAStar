package Steering;

import Data.Vector2;
import Entity.Agent;

// Facing provides helper methods to turn an Agent toward a direction smoothly.
public class Facing 
{
    // Maximum turn rate in radians per second. Samr as kinematic.
    private final double maxTurnRate;

    public Facing() 
    {
        this(Math.PI * 4.0); // Magic number: allow up to ~720 deg/s default.
    }

    // Construct with a custom maximum turn rate.
    public Facing(double maxTurnRate) 
    {
        this.maxTurnRate = Math.max(0.0, maxTurnRate);
    }

    // Turn toward a world-space target position.
    public void faceTowards(Agent agent, Vector2 target, double dt) 
    {
        if (agent == null || target == null || dt <= 0.0) 
        { 
            // Invalid input or zero time step -> no rotation update.
            return;
        }

        // Compute the vector from the Agent to the target position.
        Vector2 toTarget = target.sub(agent.getKinematic().state.position);
        if (toTarget.lengthSq() == 0.0) 
        {     
            //direction undefined, keep current facing.
            return;
        }

        // Convert the target vector into a desired orientation.
        double desired = Math.atan2(toTarget.y, toTarget.x);
        faceOrientation(agent, desired, dt);
    }

    // Turn toward current velocity direction (used for "look where you're going").
    public void faceVelocity(Agent agent, double dt) {
        if (agent == null || dt <= 0.0) { // Invalid input or zero time step -> no rotation update.
            return;
        }
        Vector2 vel = agent.getKinematic().velocity;
        if (vel.lengthSq() == 0.0) { // No movement -> keep current facing.
            return;
        }
        double desired = Math.atan2(vel.y, vel.x);
        faceOrientation(agent, desired, dt);
    }

    // Core turn logic that limits rotation delta by maxTurnRate * dt.
    // current = existing orientation, delta = shortest angular difference, maxStep = per-frame rotation cap.
    private void faceOrientation(Agent agent, double desiredOrientation, double dt) {
        agent.getKinematic().state.rotation = (float) computeFacing(
            agent.getKinematic().state.rotation,
            desiredOrientation,
            dt
        );
    }

    private double computeFacing(double current, double desiredOrientation, double dt) {
        double delta = wrapAngle(desiredOrientation - current);
        double maxStep = maxTurnRate * dt;
        // Clamp rotation change to avoid snapping.
        double clamped = Math.max(-maxStep, Math.min(maxStep, delta));
        return current + clamped;
    }

    // Wrap angle to [-PI, PI] for minimal rotation path.
    private double wrapAngle(double angle) 
    {
        while (angle > Math.PI) { 
            // If angle is too large, wrap down to the equivalent shorter turn.
            angle -= Math.PI * 2.0;
        }
       
        while (angle < -Math.PI) { 
            // If angle is too small, wrap up to the equivalent shorter turn.
            angle += Math.PI * 2.0;
        }
        return angle;
    }
}

