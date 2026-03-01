package PathApp;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// SystemPipeline runs systems in a fixed update order.
public class SystemPipeline
{
    private final List<WorldSystem> systems = new ArrayList<>();

    public SystemPipeline add(WorldSystem system)
    {
        if (system != null)
        {
            systems.add(system);
        }
        return this;
    }

    public List<WorldSystem> getSystems()
    {
        return Collections.unmodifiableList(systems);
    }

    public void update(WorldContext context, double dt)
    {
        for (WorldSystem system : systems)
        {
            if (system != null && system.shouldUpdate(context))
            {
                system.update(context, dt);
            }
        }
    }
}
