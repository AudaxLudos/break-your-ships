package breakyourships.listeners;

import breakyourships.ui.DModPickerButton;
import breakyourships.utils.ReflectionUtils;
import breakyourships.utils.UIUtils;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CoreInteractionListener;
import com.fs.starfarer.api.campaign.CoreUITabId;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.campaign.listeners.CharacterStatsRefreshListener;
import com.fs.starfarer.api.campaign.listeners.CoreUITabListener;
import com.fs.starfarer.api.campaign.listeners.RefitScreenListener;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.ui.ButtonAPI;
import com.fs.starfarer.api.ui.UIComponentAPI;
import com.fs.starfarer.api.ui.UIPanelAPI;
import com.fs.starfarer.api.util.Pair;
import org.apache.log4j.Logger;

import java.util.Objects;

public class RefitUIListener implements CoreInteractionListener, CoreUITabListener, RefitScreenListener, CharacterStatsRefreshListener {
    public static Logger log = Global.getLogger(RefitUIListener.class);
    private boolean insideRefitScreen = false;
    private ShipAPI lastSelectedRealShip;

    @Override
    public void reportAboutToOpenCoreTab(CoreUITabId tab, Object param) {
        if (tab.equals(CoreUITabId.REFIT)) {
            this.insideRefitScreen = true;
        }
    }

    @Override
    public void reportOpenedCoreTab(CoreUITabId tab, Object param) {
        if (tab.equals(CoreUITabId.REFIT)) {
            this.insideRefitScreen = true;
            // replaceRepairDModsButton();
        }
    }


    @Override
    public void coreUIDismissed() {
        this.insideRefitScreen = false;
    }

    @Override
    public void reportFleetMemberVariantSaved(FleetMemberAPI member, MarketAPI dockedAt) {
    }

    @Override
    public void reportAboutToRefreshCharacterStatEffects() {

    }

    @Override
    public void reportRefreshedCharacterStatEffects() {
        if (this.insideRefitScreen) {
            replaceRepairDModsButton();
        }
    }

    public void replaceRepairDModsButton() {
        UIPanelAPI designDisplay = UIUtils.getRefitDesignDisplay();
        ButtonAPI buttonToHide = null;
        if (designDisplay != null) {
            for (UIComponentAPI parentComp : designDisplay.getChildrenCopy2()) {
                if (parentComp instanceof ButtonAPI btn) {
                    if (Objects.equals(btn.getText(), "Repair d-mods... [G]") || Objects.equals(btn.getText(), "Restore... [G]")) {
                        buttonToHide = btn;
                    }
                }
            }
        } else {
            log.error("Failed to replace repair d-mods button");
        }

        if (buttonToHide != null) {
            buttonToHide.setOpacity(0f);
            Pair<ShipAPI, ShipAPI> moduleAndRoot = getSelectedShip();
            final ShipAPI module = moduleAndRoot.one;
            ShipAPI root = moduleAndRoot.two;
            designDisplay.addComponent(new DModPickerButton(module).getMainPanel());
        } else {
            log.error("Failed to replace repair d-mods button");
        }
    }

    /**
     * (Currently selected module, last selected ship with a fleet member attached)
     * (null, null) if not inside the refit screen
     */
    public Pair<ShipAPI, ShipAPI> getSelectedShip() {
        if (!this.insideRefitScreen) {
            return new Pair<>(null, null);
        }

        UIPanelAPI shipDisplay = UIUtils.getShipDisplay();
        if (shipDisplay == null) {
            log.error("Failed to get selected refit ship");
            return new Pair<>(null, null);
        }
        ShipAPI ship = (ShipAPI) ReflectionUtils.invoke("getShip", shipDisplay, new Object[]{}, null, null);

        if (ship != null && ship.getFleetMember() != null && ship.getFleetMember().getShipName() != null) {
            this.lastSelectedRealShip = ship;
            return new Pair<>(ship, ship);
        }
        return new Pair<>(ship, this.lastSelectedRealShip);
    }
}
