package achievementsrenewed.scripts;

import com.fs.starfarer.api.campaign.StarSystemAPI;

/**
 * Whether the player's fleet has really been inside a star system in this save.
 *
 * isEnteredByPlayer() is no good for that: at the start of a new game the game itself sets it on every
 * system that holds a market (CoreLifecyclePluginImpl.updateKnownPlanets), so the whole inhabited Sector
 * reads as entered before the player has moved. The last visit time is only written while the system is
 * the player's current location, and it is 0 until then. The game's clock counts from 1970 and cycle 206
 * is before that, so a set time is negative: compare with 0, never with greater than 0.
 */
final class Visited {

    private Visited() {}

    static boolean by(StarSystemAPI system) {
        return system != null && system.getLastPlayerVisitTimestamp() != 0L;
    }
}
