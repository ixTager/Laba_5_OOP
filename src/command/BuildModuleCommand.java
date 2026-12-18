package command;

import module.Module;

public class BuildModuleCommand implements Command {
    private final CommandReceiver commandReceiver;
    private final String category;
    private final String name;

    public BuildModuleCommand(CommandReceiver commandReceiver, String category, String name) {
        if (commandReceiver == null)
            throw new IllegalArgumentException("CommandReceiver cannot be null");
        if (category == null || category.isBlank())
            throw new IllegalArgumentException("Category cannot be blank or null");
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Name cannot be blank or null");

        this.commandReceiver = commandReceiver;
        this.category = category;
        this.name = name;
    }

    @Override
    public void execute() {
        Module built = commandReceiver.buildModule(category, name);
        System.out.println("Построен модуль ID " + built.getId()
                + " (" + built.getType() + "): " + built.getName());
    }
}
