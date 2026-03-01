package PathApp;

// AnimationSystem advances sprite animation state each update tick.
public class AnimationSystem implements WorldSystem
{
    @Override
    public void update(WorldContext context, double dt)
    {
        context.getWorld().updateAgentAnimation(dt);
    }
}
