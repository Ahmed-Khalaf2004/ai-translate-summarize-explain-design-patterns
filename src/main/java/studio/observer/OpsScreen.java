package studio.observer;

import java.util.Map;
import java.util.TreeMap;
import studio.domain.Order;
import studio.domain.OrderStatus;

/** ConcreteObserver: the operator's board with the latest status of every order. */
public class OpsScreen implements OrderObserver {
    private final Map<Integer, OrderStatus> board = new TreeMap<>();

    @Override
    public void update(Order order) { board.put(order.id(), order.status()); }

    public Map<Integer, OrderStatus> board() { return new TreeMap<>(board); }
}
