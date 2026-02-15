package Entity;

import Data.Kinematic;

// Actor provides the base class with
// a shared kinematic component for game entities with movement.
public abstract class Actor 
{
    protected Kinematic kinematic;

    // Constructor initializes a default kinematic state.
    protected Actor() 
    {
        this.kinematic = new Kinematic(); //origin with 0 rotation.
    }

    // Returns the kinematic component.
    public Kinematic getKinematic() 
    {
        return kinematic;
    }
}
