package breakyourships.ui;

import breakyourships.utils.UIUtils;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.BaseCustomUIPanelPlugin;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.ui.*;
import com.fs.starfarer.api.util.Misc;
import org.apache.log4j.Logger;
import org.lwjgl.input.Keyboard;

public class DModPickerButton extends BaseCustomUIPanelPlugin {
    public static final Logger log = Global.getLogger(DModPickerButton.class);
    private final CustomPanelAPI mainPanel;
    private final ShipAPI ship;

    public DModPickerButton(ShipAPI ship) {
        this.ship = ship;
        this.mainPanel = Global.getSettings().createCustom(190f, 25f, this);
        TooltipMakerAPI mainElem = this.mainPanel.createUIElement(190f, 25f, false);
        mainElem.setButtonFontOrbitron20();
        ButtonAPI button = mainElem.addButton("Modify d-mods", ship, Misc.getBasePlayerColor(), Misc.getDarkPlayerColor(), Alignment.MID, CutStyle.BL_TR, 190f, 25f, 0f);
        button.setShortcut(Keyboard.KEY_G, true);
        this.mainPanel.addUIElement(mainElem).setXAlignOffset(-5f);
    }

    @Override
    public void buttonPressed(Object buttonId) {
        if (buttonId instanceof ShipAPI) {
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
            UIComponentAPI component = new DModPickerUI(this.ship, coreUI, refitUI).getMainPanel();
            coreUI.addComponent(component).inTL(refitUI.getX() - 3f, 9f);
        }
    }

    public CustomPanelAPI getMainPanel() {
        return this.mainPanel;
    }
}
