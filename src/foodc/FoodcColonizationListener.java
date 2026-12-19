package foodc;

import com.fs.starfarer.api.campaign.PlanetAPI;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.campaign.listeners.EconomyTickListener;
import com.fs.starfarer.api.campaign.listeners.PlayerColonizationListener;

import foodc.econ.FoodcMarketInstaller;

/** Handle player founding immediately and catch later NPC settlements on economy ticks. */
public class FoodcColonizationListener implements PlayerColonizationListener, EconomyTickListener {

    @Override
    public void reportPlayerColonizedPlanet(PlanetAPI planet) {
        FoodcMarketInstaller.ensureConsumerMarket(planet.getMarket());
    }

    @Override
    public void reportPlayerAbandonedColony(MarketAPI colony) {
        // The industry goes away with the market.
    }

    @Override
    public void reportEconomyTick(int iterIndex) {
        FoodcMarketInstaller.ensureConsumerMarkets();
    }

    @Override
    public void reportEconomyMonthEnd() {
    }
}
