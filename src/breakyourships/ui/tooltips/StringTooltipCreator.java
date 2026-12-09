package breakyourships.ui.tooltips;

import com.fs.starfarer.api.ui.BaseTooltipCreator;
import com.fs.starfarer.api.ui.TooltipMakerAPI;

public class StringTooltipCreator extends BaseTooltipCreator {
    private final String text;
    private float width = 300f;

    public StringTooltipCreator(String text) {
        this.text = text;
    }

    public StringTooltipCreator(String text, float width) {
        this.text = text;
        this.width = width;
    }

    @Override
    public float getTooltipWidth(Object tooltipParam) {
        return this.width;
    }

    @Override
    public void createTooltip(TooltipMakerAPI tooltip, boolean expanded, Object tooltipParam) {
        tooltip.addPara(this.text, 0f);
    }
}
