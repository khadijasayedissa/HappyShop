package ci553.happyshop.client.customer;

import ci553.happyshop.catalogue.Product;
import ci553.happyshop.catalogue.exception.ExcessiveOrderQuantityException;
import ci553.happyshop.catalogue.exception.UnderMinimumPaymentException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import ci553.happyshop.storageAccess.DatabaseRW;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CheckoutRulesTest {

    // helper: a model whose trolley holds one product at the given price
    private CustomerModel modelWithTotal(double price) {
        CustomerModel model = new CustomerModel(null); // no database needed for these tests
        model.getTrolley().addProduct(new Product("0001", "Test item", "0001.jpg", price, 1, 100));
        return model;
    }

    @Test
    void totalJustUnderFivePoundsIsRefused() {
        CustomerModel model = modelWithTotal(4.99);
        assertThrows(UnderMinimumPaymentException.class, () -> model.validateTrolley());
    }

    @Test
    void totalOfExactlyFivePoundsIsAccepted() {
        CustomerModel model = modelWithTotal(5.00);
        assertDoesNotThrow(() -> model.validateTrolley());
    }

    @Test
    void totalJustOverFivePoundsIsAccepted() {
        CustomerModel model = modelWithTotal(5.01);
        assertDoesNotThrow(() -> model.validateTrolley());
    }


    // helper: a model whose trolley holds the given quantity of one £10 product
    private CustomerModel modelWithQuantity(int quantity) {
        CustomerModel model = new CustomerModel(null);
        model.getTrolley().addProduct(new Product("0001", "Test item", "0001.jpg", 10.00, quantity, 100));
        return model;
    }

    @Test
    void quantityOfFortyNineIsAccepted() {
        CustomerModel model = modelWithQuantity(49);
        assertDoesNotThrow(() -> model.validateTrolley());
    }

    @Test
    void quantityOfExactlyFiftyIsAccepted() {
        CustomerModel model = modelWithQuantity(50);
        assertDoesNotThrow(() -> model.validateTrolley());
    }

    @Test
    void quantityOfFiftyOneIsRefused() {
        CustomerModel model = modelWithQuantity(51);
        assertThrows(ExcessiveOrderQuantityException.class, () -> model.validateTrolley());
    }


    @Test
    void refusedCheckoutTakesNoStockAndKeepsTrolley() {
        DatabaseRW mockDatabase = mock(DatabaseRW.class);
        CustomerModel model = new CustomerModel(mockDatabase);
        model.cusView = mock(CustomerView.class);
        model.getTrolley().addProduct(new Product("0001", "Test item", "0001.jpg", 4.99, 1, 100));

        model.checkOut();

        verify(mockDatabase, never()).purchaseStocks(any());
        assertEquals(1, model.getTrolley().getProducts().size());
    }
}