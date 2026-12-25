package ci553.happyshop.catalogue;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Remembers the changes made to a trolley, so the latest one can be undone.
 */
public class TrolleyHistory {
    private final Deque<TrolleyCommand> done = new ArrayDeque<>();

    public void run(TrolleyCommand command) {
        command.execute();
        done.push(command);
    }

    // Undoes the latest change. Returns false if there is nothing to undo.
    public boolean undo() {
        if (done.isEmpty()) {
            return false;
        }
        done.pop().undo();
        return true;
    }

    // Forgets every change, for example after a checkout
    public void clear() {
        done.clear();
    }
}