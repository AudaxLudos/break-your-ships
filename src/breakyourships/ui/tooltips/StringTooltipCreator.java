package breakyourships.ui.tooltips;

import com.fs.starfarer.api.ui.BaseTooltipCreator;
import com.fs.starfarer.api.ui.TooltipMakerAPI;

public class StringTooltipCreator extends BaseTooltipCreator {
    private final String text;

    public StringTooltipCreator(String text) {
        this.text = text;
    }

    @Override
    public float getTooltipWidth(Object tooltipParam) {
        return 300f;
    }

    @Override
    public void createTooltip(TooltipMakerAPI tooltip, boolean expanded, Object tooltipParam) {
        tooltip.addPara(this.text, 0f);
    }
}
