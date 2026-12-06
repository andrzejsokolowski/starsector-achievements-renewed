package achievementsrenewed;

import com.fs.starfarer.api.GameState;
import com.fs.starfarer.api.Global;
import lunalib.lunaSettings.LunaSettings;
import lunalib.lunaSettings.LunaSettingsListener;
import org.apache.log4j.Logger;
import org.json.JSONObject;

/**
 * The LunaLib switch "Wipe all progress" (1.1.0, ACR-17). LunaLib has no button field, so it is a switch
 * this mod acts on and turns off again. It is turned off before the wipe: if it could not be turned off,
 * the wipe would run again at every start of the game, so it is skipped and the switch stays on.
 *
 * <p>The wipe is the Reset button's: the done list in saves/common (and the copy of an unreadable one) and
 * this save's intel entries. Saves keep their own records (battles won, counts), so a save that is loaded
 * gets back what it still meets at the next check.</p>
 */
public final class WipeSwitch implements LunaSettingsListener {

    private static final Logger LOG = Global.getLogger(WipeSwitch.class);

    public static final String KEY = "acr_wipeProgress";
    /** LunaLib's file for this mod's values, in saves/common (the game adds .data). */
    private static final String LUNA_FILE = "LunaSettings/" + Ids.MOD_ID + ".json";

    /** At startup: listens for the switch, and handles one left on (LunaLib's console command skips listeners). */
    public static void register() {
        try {
            if (!LunaSettings.hasSettingsListenerOfClass(WipeSwitch.class)) {
                LunaSettings.addSettingsListener(new WipeSwitch());
            }
        } catch (Throwable t) {
            LOG.error("Achievements: could not listen to LunaLib settings; the wipe switch works at the next start only", t);
        }
        check();
    }

    @Override
    public void settingsChanged(String modId) {
        if (Ids.MOD_ID.equals(modId)) check();
    }

    private static void check() {
        if (!Settings.wipeRequested()) return;
        if (!turnOff()) {
            LOG.error("Achievements: could not turn the 'Wipe all progress' switch off, so nothing was wiped "
                    + "(it would wipe again at every start). Turn it off in the LunaLib settings.");
            return;
        }
        try {
            Tracker.reset();
            if (Global.getSettings().fileExistsInCommon(Ids.COMMON_BACKUP)) {
                Global.getSettings().deleteTextFileFromCommon(Ids.COMMON_BACKUP);
            }
            LOG.info("Achievements: all progress wiped from the LunaLib settings");
            if (Global.getCurrentState() == GameState.CAMPAIGN && Global.getSector() != null) {
                Global.getSector().getCampaignUI().addMessage("Achievements: all progress wiped.");
            }
        } catch (Throwable t) {
            LOG.error("Achievements: the wipe failed", t);
        }
    }

    /** Writes the switch as off to LunaLib's file and reloads it. True only once LunaLib reads it as off. */
    private static boolean turnOff() {
        try {
            if (!Global.getSettings().fileExistsInCommon(LUNA_FILE)) return false;
            JSONObject json = new JSONObject(Global.getSettings().readTextFileFromCommon(LUNA_FILE));
            // A file without the key was not read right; writing it back would lose the other values.
            if (!json.has(KEY)) return false;
            json.put(KEY, false);
            Global.getSettings().writeTextFileToCommon(LUNA_FILE, json.toString(3));
            LunaSettings.SettingsCreator.refresh(Ids.MOD_ID);
            return !Settings.wipeRequested();
        } catch (Throwable t) {
            LOG.error("Achievements: could not write the LunaLib settings file", t);
            return false;
        }
    }
}
