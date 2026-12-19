package foodc.econ;

import com.fs.starfarer.api.impl.campaign.econ.impl.BaseIndustry;

/**
 * The parts of a colony that actually eat: street kitchens, company canteens,
 * officers' messes and the shops that supply them. Keeps a standing demand for
 * the sector's specialty foods so the Central Kitchens have somewhere to sell.
 *
 * Added automatically to eligible colonies by FoodcMarketInstaller. Tagged
 * as a structure so it does not use up an industry slot.
 */
public class ConsumerMarket extends BaseIndustry {

    public static final String ID = "foodc_consumer_market";

    /** Stability granted while all five foods are available. */
    public static final float STABILITY_BONUS_WITH_LOBSTER = 2f;
    /** Stability granted while only the everyday foods are available. */
    public static final float STABILITY_BONUS_BASE = 1f;

    @Override
    public void apply() {
        super.apply(true);

        if (!isFunctional()) {
            demand.clear();
            market.getStability().unmodifyFlat(getModId(1));
            return;
        }

        int qty = demandFor(market.getSize());
        for (String food : FoodcFoods.MARKET_FOODS) {
            demand(food, qty);
        }
        updateStability();
    }

    @Override
    public void unapply() {
        super.unapply();
        if (market != null) {
            market.getStability().unmodifyFlat(getModId(1));
        }
    }

    private boolean stocked(String food) {
        // Even a colony with zero effective demand must have the food to earn stability.
        int required = Math.max(1, getDemand(food).getQuantity().getModifiedInt());
        return FoodcFoods.available(market, food) >= required;
    }

    private void updateStability() {
        for (String staple : FoodcFoods.STAPLES) {
            if (!stocked(staple)) {
                market.getStability().unmodifyFlat(getModId(1));
                return;
            }
        }

        boolean lobster = stocked(FoodcFoods.TRITACH_LOBSTER);
        market.getStability().modifyFlat(getModId(1),
                lobster ? STABILITY_BONUS_WITH_LOBSTER : STABILITY_BONUS_BASE,
                lobster ? "Consumer market demand met, lobster included" : "Consumer market demand met");
    }

    private static int demandFor(int size) {
        // The old 1.5 at size 4 displayed two icons but counted as one for stability.
        return size <= 3 ? 1 : Math.max(2, size - 3);
    }

    @Override
    public boolean canShutDown() {
        return false;
    }

    @Override
    public boolean showShutDown() {
        return false;
    }

    @Override
    public boolean isAvailableToBuild() {
        return false;
    }

    @Override
    public boolean showWhenUnavailable() {
        return false;
    }
}
