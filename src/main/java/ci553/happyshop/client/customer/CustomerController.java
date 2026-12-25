package ci553.happyshop.client.customer;

public class CustomerController {
    public CustomerModel cusModel;

    public CustomerView cusView;

    // Called when the customer clicks a product in the results list
    void selectProduct(String productId) {
        cusModel.selectProduct(productId);
    }

    public void doAction(String action) {
        switch (action) {
            case "Search":
                cusModel.search(cusView.getSearchText());
                break;
            case "Add to Trolley":
                cusModel.addToTrolley();
                break;
            case "Cancel":
                cusModel.cancel();
                break;
            case "Undo":
                cusModel.undo();
                break;
            case "Check Out":
                cusModel.checkOut();
                break;
            case "OK & Close":
                cusModel.closeReceipt();
                break;
        }
    }

}