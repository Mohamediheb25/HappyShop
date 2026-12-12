package ci553.happyshop.client.customer;

import ci553.happyshop.catalogue.OrganizedTrolley;
import ci553.happyshop.catalogue.Product;
import ci553.happyshop.catalogue.Trolley;
import ci553.happyshop.storageAccess.DatabaseRW;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OrganizedCustomerModelTest {

    @Test
    void organizedModelUsesOrganizedTrolley() {
        CustomerModel model = new OrganizedCustomerModel(mock(DatabaseRW.class));
        assertInstanceOf(OrganizedTrolley.class, model.getTrolley());
    }

    @Test
    void normalModelUsesNormalTrolley() {
        CustomerModel model = new CustomerModel(mock(DatabaseRW.class));
        assertEquals(Trolley.class, model.getTrolley().getClass());
    }

    @Test
    void removeSelectedItemFromTrolley() {
        CustomerModel model = new OrganizedCustomerModel(mock(DatabaseRW.class));
        CustomerView view = mock(CustomerView.class);
        model.cusView = view;

        model.getTrolley().addProduct(new Product("0001", "toast", "0001.jpg", 2.5, 10));
        model.getTrolley().addProduct(new Product("0002", "milk", "0002.jpg", 1.0, 10));

        when(view.getSelectedTrolleyId()).thenReturn("0001");
        model.removeFromTrolley();

        assertEquals(1, model.getTrolley().getProducts().size());
        assertEquals("0002", model.getTrolley().getProducts().get(0).getProductId());
        verify(view).updateTrolleyTable(any());
    }

    @Test
    void removeWithNothingSelectedChangesNothing() {
        CustomerModel model = new OrganizedCustomerModel(mock(DatabaseRW.class));
        CustomerView view = mock(CustomerView.class);
        model.cusView = view;

        model.getTrolley().addProduct(new Product("0001", "toast", "0001.jpg", 2.5, 10));

        when(view.getSelectedTrolleyId()).thenReturn(null);
        model.removeFromTrolley();

        assertEquals(1, model.getTrolley().getProducts().size());
    }
}
