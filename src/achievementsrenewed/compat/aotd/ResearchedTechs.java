package achievementsrenewed.compat.aotd;

import data.kaysaar.aotd.vok.scripts.research.AoTDFactionResearchManager;
import data.kaysaar.aotd.vok.scripts.research.AoTDMainResearchManager;
import data.kaysaar.aotd.vok.scripts.research.models.ResearchOption;

import achievementsrenewed.api.AchievementScript;
import achievementsrenewed.api.AchievementSpec;

/**
 * The technologies the player has researched with AoTD - Vaults of Knowledge in this save, not counting the
 * ones known from the start. Read through its public research manager. Only this package may name AoTD
 * (checkAotdIsolated); the row naming this class needs the mod aotd_vok, so the class is made only when the
 * mod is enabled (Rule Book - Renewed's golden levels of Red Tape and Open Archives, 2026-12-07).
 */
public final class ResearchedTechs implements AchievementScript {

    @Override
    public int count(AchievementSpec spec) {
        AoTDMainResearchManager main = AoTDMainResearchManager.getInstance();
        if (main == null) return 0;
        AoTDFactionResearchManager player = main.getManagerForPlayer();
        if (player == null || player.getResearchRepoOfFaction() == null) return 0;
        int researched = 0;
        for (ResearchOption option : player.getResearchRepoOfFaction()) {
            if (option == null || !option.isResearched()) continue;
            if (option.getSpec() != null && option.getSpec().isResearched()) continue; // known from the start
            researched++;
        }
        return researched;
    }
}
