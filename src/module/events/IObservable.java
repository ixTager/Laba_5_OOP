package module.events;

public interface IObservable {
    void subscribe(IObserver IObserver);
    void unsubscribe(IObserver IObserver);
    void notifyObservers(ModuleEvent event);
}
