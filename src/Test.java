import command.CommandCenter;
import environment.Environment;
import environment.EnvironmentAction;
import facade.StationFacade;
import log.impl.logger.ConsoleLogger;
import mediator.DefaultStationMediator;
import mediator.StationMediator;
import module.Module;
import module.fabric.ModuleFactory;
import module.fabric.StandardModuleFactory;
import proxy.LoggingProxy;
import station.Station;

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

        return new StationFacade(mediator, loggingProxy, loggingProxy);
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

    // Сценарий 1. Консольное логирование в текстовом формате.
    public void consoleLogInTextFormat() {
        System.out.println("\n Сценарий 1: Console Logger ");

        Station station = new Station(STATION_CAPACITY);
        CommandCenter commandCenter = new CommandCenter(station);

        StationFacade facade = createFacade(station, commandCenter, new StandardModuleFactory());

        facade.processInput("set_logger console");
        facade.processInput("set_format text");
        facade.processInput("build solar SolarPanel");
        facade.processInput("activate 0");

        if (station.getStationSize() == 1 && stationModule(station, 0).getState() == module.ModuleState.ON)
            System.out.println("Сценарий выполнен успешно.");
        else
            System.out.println("Ошибка выполнения сценария.");
    }

    // Сценарий 2. Файловое логирование в формате JSON.
    public void fileLoggingInJSON() {
        System.out.println("\n Сценарий 2: File Logger ");

        Station station = new Station(STATION_CAPACITY);
        CommandCenter commandCenter = new CommandCenter(station);

        StationFacade facade = createFacade(station, commandCenter, new StandardModuleFactory());

        facade.processInput("set_logger file logs.json");
        facade.processInput("set_format json");
        facade.processInput("build biology BioLab");
        facade.processInput("research 0");

        if (station.getStationSize() == 1)
            System.out.println("Сценарий выполнен успешно");
        else
            System.out.println("Ошибка выполнения сценария.");
    }

    // Сценарий 3. Авария и временное отключение логирования.
    public void suspensionOfLogging() {
        System.out.println("\n Сценарий 3: авария и отключение логирования ");

        Station station = new Station(STATION_CAPACITY);
        CommandCenter commandCenter = new CommandCenter(station);

        StationFacade facade = createFacade(station, commandCenter, new StandardModuleFactory());

        facade.processInput("build solar SolarPanel");
        facade.processInput("build biology BioLab");

        facade.processInput("damage 1");
        facade.processInput("set_logger null");
        facade.processInput("repair 1");
        facade.processInput("set_logger console");
        facade.processInput("status");

        if (station.getStationSize() == 2 && stationModule(station, 1).getDurability().getValue() > 0)
            System.out.println("Сценарий выполнен успешно.");
        else
            System.out.println("Ошибка выполнения сценария.");
    }

    // Сценарий 4. Переключение форматов логирования на лету.
    public void switchingLoggingFormats() {
        System.out.println("\n Сценарий 4: переключение форматов ");

        Station station = new Station(STATION_CAPACITY);
        CommandCenter commandCenter = new CommandCenter(station);

        StationFacade facade = createFacade(station, commandCenter, new StandardModuleFactory());

        facade.processInput("build solar SolarPanel");

        facade.processInput("set_format csv");
        facade.processInput("list_modules");

        facade.processInput("set_format text");
        facade.processInput("list_modules");

        if (station.getStationSize() == 1)
            System.out.println("Сценарий выполнен успешно.");
        else
            System.out.println("Ошибка выполнения сценария.");
    }

    public static void main(String[] args) {
        Test test = new Test();

        test.consoleLogInTextFormat();
        test.fileLoggingInJSON();
        test.suspensionOfLogging();
        test.switchingLoggingFormats();
    }
}
