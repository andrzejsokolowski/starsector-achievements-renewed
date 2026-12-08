package achievementsrenewed;

import org.apache.log4j.Logger;
import org.json.JSONObject;

import com.fs.starfarer.api.Global;

import lunalib.lunaSettings.LunaSettings;

/**
 * LunaLib values, read live. A missing value falls back to the default in LunaSettings.csv. Also the list's
 * own switch between hints and exact conditions, kept in saves/common for every save.
 */
public final class Settings {

    private static final Logger LOG = Global.getLogger(Settings.class);
    private static final String KEY_EXACT = "exactConditions";

    /** The list shows exact conditions; null until read from saves/common. */
    private static Boolean showHowTo;

    private Settings() {}

    /** The list shows the exact condition of every achievement instead of its hint (its footer button). */
    public static boolean showHowTo() {
        if (showHowTo == null) showHowTo = readShowHowTo();
        return showHowTo;
    }

    /** Sets the list's hints / exact conditions switch and keeps it for every save. */
    public static void setShowHowTo(boolean on) {
        showHowTo = on;
        try {
            JSONObject root = new JSONObject();
            root.put(KEY_EXACT, on);
            Global.getSettings().writeTextFileToCommon(Ids.COMMON_VIEW, root.toString(2));
        } catch (Throwable t) {
            LOG.error("Achievements: could not save " + Ids.COMMON_VIEW, t);
        }
    }

    private static boolean readShowHowTo() {
        try {
            if (!Global.getSettings().fileExistsInCommon(Ids.COMMON_VIEW)) return false;
            String text = Global.getSettings().readTextFileFromCommon(Ids.COMMON_VIEW);
            if (text == null || text.trim().isEmpty()) return false;
            return new JSONObject(text).optBoolean(KEY_EXACT, false);
        } catch (Throwable t) {
            LOG.error("Achievements: could not read " + Ids.COMMON_VIEW + ", showing hints", t);
            return false;
        }
    }

    public static boolean showMessage() {
        return flag("acr_showMessage", true);
    }

    /** The "Wipe all progress" switch is on (see {@link WipeSwitch}). */
    public static boolean wipeRequested() {
        return flag(WipeSwitch.KEY, false);
    }

    /** Key code of the hotkey that opens the list; 0 or less when there is none. */
    public static int hotkey() {
        try {
            Integer value = LunaSettings.getInt(Ids.MOD_ID, "acr_hotkey");
            return value == null ? 37 : value;
        } catch (Throwable t) {
            return 37;
        }
    }

    private static boolean flag(String key, boolean fallback) {
        try {
            Boolean value = LunaSettings.getBoolean(Ids.MOD_ID, key);
            return value == null ? fallback : value;
        } catch (Throwable t) {
            return fallback;
        }
    }
}
