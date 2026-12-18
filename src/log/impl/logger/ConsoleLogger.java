package log.impl.logger;

import log.Logger;

public class ConsoleLogger extends Logger {
    @Override
    protected void write(String message) {
        System.out.println(message);
    }
}