package ci553.happyshop.catalogue;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TrolleyHistoryTest {

    private final Trolley trolley = new OrganizedTrolley();
    private final TrolleyHistory history = new TrolleyHistory();
    private final Product tv = new Product("0001", "40 inch TV", "0001.jpg", 269.00, 1, 100);
    private final Product radio = new Product("0002", "DAB Radio", "0002.jpg", 29.99, 1, 100);

    @Test
    void undoRemovesTheLastProductAdded() {
        history.run(new AddProductCommand(trolley, radio));
        history.run(new AddProductCommand(trolley, tv));

        history.undo();

        assertEquals(1, trolley.getProducts().size());
        assertEquals("0002", trolley.getProducts().get(0).getProductId());
    }

    @Test
    void undoLowersTheQuantityWhenTheProductWasAddedTwice() {
        history.run(new AddProductCommand(trolley, tv));
        history.run(new AddProductCommand(trolley, tv));

        history.undo();

        assertEquals(1, trolley.getProducts().size());
        assertEquals(1, trolley.getProducts().get(0).getOrderedQuantity());
    }

    @Test
    void undoAfterCancelBringsTheTrolleyBack() {
        history.run(new AddProductCommand(trolley, tv));
        history.run(new AddProductCommand(trolley, radio));
        history.run(new ClearTrolleyCommand(trolley));

        history.undo();

        assertEquals(2, trolley.getProducts().size());
    }

    @Test
    void undoReturnsFalseWhenThereIsNothingToUndo() {
        assertFalse(history.undo());
    }
}