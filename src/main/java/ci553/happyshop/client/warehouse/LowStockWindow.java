package ci553.happyshop.client.warehouse;

import ci553.happyshop.catalogue.Product;
import ci553.happyshop.orderManagement.StockMonitor;
import ci553.happyshop.utility.UIStyle;
import ci553.happyshop.utility.WindowBounds;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * A pop-up that tells warehouse staff when a product is running low.
 * It listens to the StockMonitor, so the customer side never needs to know about it.
 */
public class LowStockWindow {
    private final WarehouseView warehouseView;
    private final TextArea taProducts = new TextArea();
    private Stage window;

    public LowStockWindow(WarehouseView warehouseView) {
        this.warehouseView = warehouseView;
    }

    public void registerWithStockMonitor() {
        StockMonitor.getStockMonitor().addLowStockListener(event ->
                Platform.runLater(() -> showProduct((Product) event.getNewValue())));
    }

    private void showProduct(Product product) {
        if (window == null) {
            createWindow();
        }
        taProducts.appendText(String.format("%s %s: only %d left\n",
                product.getProductId(), product.getProductDescription(), product.getStockQuantity()));

        // Open on top of the warehouse window this pop-up belongs to
        WindowBounds bounds = warehouseView.getWindowBounds();
        window.setX(bounds.x + bounds.width - UIStyle.AlertSimulatorWinWidth);
        window.setY(bounds.y);
        window.show();
        window.toFront();
    }

    private void createWindow() {
        Label laTitle = new Label("Low stock: please reorder");
        laTitle.setStyle(UIStyle.alertTitleLabelStyle);

        taProducts.setEditable(false);
        taProducts.setWrapText(true);
        taProducts.setStyle(UIStyle.alertContentTextAreaStyle);

        Button btnOk = new Button("Ok");
        btnOk.setStyle(UIStyle.alertBtnStyle);
        btnOk.setOnAction(e -> window.close());

        VBox root = new VBox(5, laTitle, taProducts, btnOk);
        root.setAlignment(Pos.CENTER);
        root.setStyle(UIStyle.rootStyleGray);

        window = new Stage();
        window.setTitle("Low stock");
        window.setScene(new Scene(root, UIStyle.AlertSimulatorWinWidth, UIStyle.AlertSimulatorWinHeight));
        window.setOnHidden(e -> taProducts.clear()); // start with an empty list next time
    }
}