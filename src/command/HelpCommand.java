package command;

public class HelpCommand implements Command {

    @Override
    public void execute() {
        System.out.println("Available commands:");
        System.out.println("activate <index> - Activate module");
        System.out.println("deactivate <index> - Deactivate module");
        System.out.println("move <fromIndex> <toIndex> - Move module");
        System.out.println("repair <index> - Repair module");
        System.out.println("energy <index> <percent> - Give module <percent>% of its capacity from station reserve");
        System.out.println("research <index> - Start research");
        System.out.println("build <type> <name> - Build module (crew | solar | biology)");
        System.out.println("status [index] - Show status of the station or of one module");
        System.out.println("save <file> - Save station state to a file");
        System.out.println("load <file> - Load station state from a file (replaces current state)");
        System.out.println("trigger event <type> [strength] [duration] [moduleIndex] - Trigger an external event"
                + " (solar_storm | meteor_shower | cargo_container | space_anomaly)");
        System.out.println("help - Show available commands");
    }
}
