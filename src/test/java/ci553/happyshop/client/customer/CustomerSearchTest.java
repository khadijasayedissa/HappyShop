package ci553.happyshop.client.customer;

import ci553.happyshop.catalogue.Product;
import ci553.happyshop.storageAccess.DatabaseRW;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.*;
import java.util.ArrayList;
import java.util.List;

class CustomerSearchTest {
    private DatabaseRW mockDatabase;
    private CustomerView mockView;
    private CustomerModel model;

    @BeforeEach
    void setUp() {
        mockDatabase = mock(DatabaseRW.class);
        mockView = mock(CustomerView.class);
        model = new CustomerModel(mockDatabase, mock(RemoveProductNotifier.class));
        model.cusView = mockView;
    }

    @Test
    void searchShowsTheProductAndIgnoresSpaces() {
        when(mockDatabase.searchProducts("0001"))
                .thenReturn(new ArrayList<>(List.of(
                        new Product("0001", "40 inch TV", "0001.jpg", 269.00, 100))));
        model.search(" 0001 ");

        verify(mockView).update(any(), contains("40 inch TV"), any(), any());
    }

    @Test
    void emptySearchAsksForAnIdAndSkipsTheDatabase() {
        model.search("   ");

        verify(mockDatabase, never()).searchProducts(anyString());
        verify(mockView).update(any(), contains("Please type a product ID or keyword"), any(), any());
    }

    @Test
    void keywordWithSeveralMatchesListsThemAll() {
        Product usb = new Product("0007", "USB Drive", "0007.jpg", 6.99, 100);
        Product usb2 = new Product("0008", "USB2 Drive", "0008.jpg", 7.99, 100);
        when(mockDatabase.searchProducts("usb"))
                .thenReturn(new ArrayList<>(List.of(usb, usb2)));

        model.search("usb");

        verify(mockView).showSearchResults(List.of(usb, usb2));
        verify(mockView).update(any(), contains("2 products found"), any(), any());
    }

    @Test
    void keywordWithOneMatchShowsTheProductStraightAway() {
        Product toaster = new Product("0003", "Toaster", "0003.jpg", 19.99, 100);
        when(mockDatabase.searchProducts("toast"))
                .thenReturn(new ArrayList<>(List.of(toaster)));

        model.search("toast");

        verify(mockView).update(any(), contains("Toaster"), any(), any());
    }

    @Test
    void outOfStockProductsAreLeftOut() {
        Product inStock = new Product("0007", "USB Drive", "0007.jpg", 6.99, 100);
        Product soldOut = new Product("0008", "USB2 Drive", "0008.jpg", 7.99, 0);
        when(mockDatabase.searchProducts("usb"))
                .thenReturn(new ArrayList<>(List.of(inStock, soldOut)));

        model.search("usb");

        verify(mockView).update(any(), contains("0007"), any(), any());
    }

    @Test
    void clickingAResultShowsThatProduct() {
        when(mockDatabase.searchProductById("0008"))
                .thenReturn(new Product("0008", "USB2 Drive", "0008.jpg", 7.99, 100));

        model.selectProduct("0008");

        verify(mockView).update(any(), contains("USB2 Drive"), any(), any());
    }
}
