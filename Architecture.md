## UML-диаграмма классов

```plantuml
@startuml
skinparam classAttributeIconSize 0

abstract class Module {
  - id: int
  - name: String
  - efficiency: int
  - state: ModuleState
  - durability: Durability
  - energyConsumption: EnergyConsumption
  - capacity: Capacity
  - energyReserve: int
  - logger: ILogger
  + setLogger(logger): void
  + clone(): Module
  + getType(): String
  + activate(): void
  + deactivate(): void
  + takeDamage(amount): void
  + changeEfficiency(delta): void
  + setName(name): void
  + subscribe(observer): void
  + unsubscribe(observer): void
  + notifyObservers(event): void
  + createModule(type): Module
  + {static} restoreFromData(data): Module
}

class ResidentialModule
class EnergyModule
class ResearchModule

class CrewCabin
class MedicalCabin
class SolarModule
class ReactorModule
class BiologyLab
class PhysicsLab

Module <|-- ResidentialModule
Module <|-- EnergyModule
Module <|-- ResearchModule

ResidentialModule <|-- CrewCabin
ResidentialModule <|-- MedicalCabin
EnergyModule <|-- SolarModule
EnergyModule <|-- ReactorModule
ResearchModule <|-- BiologyLab
ResearchModule <|-- PhysicsLab

class Durability
class EnergyConsumption
class Capacity
enum ModuleState

Module *-- Durability
Module *-- EnergyConsumption
Module *-- Capacity
Module --> ModuleState


class Station {
  - maxModules: int
  - modules: List<Module>
  - energyReserve: int
  - logger: ILogger
  + setLogger(logger): void
  + addModule(module): void
  + removeById(id): void
  + removeByIndex(index): void
  + transferFrom(source): void
  + sortByEfficiency(): void
  + getIterator(): Iterator
  + findById(id): Module
  + getStationSize(): int
  + createMemento(): StationMemento
  + restore(memento): void
}

class StationIterator {
  - modules: List<Module>
  - current: int
  + hasNext(): boolean
  + next(): Module
}

interface Iterable
interface Iterator

Station ..|> Iterable
StationIterator ..|> Iterator
Station "1" o-- "*" Module
Station ..> StationIterator


interface ModuleFactory {
  + createResidentialModule(): ResidentialModule
  + createEnergyModule(): EnergyModule
  + createResearchModule(name): ResearchModule
}

class StandardModuleFactory
class AdvancedModuleFactory

ModuleFactory <|.. StandardModuleFactory
ModuleFactory <|.. AdvancedModuleFactory

StandardModuleFactory ..> CrewCabin
StandardModuleFactory ..> SolarModule
StandardModuleFactory ..> BiologyLab

AdvancedModuleFactory ..> MedicalCabin
AdvancedModuleFactory ..> ReactorModule
AdvancedModuleFactory ..> PhysicsLab


interface IObservable {
  + subscribe(observer): void
  + unsubscribe(observer): void
  + notifyObservers(event): void
}

interface IObserver {
  + onModuleEvent(event): void
}

class ModuleEvent {
  - type: ModuleEventType
  - timestamp: long
  - moduleId: int
  - amount: int
}

enum ModuleEventType {
  ACTIVATED
  DAMAGED
  ENERGY_CONSUMED
  ENERGY_RECEIVED
  DESTROYED
}

IObservable <|.. Module
IObserver <|.. CommandCenter
Module ..> ModuleEvent
ModuleEvent --> ModuleEventType
CommandCenter ..> ModuleEvent


class CommandCenter {
  - station: Station
  - proxy: EnvironmentProxy
  - totalDamage: int
  - destroyedModuleIds: Set<Integer>
  - pendingRemoval: List<Module>
  - logger: ILogger
  + setLogger(logger): void
  + reportAlert(message): void
  + add(module): void
  + remove(module): void
  + setEnvironment(environment): void
  + applyEnvironment(tick): void
  + consumeEnergyForTick(): void
  + flushDestroyed(): void
  + printStats(): void
  + interact(object, module): void
  + transferEnergy(source, target, amount): void
  + conductResearch(module, bonus): boolean
  + repairModule(module, amount): boolean
  + getOxygenLevel(): int
  + getSafetyLevel(): int
  + getSafetyStatus(): String
  + onModuleEvent(event): void
}

CommandCenter --> Station
CommandCenter --> EnvironmentProxy
CommandCenter ..> ExternalObject


interface Environment {
  + getName(): String
  + getConsumptionMultiplier(module): double
  + allows(module, action): boolean
  + applyEffect(module, tick): void
}

class EnvironmentProxy {
  - environment: Environment
  + getName(): String
  + getConsumptionMultiplier(module): double
  + allows(module, action): boolean
  + applyEffect(module, tick): void
}

class EarthOrbit
class DeepSpace
class AsteroidField

enum EnvironmentAction {
  APPLY_EFFECT
  RESEARCH
  ENERGY_TRANSFER
  REPAIR
}

Environment <|.. EnvironmentProxy
Environment <|.. EarthOrbit
Environment <|.. DeepSpace
Environment <|.. AsteroidField

EnvironmentProxy o-- Environment
EnvironmentProxy ..> EnvironmentAction


interface InteractionStrategy {
  + apply(module): void
}

class InteractionStrategies {
  + {static} forModule(module, strength): InteractionStrategy
}

class ResidentialStrategy {
  - strength: int
}
class EnergyStrategy {
  - strength: int
}
class ResearchStrategy {
  - strength: int
}

InteractionStrategy <|.. ResidentialStrategy
InteractionStrategy <|.. EnergyStrategy
InteractionStrategy <|.. ResearchStrategy

InteractionStrategies ..> InteractionStrategy
DeepSpace ..> InteractionStrategies
AsteroidField ..> InteractionStrategies
SolarStorm ..> InteractionStrategies


abstract class ExternalObject {
  - strength: int
  + interact(center, module): void
}

class CargoContainer
class MeteorShower
class SolarStorm
class SpaceAnomaly

ExternalObject <|-- CargoContainer
ExternalObject <|-- MeteorShower
ExternalObject <|-- SolarStorm
ExternalObject <|-- SpaceAnomaly

ExternalObject ..> CommandCenter

interface StationMediator {
    + findModule(index): Module
    + activateModule(index): void
    + deactivateModule(index): void
    + moveModule(from, to): void
    + repairModule(index, amount): boolean
    + distributeEnergy(index, percent): boolean
    + transferEnergy(from, to, amount): void
    + requestEnergy(index, amount): boolean
    + conductResearch(index, bonus): boolean
    + buildModule(type, name): Module
    + getModules(): List<Module>
    + getStatus(index): String
    + getDamageNotifications(): int
}

class DefaultStationMediator {
    - station: Station
    - commandCenter: CommandCenter
    - moduleFactory: ModuleFactory
    - logger: ILogger
    - damageNotifications: int
    + onModuleEvent(event): void
    - supplyEnergy(target, amount): boolean
}

IObserver <|-- StationMediator
StationMediator <|.. DefaultStationMediator
DefaultStationMediator --> Station
DefaultStationMediator --> CommandCenter
DefaultStationMediator --> ModuleFactory
Module ..> DefaultStationMediator : события (Observer)

interface Command {
    + execute(): void
}

interface CommandReceiver {
    + activateModule(index): void
    + deactivateModule(index): void
    + moveModule(from, to): void
    + repairModule(index, amount): boolean
    + damageModule(index, amount): void
    + distributeEnergy(index, percent): boolean
    + startResearch(index, bonus): boolean
    + buildModule(type, name): Module
    + getStatus(index): String
    + setLogger(type, filePath): void
    + setFormat(format): void
}

class StationFacade {
    - mediator: StationMediator
    - chain: Handler
    - logger_: ILogger
    - loggingProxy: LoggingProxy
    + processInput(input): void
    + requestEnergy(index, amount): boolean
    + setLogger(type, filePath): void
    + setFormat(format): void
}

StationFacade ..|> CommandReceiver
StationFacade --> StationMediator
StationFacade --> Handler : первое звено цепочки
Handler ..> Command : создаёт
CommandReceiver <.. Handler : передаёт в команды

class ActivateModuleCommand
class DeactivateModuleCommand
class MoveModuleCommand
class RepairModuleCommand
class DistributeEnergyCommand
class StartResearchCommand
class BuildModuleCommand
class StatusCommand
class DamageCommand
class SetLoggerCommand
class SetFormatCommand
class SaveStationCommand
class LoadStationCommand

Command <|.. ActivateModuleCommand
Command <|.. DeactivateModuleCommand
Command <|.. MoveModuleCommand
Command <|.. RepairModuleCommand
Command <|.. DistributeEnergyCommand
Command <|.. StartResearchCommand
Command <|.. BuildModuleCommand
Command <|.. StatusCommand
Command <|.. DamageCommand
Command <|.. SetLoggerCommand
Command <|.. SetFormatCommand
Command <|.. SaveStationCommand
Command <|.. LoadStationCommand

CommandReceiver <.. ActivateModuleCommand
CommandReceiver <.. DeactivateModuleCommand
CommandReceiver <.. MoveModuleCommand
CommandReceiver <.. RepairModuleCommand
CommandReceiver <.. DistributeEnergyCommand
CommandReceiver <.. StartResearchCommand
CommandReceiver <.. BuildModuleCommand
CommandReceiver <.. StatusCommand
CommandReceiver <.. DamageCommand
CommandReceiver <.. SetLoggerCommand
CommandReceiver <.. SetFormatCommand
SaveStationCommand ..> StationSaver
LoadStationCommand ..> StationLoader
LoadStationCommand ..> Station

abstract class Handler {
    # next: Handler
    + handle(input): Command
    # passToNext(input): Command
    + setNext(next): Handler
}

class ActivateHandler
class DeactivateHandler
class MoveHandler
class RepairHandler
class DamageHandler
class EnergyHandler
class ResearchHandler
class BuildHandler
class StatusHandler
class ListModulesHandler
class SetLoggerHandler
class SetFormatHandler
class HelpHandler
class SaveStationHandler
class LoadStationHandler

Handler <|-- ActivateHandler
Handler <|-- DeactivateHandler
Handler <|-- MoveHandler
Handler <|-- RepairHandler
Handler <|-- EnergyHandler
Handler <|-- ResearchHandler
Handler <|-- BuildHandler
Handler <|-- StatusHandler
Handler <|-- ListModulesHandler
Handler <|-- SetLoggerHandler
Handler <|-- SetFormatHandler
Handler <|-- DamageHandler
Handler <|-- HelpHandler
Handler <|-- SaveStationHandler
Handler <|-- LoadStationHandler

Handler --> Handler : next


' --- Сохранение и восстановление состояния (Memento) ---

class StationMemento {
  - modulesData: List<ModuleData>
  - resourcesData: ResourcesData
  - stateData: StationStateData
  - activeEventsData: List<ActiveEventData>
  - environmentData: EnvironmentData
  - version: int
  - checksum: String
}

class ModuleData
class ResourcesData
class StationStateData
class ActiveEventData
class EnvironmentData

Station ..> StationMemento : создаёт и восстанавливает
StationMemento *-- ModuleData
StationMemento *-- ResourcesData
StationMemento *-- StationStateData
StationMemento *-- ActiveEventData
StationMemento o-- EnvironmentData
Module ..> ModuleData : restoreFromData(data)

class StationSaver {
  + save(station, filename): void
}

class StationLoader {
  + load(filename): StationMemento
}

class FileValidator {
  - {static} SIGNATURE: String
  - {static} SUPPORTED_VERSION: int
  + {static} validateSignature(signature): boolean
  + {static} validateVersion(version): boolean
  + {static} validateChecksum(data, checksum): boolean
  + {static} validate(filename): boolean
}

class StationSerializer {
  + {static} serialize(memento): String
  + {static} deserialize(json): StationMemento
}

class JsonParser {
  + parse(json): Object
}

StationSaver ..> Station : получает состояние
StationSaver ..> StationSerializer
StationLoader ..> FileValidator
StationLoader ..> StationSerializer
StationSerializer ..> JsonParser
FileValidator ..> StationSerializer
StationFacade ..> StationSaver
StationFacade ..> StationLoader
StationFacade ..> FileValidator
StationFacade ..> LoggingProxy : журналирует SAVE / LOAD

class LogEvent {
  - timestamp: LocalDateTime
  - level: String
  - source: String
  - message: String
  + {static} getCurrentTimestamp(): String
}

interface ILogFormatter {
  + format(event): String
}

interface ILogger {
  + log(event): void
  + logFormatted(message): void
  + setFormatter(formatter): void
}

class Logger {
  - formatter: ILogFormatter
  # write(message): void
}

class ConsoleLogger
class FileLogger {
  - filePath: Path
}
class NullLogger

class LoggingProxy {
  - currentLogger_: ILogger
  - formatter_: ILogFormatter
  + setLogger(logger): void
  + setLoggerFromString(type): void
  + setFormatterFromString(type): void
}

class TextFormatter
class JsonFormatter
class CsvFormatter

class FormatterFactory {
  + {static} createFormatter(type): ILogFormatter
}

ILogger <|.. Logger
ILogger <|.. NullLogger
ILogger <|.. LoggingProxy
Logger <|-- ConsoleLogger
Logger <|-- FileLogger

ILogFormatter <|.. TextFormatter
ILogFormatter <|.. JsonFormatter
ILogFormatter <|.. CsvFormatter

LoggingProxy o-- ILogger : currentLogger_
LoggingProxy o-- ILogFormatter : formatter_
LoggingProxy ..> FormatterFactory
FormatterFactory ..> ILogFormatter
ILogger ..> LogEvent
ILogFormatter ..> LogEvent

Module o-- ILogger
Station o-- ILogger
CommandCenter o-- ILogger
DefaultStationMediator o-- ILogger
StationFacade o-- ILogger
StationFacade --> LoggingProxy : переключает логгер и формат

@enduml
```

