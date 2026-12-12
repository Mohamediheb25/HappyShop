package ci553.happyshop.client.customer;

import ci553.happyshop.catalogue.OrganizedTrolley;
import ci553.happyshop.catalogue.Trolley;
import ci553.happyshop.storageAccess.DatabaseRW;

/**
 * Same as CustomerModel but uses an OrganizedTrolley.
 */
public class OrganizedCustomerModel extends CustomerModel {

    public OrganizedCustomerModel(DatabaseRW databaseRW) {
        super(databaseRW);
    }

    @Override
    protected Trolley createTrolley() {
        return new OrganizedTrolley();
    }
}
