package breakyourships.ui.tooltips;

import breakyourships.ui.plugins.ImagePlugin;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.ui.*;
import com.fs.starfarer.api.util.Misc;

import java.awt.*;

public class DModStatusTooltipCreator extends BaseTooltipCreator {
    private static final float ICON_SIZE = 24f;
    private static final float ICON_TEXT_GAP = 5f;

    @Override
    public float getTooltipWidth(Object tooltipParam) {
        return 300f;
    }

    @Override
    public void createTooltip(TooltipMakerAPI tooltip, boolean expanded, Object tooltipParam) {
        float width = getTooltipWidth(tooltipParam);
        tooltip.addPara("Shows whether a hullmod is installed, any special requirements pertaining to its installation or removal.", 0f);

        tooltip.addCustom(createIconRow("graphics/ui/buttons/lock20.png", Misc.getHighlightColor(), "Originally installed d-mod that can be removed.", width), 10f);
        tooltip.addCustom(createIconRow("graphics/ui/buttons/unlocked20.png", Misc.getHighlightColor(), "Originally installed d-mod that can be reinstalled.", width), 8f);
        tooltip.addCustom(createIconRow("graphics/ui/buttons/lock20.png", Misc.getBasePlayerColor(), "Added d-mod that can be removed.", width), 8f);
        tooltip.addCustom(createIconRow("graphics/ui/buttons/unlocked20.png", Misc.getBasePlayerColor(), "Available d-mod that can be installed.", width), 8f);
        tooltip.addCustom(createIconRow("graphics/ui/buttons/lock20.png", Misc.getNegativeHighlightColor(), "A d-mod that cannot be removed.", width), 8f);
        tooltip.addCustom(createIconRow("graphics/ui/buttons/unlocked20.png", Misc.getNegativeHighlightColor(), "A d-mod that cannot be installed.", width), 8f);
    }

    private static CustomPanelAPI createIconRow(String spritePath, Color iconColor, String text, float width) {
        float textWidth = width - ICON_SIZE - ICON_TEXT_GAP;
        CustomPanelAPI row = Global.getSettings().createCustom(width, ICON_SIZE, null);

        TooltipMakerAPI textElem = row.createUIElement(textWidth, ICON_SIZE, false);
        LabelAPI label = textElem.addPara(text, 0f);
        float rowHeight = Math.max(ICON_SIZE, label.getPosition().getHeight());
        label.getPosition().setSize(textWidth, rowHeight);
        label.setAlignment(Alignment.LMID);
        row.getPosition().setSize(width, rowHeight);

        CustomPanelAPI icon = row.createCustomPanel(ICON_SIZE, ICON_SIZE, new ImagePlugin(spritePath, iconColor));
        row.addComponent(icon).inLMid(0f);
        row.addUIElement(textElem).rightOfMid(icon, ICON_TEXT_GAP);
        return row;
    }
}
