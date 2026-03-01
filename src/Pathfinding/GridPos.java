package Pathfinding;

// GridPos stores integer coordinates for a grid cell.
// It is used throughout pathfinding and rendering to identify grid positions.
public class GridPos
{
    public final int x;
    public final int y;

    // Construct a grid position with integer coordinates.
    public GridPos(int x, int y)
    {
        this.x = x;
        this.y = y;
    }

    // Compare positions for equality by coordinates.
    // Output: true when both coordinates match.
    @Override
    public boolean equals(Object obj)
    {
        if (this == obj)
            {
                return true;
            }
        if (obj == null || getClass() != obj.getClass())
            {
                return false;

            }
        GridPos other = (GridPos) obj;
        return x == other.x && y == other.y;
    }

    // Compute a hash code from the coordinates.
    // Output: a combined hash code for x and y.
    @Override
    public int hashCode()
    {
        // Compute a simple prime-based hash.
        int result = 17;
        result = 31 * result + x;
        result = 31 * result + y;
        return result;
    }

    // Return a readable string representation.
    // Output: "(x,y)" formatted string.
    @Override
    public String toString()
    {
        return "(" + x + "," + y + ")";
    }
}


