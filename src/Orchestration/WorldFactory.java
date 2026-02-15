package Orchestration;

import java.util.Map;

// WorldFactory builds a World from a configuration map.
// WorldAdmin calls it when the configuration phase completes.
@FunctionalInterface
public interface WorldFactory
{
    // Build a world instance using the provided configuration map.
    World create(Map<String, Object> config);
}
