package ci553.happyshop.client.customer;

import ci553.happyshop.catalogue.Order;
import ci553.happyshop.catalogue.OrganizedTrolley;
import ci553.happyshop.catalogue.Product;
import ci553.happyshop.catalogue.Trolley;
import ci553.happyshop.catalogue.AddProductCommand;
import ci553.happyshop.catalogue.ClearTrolleyCommand;
import ci553.happyshop.catalogue.TrolleyHistory;
import ci553.happyshop.storageAccess.DatabaseRW;
import ci553.happyshop.orderManagement.OrderHub;
import ci553.happyshop.orderManagement.StockMonitor;
import ci553.happyshop.utility.StorageLocation;
import ci553.happyshop.utility.ProductListFormatter;
import ci553.happyshop.catalogue.exception.UnderMinimumPaymentException;
import ci553.happyshop.catalogue.exception.ExcessiveOrderQuantityException;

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
    private Trolley trolley =  new OrganizedTrolley();// holds the products currently in the customer's trolley
    private final TrolleyHistory trolleyHistory = new TrolleyHistory(); // lets the customer undo changes
    private final RemoveProductNotifier removeProductNotifier; // pop-up for removed products
    private static final int MIN_PAYMENT_PENCE = 500; // £5.00
    private static final int
    MAX_QUANTITY = 50; // per product

    // Data passed to CustomerView for UI updates (including search, trolley and receipt page)
    private String searchResultImageName = "imageHolder.jpg";
    private String searchResultProductText = "No product has been searched yet";
    private String trolleyContentsText = "";
    private String receiptContentsText = "";

    public CustomerModel(DatabaseRW databaseRW){
        this(databaseRW, new RemoveProductNotifier());
    }

    // Lets a test pass in a mock notifier, so no real window opens
    CustomerModel(DatabaseRW databaseRW, RemoveProductNotifier removeProductNotifier){
        this.databaseRW = databaseRW;
        this.removeProductNotifier = removeProductNotifier;
    }

    // Finds products by ID or by part of the description
    void search(String query){
        query = query.trim();
        searchResult = null;
        ArrayList<Product> matches = new ArrayList<>();

        if(query.isEmpty()){
            searchResultProductText = "Please type a product ID or keyword";
        }
        else{
            matches = databaseRW.searchProducts(query); // tries the ID first, then the keyword
            matches.removeIf(p -> p.getStockQuantity() <= 0); // customers can't buy these

            if(matches.isEmpty()){
                searchResultProductText = "No available product was found for " + query;
            }
            else if(matches.size() == 1){
                showProduct(matches.get(0));
            }
            else{
                searchResultProductText = matches.size() + " products found. Click one to see it.";
            }
        }
        System.out.println(searchResultProductText);
        cusView.showSearchResults(matches);
        updateView();
    }
    // Called when the customer clicks a product in the results list
    void selectProduct(String productId){
        Product product = databaseRW.searchProductById(productId); // read again, so the stock is up to date
        if(product != null && product.getStockQuantity() > 0){
            showProduct(product);
        }
        else{
            searchResult = null;
            searchResultProductText = "Sorry, this product is no longer available";
        }
        updateView();
    }

    private void showProduct(Product product){
        searchResult = product;
        int stock = product.getStockQuantity();
        String baseInfo = String.format("Product_Id: %s\n%s,\nPrice: £%.2f",
                product.getProductId(), product.getProductDescription(), product.getUnitPrice());
        String quantityInfo = stock < 100 ? String.format("\n%d units left.", stock) : "";
        searchResultProductText = baseInfo + quantityInfo;
    }

    void addToTrolley(){
        if(searchResult != null){
            trolleyHistory.run(new AddProductCommand(trolley, searchResult));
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
            // check the checkout rules first so a refused order never touches the stock
            try {
                validateTrolley();
            } catch
            (UnderMinimumPaymentException | ExcessiveOrderQuantityException e)
            {
                searchResult =
                        null;
                searchResultProductText =
                        e.getMessage();
                System.out.println("Checkout refused" + e.getMessage());
                updateView();
                return;
            }
            ArrayList<Product> groupedProducts= groupProductsById(trolley.getProducts());
            ArrayList<Product> insufficientProducts= databaseRW.purchaseStocks(groupedProducts);

            if(insufficientProducts.isEmpty()){ // If stock is sufficient for all products
                OrderHub orderHub =OrderHub.getOrderHub();
                Order theOrder = orderHub.newOrder(trolley.getProducts());
                StockMonitor.getStockMonitor().checkAfterOrder(groupedProducts, databaseRW);
                trolley.clear();
                trolleyHistory.clear(); // a finished order can't be undone
                removeProductNotifier.closeNotifierWindow(); // close pop-up if still open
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
            else{ // Some products have insufficient stock
                StringBuilder errorMsg = new StringBuilder();
                for(Product p : insufficientProducts){
                    errorMsg.append("\u2022 "+ p.getProductId()).append(", ")
                            .append(p.getProductDescription()).append(" (Only ")
                            .append(p.getStockQuantity()).append(" available, ")
                            .append(p.getOrderedQuantity()).append(" requested)\n");
                }
                searchResult =null;

                // 1. Remove products with insufficient stock from the trolley
                for (Product shortItem : insufficientProducts) {
                    trolley.getProducts().removeIf(p -> p.getProductId().equals(shortItem.getProductId()));
                }
                trolleyHistory.clear(); // the trolley was changed by the shop, not the customer
                trolleyContentsText = ProductListFormatter.buildString(trolley.getProducts());

                // 2. Show the pop-up instead of writing the error in the search box
                removeProductNotifier.cusView = cusView;
                removeProductNotifier.showRemovalMsg("Removed from your trolley due to insufficient stock:\n" + errorMsg);
                searchResultProductText = "Some products were removed from your trolley.";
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
     */
    private ArrayList<Product> groupProductsById(ArrayList<Product> proList) {
        Map<String, Product> grouped = new HashMap<>();
        for (Product p : proList) {
            String id = p.getProductId();
            if (grouped.containsKey(id)) {
                Product existing = grouped.get(id);
                existing.setOrderedQuantity(existing.getOrderedQuantity() + p.getOrderedQuantity());
            } else {
                grouped.put(id,new Product(p.getProductId(),p.getProductDescription(),
                        p.getProductImageName(),p.getUnitPrice(),p.getOrderedQuantity(),p.getStockQuantity()));
            }
        }
        return new ArrayList<>(grouped.values());
    }

    // check the checkout rules before any stock is taken
    void validateTrolley() throws UnderMinimumPaymentException, ExcessiveOrderQuantityException {
        double total = 0;
        for (Product p : trolley.getProducts()) {
            if (p.getOrderedQuantity() > MAX_QUANTITY) {
                throw new ExcessiveOrderQuantityException(
                        String.format("You can order up to %d of each product. You have %d of %s.",
                                MAX_QUANTITY, p.getOrderedQuantity(), p.getProductDescription()));
            }
            total += p.getUnitPrice() * p.getOrderedQuantity();
        }
        // Compare in whole pence, because doubles can't store every price exactly
        if (Math.round(total * 100) < MIN_PAYMENT_PENCE) {
            throw new UnderMinimumPaymentException(
                    String.format("The minimum payment is £5.00. Your total is £%.2f.", total));
        }
    }

    // Undoes the customer's latest trolley change (adding a product or cancelling)
    void undo(){
        boolean undone = trolleyHistory.undo();
        if(!trolley.getProducts().isEmpty()){
            trolleyContentsText = ProductListFormatter.buildString(trolley.getProducts());
        }
        else{
            trolleyContentsText = undone ? "" : "There is nothing to undo";
        }
        updateView();
    }

    void cancel(){
        if(!trolley.getProducts().isEmpty()){
            trolleyHistory.run(new ClearTrolleyCommand(trolley));
        }
        removeProductNotifier.closeNotifierWindow(); // close pop-up if still open
        trolleyContentsText ="";
        updateView();
    }
    void closeReceipt(){
        receiptContentsText ="";
    }

    void updateView() {
        if(searchResult != null){
            searchResultImageName = searchResult.getProductImageName();
            String relativeImageUrl = StorageLocation.imageFolder + searchResultImageName;
            Path imageFullPath = Paths.get(relativeImageUrl).toAbsolutePath();
            searchResultImageName = imageFullPath.toUri().toString();
            System.out.println("Image absolute path: " + imageFullPath);
        }
        else{
            searchResultImageName = "imageHolder.jpg";
        }
        cusView.update(searchResultImageName, searchResultProductText, trolleyContentsText, receiptContentsText);
    }

    //for test
    public Trolley getTrolley() {
        return trolley;
    }
}