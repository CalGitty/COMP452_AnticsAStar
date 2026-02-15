package Steering;
import Data.SteeringOutput;
import Entity.Agent;

// SteeringBehaviour defines a steering calculation contract.
public interface SteeringBehaviour 
{
    // Produces steering output for an Agent.
   SteeringOutput getSteering(Agent agent);
}   

