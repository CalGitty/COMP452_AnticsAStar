package Data;

// Vector2 is an immutable 2D vector with helper math.
public class Vector2 
{

    public final double x;
    public final double y;

    // Constructor sets x and y components.
    public Vector2(double x, double y) 
    {
        this.x = x;
        this.y = y;
    }

    // Convenience zero vector.
    public static Vector2 zero() 
    {
        return new Vector2(0.0, 0.0); // Magic number: 0.0 is the origin component.
    }

    // Vector addition.
    public Vector2 add(Vector2 other) 
    {
        // (x1 + x2, y1 + y2).
        return new Vector2(this.x + other.x, this.y + other.y);
    }

    // Vector subtraction.
    public Vector2 sub(Vector2 other) 
    {
        // (x1 - x2, y1 - y2).
        return new Vector2(this.x - other.x, this.y - other.y);
    }

    // Scalar multiply.
    public Vector2 mul(double scalar) 
    {
        // (x * s, y * s).
        return new Vector2(this.x * scalar, this.y * scalar);
    }

    // Scalar divide with zero guard.
    public Vector2 div(double scalar) 
    {
        
        // Avoid division by zero to keep vector unchanged.
        if (scalar == 0.0) 
            {
                return new Vector2(this.x, this.y);
            }
        
        // (x / s, y / s).
        return new Vector2(this.x / scalar, this.y / scalar);
    }

    // Vector magnitude.
    public double length() 
    {
        // sqrt(x^2 + y^2).
        return Math.sqrt(x * x + y * y);
    }

    // Squared magnitude (avoids sqrt).
    public double lengthSq() 
    {
        // x^2 + y^2.
        return x * x + y * y;
    }

    // Normalizes to unit length.
    public Vector2 normalize() 
    {
        double len = length();
        
        // If vector is zero-length, return zero vector to avoid NaN.
        if (len == 0.0) 
            {
                  return new Vector2(0.0, 0.0); // Magic number: 0.0 indicates no direction.
            }
        // (x/len, y/len).
        return new Vector2(x / len, y / len);
    }

    // Limits magnitude to max.
    public Vector2 limit(double max) 
    {
        double lenSq = lengthSq();
        
        // If vector is zero-length, no change needed.
        if (lenSq == 0.0) 
            {
                return this;
            }
        double maxSq = max * max;
        
        // Only scale down when over max to preserve smaller vectors.
        if (lenSq > maxSq) 
            {
                // normalize then scale to max magnitude.
                return normalize().mul(max);
            }
        return this;
    }

    // Euclidean distance to another point.
    public double distance(Vector2 other) 
    {
        double dx = this.x - other.x;
        double dy = this.y - other.y;
        
        // sqrt(dx^2 + dy^2).
        return Math.sqrt(dx * dx + dy * dy);
    }

    // Squared distance to another point.
    public double distanceSq(Vector2 other) 
    {
        double dx = this.x - other.x;
        double dy = this.y - other.y;
       
        // dx^2 + dy^2.
        return dx * dx + dy * dy;
    }

}
