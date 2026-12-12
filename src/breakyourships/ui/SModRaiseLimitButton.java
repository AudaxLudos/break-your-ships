package breakyourships.ui;

import breakyourships.ui.tooltips.StringTooltipCreator;
import breakyourships.utils.UIUtils;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.BaseCustomUIPanelPlugin;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.ui.*;
import com.fs.starfarer.api.util.Misc;
import org.apache.log4j.Logger;
import org.lwjgl.input.Keyboard;

public class SModRaiseLimitButton extends BaseCustomUIPanelPlugin {
    public static final Logger log = Global.getLogger(DModPickerButton.class);
    private final CustomPanelAPI mainPanel;

    public SModRaiseLimitButton(ShipAPI ship) {
        this.mainPanel = Global.getSettings().createCustom(190f, 25f, this);
        TooltipMakerAPI mainElem = this.mainPanel.createUIElement(190f, 25f, false);
        mainElem.setButtonFontOrbitron20();
        ButtonAPI button = mainElem.addButton("Raise s-mod limit", ship, Misc.getStoryOptionColor(), Misc.getStoryDarkColor(), Alignment.MID, CutStyle.BL_TR, 190f, 25f, 0f);
        button.setShortcut(Keyboard.KEY_R, false);
        button.setEnabled(SModRaiseLimitUI.canAffordStoryPointsCost(ship.getVariant()));
        if (!button.isEnabled()) {
            mainElem.addTooltipTo(new StringTooltipCreator("Not enough story points to increase s-mod limit.", 400f, true), button, TooltipMakerAPI.TooltipLocation.ABOVE);
        }
        this.mainPanel.addUIElement(mainElem).setXAlignOffset(-5f);
    }

    @Override
    public void buttonPressed(Object buttonId) {
        if (buttonId instanceof ShipAPI ship) {
            UIPanelAPI coreUI = UIUtils.getCoreUI();
            if (coreUI == null) {
                log.error("Failed to show d-mod picker menu");
                return;
            }
            UIPanelAPI refitUI = UIUtils.getRefitUI();
            if (refitUI == null) {
                log.error("Failed to show d-mod picker menu");
                return;
            }
            UIComponentAPI component = new SModRaiseLimitUI(ship, coreUI).getMainPanel();
            coreUI.addComponent(component).inMid();
        }
    }

    public CustomPanelAPI getMainPanel() {
        return this.mainPanel;
    }
}
