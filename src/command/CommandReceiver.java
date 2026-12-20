package command;

import module.Module;

public interface CommandReceiver {
    void activateModule(int moduleId);
    void deactivateModule(int moduleId);
    void moveModule(int fromIndex, int toIndex);
    boolean repairModule(int moduleId, int amount);
    boolean distributeEnergy(int moduleId, int amount);
    boolean startResearch(int moduleId, int efficiencyBonus);
    Module buildModule(String type, String name);
    String getStatus(Integer moduleId);
    void setLogger(String type, String filePath);
    void setFormat(String format);
    void damageModule(int moduleIndex, int amount);
    void saveStation(String filename);
    void loadStation(String filename);
    void triggerEvent(String type, int strength, long duration, int moduleIndex);
}
