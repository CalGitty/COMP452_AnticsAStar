package PathApp;

import Pathfinding.SearchStatus;

// SearchSystem advances A* while the world is actively running.
public class SearchSystem implements WorldSystem
{
    @Override
    public boolean shouldUpdate(WorldContext context)
    {
        PathfindingWorld world = context.getWorld();
        return world.isRunning() && world.getSearchStatus() == SearchStatus.RUNNING;
    }

    @Override
    public void update(WorldContext context, double dt)
    {
        context.getWorld().stepSearch(dt);
    }
}
