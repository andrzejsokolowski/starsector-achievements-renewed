package achievementsrenewed.scripts;

import java.util.function.Predicate;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignTerrainAPI;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.campaign.StarSystemAPI;

import achievementsrenewed.api.AchievementScript;
import achievementsrenewed.api.AchievementSpec;

/**
 * The Content Unlocking Missions rows (mod timid_cum) that no built-in word can check, by the row's id. They
 * read only what that mod leaves in the save:
 *
 * - The wrecks it places once (sector memory $CUM_generated) and marks with a $cum_*_eventRef key. A wreck
 *   is taken when no entity of its system carries the key any more: salvaging it removes it, and the mod's
 *   own salvage clears the key. The system's anchor (the entity or terrain the mod placed it at) must exist,
 *   so a sector without that spot never counts.
 * - The guarded wrecks (Ambush, Sinking the Bismar) keep their key; the mod sets $defenderFleetDefeated on
 *   the wreck when its guards lose. A guarded wreck can only be salvaged after that, so a gone wreck counts.
 * - The Abandoned Research Station in Tia. Vanilla has two entities with the id abandoned_spacedock (Tia and
 *   Kumari Kandam), so the sector-wide lookup of entity_memory can find the wrong one; the station is looked
 *   up inside Tia, as the mod itself does.
 */
public final class ContentUnlocking implements AchievementScript {

    private static final String GENERATED = "$CUM_generated";
    private static final String DEFEATED = "$defenderFleetDefeated";

    @Override
    public int count(AchievementSpec spec) {
        switch (spec.id) {
            case "acr_q_cum_cherenkov":
                return wreckTaken("Askonia", "$cum_afoc_eventRef", s -> hasNamed(s, "Askonia Fringe Listening Station"));
            case "acr_q_cum_wolf_pack":
                return wreckTaken("Valhalla", "$cum_twp_eventRef", s -> s.getEntityById("valhalla") != null);
            case "acr_q_cum_coral_nebula":
                return wreckTaken("Zagan", "$cum_cn_eventRef", s -> hasTerrain(s, 7800f, 500f));
            case "acr_q_cum_ambush":
                return guardsBeaten("Valhalla", "$cum_a_eventRef", s -> hasTerrain(s, 6000f, 250f));
            case "acr_q_cum_bismar":
                return guardsBeaten("Duzahk", "$cum_stb_eventRef", s -> s.getEntityById("duzahk2") != null);
            case "acr_q_cum_np_scan":
                return tiaStation("$cum_np_discover1");
            case "acr_q_cum_np_step2":
                return tiaStation("$cum_np_discover2");
            case "acr_q_cum_np_step3":
                return tiaStation("$cum_np_discover3");
            case "acr_q_cum_np_step4":
                return tiaStation("$cum_np_discover4");
            case "acr_q_cum_nothing_personal":
                return tiaStation("$cum_np_discover5");
            default:
                return 0;
        }
    }

    /** The system, when the mod has placed its content and the spot it used exists; else null. */
    private static StarSystemAPI placed(String systemName, Predicate<StarSystemAPI> anchor) {
        if (Global.getSector().getMemoryWithoutUpdate().get(GENERATED) == null) return null;
        StarSystemAPI system = Global.getSector().getStarSystem(systemName);
        return system != null && anchor.test(system) ? system : null;
    }

    /** 1 once the wreck marked with this key is gone or no longer marked. */
    private static int wreckTaken(String systemName, String key, Predicate<StarSystemAPI> anchor) {
        StarSystemAPI system = placed(systemName, anchor);
        if (system == null) return 0;
        return marked(system, key) == null ? 1 : 0;
    }

    /** 1 once the guards of the wreck marked with this key are beaten, or the wreck is gone. */
    private static int guardsBeaten(String systemName, String key, Predicate<StarSystemAPI> anchor) {
        StarSystemAPI system = placed(systemName, anchor);
        if (system == null) return 0;
        SectorEntityToken wreck = marked(system, key);
        if (wreck == null) return 1;
        return wreck.getMemoryWithoutUpdate().getBoolean(DEFEATED) ? 1 : 0;
    }

    /** The entity of the system whose memory holds this key as true, or null. */
    private static SectorEntityToken marked(StarSystemAPI system, String key) {
        for (SectorEntityToken entity : system.getAllEntities()) {
            if (entity.getMemoryWithoutUpdate().getBoolean(key)) return entity;
        }
        return null;
    }

    /** The system has an entity of this name (the mod's test, without the deprecated getEntityByName). */
    private static boolean hasNamed(StarSystemAPI system, String name) {
        for (SectorEntityToken entity : system.getAllEntities()) {
            if (name.equals(entity.getName())) return true;
        }
        return false;
    }

    /** The system has a terrain on this circular orbit, the test the mod places its wreck by. */
    private static boolean hasTerrain(StarSystemAPI system, float radius, float period) {
        for (Object object : system.getEntities(CampaignTerrainAPI.class)) {
            if (!(object instanceof SectorEntityToken)) continue;
            SectorEntityToken terrain = (SectorEntityToken) object;
            if (terrain.getCircularOrbitRadius() == radius && terrain.getCircularOrbitPeriod() == period) return true;
        }
        return false;
    }

    /** 1 when the Abandoned Research Station in Tia has this key set. */
    private static int tiaStation(String key) {
        StarSystemAPI tia = Global.getSector().getStarSystem("Tia");
        SectorEntityToken station = tia == null ? null : tia.getEntityById("abandoned_spacedock");
        return station != null && station.getMemoryWithoutUpdate().getBoolean(key) ? 1 : 0;
    }
}
