package ci553.happyshop.client.customer;

import ci553.happyshop.catalogue.Product;
import ci553.happyshop.storageAccess.DatabaseRW;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class CheckoutStockTest {

    private DatabaseRW db;
    private RemoveProductNotifier notifier;
    private CustomerModel model;

    @BeforeEach
    void setUp() {
        db = mock(DatabaseRW.class);
        notifier = mock(RemoveProductNotifier.class);
        model = new OrganizedCustomerModel(db);
        model.cusView = mock(CustomerView.class);
        model.removeProductNotifier = notifier;
    }

    @Test
    void productWithLowStockIsRemovedFromTrolley() {
        Product tv = new Product("0001", "TV", "0001.jpg", 269.0, 100);
        Product toaster = new Product("0003", "Toaster", "0003.jpg", 19.99, 2);
        model.getTrolley().addProduct(tv);
        model.getTrolley().addProduct(toaster);

        // database says the toaster doesn't have enough stock
        ArrayList<Product> insufficient = new ArrayList<>();
        insufficient.add(toaster);
        when(db.purchaseStocks(any())).thenReturn(insufficient);

        model.checkOut();

        assertEquals(1, model.getTrolley().getProducts().size());
        assertEquals("0001", model.getTrolley().getProducts().get(0).getProductId());
    }

    @Test
    void notifierIsShownWhenStockIsLow() {
        Product toaster = new Product("0003", "Toaster", "0003.jpg", 19.99, 2);
        model.getTrolley().addProduct(toaster);

        ArrayList<Product> insufficient = new ArrayList<>();
        insufficient.add(toaster);
        when(db.purchaseStocks(any())).thenReturn(insufficient);

        model.checkOut();

        verify(notifier).showRemovalMsg(contains("0003"));
        assertTrue(model.getTrolley().getProducts().isEmpty());
    }

    @Test
    void notifierIsNotShownWhenStockIsFine() {
        model.getTrolley().addProduct(new Product("0001", "TV", "0001.jpg", 269.0, 100));
        when(db.purchaseStocks(any())).thenReturn(new ArrayList<>());

        model.checkOut();

        verify(notifier, never()).showRemovalMsg(anyString());
        verify(notifier).closeNotifierWindow();
        assertTrue(model.getTrolley().getProducts().isEmpty());
    }

    @Test
    void cancelClosesNotifier() {
        model.getTrolley().addProduct(new Product("0001", "TV", "0001.jpg", 269.0, 100));
        model.cancel();

        verify(notifier).closeNotifierWindow();
        assertTrue(model.getTrolley().getProducts().isEmpty());
    }

    @Test
    void worksWithoutNotifier() {
        model.removeProductNotifier = null;
        Product toaster = new Product("0003", "Toaster", "0003.jpg", 19.99, 2);
        model.getTrolley().addProduct(toaster);

        ArrayList<Product> insufficient = new ArrayList<>();
        insufficient.add(toaster);
        when(db.purchaseStocks(any())).thenReturn(insufficient);

        assertDoesNotThrow(() -> model.checkOut());
        assertTrue(model.getTrolley().getProducts().isEmpty());
    }
}
