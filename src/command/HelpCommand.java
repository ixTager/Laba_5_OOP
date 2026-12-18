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
        System.out.println("help - Show available commands");
    }
}
