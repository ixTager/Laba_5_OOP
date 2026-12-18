package module.types.research;

import module.Module;
import module.ModuleState;
import module.moduleData.Capacity;
import module.moduleData.Durability;
import module.moduleData.EnergyConsumption;

public class ResearchModule extends Module {
    public ResearchModule() {
        super(2, "ResearchModule", ModuleState.ON,
                new Durability(8), new EnergyConsumption(2), new Capacity(20));
    }

    public ResearchModule(Module module) {
        super(module);
    }

    @Override
    public Module clone() {
        return new ResearchModule(this);
    }

    @Override
    public String getType() {
        return "ResearchModule";
    }
}
