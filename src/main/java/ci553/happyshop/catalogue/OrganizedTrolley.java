package ci553.happyshop.catalogue;

import java.util.Comparator;

public class OrganizedTrolley extends Trolley {

    @Override
    public void addProduct(Product product) {
        // 1. Merge: if this product is already in the trolley, add to its quantity
        for (Product p : getProducts()) {
            if (p.getProductId().equals(product.getProductId())) {
                p.setOrderedQuantity(p.getOrderedQuantity() + product.getOrderedQuantity());
                return;
            }
        }
        // 2. Otherwise add a copy of the product
        Product copy = new Product(product.getProductId(), product.getProductDescription(),
                product.getProductImageName(), product.getUnitPrice(),
                product.getOrderedQuantity(), product.getStockQuantity());
        super.addProduct(copy);

        // 3. Sort the trolley by product ID
        getProducts().sort(Comparator.comparing(Product::getProductId));
    }
}