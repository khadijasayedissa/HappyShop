package ci553.happyshop.orderManagement;

import org.junit.jupiter.api.Test;

import java.beans.PropertyChangeEvent;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OrderHubTest {

    private final OrderHub orderHub = OrderHub.getOrderHub();

    @Test
    void listenerIsToldWhenOrdersChange() {
        List<PropertyChangeEvent> events = new ArrayList<>();
        orderHub.addOrderListener(event -> events.add(event));

        orderHub.notifyOrderDashboards();

        assertEquals(1, events.size());
        assertEquals("orderMap", events.get(0).getPropertyName());
        assertEquals(orderHub.getOrderMap(), events.get(0).getNewValue());
    }

    @Test
    void everyListenerIsTold() {
        List<PropertyChangeEvent> first = new ArrayList<>();
        List<PropertyChangeEvent> second = new ArrayList<>();
        orderHub.addOrderListener(event -> first.add(event));
        orderHub.addOrderListener(event -> second.add(event));

        orderHub.notifyOrderDashboards();

        assertEquals(1, first.size());
        assertEquals(1, second.size());
    }

    @Test
    void listenerGetsACopyOfTheOrders() {
        List<PropertyChangeEvent> events = new ArrayList<>();
        orderHub.addOrderListener(event -> events.add(event));

        orderHub.notifyOrderDashboards();

        assertEquals(1, events.size());
        assertNotSame(orderHub.getOrderMap(), events.get(0).getNewValue());
    }
}