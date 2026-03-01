package PathApp;

import java.awt.Dimension;
import java.awt.Graphics2D;

import Orchestration.Style;
import Pathfinding.GridMap;
import Pathfinding.GridPos;
import Pathfinding.SearchStatus;

// RenderPipeline draws grid layers, overlays, and completion HUD in order.
public class RenderPipeline
{
    // Draw a full frame in the correct render order using a read-only world view.
    public void render(WorldView world, Graphics2D graphics)
    {
        if (world == null || graphics == null)
        {
            return;
        }

        GridMap grid = world.getGrid();
        if (grid == null)
        {
            return;
        }

        GridPos start = world.getStart();
        GridPos goal = world.getGoal();
        world.getGridRenderer().draw(graphics, grid, world.getSearch(), start, goal);
        world.drawAgentOverlay(graphics);

        int gridPixelWidth = grid.getWidth() * world.getCellSize();
        Dimension viewport = world.getPreferredSize();
        Style style = world.getStyle();
        SearchStatus status = world.getSearchStatus();

        if (status == SearchStatus.RUNNING)
        {
            world.getHudRenderer().drawHud(graphics, style, world.getSearch().getLastExpansionLines(), gridPixelWidth, viewport);
            world.getHudRenderer().drawLegend(graphics, style, gridPixelWidth, viewport);
            return;
        }

        if (status == SearchStatus.FOUND || status == SearchStatus.NO_PATH)
        {
            double cost = world.getSummaryCost();
            double elapsedMs = world.getElapsedMs();
            String resetText = world.isBatchAwaitingAdvance()
                ? "Press R to reset. Press SPACE to run next batch."
                : "Press R to reset.";
            world.getHudRenderer().drawCompletionSummary(graphics, style, viewport, status, cost, elapsedMs, resetText);
        }
    }
}
