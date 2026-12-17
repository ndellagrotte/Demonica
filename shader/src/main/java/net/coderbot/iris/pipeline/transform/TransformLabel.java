package net.coderbot.iris.pipeline.transform;

import java.util.function.Supplier;

/** Demonica: the name of the program being transformed on this thread, so each transform's log line says which. */
public final class TransformLabel {
    private static final ThreadLocal<String> CURRENT = new ThreadLocal<>();

    private TransformLabel() {
    }

    public static <T> T with(String name, Supplier<T> transform) {
        final String previous = CURRENT.get();
        CURRENT.set(name);
        try {
            return transform.get();
        } finally {
            CURRENT.set(previous);
        }
    }

    static String current() {
        final String name = CURRENT.get();
        return name != null ? name : "<unnamed>";
    }
}