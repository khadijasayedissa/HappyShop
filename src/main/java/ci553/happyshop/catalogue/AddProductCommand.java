package ci553.happyshop.catalogue;

/**
 * Adds a product to the trolley.
 */
public class AddProductCommand implements TrolleyCommand {
    private final Trolley trolley;
    private final Product product;

    public AddProductCommand(Trolley trolley, Product product) {
        this.trolley = trolley;
        this.product = product;
    }

    @Override
    public void execute() {
        trolley.addProduct(product);
    }

    @Override
    public void undo() {
    }
}