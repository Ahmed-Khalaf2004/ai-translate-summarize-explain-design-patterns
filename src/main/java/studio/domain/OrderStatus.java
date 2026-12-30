package studio.domain;

/** An enum is enough here: each status only needs to know which step may follow. */
public enum OrderStatus {
    CREATED, PAID, RUNNING, DELIVERED, CANCELLED, FAILED;

    public boolean canMoveTo(OrderStatus next) {
        return switch (this) {
            case CREATED -> next == PAID || next == CANCELLED;
            case PAID -> next == RUNNING || next == CANCELLED;
            case RUNNING -> next == DELIVERED || next == FAILED;
            case DELIVERED, CANCELLED, FAILED -> false;
        };
    }
}
