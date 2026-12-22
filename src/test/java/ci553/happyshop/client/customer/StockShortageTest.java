package ci553.happyshop.client.customer;

import ci553.happyshop.catalogue.Product;
import ci553.happyshop.storageAccess.DatabaseRW;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.*;

class StockShortageTest {

    @Test
    void onlyTheShortProductIsRemovedAndTheCustomerIsTold() {
        // Arrange: a TV that is in stock, and 2 radios when only 1 is left
        DatabaseRW mockDatabase = mock(DatabaseRW.class);
        RemoveProductNotifier mockNotifier = mock(RemoveProductNotifier.class);
        CustomerModel model = new CustomerModel(mockDatabase, mockNotifier);
        model.cusView = mock(CustomerView.class);

        Product tv = new Product("0001", "40 inch TV", "0001.jpg", 269.00, 1, 100);
        Product radio = new Product("0002", "DAB Radio", "0002.jpg", 29.99, 2, 1);
        model.getTrolley().addProduct(tv);
        model.getTrolley().addProduct(radio);
        when(mockDatabase.purchaseStocks(any())).thenReturn(new ArrayList<>(List.of(radio)));

        // Act
        model.checkOut();

        // Assert: only the TV is left, and the pop-up names the radio
        assertEquals(1, model.getTrolley().getProducts().size());
        assertEquals("0001", model.getTrolley().getProducts().get(0).getProductId());
        verify(mockNotifier).showRemovalMsg(contains("DAB Radio"));
    }
}