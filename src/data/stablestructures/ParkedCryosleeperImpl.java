package data.stablestructures;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.FactionAPI;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.campaign.StarSystemAPI;
import com.fs.starfarer.api.campaign.econ.Industry;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import com.fs.starfarer.api.util.Misc;
import data.kaysaar.aotd.tot.stablestructures.AoTDStableStructureImpl;
import data.plugins.AodCryosleeperPLugin;

public class ParkedCryosleeperImpl extends AoTDStableStructureImpl {
    @Override
    public boolean isAvailableToBuild(StarSystemAPI systemAPI, FactionAPI factionAttemptingToBuildIt) {
        return false;
    }

    @Override
    public boolean showWhenUnavailable(StarSystemAPI systemAPI, FactionAPI factionAttemptingToBuildIt) {
        return false;
    }

    @Override
    public int getSystemStructureCapacityBonus() {
        return 1;
    }

    @Override
    public boolean canBeShutDown() {
        return false;
    }

    @Override
    public void apply() {
        CryosleeperMemorialEffects.apply(this);
    }

    @Override
    public void unapply() {
        CryosleeperMemorialEffects.unapply(this);
    }


    @Override
    public void createTooltipForEffectSection(TooltipMakerAPI tooltip, AoTDStableStructureTooltipMode mode) {
        SectorEntityToken entity = currentlyAssignedToken;
        if (entity != null && entity.getMemoryWithoutUpdate().getBoolean(CryosleeperStructureOptionProvider.MEMORIAL_FLAG)) {
            tooltip.addPara("This former cryogenic vessel is now a permanent Domain memorial.", 5f);
            new CryosleeperStructureOptionProvider().addMemorialEffects(tooltip, entity, 5f);
            return;
        }
        if (entity != null && entity.getMemoryWithoutUpdate().getBoolean("$depleted")) {
            tooltip.addPara("All cryogenic passenger reserves have been exhausted. The empty vessel may be preserved as a memorial or dismantled for materials.",
                    5f);
            return;
        }
        int targetSize = (int) AodCryosleeperPLugin.sizeCryosleeper;
        tooltip.addPara(
                "Enables a Cryorevival Facility at its host colony, supporting population growth past size 6 " +
                        "and toward size %s.",
                5f, Misc.getHighlightColor(), String.valueOf(targetSize)
        );

        if (entity == null || entity.isExpired()) {
            tooltip.addPara("Status: %s", 5f, Misc.getNegativeHighlightColor(), "Cryosleeper no longer present");
            return;
        }

        MemoryAPI memory = entity.getMemoryWithoutUpdate();
        if (memory.getBoolean("$depleted")) {
            tooltip.addPara("Status: %s", 5f, Misc.getNegativeHighlightColor(), "Cryogenic passenger reserves depleted");
            return;
        }
        if (memory.getBoolean("$reawakening")) {
            tooltip.addPara("Status: %s", 5f, Misc.getPositiveHighlightColor(), "Re-awakening process underway");
            return;
        }
        if (memory.getBoolean("$inTransit") || memory.getBoolean("$deploying")) {
            tooltip.addPara("Status: %s", 5f, Misc.getNegativeHighlightColor(), "In transit - colony growth support unavailable");
            return;
        }
        if (memory.getBoolean("$hasDefenders") && !memory.getBoolean("$defenderFleetDefeated")) {
            tooltip.addPara("Status: %s", 5f, Misc.getNegativeHighlightColor(), "Automated defenses active - guardian fleet must be defeated");
            return;
        }

        MarketAPI host = entity.getMarket();
        if (host == null || !host.hasCondition("cryo_in_system")) {
            StarSystemAPI system = entity.getStarSystem();
            if (system != null) {
                for (MarketAPI market : Global.getSector().getEconomy().getMarkets(system)) {
                    if (market.hasCondition("cryo_in_system")) {
                        host = market;
                        break;
                    }
                }
            }
        }

        if (host == null || !host.hasCondition("cryo_in_system")) {
            tooltip.addPara("Status: %s", 5f, Misc.getGrayColor(), "No host colony with an orbiting cryosleeper link");
            return;
        }

        Industry facility = host.getIndustry("cryorevival");
        if (facility == null) {
            tooltip.addPara("Status: %s", 5f, Misc.getPositiveHighlightColor(), "Established at " + host.getName() + " - Cryorevival Facility available");
        } else if (facility.isFunctional()) {
            tooltip.addPara("Status: %s", 5f, Misc.getPositiveHighlightColor(), "Cryorevival Facility operational at " + host.getName());
        } else {
            tooltip.addPara("Status: %s", 5f, Misc.getGrayColor(), "Cryorevival Facility at " + host.getName() + " is not yet operational");
        }
    }
}
