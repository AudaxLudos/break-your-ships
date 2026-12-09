package breakyourships.ui.tooltips;

import com.fs.starfarer.api.ui.BaseTooltipCreator;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import com.fs.starfarer.api.util.Misc;
import com.fs.starfarer.campaign.ui.marketinfo.CommodityTooltipFactory;

public class DModStatusTooltipCreator extends BaseTooltipCreator {
    @Override
    public float getTooltipWidth(Object tooltipParam) {
        return 300f;
    }

    @Override
    public void createTooltip(TooltipMakerAPI tooltip, boolean expanded, Object tooltipParam) {
        tooltip.addPara("Shows whether a hullmod is installed, any special requirements pertaining to its installation or removal", 0f);

        tooltip.addCustom(CommodityTooltipFactory.o00000("graphics/ui/buttons/lock20.png", Misc.getHighlightColor(), false, "Originally installed d-mod that can be removed.", getTooltipWidth(null), 24f), 0f);
        tooltip.addCustom(CommodityTooltipFactory.o00000("graphics/ui/buttons/unlocked20.png", Misc.getHighlightColor(), false, "Originally installed d-mod that can be reinstalled.", getTooltipWidth(null), 24f), 0f);
        tooltip.addCustom(CommodityTooltipFactory.o00000("graphics/ui/buttons/lock20.png", Misc.getBasePlayerColor(), false, "Added d-mod that can be removed.", getTooltipWidth(null), 24f), 0f);
        tooltip.addCustom(CommodityTooltipFactory.o00000("graphics/ui/buttons/unlocked20.png", Misc.getBasePlayerColor(), false, "Available d-mod that can be installed.", getTooltipWidth(null), 24f), 0f);
        tooltip.addCustom(CommodityTooltipFactory.o00000("graphics/ui/buttons/lock20.png", Misc.getNegativeHighlightColor(), false, "A d-mod that cannot be removed.", getTooltipWidth(null), 24f), 0f);
        tooltip.addCustom(CommodityTooltipFactory.o00000("graphics/ui/buttons/unlocked20.png", Misc.getNegativeHighlightColor(), false, "A d-mod that cannot be installed.", getTooltipWidth(null), 24f), 0f);
    }
}
