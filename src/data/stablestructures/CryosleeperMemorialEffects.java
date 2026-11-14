package data.stablestructures;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.campaign.StarSystemAPI;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.campaign.econ.MonthlyReport;
import com.fs.starfarer.api.campaign.listeners.EconomyTickListener;
import com.fs.starfarer.api.impl.campaign.shared.SharedData;
import data.kaysaar.aotd.tot.stablestructures.AoTDStableStructureImpl;

public class CryosleeperMemorialEffects implements EconomyTickListener {
    public static final float STABILITY_BONUS = 1f;
    public static final float ACCESSIBILITY_BONUS = 0.10f;
    public static final int ARK_MONTHLY_TOURISM_INCOME = 250000;
    public static final int CRYOSLEEPER_MONTHLY_TOURISM_INCOME = 100000;

    public static int getMonthlyTourismIncome(SectorEntityToken entity) {
        if (entity == null) return 0;
        return "ark".equals(entity.getCustomEntityType())
                ? ARK_MONTHLY_TOURISM_INCOME : CRYOSLEEPER_MONTHLY_TOURISM_INCOME;
    }

    public static boolean isMemorial(SectorEntityToken entity) {
        return entity != null && !entity.isExpired() && entity.getFaction() != null
                && entity.getFaction().isPlayerFaction()
                && entity.getMemoryWithoutUpdate().getBoolean(CryosleeperStructureOptionProvider.MEMORIAL_FLAG);
    }

    public static void apply(AoTDStableStructureImpl structure) {
        if (structure == null || !structure.isFunctional()) return;
        SectorEntityToken entity = structure.getCurrentlyTiedEntity();
        if (!isMemorial(entity)) return;

        String modId = structure.getModId() + "_memorial";
        StarSystemAPI system = entity.getStarSystem();
        for (MarketAPI market : Global.getSector().getEconomy().getMarketsCopy()) {
            if (system != null && market.getStarSystem() == system) {
                market.getStability().modifyFlat(modId, STABILITY_BONUS, "Domain Memorial");
            }
            if (market.getFaction() != null && market.getFaction().isPlayerFaction()) {
                market.getAccessibilityMod().modifyFlat(modId, ACCESSIBILITY_BONUS, "Domain Memorial");
            }
        }
    }

    public static void unapply(AoTDStableStructureImpl structure) {
        if (structure == null || structure.getCurrentlyTiedEntity() == null) return;
        String modId = structure.getModId() + "_memorial";
        for (MarketAPI market : Global.getSector().getEconomy().getMarketsCopy()) {
            market.getStability().unmodifyFlat(modId);
            market.getAccessibilityMod().unmodifyFlat(modId);
        }
    }

    public static void refreshTourismReport() {
        if (Global.getSector() == null) return;
        MonthlyReport report = SharedData.getData().getCurrentReport();
        if (report == null) return;

        MonthlyReport.FDNode parent = null;
        for (StarSystemAPI system : Global.getSector().getStarSystems()) {
            for (SectorEntityToken entity : system.getAllEntities()) {
                if (!isMemorial(entity)) continue;
                if (parent == null) {
                    parent = report.getNode("aotd_domain_memorial_tourism");
                    parent.name = "Domain Memorial Tourism";
                    parent.icon = Global.getSector().getPlayerFaction().getCrest();
                }
                MonthlyReport.FDNode entry = report.getNode(parent, entity.getId());
                entry.name = entity.getName() + " - " + system.getName();
                entry.icon = entity.getCustomEntitySpec() == null
                        ? Global.getSector().getPlayerFaction().getCrest()
                        : entity.getCustomEntitySpec().getIconName();
                entry.income = getMonthlyTourismIncome(entity);
            }
        }
    }

    @Override
    public void reportEconomyTick(int iterIndex) {
        refreshTourismReport();
    }

    @Override
    public void reportEconomyMonthEnd() {
        refreshTourismReport();
    }
}
