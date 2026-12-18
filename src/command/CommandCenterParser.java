package command;

import station.Station;

import java.util.LinkedHashSet;
import java.util.Set;

public class CommandCenterParser {
    public static CommandCenter parse(String data, Station station) {
        if (data == null || station == null)
            throw new IllegalArgumentException("Data or station cannot be null");

        try {
            String content = data.substring("CommandCenter{".length(), data.length() - 1);
            String[] fields = content.split(", ");

            int totalDamage = Integer.parseInt(fields[6].split("=")[1]);
            int damageEvents = Integer.parseInt(fields[7].split("=")[1]);
            int activations = Integer.parseInt(fields[8].split("=")[1]);
            int moduleEnergyConsumed = Integer.parseInt(fields[9].split("=")[1]);
            int stationEnergyConsumed = Integer.parseInt(fields[10].split("=")[1]);

            int idsStart = content.indexOf("destroyedModuleIds=[") + "destroyedModuleIds=[".length();
            int idsEnd = content.lastIndexOf(']');
            String idsText = content.substring(idsStart, idsEnd);
            Set<Integer> destroyedIds = new LinkedHashSet<>();

            if (!idsText.isBlank()) {
                for (String id : idsText.split(", "))
                    destroyedIds.add(Integer.parseInt(id));
            }

            CommandCenter center = new CommandCenter(station);
            center.restoreStatistics(totalDamage, damageEvents, activations, moduleEnergyConsumed, stationEnergyConsumed, destroyedIds);
            return center;

        }
        catch (RuntimeException e) {
            throw new IllegalArgumentException("Cannot parse CommandCenter: " + data, e);
        }
    }
}