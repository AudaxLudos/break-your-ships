package breakyourships.ui.tooltips;

import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.impl.codex.CodexDataV2;
import com.fs.starfarer.api.loading.HullModSpecAPI;
import com.fs.starfarer.api.ui.BaseTooltipCreator;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import com.fs.starfarer.api.util.Misc;

import java.util.Objects;

public class DModTooltipCreator extends BaseTooltipCreator {
    private final HullModSpecAPI dModSpec;
    private final ShipAPI ship;

    public DModTooltipCreator(HullModSpecAPI dModSpec, ShipAPI ship) {
        this.dModSpec = dModSpec;
        this.ship = ship;
    }

    @Override
    public float getTooltipWidth(Object tooltipParam) {
        return this.dModSpec.getEffect().getTooltipWidth();
    }

    @Override
    public void createTooltip(TooltipMakerAPI tooltip, boolean expanded, Object tooltipParam) {
        tooltip.addPara(this.dModSpec.getDisplayName(), Misc.getBasePlayerColor(), 0f);
        tooltip.addSpacer(10f);
        if (!Objects.equals(this.dModSpec.getManufacturer(), "Common")) {
            tooltip.addPara(
                    "Design Type: %s",
                    0f,
                    Misc.getGrayColor(),
                    Misc.getDesignTypeColor(this.dModSpec.getManufacturer()),
                    this.dModSpec.getManufacturer()
            );
            tooltip.addSpacer(10f);
        }

        tooltip.addPara(
                this.dModSpec.getDescriptionFormat(),
                0f,
                Misc.getTextColor(),
                Misc.getHighlightColor(),
                this.dModSpec.getEffect().getDescriptionParam(0, this.ship.getHullSize(), this.ship),
                this.dModSpec.getEffect().getDescriptionParam(1, this.ship.getHullSize(), this.ship),
                this.dModSpec.getEffect().getDescriptionParam(2, this.ship.getHullSize(), this.ship),
                this.dModSpec.getEffect().getDescriptionParam(3, this.ship.getHullSize(), this.ship),
                this.dModSpec.getEffect().getDescriptionParam(4, this.ship.getHullSize(), this.ship),
                this.dModSpec.getEffect().getDescriptionParam(5, this.ship.getHullSize(), this.ship),
                this.dModSpec.getEffect().getDescriptionParam(6, this.ship.getHullSize(), this.ship),
                this.dModSpec.getEffect().getDescriptionParam(7, this.ship.getHullSize(), this.ship),
                this.dModSpec.getEffect().getDescriptionParam(8, this.ship.getHullSize(), this.ship),
                this.dModSpec.getEffect().getDescriptionParam(9, this.ship.getHullSize(), this.ship)
        );

        this.dModSpec.getEffect().addPostDescriptionSection(
                tooltip,
                this.ship.getHullSize(),
                this.ship,
                getTooltipWidth(tooltip),
                false
        );

        if (Misc.usePartsBasedDModRepairs()) {
            tooltip.addPara("This is a d-mod - usually a result of near-permanent damage suffered by the hull - and can only be removed through extensive dockyard repairs.", 10f, Misc.getGrayColor(), Misc.getNegativeHighlightColor(), "d-mod");
        } else {
            tooltip.addPara("This d-mod - a result of near-permanent damage suffered by the hull - can only be removed with a full restoration at a dockyard.", 10f, Misc.getGrayColor(), Misc.getNegativeHighlightColor(), "d-mod");
        }

        tooltip.setCodexEntryId(CodexDataV2.getHullmodEntryId(this.dModSpec.getId()));
    }
}
