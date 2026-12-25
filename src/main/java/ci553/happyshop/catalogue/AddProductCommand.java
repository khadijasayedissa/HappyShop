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
        for (Product p : trolley.getProducts()) {
            if (p.getProductId().equals(product.getProductId())) {
                p.setOrderedQuantity(p.getOrderedQuantity() - product.getOrderedQuantity());
            }
        }
        // Take the product out completely if none are left
        trolley.getProducts().removeIf(p -> p.getOrderedQuantity() <= 0);
    }
}