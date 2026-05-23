package com.androiddoctorr.populi;

import org.slf4j.Logger;

/**
 * Centralized try/catch for scheduled work — logs once and keeps the server alive.
 */
public final class SafeExecutor {

    private SafeExecutor() {
    }

    public static void run(String phase, Logger logger, Runnable runnable) {
        try {
            runnable.run();
        } catch (Throwable t) {
            logger.error("[Populi] Uncaught error in phase `{}` — swallowing to avoid crashing the server.", phase, t);
        }
    }
}
