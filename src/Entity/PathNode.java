package Entity;
import Data.Vector2;

// PathNode stores a waypoint position for path following.
public class PathNode
{
    private final Vector2 position;

    // PathNode method.
    public PathNode(Vector2 position)
    {
        this.position = position;
    }

    // position method.
    public Vector2 position()
    {
        return position;
    }
}

