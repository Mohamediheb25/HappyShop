package ci553.happyshop.catalogue;

import java.util.Collections;

/**
 * Trolley that merges products with the same ID and keeps them sorted by ID.
 */
public class OrganizedTrolley extends Trolley {

    @Override
    public void addProduct(Product product) {
        if (product == null) {
            return;
        }

        // if the product is already in the trolley just increase the quantity
        for (Product p : getProducts()) {
            if (p.getProductId().equals(product.getProductId())) {
                p.setOrderedQuantity(p.getOrderedQuantity() + product.getOrderedQuantity());
                return;
            }
        }

        // add a copy, not the search result itself
        // (otherwise adding the same product again doubles the quantity)
        Product copy = new Product(product.getProductId(), product.getProductDescription(),
                product.getProductImageName(), product.getUnitPrice(),
                product.getOrderedQuantity(), product.getStockQuantity());
        getProducts().add(copy);
        Collections.sort(getProducts()); // Product compares by ID
    }
}
