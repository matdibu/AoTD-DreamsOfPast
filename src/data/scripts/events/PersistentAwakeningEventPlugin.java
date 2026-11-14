package data.scripts.events;

import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.campaign.econ.MarketAPI;

public class PersistentAwakeningEventPlugin extends AwakeningEventPlugin {
    protected SectorEntityToken sourceEntity;

    public PersistentAwakeningEventPlugin(MarketAPI market, AwakeningType type, SectorEntityToken sourceEntity) {
        super(market, type);
        this.sourceEntity = sourceEntity;
    }

    @Override
    public void advance(float amount) {
        super.advance(amount);
        if (!finishedAwakening || sourceEntity == null || sourceEntity.isExpired()) return;

        sourceEntity.getMemoryWithoutUpdate().set("$depleted", true);
        sourceEntity.getMemoryWithoutUpdate().unset("$reawakening");
        sourceEntity = null;
    }
}
