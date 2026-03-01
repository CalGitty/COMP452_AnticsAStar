package Orchestration;

import java.awt.event.KeyEvent;

// InputHandler allows worlds to intercept keys before default routing.
public interface InputHandler
{
    boolean handleInput(KeyEvent e);
}
