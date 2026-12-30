package studio.observer;

import studio.domain.Order;

/** Observer: anyone who wants to hear about order changes. */
public interface OrderObserver {
    /**
     * Receives the order itself because one observer follows many orders. Each observer then pulls
     * only the details it needs, so a new field in Order does not change this method.
     */
    void update(Order order);
}
