package net.coderbot.iris;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Demonica: the pack is parsed again on every load, which repeated the same lines. A message is logged at INFO or WARN
 * the first time and at DEBUG while it stays identical.
 */
public final class LogOnce {
    private static final Set<String> SEEN = ConcurrentHashMap.newKeySet();

    private LogOnce() {
    }

    public static void info(String message) {
        if (SEEN.add(message)) {
            Iris.logger.info(message);
        } else {
            Iris.logger.debug(message);
        }
    }

    public static void warn(String message, Throwable cause) {
        if (SEEN.add(message)) {
            Iris.logger.warn(message);
        }
        Iris.logger.debug(message, cause);
    }
}