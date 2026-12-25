package ci553.happyshop.catalogue;

/**
 * One change to the trolley that can be done and undone (Command pattern).
 */
public interface TrolleyCommand {
    void execute();

    void undo();
}