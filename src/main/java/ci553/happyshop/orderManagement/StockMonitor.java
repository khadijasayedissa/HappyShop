package ci553.happyshop.orderManagement;

import ci553.happyshop.catalogue.Product;
import ci553.happyshop.storageAccess.DatabaseRW;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.List;

/**
 * Checks stock after an order and tells its listeners when a product is running low.
 */
public class StockMonitor {
    static final int LOW_STOCK_LEVEL = 10;

    private static StockMonitor stockMonitor; // singleton instance
    private final PropertyChangeSupport stockChanges = new PropertyChangeSupport(this);

    StockMonitor() {} // not public, so only tests can make their own

    public static StockMonitor getStockMonitor() {
        if (stockMonitor == null) {
            stockMonitor = new StockMonitor();
        }
        return stockMonitor;
    }

    public void addLowStockListener(PropertyChangeListener listener) {
        stockChanges.addPropertyChangeListener(listener);
    }

    // Called after an order has taken its stock from the database
    public void checkAfterOrder(List<Product> orderedProducts, DatabaseRW databaseRW) {
        for (Product ordered : orderedProducts) {
            Product current = databaseRW.searchProductById(ordered.getProductId()); // the stock left now
            if (current == null) {
                continue; // the warehouse has deleted this product
            }
            int stockNow = current.getStockQuantity();
            int stockBefore = stockNow + ordered.getOrderedQuantity();
            if (stockBefore >= LOW_STOCK_LEVEL && stockNow < LOW_STOCK_LEVEL) {
                stockChanges.firePropertyChange("lowStock", null, current);
            }
        }
    }
}