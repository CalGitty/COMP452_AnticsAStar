package PathApp;

// WorldSystem defines ordered update hooks for the simulation pipeline.
public interface WorldSystem
{
    default boolean shouldUpdate(WorldContext context)
    {
        return true;
    }

    default void update(WorldContext context, double dt)
    {
    }
}
