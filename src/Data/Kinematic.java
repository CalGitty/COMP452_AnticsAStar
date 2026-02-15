package Data;


// Kinematic data stores dynamic movement state for an actor.
// Actor keeps track of its current velocity as well as position
// Angular velocity represents how fast the character’s orientation is changing.
// Uses composition and euler integration to update position and velocity.
public class Kinematic 
{
    public Static state; 
    public Vector2 velocity;
    public double angular; // Angular velocity in radians/sec change in facing.

    public double maxSpeed;
    public double maxAcceleration;

    // Default constructor initializes at origin with zero motion.
    public Kinematic() 
    {
        this.state = new Static();
        this.velocity = Vector2.zero();
        this.angular = 0.0;
        this.maxSpeed = 0.0;
        this.maxAcceleration = 0.0;
    }

    // Constructor sets position and zero motion.
    public Kinematic(Vector2 position, double rotation) 
    {
        this.state = new Static(position, rotation);
        this.velocity = Vector2.zero();
        this.angular = 0.0;
        this.maxSpeed = 0.0;
        this.maxAcceleration = 0.0;
    }

    // Constructor sets full kinematic state.
    public Kinematic(Vector2 position, Vector2 velocity, double angular, double maxSpeed, double maxAcceleration) 
    {
        this.state = new Static(position);
        this.velocity = velocity;
        this.angular = angular;
        this.maxSpeed = maxSpeed;
        this.maxAcceleration = maxAcceleration;
    }

    // Integrates steering over time into velocity and position.
    // Updates velocity before position to provide stability.
    // Ignores kinematic acceleration of 1/2at sq 
    // steering force often changes every frame anyway, 
    // making the "constant acceleration" assumption less accurate and the extra precision unnecessary.
    public void update(SteeringOutput steering, double deltaTime) 
    {
        // If no steering provided, keep current motion to avoid null access.
        if (steering == null || steering.linear == null) 
            {
                return;
            }

        // v = v + a * dt (linear acceleration changes velocity).
        velocity = velocity.add(steering.linear.mul(deltaTime));

        //Update angular acceleration.
        angular += steering.angular *deltaTime;

        // Clamp speed only when maxSpeed is set to a positive value.
        if (maxSpeed > 0.0) 
            {
                // limit the velocity vector to maxSpeed magnitude.
                velocity = velocity.limit(maxSpeed);
            }

        //Update the static state
        // p = p + v * dt (velocity changes position).
        state.position = state.position.add(velocity.mul(deltaTime));

        // Rotation is handled by Facing; kinematic integration only updates translation.
    }

    
}
