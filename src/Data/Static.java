package Data;

// Static stores state of non-moving object includes:
// the two linear coordinates,
// an object facing in any direction has one orientation value. 
// The orientation value represents an angle from a reference axis.
public class Static 
{
    public Vector2 position; // linear 2D position
    public double rotation = 0.0f; // orientation angle,  default to x-axis 

    // Default constructor initializes at origin, default rotation.
    public Static() 
    {
        position = new Vector2(0, 0);
    }

    // Constructor sets position, default rotation.
    public Static(Vector2 position) 
    {
        this.position = position;
    }

    // Constructor sets position and rotation.
    public Static(Vector2 position, double rotation) 
    {
        this.position = position;
        this.rotation = rotation;
    }
}
