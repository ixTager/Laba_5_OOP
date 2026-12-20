package serialization;

import serialization.dto.*;

import java.time.Instant;
import java.util.*;

public final class StationSerializer {
    private StationSerializer() {}

    public static String serialize(StationMemento memento) {
        if (memento == null)
            throw new IllegalArgumentException("Memento cannot be null");

        Map<String, Object> root = new LinkedHashMap<>();

        root.put("version", memento.getVersion());

        List<Object> modules = new ArrayList<>();

        for (ModuleData module : memento.getModulesData()) {
            Map<String, Object> data = new LinkedHashMap<>();

            data.put("id", module.getId());
            data.put("name", module.getName());
            data.put("type", module.getType());
            data.put("health", module.getHealth());
            data.put("maxHealth", module.getMaxHealth());
            data.put("isActive", module.isActive());
            data.put("positionIndex", module.getPositionIndex());
            data.put("efficiency", module.getEfficiency());
            data.put("capacity", module.getCapacity());
            data.put("energyReserve", module.getEnergyReserve());
            data.put("energyConsumption", module.getEnergyConsumption());

            modules.add(data);
        }

        root.put("modulesData", modules);

        ResourcesData resources = memento.getResourcesData();

        if (resources == null) {
            root.put("resourcesData", null);
        }
        else {
            Map<String, Object> data = new LinkedHashMap<>();

            data.put("energy", resources.energy());
            data.put("oxygen", resources.oxygen());
            data.put("safetyLevel", resources.safetyLevel());
            data.put("fuel", resources.fuel());
            data.put("water", resources.water());

            root.put("resourcesData", data);
        }

        StationStateData state = memento.getStateData();

        if (state == null) {
            root.put("stateData", null);
        }
        else {
            Map<String, Object> data = new LinkedHashMap<>();

            data.put("maxModules", state.maxModules());
            data.put("currentModules", state.currentModules());
            data.put("environmentType", state.environmentType());
            data.put("saveTimestamp", state.saveTimestamp().toString());

            root.put("stateData", data);
        }

        List<Object> events = new ArrayList<>();

        for (ActiveEventData event : memento.getActiveEventsData()) {
            Map<String, Object> data = new LinkedHashMap<>();

            data.put("type", event.type());
            data.put("strength", event.strength());
            data.put("remainingTime", event.remainingTime());
            data.put("affectedModuleIndex", event.affectedModuleIndex());

            events.add(data);
        }

        root.put("activeEventsData", events);

        EnvironmentData environment = memento.getEnvironmentData();

        if (environment == null) {
            root.put("environmentData", null);
        }
        else {
            Map<String, Object> data = new LinkedHashMap<>();

            data.put("type", environment.type());
            data.put("hazardLevel", environment.hazardLevel());
            data.put("temperature", environment.temperature());
            data.put("radiationLevel", environment.radiationLevel());

            root.put("environmentData", data);
        }

        return writeJson(root);
    }

    public static StationMemento deserialize(String json) {
        Object parsed = JsonParser.parse(json);
        Map<String, Object> root = asObject(parsed, "root");

        int version = getInt(root, "version");

        if (!FileValidator.validateVersion(version))
            throw new IllegalArgumentException("Unsupported save version: " + version);

        List<ModuleData> modules = new ArrayList<>();

        for (Object item : getArray(root, "modulesData")) {
            Map<String, Object> data = asObject(item, "module");

            modules.add(new ModuleData(
                    getInt(data, "id"),
                    getString(data, "name"),
                    getString(data, "type"),
                    getInt(data, "health"),
                    getInt(data, "maxHealth"),
                    getBoolean(data, "isActive"),
                    getInt(data, "positionIndex"),
                    getInt(data, "efficiency"),
                    getInt(data, "capacity"),
                    getInt(data, "energyReserve"),
                    getInt(data, "energyConsumption")
            ));
        }

        ResourcesData resources = null;

        Object resourcesObject = root.get("resourcesData");

        if (resourcesObject != null) {
            Map<String, Object> data = asObject(resourcesObject, "resourcesData");

            resources = new ResourcesData(
                    getInt(data, "energy"),
                    getInt(data, "oxygen"),
                    getInt(data, "safetyLevel"),
                    getInt(data, "fuel"),
                    getInt(data, "water")
            );
        }

        StationStateData state = null;

        Object stateObject = root.get("stateData");

        if (stateObject != null) {
            Map<String, Object> data = asObject(stateObject, "stateData");

            Instant saveTimestamp;

            try {
                saveTimestamp = Instant.parse(getString(data, "saveTimestamp"));
            }
            catch (RuntimeException e) {
                throw new IllegalArgumentException("Invalid save timestamp", e);
            }

            state = new StationStateData(
                    getInt(data, "maxModules"),
                    getInt(data, "currentModules"),
                    getInt(data, "environmentType"),
                    saveTimestamp
            );
        }

        if (resources == null || state == null) {
            throw new IllegalArgumentException("Memento does not contain station data");
        }

        List<ActiveEventData> events = new ArrayList<>();

        for (Object item : getArray(root, "activeEventsData")) {
            Map<String, Object> data = asObject(item, "active event");

            events.add(new ActiveEventData(
                    getString(data, "type"),
                    getInt(data, "strength"),
                    getLong(data, "remainingTime"),
                    getInt(data, "affectedModuleIndex")
            ));
        }

        EnvironmentData environment = null;

        Object environmentObject = root.get("environmentData");

        if (environmentObject != null) {
            Map<String, Object> data = asObject(environmentObject, "environmentData");

            environment = new EnvironmentData(
                    getString(data, "type"),
                    getInt(data, "hazardLevel"),
                    getDouble(data, "temperature"),
                    getDouble(data, "radiationLevel")
            );
        }

        return new StationMemento(modules, resources, state, events, environment, version, null);
    }

    private static Map<String, Object> asObject(Object value, String field) {
        if (!(value instanceof Map<?, ?> map))
            throw new IllegalArgumentException("Expected JSON object: " + field);

        Map<String, Object> result = new LinkedHashMap<>();

        for (Map.Entry<?, ?> entry : map.entrySet()) {
            if (!(entry.getKey() instanceof String key))
                throw new IllegalArgumentException("Invalid object key: " + field);

            result.put(key, entry.getValue());
        }

        return result;
    }

    private static List<Object> getArray(Map<String, Object> object, String key) {
        Object value = object.get(key);

        if (!(value instanceof List<?> list))
            throw new IllegalArgumentException("Expected JSON array: " + key);

        return new ArrayList<>(list);
    }

    private static String getString(Map<String, Object> object, String key) {
        Object value = object.get(key);

        if (!(value instanceof String))
            throw new IllegalArgumentException("Expected string: " + key);

        return (String) value;
    }

    private static int getInt(Map<String, Object> object, String key) {
        return asInt(object.get(key), key);
    }

    private static int asInt(Object value, String field) {
        if (!(value instanceof Long number)
                || number < Integer.MIN_VALUE
                || number > Integer.MAX_VALUE)
            throw new IllegalArgumentException("Expected integer: " + field);

        return number.intValue();
    }

    private static long getLong(Map<String, Object> object, String key) {
        Object value = object.get(key);

        if (!(value instanceof Long))
            throw new IllegalArgumentException("Expected long integer: " + key);

        return (Long) value;
    }

    private static double getDouble(Map<String, Object> object, String key) {
        Object value = object.get(key);

        if (!(value instanceof Number number))
            throw new IllegalArgumentException("Expected number: " + key);

        return number.doubleValue();
    }

    private static boolean getBoolean(Map<String, Object> object, String key) {
        Object value = object.get(key);

        if (!(value instanceof Boolean))
            throw new IllegalArgumentException("Expected boolean: " + key);

        return (Boolean) value;
    }

    private static String writeJson(Object value) {
        if (value == null)
            return "null";

        if (value instanceof String string)
            return "\"" + escapeString(string) + "\"";

        if (value instanceof Number || value instanceof Boolean)
            return value.toString();

        if (value instanceof Map<?, ?> map) {
            StringBuilder result = new StringBuilder("{");
            boolean first = true;

            for (Map.Entry<?, ?> entry : map.entrySet()) {
                if (!first)
                    result.append(",");

                if (!(entry.getKey() instanceof String key))
                    throw new IllegalArgumentException("JSON object keys must be strings");

                result.append(writeJson(key));
                result.append(":");
                result.append(writeJson(entry.getValue()));

                first = false;
            }

            return result.append("}").toString();
        }

        if (value instanceof List<?> list) {
            StringBuilder result = new StringBuilder("[");
            boolean first = true;

            for (Object item : list) {
                if (!first)
                    result.append(",");

                result.append(writeJson(item));
                first = false;
            }

            return result.append("]").toString();
        }

        throw new IllegalArgumentException("Unsupported JSON value");
    }

    private static String escapeString(String value) {
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);

            switch (c) {
                case '"':
                    result.append("\\\"");
                    break;
                case '\\':
                    result.append("\\\\");
                    break;
                case '\b':
                    result.append("\\b");
                    break;
                case '\f':
                    result.append("\\f");
                    break;
                case '\n':
                    result.append("\\n");
                    break;
                case '\r':
                    result.append("\\r");
                    break;
                case '\t':
                    result.append("\\t");
                    break;
                default:
                    if (c < 0x20)
                        result.append(String.format("\\u%04x", (int) c));
                    else
                        result.append(c);
            }
        }

        return result.toString();
    }
}