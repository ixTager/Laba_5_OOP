package serialization;

import module.ModuleState;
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
            data.put("type", module.getType());
            data.put("name", module.getName());
            data.put("efficiency", module.getEfficiency());
            data.put("energyReserve", module.getEnergyReserve());
            data.put("state", module.getState().name());
            data.put("durability", module.getDurability());
            data.put("maxDurability", module.getMaxDurability());
            data.put("energyConsumption", module.getEnergyConsumption());
            data.put("capacity", module.getCapacity());
            data.put("position", module.position());

            modules.add(data);
        }

        root.put("modulesData", modules);

        ResourcesData resources = memento.getResourcesData();

        if (resources == null) {
            root.put("resourcesData", null);
        }
        else {
            Map<String, Object> data = new LinkedHashMap<>();

            data.put("stationEnergy", resources.stationEnergy());
            data.put("oxygenLevel", resources.oxygenLevel());
            data.put("safetyLevel", resources.safetyLevel());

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
            data.put("totalDamage", state.totalDamage());
            data.put("damageEvents", state.damageEvents());
            data.put("activations", state.activations());
            data.put("moduleEnergyConsumed", state.moduleEnergyConsumed());
            data.put("stationEnergyConsumed", state.stationEnergyConsumed());
            data.put("destroyedModuleIds", new ArrayList<>(state.destroyedModuleIds()));
            data.put("savedAt", state.savedAt().toString());

            root.put("stateData", data);
        }

        List<Object> events = new ArrayList<>();

        for (ActiveEventData event : memento.getActiveEventsData()) {
            Map<String, Object> data = new LinkedHashMap<>();

            data.put("type", event.type());
            data.put("strength", event.strength());
            data.put("remainingTime", event.remainingTime());
            data.put("affectedModuleId", event.affectedModuleId());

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

            ModuleState moduleState;

            try {
                moduleState = ModuleState.valueOf(getString(data, "state"));
            }
            catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Invalid module state", e);
            }

            modules.add(new ModuleData(getInt(data, "id"), getString(data, "type"),
                    getString(data, "name"), getInt(data, "efficiency"),
                    getInt(data, "energyReserve"), moduleState,
                    getInt(data, "durability"), getInt(data, "maxDurability"),
                    getInt(data, "energyConsumption"), getInt(data, "capacity"),
                    getInt(data, "position")));
        }

        ResourcesData resources = null;

        Object resourcesObject = root.get("resourcesData");

        if (resourcesObject != null) {
            Map<String, Object> data = asObject(resourcesObject, "resourcesData");

            resources = new ResourcesData(getInt(data, "stationEnergy"),
                    getInt(data, "oxygenLevel"), getInt(data, "safetyLevel")
            );
        }

        StationStateData state = null;

        Object stateObject = root.get("stateData");

        if (stateObject != null) {
            Map<String, Object> data = asObject(stateObject, "stateData");

            Set<Integer> destroyedIds = new HashSet<>();

            for (Object id : getArray(data, "destroyedModuleIds")) {
                destroyedIds.add(asInt(id, "destroyedModuleIds"));
            }

            Instant savedAt;

            try {
                savedAt = Instant.parse(getString(data, "savedAt"));
            }
            catch (RuntimeException e) {
                throw new IllegalArgumentException("Invalid save timestamp", e);
            }

            state = new StationStateData(getInt(data, "maxModules"), getInt(data, "currentModules"),
                    getInt(data, "totalDamage"), getInt(data, "damageEvents"),
                    getInt(data, "activations"), getInt(data, "moduleEnergyConsumed"),
                    getInt(data, "stationEnergyConsumed"), destroyedIds, savedAt);
        }

        List<ActiveEventData> events = new ArrayList<>();

        for (Object item : getArray(root, "activeEventsData")) {
            Map<String, Object> data = asObject(item, "active event");

            events.add(new ActiveEventData(getString(data, "type"), getInt(data, "strength"),
                    getLong(data, "remainingTime"), getInt(data, "affectedModuleId")));
        }

        EnvironmentData environment = null;

        Object environmentObject = root.get("environmentData");

        if (environmentObject != null) {
            Map<String, Object> data = asObject(environmentObject, "environmentData");
            environment = new EnvironmentData(getString(data, "type"));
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
        if (!(value instanceof Long number) || number < Integer.MIN_VALUE || number > Integer.MAX_VALUE)
            throw new IllegalArgumentException("Expected integer: " + field);

        return number.intValue();
    }

    private static long getLong(Map<String, Object> object, String key) {
        Object value = object.get(key);

        if (!(value instanceof Long))
            throw new IllegalArgumentException("Expected long integer: " + key);

        return (Long) value;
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
