package foodc.econ;

import java.util.ArrayList;
import java.util.List;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.MutableStat;
import com.fs.starfarer.api.impl.campaign.econ.impl.BaseIndustry;
import com.fs.starfarer.api.impl.campaign.ids.Commodities;
import com.fs.starfarer.api.impl.campaign.ids.Conditions;
import com.fs.starfarer.api.util.Pair;

/**
 * Keeps its original specialty after a change of ownership. Production is
 * limited by the ingredient with the lowest fraction of demand supplied.
 *
 * Tagged as a structure in industries.csv, so it does not use up one of a
 * colony's industry slots.
 */
public class CentralKitchen extends BaseIndustry {

    public static final String ID = "foodc_central_kitchen";

    /** Output is divided by this before it hits the market. */
    public static final float OUTPUT_DIVISOR = 1.5f;

    /**
     * Fixed the first time the industry is applied, then carried in the save:
     * a captured market keeps making what its kitchen was built to make, no
     * matter who owns it afterwards.
     */
    private String specialtyId;

    @Override
    public void apply() {
        super.apply(true);

        int size = market.getSize();
        if (specialtyId == null) {
            specialtyId = FoodcFoods.getSpecialty(market.getFactionId());
        }
        String specialty = specialtyId;
        int mult = Math.max(1, size / 2); // size 4-5 -> x2, 6-7 -> x3, 8-9 -> x4

        // output
        float raw = size - 1;
        if (market.hasCondition(Conditions.FARMLAND_RICH)
                || market.hasCondition(Conditions.FARMLAND_BOUNTIFUL)) {
            raw += 1;
        }
        float divisor = OUTPUT_DIVISOR;
        if (FoodcFoods.TRITACH_LOBSTER.equals(specialty)) {
            divisor *= 1.2f; // the blue lobster dish is scarcer than the rest
        }
        supply(specialty, Math.max(1, Math.round(raw / divisor)) * mult);

        // production inputs, scaled the same way as the output
        List<String> inputs = getInputs(specialty);
        // A 0.1 save may retain imports owned by the kitchen. Leave other modifiers
        // alone and never remove the artisanal food in the lobster recipe.
        for (String food : FoodcFoods.MARKET_FOODS) {
            if (!inputs.contains(food) && demand.containsKey(food)) {
                getDemand(food).getQuantity().unmodifyFlat(getModId(0));
            }
        }
        for (String commodityId : inputs) {
            demand(commodityId, getInputAmount(commodityId, size) * mult);
        }

        if (!isFunctional()) {
            supply.clear();
            return;
        }
        applyIngredientLimit(specialty, inputs);
    }

    private void applyIngredientLimit(String specialty, List<String> inputs) {
        MutableStat output = getSupply(specialty).getQuantity();
        // Measure full capacity including bonuses, without the last tick's shortage.
        output.unmodifyFlat(getModId(1));
        if (Global.CODEX_TOOLTIP_MODE) return;

        int capacity = Math.max(0, output.getModifiedInt());
        Pair<String, Integer> loss = new Pair<String, Integer>();
        loss.two = 0;
        for (String id : inputs) {
            int required = getDemand(id).getQuantity().getModifiedInt();
            if (required <= 0) continue;
            int available = FoodcFoods.available(market, id);
            if (available >= required) continue;

            // Floor once in whole units. Always compare against full capacity,
            // so two half-supplied ingredients still allow half production.
            int supported = (int) ((long) capacity * available / required);
            int missing = capacity - supported;
            if (missing > loss.two) {
                loss.one = id;
                loss.two = missing;
            }
        }
        if (loss.two > 0) applyDeficitToProduction(1, loss, specialty);
    }

    private static List<String> getInputs(String specialty) {
        List<String> ids = new ArrayList<String>();

        if (FoodcFoods.HEGEMONY_HOTPOT.equals(specialty)
                || FoodcFoods.SPICE_STEW.equals(specialty)) {
            ids.add(Commodities.FOOD);
            ids.add(Commodities.ORGANICS);
            ids.add(Commodities.DOMESTIC_GOODS);
        } else if (FoodcFoods.ARTISANAL.equals(specialty)) {
            ids.add(Commodities.DOMESTIC_GOODS);
            ids.add(Commodities.ORGANICS);
        } else if (FoodcFoods.TRITACH_LOBSTER.equals(specialty)) {
            ids.add(Commodities.LOBSTER);
            ids.add(FoodcFoods.ARTISANAL);
            ids.add(Commodities.LUXURY_GOODS);
        } else if (FoodcFoods.PIRATE_MIX.equals(specialty)) {
            ids.add(Commodities.FOOD);
            ids.add(Commodities.ORGANICS);
        }

        return ids;
    }

    private static int getInputAmount(String commodityId, int size) {
        if (Commodities.FOOD.equals(commodityId) || Commodities.ORGANICS.equals(commodityId)) {
            return Math.max(1, Math.round((size - 2) / 2f));
        }
        if (Commodities.DOMESTIC_GOODS.equals(commodityId)
                || Commodities.LUXURY_GOODS.equals(commodityId)) {
            return Math.max(1, (size - 4) / 2);
        }
        // lobster and artisanal food: small quantities of expensive ingredients
        return Math.max(1, (size - 5) / 2);
    }

    @Override
    public boolean isAvailableToBuild() {
        return super.isAvailableToBuild();
    }

    @Override
    public String getUnavailableReason() {
        return super.getUnavailableReason();
    }

    @Override
    protected boolean canImproveToIncreaseProduction() {
        return true;
    }
}
