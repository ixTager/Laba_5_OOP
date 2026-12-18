package station;

import module.Module;
import module.ModuleParser;

public class StationParser {
    public static Station parse(String data) {
        if (data == null || !data.startsWith("Station{") || !data.endsWith("}"))
            throw new IllegalArgumentException("Invalid station data");

        try {
            String content = data.substring(8, data.length() - 1);

            int countIndex = content.indexOf(", moduleCount=");
            int maxIndex = content.indexOf(", maxModules=");
            int energyIndex = content.indexOf(", energyReserve=");

            String modulesData = content.substring("modules=[".length(), countIndex);

            int maxModules = Integer.parseInt(content.substring(maxIndex + 13, energyIndex));

            int energy = Integer.parseInt(content.substring(energyIndex + 16));

            Station station = new Station(maxModules);

            if (!modulesData.isBlank()) {
                String[] modules = modulesData.split("}, ");

                for (String moduleData : modules) {
                    if (!moduleData.endsWith("}"))
                        moduleData += "}";

                    Module module = ModuleParser.parse(moduleData);
                    station.addModule(module);
                }
            }

            station.restoreEnergyReserve(energy);

            return station;

        }
        catch (RuntimeException e) {
            throw new IllegalArgumentException("Cannot parse station: " + data, e);
        }
    }
}