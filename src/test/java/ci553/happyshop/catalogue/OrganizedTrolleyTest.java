package ci553.happyshop.catalogue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OrganizedTrolleyTest {

    private OrganizedTrolley trolley;

    @BeforeEach
    void setUp() {
        trolley = new OrganizedTrolley();
    }

    // helper to make a test product
    private Product product(String id) {
        return new Product(id, "item " + id, id + ".jpg", 10.0, 50);
    }

    @Test
    void sameProductIsMerged() {
        trolley.addProduct(product("0001"));
        trolley.addProduct(product("0001"));

        assertEquals(1, trolley.getProducts().size());
        assertEquals(2, trolley.getProducts().get(0).getOrderedQuantity());
    }

    @Test
    void productsAreSortedById() {
        trolley.addProduct(product("0003"));
        trolley.addProduct(product("0001"));
        trolley.addProduct(product("0002"));

        List<String> ids = trolley.getProducts().stream().map(Product::getProductId).toList();
        assertEquals(List.of("0001", "0002", "0003"), ids);
    }

    @Test
    void addingSameObjectThreeTimesGivesQuantityThree() {
        // the model passes the same searchResult object every time
        Product p = product("0005");
        trolley.addProduct(p);
        trolley.addProduct(p);
        trolley.addProduct(p);

        assertEquals(3, trolley.getProducts().get(0).getOrderedQuantity());
        assertEquals(1, p.getOrderedQuantity()); // original should not change
    }

    @Test
    void mergeAndSortTogether() {
        trolley.addProduct(product("0004"));
        trolley.addProduct(product("0002"));
        trolley.addProduct(product("0004"));
        trolley.addProduct(product("0001"));

        List<Product> items = trolley.getProducts();
        assertEquals(3, items.size());
        assertEquals("0001", items.get(0).getProductId());
        assertEquals("0002", items.get(1).getProductId());
        assertEquals("0004", items.get(2).getProductId());
        assertEquals(2, items.get(2).getOrderedQuantity());
    }

    @Test
    void nullIsIgnored() {
        trolley.addProduct(null);
        assertTrue(trolley.getProducts().isEmpty());
    }

    @Test
    void removeProductWorks() {
        trolley.addProduct(product("0001"));
        trolley.addProduct(product("0002"));

        assertTrue(trolley.removeProduct("0001"));
        assertEquals(1, trolley.getProducts().size());
        assertEquals("0002", trolley.getProducts().get(0).getProductId());
    }

    @Test
    void removeMissingProductReturnsFalse() {
        trolley.addProduct(product("0001"));
        assertFalse(trolley.removeProduct("0009"));
        assertEquals(1, trolley.getProducts().size());
    }

    @Test
    void normalTrolleyDoesNotMerge() {
        Trolley normal = new Trolley();
        normal.addProduct(product("0002"));
        normal.addProduct(product("0001"));
        normal.addProduct(product("0002"));
        assertEquals(3, normal.getProducts().size());
    }
}
