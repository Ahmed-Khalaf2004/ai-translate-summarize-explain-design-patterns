package studio.notification;

import java.util.Map;
import java.util.TreeMap;
import studio.domain.Order;
import studio.domain.OrderStatus;

/** What the operator sees: the latest status of every order. */
public class OpsScreen {
    private final Map<Integer, OrderStatus> board = new TreeMap<>();

    public void refresh(Order order) { board.put(order.id(), order.status()); }

    public Map<Integer, OrderStatus> board() { return new TreeMap<>(board); }
}
