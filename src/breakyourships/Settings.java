package breakyourships;

import com.fs.starfarer.api.Global;
import lunalib.lunaSettings.LunaSettings;
import lunalib.lunaSettings.LunaSettingsListener;

public class Settings {
    public static final String MOD_ID = "breakyourships";
    public static boolean CAN_RAISE_SMOD_LIMITS = true;

    public static void load() {
        if (isLunaLibEnabled()) {
            LunaSettings.addSettingsListener(new BYSLunaSettingsListener());
        }
        setSettings();
    }

    public static boolean isLunaLibEnabled() {
        return Global.getSettings().getModManager().isModEnabled("lunalib");
    }

    public static void setSettings() {
        CAN_RAISE_SMOD_LIMITS = getBoolean("bys_canRaiseSModLimits");
    }

    public static boolean getBoolean(String settingId) {
        if (isLunaLibEnabled()) {
            Boolean val = LunaSettings.getBoolean(MOD_ID, settingId);
            if (val != null) {
                return val;
            }
        }
        return Global.getSettings().getBoolean(settingId);
    }

    public static class BYSLunaSettingsListener implements LunaSettingsListener {
        @Override
        public void settingsChanged(String s) {
            Settings.setSettings();
        }
    }
}
