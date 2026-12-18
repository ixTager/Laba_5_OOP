package module.types.residential;

import module.Module;
import module.ModuleState;
import module.moduleData.Capacity;
import module.moduleData.Durability;
import module.moduleData.EnergyConsumption;

public class ResidentialModule extends Module {
    public ResidentialModule() {
        super(5, "ResidentialModule",
                ModuleState.OFF, new Durability(10), new EnergyConsumption(3), new Capacity(20));
    }

    public ResidentialModule(Module module) {
        super(module);
    }

    @Override
    public Module clone() {
        return new ResidentialModule(this);
    }

    @Override
    public String getType() {
        return "ResidentialModule";
    }
}
