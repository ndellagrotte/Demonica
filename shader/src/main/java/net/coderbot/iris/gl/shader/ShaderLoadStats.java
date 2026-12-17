package net.coderbot.iris.gl.shader;

import net.coderbot.iris.Iris;
import net.coderbot.iris.gui.ShaderLoadingScreen;

import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.locks.LockSupport;

/**
 * Where a pipeline's load time goes, on the render thread: waiting for GLSL transforms and compiling programs. Both
 * are also where the loading screen gets redrawn.
 */
public final class ShaderLoadStats {
    private static long transformWaitNs;
    private static long compileNs;
    private static int programs;

    private ShaderLoadStats() {
    }

    public static void reset() {
        transformWaitNs = 0;
        compileNs = 0;
        programs = 0;
    }

    /** {@link CompletableFuture#join()}, keeping the loading screen alive while the transform runs. */
    public static <T> T join(CompletableFuture<T> transform) {
        final long start = System.nanoTime();
        while (!transform.isDone()) {
            ShaderLoadingScreen.pump();
            LockSupport.parkNanos(2_000_000L);
        }
        transformWaitNs += System.nanoTime() - start;
        return transform.join();
    }

    public static void addProgram(long ns) {
        compileNs += ns;
        programs++;
    }

    public static void log(int loadId, String packName) {
        Iris.logger.info("[Load #{}] Shader programs for '{}': waited {} ms for GLSL transforms, {} programs compiled+linked in {} ms",
            loadId, packName, ms(transformWaitNs), programs, ms(compileNs));
    }

    private static String ms(long ns) {
        return String.format(Locale.ROOT, "%.1f", ns / 1_000_000.0);
    }
}