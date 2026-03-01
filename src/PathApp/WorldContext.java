package PathApp;

// WorldContext provides shared world access for pipeline systems.
public final class WorldContext
{
    private final PathfindingWorld world;

    public WorldContext(PathfindingWorld world)
    {
        this.world = world;
    }

    public PathfindingWorld getWorld()
    {
        return world;
    }
}
