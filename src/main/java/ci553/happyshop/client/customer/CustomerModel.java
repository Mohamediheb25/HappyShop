package ci553.happyshop.client.customer;

import ci553.happyshop.catalogue.Order;
import ci553.happyshop.catalogue.Product;
import ci553.happyshop.catalogue.Trolley;
import ci553.happyshop.storageAccess.DatabaseRW;
import ci553.happyshop.orderManagement.OrderHub;
import ci553.happyshop.utility.StorageLocation;
import ci553.happyshop.utility.ProductListFormatter;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

// This class includes TODO comments in addToTrolley() and checkout()
// indicating possible extension ideas to explore.
public class CustomerModel {
    public CustomerView cusView; //part of MVC
    private DatabaseRW databaseRW; //Interface type, not specific implementation
                                  //Benefits: Flexibility: Easily change the database implementation.

    private Product searchResult =null; // product found from search
    private final Trolley trolley; // holds the products currently in the customer's trolley
    public RemoveProductNotifier removeProductNotifier; // popup shown when products are removed at checkout

    // Data passed to CustomerView for UI updates (including search, trolley and receipt page)
    private String searchResultImageName = "imageHolder.jpg";
                    // Image file name representing the current search result.
                    // - Product image if a product is found
                   // - Default placeholder image otherwise
    private String searchResultProductText = "No product has been searched yet";
                  // Textual representation of the product from the search result.
                  // - Shows product details (e.g. "0001, 40-inch TV, ...") if found
                 // - Otherwise shows a status message
    private String trolleyContentsText = "";
                 // Textual representation of current trolley contents,
                 // used for display in the Trolley page
    private String receiptContentsText = "";
                 // Textual representation of the generated receipt after checkout,
                // used for display in the Receipt page

    // Dependency Injection via constructor
    public CustomerModel(DatabaseRW databaseRW){
        this.databaseRW = databaseRW;
        this.trolley = createTrolley();
    }

    // factory method - subclasses can override this to use a different trolley
    protected Trolley createTrolley() {
        return new Trolley();
    }

    //SELECT productID, description, image, unitPrice,inStock quantity
    void search(){
        String productId = cusView.tfId.getText().trim();
        String keyword = cusView.tfKeyword.getText().trim();

        if(!productId.isEmpty()){
            searchResult = databaseRW.searchProductById(productId); //search database
            if(searchResult != null && searchResult.getStockQuantity()>0){
                searchResultProductText = productInfo(searchResult);
                System.out.println(searchResultProductText);
            }
            else{
                searchResult =null;
                searchResultProductText = "No Product was found with ID " + productId;
                System.out.println("No Product was found with ID " + productId);
            }
        }
        else if(!keyword.isEmpty()){
            // no ID typed, so search by part of the name
            searchResult = searchByKeyword(keyword);
            if(searchResult != null){
                searchResultProductText = productInfo(searchResult);
            }
            else{
                searchResultProductText = "No Product was found for \"" + keyword + "\"";
            }
            System.out.println(searchResultProductText);
        }
        else{
            searchResult =null;
            searchResultProductText = "Please type a Product ID or a keyword";
            System.out.println("Please type ProductID or keyword.");
        }
        updateView();
    }

    // returns the first matching product that is in stock, or null
    Product searchByKeyword(String keyword){
        ArrayList<Product> results = databaseRW.searchProductByKeyword(keyword);
        if(results == null){
            return null;
        }
        for(Product p : results){
            if(p.getStockQuantity() > 0){
                return p;
            }
        }
        return null;
    }

    // text shown under the search box for a product
    private String productInfo(Product p){
        String info = String.format("Product_Id: %s\n%s,\nPrice: £%.2f",
                p.getProductId(), p.getProductDescription(), p.getUnitPrice());
        if(p.getStockQuantity() < 100){
            info += String.format("\n%d units left.", p.getStockQuantity());
        }
        return info;
    }

    void addToTrolley(){
        if(searchResult != null){
            // Add the selected product to the trolley.
            trolley.addProduct(searchResult);
            // Build a formatted string so the trolley contents can be displayed in the UI
            trolleyContentsText = ProductListFormatter.buildString(trolley.getProducts());
        }
        else{
            searchResultProductText = "Please search and get an available product before adding to trolley";
            System.out.println("must search and get an available product before add to trolley");
        }
        receiptContentsText =""; // Clear receipt to switch back to trolleyPage (receipt shows only when not empty)
        updateView();
    }

    public void checkOut()  {
        if(!trolley.getProducts().isEmpty()){
            // Group the products in the trolley by productId to optimize stock checking
            // Check the database for sufficient stock for all products in the trolley.
            // If any products are insufficient, the update will be rolled back.
            // If all products are sufficient, the database will be updated, and insufficientProducts will be empty.
            // Note: If the trolley is already organized (merged and sorted), grouping is unnecessary.
            ArrayList<Product> groupedProducts= groupProductsById(trolley.getProducts());
            ArrayList<Product> insufficientProducts= databaseRW.purchaseStocks(groupedProducts);

            if(insufficientProducts.isEmpty()){ // If stock is sufficient for all products
                //get OrderHub and tell it to make a new Order
                closeNotifier();
                OrderHub orderHub =OrderHub.getOrderHub();
                Order theOrder = orderHub.newOrder(trolley.getProducts());
                trolley.clear();
                trolleyContentsText ="";
                searchResult = null;
                searchResultProductText ="Thank you for shopping with us.";
                receiptContentsText = String.format(
                        "Order_ID: %s\nOrdered_Date_Time: %s\n%s",
                        theOrder.getOrderId(),
                        theOrder.getOrderedDateTime(),
                        ProductListFormatter.buildString(theOrder.getProductList())
                );
                System.out.println(receiptContentsText);
            }
            else{ // Some products have insufficient stock — build an error message to inform the customer
                StringBuilder errorMsg = new StringBuilder();
                for(Product p : insufficientProducts){
                    errorMsg.append("\u2022 "+ p.getProductId()).append(", ")
                            .append(p.getProductDescription()).append(" (Only ")
                            .append(p.getStockQuantity()).append(" available, ")
                            .append(p.getOrderedQuantity()).append(" requested)\n");
                }
                searchResult =null;

                // take the products with not enough stock out of the trolley
                for(Product p : insufficientProducts){
                    trolley.removeProduct(p.getProductId());
                }
                trolleyContentsText = trolley.getProducts().isEmpty() ? "" : ProductListFormatter.buildString(trolley.getProducts());

                // show the popup, or just show the message if there is no notifier (e.g. in tests)
                if(removeProductNotifier != null){
                    removeProductNotifier.showRemovalMsg("Removed from your trolley (not enough stock):\n" + errorMsg);
                    searchResultProductText = "Some products were removed from your trolley";
                }
                else{
                    searchResultProductText = "Checkout failed due to insufficient stock for the following products:\n" + errorMsg;
                }
                System.out.println("stock is not enough");
            }
        }
        else{
            trolleyContentsText = "Your trolley is empty";
            System.out.println("Your trolley is empty");
        }
        updateView();
    }

    /**
     * Groups products by their productId to optimize database queries and updates.
     * By grouping products, we can check the stock for a given `productId` once, rather than repeatedly
     */
    private ArrayList<Product> groupProductsById(ArrayList<Product> proList) {
        Map<String, Product> grouped = new HashMap<>();
        for (Product p : proList) {
            String id = p.getProductId();
            if (grouped.containsKey(id)) {
                Product existing = grouped.get(id);
                existing.setOrderedQuantity(existing.getOrderedQuantity() + p.getOrderedQuantity());
            } else {
                // Make a shallow copy to avoid modifying the original
                grouped.put(id,new Product(p.getProductId(),p.getProductDescription(),
                        p.getProductImageName(),p.getUnitPrice(),p.getOrderedQuantity(),p.getStockQuantity()));
            }
        }
        return new ArrayList<>(grouped.values());
    }

    private void closeNotifier(){
        if(removeProductNotifier != null){
            removeProductNotifier.closeNotifierWindow();
        }
    }

    // removes the item selected in the trolley table
    void removeFromTrolley(){
        String id = cusView.getSelectedTrolleyId();
        if(id == null){
            searchResultProductText = "Select an item in the trolley first";
        }
        else if(trolley.removeProduct(id)){
            searchResultProductText = "Removed product " + id + " from trolley";
        }
        trolleyContentsText = trolley.getProducts().isEmpty() ? "" : ProductListFormatter.buildString(trolley.getProducts());
        updateView();
    }

    void cancel(){
        closeNotifier();
        trolley.clear();
        trolleyContentsText ="";
        updateView();
    }
    void closeReceipt(){
        receiptContentsText ="";
    }

    void updateView() {
        if(searchResult != null){
            searchResultImageName = searchResult.getProductImageName();
            String relativeImageUrl = StorageLocation.imageFolder + searchResultImageName; //relative file path, eg images/0001.jpg
            // Get the full absolute path to the image
            Path imageFullPath = Paths.get(relativeImageUrl).toAbsolutePath();
            searchResultImageName = imageFullPath.toUri().toString(); //get the image full Uri then convert to String
            System.out.println("Image absolute path: " + imageFullPath); // Debugging to ensure path is correct
        }
        else{
            searchResultImageName = "imageHolder.jpg";
        }
        cusView.update(searchResultImageName, searchResultProductText, trolleyContentsText, receiptContentsText);
        cusView.updateTrolleyTable(trolley.getProducts());
    }
     // extra notes:
     //Path.toUri(): Converts a Path object (a file or a directory path) to a URI object.
     //File.toURI(): Converts a File object (a file on the filesystem) to a URI object

    //for test
    public Trolley getTrolley() {
        return trolley;
    }
}
