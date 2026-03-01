package PathApp;

import java.awt.event.KeyEvent;

// InputController maps key events to world actions.
public class InputController
{
    public void handleKeyPressed(PathfindingWorld world, KeyEvent event)
    {
        if (world == null || event == null)
        {
            return;
        }

        int code = event.getKeyCode();
        if (code == KeyEvent.VK_LEFT)
        {
            world.moveCurrentPosition(-1, 0);
            return;
        }
        if (code == KeyEvent.VK_RIGHT)
        {
            world.moveCurrentPosition(1, 0);
            return;
        }
        if (code == KeyEvent.VK_UP)
        {
            world.moveCurrentPosition(0, -1);
            return;
        }
        if (code == KeyEvent.VK_DOWN)
        {
            world.moveCurrentPosition(0, 1);
            return;
        }
        if (code == KeyEvent.VK_SPACE)
        {
            world.handleStartOrConfirm();
            return;
        }
        if (code >= KeyEvent.VK_0 && code <= KeyEvent.VK_9)
        {
            world.handleNumberInput(code - KeyEvent.VK_0);
            return;
        }

        world.handleAdditionalKey(code);
    }
}
