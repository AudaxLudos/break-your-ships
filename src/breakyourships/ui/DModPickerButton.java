package breakyourships.ui;

import breakyourships.utils.ReflectionUtils;
import breakyourships.utils.UIUtils;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.BaseCustomUIPanelPlugin;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.ui.*;
import com.fs.starfarer.api.util.Misc;
import org.lwjgl.input.Keyboard;

public class DModPickerButton extends BaseCustomUIPanelPlugin {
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
            try {
                UIPanelAPI currentTab = (UIPanelAPI) ReflectionUtils.invoke("getCurrentTab", UIUtils.getCoreUI(), new Object[]{}, null, null);
                UIPanelAPI refitPanel = (UIPanelAPI) ReflectionUtils.invoke("getRefitPanel", currentTab, new Object[]{}, null, null);
                UIPanelAPI modsPanel = (UIPanelAPI) ReflectionUtils.invoke("getModDisplay", refitPanel, new Object[]{}, null, null);
                UIPanelAPI designPanel = (UIPanelAPI) ReflectionUtils.invoke("getDesignDisplay", refitPanel, new Object[]{}, null, null);
                UIPanelAPI shipPanel = (UIPanelAPI) ReflectionUtils.invoke("getShipDisplay", refitPanel, new Object[]{}, null, null);
                UIComponentAPI component = new DModPickerPanel(this.ship, refitPanel, modsPanel, shipPanel).getMainPanel();
                refitPanel.addComponent(component);
            } catch (Exception e) {
                System.out.println("Failed to show d-mod picker menu");
            }
        }
    }

    public CustomPanelAPI getMainPanel() {
        return this.mainPanel;
    }
}
