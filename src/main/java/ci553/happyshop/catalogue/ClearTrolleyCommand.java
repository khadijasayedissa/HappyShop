package ci553.happyshop.catalogue;

import java.util.ArrayList;
import java.util.List;

/**
 * Empties the trolley, and remembers what was in it.
 */
public class ClearTrolleyCommand implements TrolleyCommand {
    private final Trolley trolley;
    private final List<Product> removedProducts = new ArrayList<>();

    public ClearTrolleyCommand(Trolley trolley) {
        this.trolley = trolley;
    }

    @Override
    public void execute() {
        removedProducts.addAll(trolley.getProducts());
        trolley.clear();
    }

    @Override
    public void undo() {
        trolley.getProducts().addAll(removedProducts);
    }
}