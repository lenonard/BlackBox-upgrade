package top.niunaijun.blackbox.core.system.user;

import top.niunaijun.blackbox.app.BActivityThread;
import top.niunaijun.blackbox.fake.frameworks.BUserManager;

/**
 * Explicit, package-scoped local QA fixture. Does not read or modify hardware IDs.
 * A missing profile reports no identifier rather than a bogus host-wide MD5.
 */
public final class TestIdentity {
    private TestIdentity() {}

    private static String get(int index) {
        if (BActivityThread.getAppConfig() == null) return null;
        int userId = BActivityThread.getUserId();
        String packageName = BActivityThread.getAppPackageName();
        if (userId < 0 || packageName == null) return null;
        String[] profile = BUserManager.get().getTestIdentity(userId);
        if (profile == null || profile.length != 3 || !packageName.equals(profile[0])) return null;
        String value = profile[index];
        return value == null || value.isEmpty() ? null : value;
    }

    public static String imei() { return get(1); }

    public static String serial() {
        String value = get(2);
        return value == null ? android.os.Build.UNKNOWN : value;
    }
}
