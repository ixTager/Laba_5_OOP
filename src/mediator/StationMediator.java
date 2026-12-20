package mediator;

import java.util.List;
import module.Module;
import module.events.IObserver;
import serialization.StationMemento;

public interface StationMediator extends IObserver {
    Module findModule(int moduleId);
    void activateModule(int moduleId);
    void deactivateModule(int moduleId);
    void moveModule(int fromIndex, int toIndex);
    boolean repairModule(int moduleId, int amount);
    boolean distributeEnergy(int moduleId, int percent);
    void transferEnergy(int fromModuleId, int toModuleId, int amount);
    boolean requestEnergy(int moduleIndex, int amount);
    boolean conductResearch(int moduleId, int efficiencyBonus);
    Module buildModule(String type, String name);
    List<Module> getModules();
    String getStatus(Integer moduleId);
    void applyEnvironment(long tick);
    void consumeEnergyForTick();
    int getDamageNotifications();
    void damageModule(int moduleIndex, int amount);
    StationMemento createMemento();
    void restore(StationMemento memento);
    void triggerEvent(String type, int strength, long duration, int moduleIndex);
}