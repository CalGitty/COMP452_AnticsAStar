package Steering;

import java.util.ArrayList;
import java.util.List;

import Data.SteeringOutput;
import Data.Vector2;
import Entity.Agent;

// BlendedSteering combines multiple steering behaviours by weight.
public class BlendedSteering implements SteeringBehaviour 
{
    
    // WeightedBehaviour pairs a behavior with a weight.
    public static class WeightedBehaviour 
    {
        public final SteeringBehaviour behaviour;
        public final double weight;

        // Constructor sets behavior and weight.
        public WeightedBehaviour(SteeringBehaviour behaviour, double weight) 
        {
            this.behaviour = behaviour;
            this.weight = weight;
        }
    }
    
    private final List<WeightedBehaviour> behaviours = new ArrayList<>();// Holds behaviours to blend

    // Adds a weighted behaviour to the blend.
    public void addBehaviour(SteeringBehaviour behaviour, double weight) 
    {
        behaviours.add(new WeightedBehaviour(behaviour, weight));
    }

    // Sums weighted steering outputs.
    @Override
    public SteeringOutput getSteering(Agent agent)     {
        Vector2 sum = Vector2.zero();

        // Iterate the list an sum the weights from each entry
        for (WeightedBehaviour entry : behaviours) 
        {
            SteeringOutput output = entry.behaviour.getSteering(agent);
            
            // Ignore null outputs to prevent missing behaviours from breaking the blend.
            if (output != null && output.linear != null) 
            {
                // weighted sum of linear accelerations.
                sum = sum.add(output.linear.mul(entry.weight));
            }
        }

        // return the final total of the weights as a new Steering Output.
        return new SteeringOutput(sum);
    }
}

