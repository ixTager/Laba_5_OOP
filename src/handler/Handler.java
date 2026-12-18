package handler;

import command.Command;

public abstract class Handler {
    protected Handler next;

    public Handler setNext(Handler next) {
        if (next == null)
            throw new IllegalArgumentException("Next handler cannot be null");

        this.next = next;
        return next;
    }

    public abstract Command handle(String input);

    protected Command passToNext(String input) {
        if (next != null)
            return next.handle(input);

        throw new IllegalArgumentException("Unknown command: " + input);
    }
}