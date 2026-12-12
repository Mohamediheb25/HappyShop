package ci553.happyshop.catalogue;

import java.util.ArrayList;

public class Trolley {

    private ArrayList<Product> products = new ArrayList<>();

    // basic version, just adds to the end of the list
    // see OrganizedTrolley for the merged + sorted version
    public void addProduct(Product product) {
        products.add(product);
    }

    // removes the product with this ID, returns false if it wasn't in the trolley
    public boolean removeProduct(String productId) {
        return products.removeIf(p -> p.getProductId().equals(productId));
    }

    public ArrayList<Product> getProducts() {
        return products;
    }

    public void clear() {
        products.clear();
    }
}
