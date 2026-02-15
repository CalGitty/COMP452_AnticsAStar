package Steering;

import Data.Vector2;
import Entity.Agent;

// TargetProvider provides a target vector for a steering behavior.
public interface TargetProvider
{
    // Returns the target position for the Agent.
    Vector2 getTarget(Agent agent);
}

