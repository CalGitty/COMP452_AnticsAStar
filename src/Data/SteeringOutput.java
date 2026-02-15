package Data;

// SteeringOutput holds data output from steering behaviours.
// Used to dynamically update Actor kinematics.
public class SteeringOutput 
{
    public Vector2 linear;
    public double angular;

    // Default constructor sets zero acceleration.
    public SteeringOutput() 
    {
        this.linear = Vector2.zero();
        this.angular = 0.0;
    }

    // Paramaterized constructor sets linear acceleration and angular.
    public SteeringOutput(Vector2 linear, double angular ) 
    {
        this.linear = linear;
        this.angular = angular;
    }

    // Overload constructor that only take linear acceleration.
    public SteeringOutput(Vector2 linear ) 
    {
        this.linear = linear;
        this.angular = 0.0;
    }
}
