package ci553.happyshop.client.customer;

import ci553.happyshop.catalogue.Product;
import ci553.happyshop.storageAccess.DatabaseRW;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CustomerUndoTest {

    private final DatabaseRW mockDatabase = mock(DatabaseRW.class);
    private final CustomerModel model = new CustomerModel(mockDatabase, mock(RemoveProductNotifier.class));

    @BeforeEach
    void addOneTvToTheTrolley() {
        Product tv = new Product("0001", "40 inch TV", "0001.jpg", 269.00, 1, 100);
        when(mockDatabase.searchProducts("0001")).thenReturn(new ArrayList<>(List.of(tv)));
        model.cusView = mock(CustomerView.class);
        model.search("0001");
        model.addToTrolley();
    }

    @Test
    void undoAfterCancelBringsTheProductBack() {
        model.cancel();
        assertEquals(0, model.getTrolley().getProducts().size());

        model.undo();
        assertEquals(1, model.getTrolley().getProducts().size());
    }

    @Test
    void aFinishedOrderCannotBeUndone() {
        when(mockDatabase.purchaseStocks(any())).thenReturn(new ArrayList<>());
        model.checkOut();

        model.undo();
        assertEquals(0, model.getTrolley().getProducts().size());
    }
}