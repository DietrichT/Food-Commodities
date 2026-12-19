package foodc.econ;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.impl.campaign.ids.Industries;

import org.apache.log4j.Logger;

/** Seed kitchens once per campaign and repair mandatory Consumer Markets independently. */
public class FoodcMarketInstaller {

    public static final String KITCHENS_KEY = "$foodc.centralKitchensInstalled";
    // Retained for compatibility with 0.2 saves. It no longer blocks repairs.
    public static final String CONSUMERS_KEY = "$foodc.consumerMarketsInstalled";
    private static final Logger LOG = Global.getLogger(FoodcMarketInstaller.class);

    public static void installOnce() {
        MemoryAPI memory = Global.getSector().getMemoryWithoutUpdate();

        if (!memory.getBoolean(KITCHENS_KEY)) {
            int added = installKitchens();
            memory.set(KITCHENS_KEY, true);
            LOG.info("Central Kitchens installed on " + added + " markets.");
        }

        ensureConsumerMarkets();
        if (!memory.getBoolean(CONSUMERS_KEY)) {
            memory.set(CONSUMERS_KEY, true);
        }
    }

    private static int installKitchens() {
        int added = 0;
        for (MarketAPI market : Global.getSector().getEconomy().getMarketsCopy()) {
            if (market == null) continue;
            if (market.isPlanetConditionMarketOnly()) continue;
            if (market.getFaction() == null) continue;
            if (market.getFaction().isPlayerFaction()) continue;
            if (!market.hasIndustry(Industries.POPULATION)) continue;
            if (market.hasIndustry(CentralKitchen.ID)) continue;
            if (market.getSize() < 4) continue;
            if (!isFoodMarket(market)) continue;

            market.addIndustry(CentralKitchen.ID);
            added++;

            if (Global.getSettings().isDevMode()) {
                LOG.info("  kitchen -> " + market.getName()
                        + " (" + market.getFactionId() + ", size " + market.getSize() + ")");
            }
        }
        return added;
    }

    private static boolean isFoodMarket(MarketAPI market) {
        return market.hasIndustry(Industries.FARMING)
                || market.hasIndustry(Industries.AQUACULTURE)
                || market.hasIndustry(Industries.LIGHTINDUSTRY);
    }

    public static void ensureConsumerMarkets() {
        int added = 0;
        for (MarketAPI market : Global.getSector().getEconomy().getMarketsCopy()) {
            if (ensureConsumerMarket(market)) added++;
        }
        if (added > 0) LOG.info("Consumer Markets installed on " + added + " markets.");
    }

    public static boolean ensureConsumerMarket(MarketAPI market) {
        if (market == null || market.isPlanetConditionMarketOnly() || market.getSize() < 3) return false;
        if (market.hasIndustry(ConsumerMarket.ID) || !market.hasIndustry(Industries.POPULATION)) return false;
        market.addIndustry(ConsumerMarket.ID);
        return true;
    }
}
