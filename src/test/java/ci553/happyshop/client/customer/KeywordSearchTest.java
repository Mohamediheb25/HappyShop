package ci553.happyshop.client.customer;

import ci553.happyshop.catalogue.Product;
import ci553.happyshop.storageAccess.DatabaseRW;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class KeywordSearchTest {

    private DatabaseRW db;
    private CustomerModel model;

    @BeforeEach
    void setUp() {
        db = mock(DatabaseRW.class);
        model = new OrganizedCustomerModel(db);
    }

    @Test
    void findsProductByPartOfName() {
        ArrayList<Product> results = new ArrayList<>();
        results.add(new Product("0001", "40 inch TV", "0001.jpg", 269.0, 100));
        when(db.searchProductByKeyword("tv")).thenReturn(results);

        Product found = model.searchByKeyword("tv");

        assertNotNull(found);
        assertEquals("0001", found.getProductId());
    }

    @Test
    void skipsProductsWithNoStock() {
        ArrayList<Product> results = new ArrayList<>();
        results.add(new Product("0008", "USB2 Drive", "0008.jpg", 7.99, 0));
        results.add(new Product("0009", "USB3 Drive", "0009.jpg", 8.99, 50));
        when(db.searchProductByKeyword("usb")).thenReturn(results);

        Product found = model.searchByKeyword("usb");

        assertEquals("0009", found.getProductId());
    }

    @Test
    void returnsNullWhenNothingMatches() {
        when(db.searchProductByKeyword("phone")).thenReturn(new ArrayList<>());
        assertNull(model.searchByKeyword("phone"));
    }

    @Test
    void returnsNullWhenAllOutOfStock() {
        ArrayList<Product> results = new ArrayList<>();
        results.add(new Product("0004", "Watch", "0004.jpg", 29.99, 0));
        when(db.searchProductByKeyword("watch")).thenReturn(results);

        assertNull(model.searchByKeyword("watch"));
    }
}
