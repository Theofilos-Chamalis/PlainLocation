// Modified for Plain Location by Theofilos Chamalis. See NOTICE and LICENSE.
package io.github.theofiloschamalis.plainlocation.helper;

import androidx.annotation.NonNull;

import io.github.theofiloschamalis.plainlocation.helper.logging.DefaultLogger;
import io.github.theofiloschamalis.plainlocation.helper.logging.Logger;

public final class LogUtils {

    // Class names are useless as tags once R8 has renamed or inlined them.
    private static final String TAG = "PlainLocation";

    private static boolean isEnabled = false;

    private static Logger activeLogger = new DefaultLogger();

    private LogUtils() {
        // No instance
    }

    public static void enable(boolean isEnabled) {
        LogUtils.isEnabled = isEnabled;
    }

    public static void setLogger(@NonNull Logger logger) {
        activeLogger = logger;
    }

    public static void logD(String message) {
        if (isEnabled) activeLogger.logD(TAG, message);
    }

    public static void logE(String message) {
        if (isEnabled) activeLogger.logE(TAG, message);
    }

    public static void logI(String message) {
        if (isEnabled) activeLogger.logI(TAG, message);
    }

    public static void logV(String message) {
        if (isEnabled) activeLogger.logV(TAG, message);
    }

    public static void logW(String message) {
        if (isEnabled) activeLogger.logW(TAG, message);
    }
}
