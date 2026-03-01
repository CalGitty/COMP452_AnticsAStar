package Orchestration;

// GameConfig centralizes tunable constants for the arena, Agent tuning, and timing.
// It keeps shared values consistent across world updates, steering, and rendering.
public final class GameConfig
{
    // Construct the game config.
    private GameConfig()
    {
    }

    // Arena & World
    public static final int WORLD_WIDTH = 800; // Pixel width of game area - used by World/WorldLoopPanel bounds.
    public static final int WORLD_HEIGHT = 800; // Pixel height of game area - used by World/WorldLoopPanel bounds.

    // Agent Settings
    public static final double AGENT_RADIUS = 7.0; // Collision/render radius for projectiles and shields.
    public static final double AGENT_MAX_SPEED = 300.0; // Max speed for projectiles.
    public static final double AGENT_MAX_FORCE = 700.0; // Max acceleration/force for projectiles.

    // Arrive Settings
    public static final double ARRIVE_SLOW_RADIUS = 20.0; // Arrive slow radius for shield slots.
    public static final double ARRIVE_TARGET_RADIUS = 3.0; // Arrive target radius for shield slots.
    public static final double ARRIVE_TIME_TO_TARGET = 0.04; // Arrive time-to-target tuning.

    // Increased margin for better BoundaryAvoidance steering feel
    public static final double BOUNDARY_AVOID_MARGIN = 30.0; // Boundary avoidance look-ahead margin.

    // Simulation Timing
    public static final double TIME_STEP = 0.016; // Fixed time step in seconds.

    // Pathfinding Defaults
    public static final int PATHFINDING_DEFAULT_GRID_SIZE = 16; // Default grid size (tiles per side).
    public static final int PATHFINDING_CELL_SIZE = 50; // Pixel size of each grid cell.
    public static final int PATHFINDING_MIN_VIEWPORT_WIDTH = 1000; // Minimum viewport width in pixels.
    public static final int PATHFINDING_MIN_VIEWPORT_HEIGHT = 800; // Minimum viewport height in pixels.
    public static final int PATHFINDING_TIMER_DELAY_MS = 16; // Timer delay for the pathfinding update loop.
    public static final double PATHFINDING_TIME_STEP = 1.0 / 60.0; // Fixed time step for pathfinding updates.
    public static final int PATHFINDING_PLAYER_FRAME_COUNT = 4; // Sprite frame count for the current-node marker.
    public static final double PATHFINDING_PLAYER_FRAME_DELAY_SEC = 0.04; // Seconds between sprite frames.
    public static final int PATHFINDING_HUD_LINE_COUNT = 4; // HUD line count for status overlays.
    public static final int PATHFINDING_SFX_POOL_SIZE = 4; // Pool size for pathfinding SFX clips.
    public static final String[] PATHFINDING_SFX_FILES =
    {
        "player_hit.wav",
        "power_up.wav",
        "relax.wav"
    };
}
