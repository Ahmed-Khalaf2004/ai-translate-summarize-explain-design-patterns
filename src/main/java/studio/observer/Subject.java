package studio.observer;

/** Subject: anything whose changes others may follow. */
public interface Subject {
    void registerObserver(OrderObserver observer);

    void removeObserver(OrderObserver observer);

    void notifyObservers();
}
