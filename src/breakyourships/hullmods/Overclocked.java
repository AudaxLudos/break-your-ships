package breakyourships.hullmods;

import breakyourships.ui.SModRaiseLimitUI;
import com.fs.starfarer.api.combat.BaseHullMod;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.impl.campaign.ids.Stats;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import com.fs.starfarer.api.util.Misc;

import java.awt.*;

public class Overclocked extends BaseHullMod {
    @Override
    public void applyEffectsBeforeShipCreation(ShipAPI.HullSize hullSize, MutableShipStatsAPI stats, String id) {
        stats.getDynamic().getMod(Stats.MAX_PERMANENT_HULLMODS_MOD).modifyFlat(id, SModRaiseLimitUI.getMaxSModLimit(stats.getFleetMember()));
    }

    @Override
    public void addPostDescriptionSection(TooltipMakerAPI tooltip, ShipAPI.HullSize hullSize, ShipAPI ship, float width, boolean isForModSpec) {
        float pad = 3f;
        float oPad = 10f;
        Color good = Misc.getPositiveHighlightColor();
        Color b = Misc.getHighlightColor();

        tooltip.setBulletedListMode(" - ");
        tooltip.addPara("Increases the ship's maximum s-mod limit by %s", oPad, good, SModRaiseLimitUI.getMaxSModLimit(ship.getFleetMember()) + "");
        tooltip.addPara("A maximum of %s hullmods can be s-modded", pad, b, Misc.getMaxPermanentMods(ship) + "");
        tooltip.setBulletedListMode(null);
    }
}
