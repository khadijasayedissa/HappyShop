package ci553.happyshop.client.customer;

import ci553.happyshop.catalogue.Product;
import ci553.happyshop.storageAccess.DatabaseRW;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.*;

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
        when(mockDatabase.searchProductById("0001"))
                .thenReturn(new Product("0001", "40 inch TV", "0001.jpg", 269.00, 100));

        model.search(" 0001 ");

        verify(mockView).update(any(), contains("40 inch TV"), any(), any());
    }

    @Test
    void emptySearchAsksForAnIdAndSkipsTheDatabase() {
        model.search("   ");

        verify(mockDatabase, never()).searchProductById(anyString());
        verify(mockView).update(any(), contains("Please type ProductID"), any(), any());
    }
}
