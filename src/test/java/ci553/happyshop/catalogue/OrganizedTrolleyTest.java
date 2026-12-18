package ci553.happyshop.catalogue;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class OrganizedTrolleyTest {

    // helper: make a product with ordered quantity 1 and stock 100
    private Product makeProduct(String id, String name) {
        return new Product(id, name, id + ".jpg", 10.00, 1, 100);
    }

    @Test
    void addingSameProductTwiceMergesIntoOneLine() {
        Trolley trolley = new OrganizedTrolley();
        Product toaster = makeProduct("0003", "Toaster");

        trolley.addProduct(toaster);
        trolley.addProduct(toaster);

        assertEquals(1, trolley.getProducts().size());
        assertEquals(2, trolley.getProducts().get(0).getOrderedQuantity());
    }

    @Test
    void addingSameProductThreeTimesGivesQuantityThree() {
        Trolley trolley = new OrganizedTrolley();
        Product toaster = makeProduct("0003", "Toaster");

        trolley.addProduct(toaster);
        trolley.addProduct(toaster);
        trolley.addProduct(toaster);

        assertEquals(3, trolley.getProducts().get(0).getOrderedQuantity());
    }

    @Test
    void productsAreSortedById() {
        Trolley trolley = new OrganizedTrolley();

        trolley.addProduct(makeProduct("0003", "Toaster"));
        trolley.addProduct(makeProduct("0001", "40 inch TV"));
        trolley.addProduct(makeProduct("0002", "DAB Radio"));

        assertEquals("0001", trolley.getProducts().get(0).getProductId());
        assertEquals("0002", trolley.getProducts().get(1).getProductId());
        assertEquals("0003", trolley.getProducts().get(2).getProductId());
    }

    @Test
    void originalProductIsNotChanged() {
        Trolley trolley = new OrganizedTrolley();
        Product toaster = makeProduct("0003", "Toaster");

        trolley.addProduct(toaster);
        trolley.addProduct(toaster);

        assertEquals(1, toaster.getOrderedQuantity());
    }
}