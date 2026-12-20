import command.CommandCenter;
import environment.Environment;
import environment.EnvironmentAction;
import environment.classes.AsteroidField;
import environment.classes.DeepSpace;
import facade.StationFacade;
import log.impl.logger.ConsoleLogger;
import mediator.DefaultStationMediator;
import mediator.StationMediator;
import module.Module;
import module.fabric.ModuleFactory;
import module.fabric.StandardModuleFactory;
import proxy.LoggingProxy;
import serialization.StationMemento;
import serialization.StationSerializer;
import station.Station;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Test {
    private static final int STATION_CAPACITY = 10;

    private Environment createTestEnvironment() {
        return new Environment() {
            @Override
            public String getName() {
                return "Test environment";
            }

            @Override
            public double getConsumptionMultiplier(Module module) {
                return 1.0;
            }

            @Override
            public boolean allows(Module module, EnvironmentAction action) {
                return true;
            }

            @Override
            public void applyEffect(Module module, long tick) {}
        };
    }

    private StationFacade createFacade(Station station, CommandCenter commandCenter, ModuleFactory factory) {
        if (station == null)
            throw new IllegalArgumentException("Station cannot be null");
        if (commandCenter == null)
            throw new IllegalArgumentException("CommandCenter cannot be null");
        if (factory == null)
            throw new IllegalArgumentException("ModuleFactory cannot be null");

        commandCenter.setEnvironment(createTestEnvironment());

        LoggingProxy loggingProxy = new LoggingProxy(new ConsoleLogger());
        StationMediator mediator = new DefaultStationMediator(station, commandCenter, factory, loggingProxy);

        return new StationFacade(station, mediator, loggingProxy, loggingProxy);
    }

    private Module stationModule(Station station, int index) {
        int currentIndex = 0;

        for (Module module : station) {
            if (currentIndex == index) {
                return module;
            }

            currentIndex++;
        }

        throw new IllegalArgumentException("Invalid module index: " + index);
    }

    // Сценарий 1. Сохранение текущего состояния станции.
    public void savingStationState() {
        System.out.println("\n Сценарий 1: сохранение состояния станции ");

        Station station = new Station(STATION_CAPACITY);
        CommandCenter commandCenter = new CommandCenter(station);

        StationFacade facade = createFacade(station, commandCenter, new StandardModuleFactory());

        facade.processInput("build biology BioLab");

        int initialEnergy = station.getEnergyReserve();
        int energyToConsume = Math.min(20, station.getEnergyReserve());
        station.consumeEnergy(energyToConsume);

        facade.processInput("save station1.sav");

        if (station.getStationSize() == 1 && station.getEnergyReserve() == initialEnergy - energyToConsume)
            System.out.println("Сценарий выполнен успешно.");
        else
            System.out.println("Ошибка выполнения сценария.");
    }

    // Сценарий 2. Загрузка сохранённого состояния станции.
    public void loadingStationState() {
        System.out.println("\n Сценарий 2: загрузка сохранённого состояния станции ");

        Station station = new Station(STATION_CAPACITY);
        CommandCenter commandCenter = new CommandCenter(station);

        StationFacade facade = createFacade(station, commandCenter, new StandardModuleFactory());

        facade.processInput("build solar SolarPanel");
        facade.processInput("save station2.sav");

        int savedModuleCount = station.getStationSize();
        int savedEnergy = station.getEnergyReserve();

        facade.processInput("build biology BioLab");
        int energyToConsume = Math.min(20, station.getEnergyReserve());
        station.consumeEnergy(energyToConsume);

        facade.processInput("load station2.sav");
        facade.processInput("status");

        if (station.getStationSize() == savedModuleCount
                && station.getEnergyReserve() == savedEnergy)
            System.out.println("Сценарий выполнен успешно.");
        else
            System.out.println("Ошибка восстановления состояния станции.");
    }

    // Сценарий 3. Загрузка повреждённого файла.
    public void loadingDamagedFile() {
        System.out.println("\n Сценарий 3: загрузка повреждённого файла ");

        Station station = new Station(STATION_CAPACITY);
        CommandCenter commandCenter = new CommandCenter(station);

        StationFacade facade = createFacade(station, commandCenter, new StandardModuleFactory());

        facade.processInput("build biology BioLab");
        facade.processInput("save station1.sav");

        try {
            String content = Files.readString(Path.of("station1.sav"));
            content = content.replace("BiologyLab", "BadologyLab");
            Files.writeString(Path.of("station1.sav"), content);

            try {
                facade.processInput("load station1.sav");
                System.out.println("Ошибка: повреждённый файл был загружен.");
            }
            catch (RuntimeException e) {
                System.out.println("Загрузка отклонена: " + e.getMessage());
            }
        }
        catch (IOException e) {
            System.out.println("Ошибка работы с файлом: " + e.getMessage());
        }
    }

    // Сценарий 4. Сохранение и восстановление во время работы программы.
    public void savingDuringSimulation() {
        System.out.println("\n Сценарий 4: сохранение во время симуляции ");

        Station station = new Station(STATION_CAPACITY);
        CommandCenter commandCenter = new CommandCenter(station);

        StationFacade facade = createFacade(station, commandCenter, new StandardModuleFactory());

        facade.processInput("build biology BioLab");

        int savedEnergy = station.getEnergyReserve();
        int savedDurability = stationModule(station, 0).getDurability().getValue();

        facade.processInput("save mid.sav");

        facade.processInput("damage 0");
        int energyToConsume = Math.min(20, station.getEnergyReserve());
        station.consumeEnergy(energyToConsume);

        facade.processInput("load mid.sav");

        facade.processInput("status");

        if (station.getStationSize() == 1
                && station.getEnergyReserve() == savedEnergy
                && stationModule(station, 0).getDurability().getValue() == savedDurability)
            System.out.println("Сценарий выполнен успешно.");
        else
            System.out.println("Ошибка восстановления состояния станции.");
    }

    // Проверка сериализации всех категорий данных.
    public void serializationOfAllCategories() {
        System.out.println("\n Проверка сериализации всех категорий данных ");

        Station station = new Station(STATION_CAPACITY);

        StationMemento memento = station.createMemento();
        String json = StationSerializer.serialize(memento);

        if (json.contains("\"modulesData\"")
                && json.contains("\"resourcesData\"")
                && json.contains("\"stateData\"")
                && json.contains("\"activeEventsData\"")
                && json.contains("\"environmentData\"")) {
            System.out.println("Все категории данных присутствуют в JSON.");
        }
        else
            System.out.println("Ошибка сериализации категорий данных.");
    }

    // Проверка восстановления состояния после загрузки.
    public void restorationAfterLoading() {
        System.out.println("\n Проверка восстановления состояния после загрузки ");

        Station station = new Station(STATION_CAPACITY);
        CommandCenter commandCenter = new CommandCenter(station);

        StationFacade facade = createFacade(station, commandCenter, new StandardModuleFactory());

        facade.processInput("build biology BioLab");
        facade.processInput("save restore_test.sav");

        int savedModules = station.getStationSize();
        int savedEnergy = station.getEnergyReserve();
        int savedDurability = stationModule(station, 0).getDurability().getValue();

        facade.processInput("damage 0");
        int energyToConsume = Math.min(20, station.getEnergyReserve());
        station.consumeEnergy(energyToConsume);

        facade.processInput("load restore_test.sav");

        if (station.getStationSize() == savedModules
                && station.getEnergyReserve() == savedEnergy
                && stationModule(station, 0).getDurability().getValue() == savedDurability) {
            System.out.println("Состояние станции успешно восстановлено.");
        }
        else
            System.out.println("Ошибка восстановления состояния станции.");
    }

    // Проверка отмены загрузки при неверной контрольной сумме.
    public void loadingWithInvalidChecksum() {
        System.out.println("\n Проверка загрузки с неверной контрольной суммой ");

        Station station = new Station(STATION_CAPACITY);
        CommandCenter commandCenter = new CommandCenter(station);

        StationFacade facade = createFacade(station, commandCenter, new StandardModuleFactory());

        facade.processInput("build biology BioLab");

        int savedModules = station.getStationSize();
        int savedEnergy = station.getEnergyReserve();

        facade.processInput("save checksum_test.sav");

        int energyToConsume = Math.min(20, station.getEnergyReserve());
        station.consumeEnergy(energyToConsume);

        int energyBeforeLoad = station.getEnergyReserve();

        try {
            String content = Files.readString(Path.of("checksum_test.sav"));
            content = content.replace("BiologyLab", "BadologyLab");
            Files.writeString(Path.of("checksum_test.sav"), content);

            try {
                facade.processInput("load checksum_test.sav");
                System.out.println("Ошибка: файл с неверной контрольной суммой загружен.");
            }
            catch (RuntimeException e) {
                if (station.getStationSize() == savedModules
                        && station.getEnergyReserve() == energyBeforeLoad)
                    System.out.println("Загрузка отменена, состояние станции не изменилось.");
                else
                    System.out.println("Ошибка: состояние станции изменилось после неудачной загрузки.");
            }
        }
        catch (IOException e) {
            System.out.println("Ошибка работы с файлом: " + e.getMessage());
        }
    }

    public void fullStateRoundTrip() {
        System.out.println("\n Проверка полного круга сохранения ");

        Station station = new Station(STATION_CAPACITY);
        CommandCenter commandCenter = new CommandCenter(station);

        StationFacade facade = createFacade(station, commandCenter, new StandardModuleFactory());
        commandCenter.setEnvironment(new DeepSpace());

        facade.processInput("build crew Cabin");
        facade.processInput("build solar Panel");
        station.addEnergy(100);
        station.consumeEnergy(20);
        facade.processInput("trigger event solar_storm 2 4 1");
        facade.processInput("save full.sav");

        List<String> before = describeModules(station);
        int savedEnergy = station.getEnergyReserve();
        int savedEvents = commandCenter.getActiveEvents().size();
        long savedRemaining = commandCenter.getActiveEvents().get(0).remainingTime();

        facade.processInput("build biology Lab");
        station.consumeEnergy(10);
        commandCenter.setEnvironment(new AsteroidField());
        facade.processInput("load full.sav");

        boolean ok = describeModules(station).equals(before)
                && station.getEnergyReserve() == savedEnergy
                && commandCenter.getProxy().getName().equals("Deep Space")
                && commandCenter.getActiveEvents().size() == savedEvents
                && commandCenter.getActiveEvents().get(0).remainingTime() == savedRemaining
                && commandCenter.getActiveEvents().get(0).affectedModuleIndex() == 1;

        int damageBefore = commandCenter.getDamageEvents();
        facade.processInput("damage 0");
        boolean resubscribed = commandCenter.getDamageEvents() > damageBefore;

        System.out.println(ok ? "ID, имена, прочность, энергия, окружение и события восстановлены."
                : "Ошибка: состояние восстановлено не полностью.");
        System.out.println(resubscribed ? "Подписка модулей на командный центр восстановлена."
                : "Ошибка: модули не подписаны на командный центр после загрузки.");
    }

    private List<String> describeModules(Station station) {
        List<String> result = new ArrayList<>();

        for (Module module : station) {
            result.add(module.getId() + "|" + module.getName() + "|" + module.getType() + "|"
                    + module.getDurability().getValue() + "/" + module.getDurability().getMaxDurability() + "|"
                    + module.getState() + "|" + module.getEfficiency() + "|" + module.getEnergyReserve());
        }

        return result;
    }

    public static void main(String[] args) {
        Test test = new Test();

        test.savingStationState();
        test.loadingStationState();
        test.loadingDamagedFile();
        test.savingDuringSimulation();
        test.serializationOfAllCategories();
        test.restorationAfterLoading();
        test.loadingWithInvalidChecksum();
        test.fullStateRoundTrip();
    }
}