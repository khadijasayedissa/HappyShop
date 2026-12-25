package ci553.happyshop.orderManagement;

import ci553.happyshop.catalogue.Product;
import ci553.happyshop.storageAccess.DatabaseRW;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class StockMonitorTest {

    // Pretends an order was placed, and returns the products the warehouse is alerted about
    private List<Product> alertsAfterOrder(int quantityOrdered, int stockLeft) {
        DatabaseRW mockDatabase = mock(DatabaseRW.class);
        Product ordered = new Product("0002", "DAB Radio", "0002.jpg", 29.99, quantityOrdered, 100);
        Product inDatabase = new Product("0002", "DAB Radio", "0002.jpg", 29.99, 1, stockLeft);
        when(mockDatabase.searchProductById("0002")).thenReturn(inDatabase);

        StockMonitor stockMonitor = new StockMonitor();
        List<Product> alerts = new ArrayList<>();
        stockMonitor.addLowStockListener(event -> alerts.add((Product) event.getNewValue()));

        stockMonitor.checkAfterOrder(List.of(ordered), mockDatabase);
        return alerts;

    }

    @Test
    void fallingTo9SendsAnAlert() {
        List<Product> alerts = alertsAfterOrder(3, 9); // 12 before the order

        assertEquals(1, alerts.size());
        assertEquals("0002", alerts.get(0).getProductId());
        assertEquals(9, alerts.get(0).getStockQuantity());
    }

    @Test
    void fallingTo10SendsNoAlert() {
        assertEquals(0, alertsAfterOrder(2, 10).size()); // 12 before the order
    }

    @Test
    void productThatWasAlreadyLowIsNotReportedAgain() {
        assertEquals(0, alertsAfterOrder(1, 8).size()); // 9 before the order
    }
}