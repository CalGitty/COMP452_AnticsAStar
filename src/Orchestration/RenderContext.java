package Orchestration;

import java.awt.image.BufferedImage;

import Data.Vector2;
import Entity.Agent;
import Pathfinding.AStarSearch;
import Pathfinding.GridMap;
import Pathfinding.GridPos;
import Pathfinding.SearchStatus;

// RenderContext groups render inputs into structured, reusable payloads.
// It provides anchors and data for grid, HUD, legend, summary, and agent overlays.
public abstract class RenderContext
{
    private final Vector2 anchor;

    // Construct a render context with an anchor position.
    protected RenderContext(Vector2 anchor)
    {
        this.anchor = anchor == null ? Vector2.zero() : anchor;
    }

    // Return the anchor position for this context.
    public Vector2 getAnchor()
    {
        return anchor;
    }

    // GridContext supplies grid, search, and marker inputs.
    public static final class GridContext extends RenderContext
    {
        private final GridMap grid;
        private final AStarSearch search;
        private final GridPos start;
        private final GridPos goal;

        // Construct a grid context using the active grid and search data.
        public GridContext(GridMap grid, AStarSearch search, GridPos start, GridPos goal)
        {
            super(Vector2.zero());
            this.grid = grid;
            this.search = search;
            this.start = start;
            this.goal = goal;
        }

        // Return the grid for drawing.
        public GridMap getGrid()
        {
            return grid;
        }

        // Return the current search state.
        public AStarSearch getSearch()
        {
            return search;
        }

        // Return the start marker.
        public GridPos getStart()
        {
            return start;
        }

        // Return the goal marker.
        public GridPos getGoal()
        {
            return goal;
        }
    }

    // HudContext supplies lines and layout info for the HUD box.
    public static final class HudContext extends RenderContext
    {
        private final String[] lines;
        private final int lineCount;
        private final int panelWidth;

        // Construct a HUD context with anchor and layout metrics.
        public HudContext(Vector2 anchor, String[] lines, int lineCount, int panelWidth)
        {
            super(anchor);
            this.lines = lines;
            this.lineCount = Math.max(1, lineCount);
            this.panelWidth = Math.max(0, panelWidth);
        }

        // Return the HUD lines to render.
        public String[] getLines()
        {
            return lines;
        }

        // Return the number of HUD lines to reserve space for.
        public int getLineCount()
        {
            return lineCount;
        }

        // Return the panel width in pixels.
        public int getPanelWidth()
        {
            return panelWidth;
        }
    }

    // LegendContext supplies layout info for the legend box.
    public static final class LegendContext extends RenderContext
    {
        private final int panelWidth;

        // Construct a legend context with anchor and panel width.
        public LegendContext(Vector2 anchor, int panelWidth)
        {
            super(anchor);
            this.panelWidth = Math.max(0, panelWidth);
        }

        // Return the panel width in pixels.
        public int getPanelWidth()
        {
            return panelWidth;
        }
    }

    // ConfigContext supplies grid and instruction data for the configuration screen.
    public static final class ConfigContext extends RenderContext
    {
        private final GridMap grid;
        private final GridPos start;
        private final GridPos goal;
        private final int width;
        private final int height;
        private final String title;
        private final String header;
        private final String[] lines;

        // Construct a config context with grid data and instruction text.
        public ConfigContext(
            GridMap grid,
            GridPos start,
            GridPos goal,
            int width,
            int height,
            String title,
            String header,
            String[] lines)
        {
            super(Vector2.zero());
            this.grid = grid;
            this.start = start;
            this.goal = goal;
            this.width = Math.max(1, width);
            this.height = Math.max(1, height);
            this.title = title;
            this.header = header;
            this.lines = lines;
        }

        // Return the grid to render.
        public GridMap getGrid()
        {
            return grid;
        }

        // Return the start marker.
        public GridPos getStart()
        {
            return start;
        }

        // Return the goal marker.
        public GridPos getGoal()
        {
            return goal;
        }

        // Return the config viewport width.
        public int getWidth()
        {
            return width;
        }

        // Return the config viewport height.
        public int getHeight()
        {
            return height;
        }

        // Return the title text.
        public String getTitle()
        {
            return title;
        }

        // Return the header text.
        public String getHeader()
        {
            return header;
        }

        // Return the instruction lines.
        public String[] getLines()
        {
            return lines;
        }
    }

    // SummaryContext supplies status data for the completion overlay.
    public static final class SummaryContext extends RenderContext
    {
        private final SearchStatus status;
        private final double cost;
        private final double elapsedMs;

        // Construct a summary context with anchor and search metrics.
        public SummaryContext(Vector2 anchor, SearchStatus status, double cost, double elapsedMs)
        {
            super(anchor);
            this.status = status;
            this.cost = cost;
            this.elapsedMs = elapsedMs;
        }

        // Return the search status.
        public SearchStatus getStatus()
        {
            return status;
        }

        // Return the final cost value.
        public double getCost()
        {
            return cost;
        }

        // Return the elapsed time in ms.
        public double getElapsedMs()
        {
            return elapsedMs;
        }
    }

    // AgentContext supplies render data for the current agent sprite.
    public static final class AgentContext extends RenderContext
    {
        private final Agent agent;
        private final BufferedImage[] frames;
        private final int frameIndex;
        private final int renderSize;

        // Construct an agent context with sprite data and sizing.
        public AgentContext(Vector2 anchor, Agent agent, BufferedImage[] frames, int frameIndex, int renderSize)
        {
            super(anchor);
            this.agent = agent;
            this.frames = frames;
            this.frameIndex = frameIndex;
            this.renderSize = renderSize;
        }

        // Return the agent to draw.
        public Agent getAgent()
        {
            return agent;
        }

        // Return the sprite frames for animation.
        public BufferedImage[] getFrames()
        {
            return frames;
        }

        // Return the active frame index.
        public int getFrameIndex()
        {
            return frameIndex;
        }

        // Return the render size override.
        public int getRenderSize()
        {
            return renderSize;
        }
    }
}
