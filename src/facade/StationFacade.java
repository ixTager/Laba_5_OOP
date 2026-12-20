package facade;

import command.Command;
import command.CommandReceiver;
import handler.*;
import log.ILogger;
import log.LogEvent;
import mediator.StationMediator;
import module.Module;
import proxy.LoggingProxy;
import serialization.StationLoader;
import serialization.StationMemento;
import serialization.StationSaver;
import station.Station;

import java.io.IOException;
import java.nio.file.Path;

public class StationFacade implements CommandReceiver {
    private final StationMediator mediator;
    private final Handler chain;
    private final ILogger logger_;
    private final LoggingProxy loggingProxy;

    public StationFacade(Station station, StationMediator mediator, ILogger logger, LoggingProxy loggingProxy) {
        if (station == null)
            throw new IllegalArgumentException("Station cannot be null");
        if (mediator == null)
            throw new IllegalArgumentException("Mediator cannot be null");
        if (logger == null)
            throw new IllegalArgumentException("Logger cannot be null");
        if (loggingProxy == null)
            throw new IllegalArgumentException("LoggingProxy cannot be null");

        this.logger_ = logger;
        this.loggingProxy = loggingProxy;
        this.mediator = mediator;
        this.chain = buildChain();
    }

    private Handler buildChain() {
        Handler first = new ActivateHandler(this);

        first.setNext(new DeactivateHandler(this))
                .setNext(new MoveHandler(this))
                .setNext(new RepairHandler(this))
                .setNext(new DamageHandler(this))
                .setNext(new EnergyHandler(this))
                .setNext(new ResearchHandler(this))
                .setNext(new BuildHandler(this))
                .setNext(new StatusHandler(this))
                .setNext(new ListModulesHandler(this))
                .setNext(new SetLoggerHandler(this))
                .setNext(new SetFormatHandler(this))
                .setNext(new SaveStationHandler(this))
                .setNext(new LoadStationHandler(this))
                .setNext(new TriggerEventHandler(this))
                .setNext(new HelpHandler());;

        return first;
    }

    public void processInput(String input) {
        if (input == null || input.isBlank())
            throw new IllegalArgumentException("Empty command. Type 'help' for the list of commands");

        logger_.log(new LogEvent("INFO", "USER",
                "Received command: " + input));

        try {
            Command command = chain.handle(input);
            command.execute();

            logger_.log(new LogEvent("INFO", "USER", "Command executed successfully: " + input));

        }
        catch (RuntimeException e) {
            logger_.log(new LogEvent("ERROR", "USER",
                    "Command failed: " + input + ". Reason: " + e.getMessage()));

            throw e;
        }
    }

    @Override
    public void saveStation(String filename) {
        try {
            StationSaver saver = new StationSaver();
            saver.save(mediator.createMemento(), filename);
        }
        catch (IOException e) {
            throw new RuntimeException("Не удалось сохранить состояние станции", e);
        }
        loggingProxy.log(new LogEvent("INFO", "SAVE", "Station state saved to " + filename));
    }

    @Override
    public void loadStation(String filename) {
        try {
            StationLoader loader = new StationLoader();
            StationMemento memento = loader.load(filename);
            mediator.restore(memento);
        }
        catch (IOException e) {
            throw new RuntimeException("Не удалось загрузить состояние станции", e);
        }
        loggingProxy.log(new LogEvent("INFO", "LOAD", "Station state loaded from " + filename));
    }

    @Override
    public void triggerEvent(String type, int strength, long duration, int moduleIndex) {
        mediator.triggerEvent(type, strength, duration, moduleIndex);
    }

    public void activateModule(int moduleId) {
        mediator.activateModule(moduleId);
    }

    public void deactivateModule(int moduleId) {
        mediator.deactivateModule(moduleId);
    }

    public boolean requestEnergy(int moduleIndex, int amount) {
        return mediator.requestEnergy(moduleIndex, amount);
    }

    public void moveModule(int fromIndex, int toIndex) {
        mediator.moveModule(fromIndex, toIndex);
    }

    public boolean repairModule(int moduleId, int amount) {
        return mediator.repairModule(moduleId, amount);
    }

    public void damageModule(int moduleIndex, int amount) {
        mediator.damageModule(moduleIndex, amount);
    }

    public boolean distributeEnergy(int moduleId, int amount) {
        return mediator.distributeEnergy(moduleId, amount);
    }

    public void transferEnergy(int fromModuleId, int toModuleId, int amount) {
        mediator.transferEnergy(fromModuleId, toModuleId, amount);
    }

    public boolean startResearch(int moduleId, int efficiencyBonus) {
        return mediator.conductResearch(moduleId, efficiencyBonus);
    }

    public Module buildModule(String type, String name) {
        return mediator.buildModule(type, name);
    }

    public String getStatus(Integer moduleId) {
        return mediator.getStatus(moduleId);
    }

    public void applyEnvironment(long tick) {
        mediator.applyEnvironment(tick);
    }

    public void consumeEnergyForTick() {
        mediator.consumeEnergyForTick();
    }

    public void setLogger(String type, String filePath) {
        if (type == null || type.isBlank())
            throw new IllegalArgumentException("Logger type cannot be empty");

        switch (type.trim().toLowerCase()) {
            case "console" -> loggingProxy.setLoggerFromString("console");
            case "null" -> loggingProxy.setLoggerFromString("null");
            case "file" -> {
                if (filePath == null || filePath.isBlank())
                    throw new IllegalArgumentException("File path cannot be empty");

                loggingProxy.setLogger(new log.impl.logger.FileLogger(Path.of(filePath)));
            }
            default -> throw new IllegalArgumentException("Unknown logger type: " + type);
        }
    }

    public void setFormat(String format) {
        loggingProxy.setFormatterFromString(format);
    }
}
