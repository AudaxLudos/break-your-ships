package breakyourships.listeners;

import breakyourships.ui.DModPickerButton;
import breakyourships.utils.ReflectionUtils;
import breakyourships.utils.UIUtils;
import com.fs.starfarer.api.campaign.CoreInteractionListener;
import com.fs.starfarer.api.campaign.CoreUITabId;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.campaign.listeners.CharacterStatsRefreshListener;
import com.fs.starfarer.api.campaign.listeners.CoreUITabListener;
import com.fs.starfarer.api.campaign.listeners.RefitScreenListener;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.ui.ButtonAPI;
import com.fs.starfarer.api.ui.UIPanelAPI;
import com.fs.starfarer.api.util.Pair;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class RefitUIListener implements CoreInteractionListener, CoreUITabListener, RefitScreenListener, CharacterStatsRefreshListener {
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
        try {
            UIPanelAPI currentTab = (UIPanelAPI) ReflectionUtils.invoke("getCurrentTab", UIUtils.getCoreUI(), new Object[]{}, null, null);
            UIPanelAPI refitPanel = (UIPanelAPI) ReflectionUtils.invoke("getRefitPanel", currentTab, new Object[]{}, null, null);
            UIPanelAPI designDisplay = (UIPanelAPI) ReflectionUtils.invoke("getDesignDisplay", refitPanel, new Object[]{}, null, null);
            ButtonAPI buttonToHide = null;
            if (designDisplay != null) {
                List<?> parentList = Collections.singletonList(ReflectionUtils.invoke("getChildrenNonCopy", designDisplay, new Object[]{}, null, null));
                for (Object childList : parentList) {
                    if (childList instanceof List<?> subChildren) {
                        for (Object subChild : subChildren) {
                            if (subChild instanceof ButtonAPI btn) {
                                if (Objects.equals(btn.getText(), "Repair d-mods... [G]") || Objects.equals(btn.getText(), "Restore... [G]")) {
                                    buttonToHide = btn;
                                }
                            }
                        }
                    }
                }
            }
            if (buttonToHide != null) {
                buttonToHide.setOpacity(0f);
                Pair<ShipAPI, ShipAPI> moduleAndRoot = getSelectedShip(UIUtils.getCoreUI());
                final ShipAPI module = moduleAndRoot.one;
                ShipAPI root = moduleAndRoot.two;
                designDisplay.addComponent(new DModPickerButton(module).getMainPanel());
            }
        } catch (Exception e) {
            // e.printStackTrace();
            System.out.println("Failed to replace repair d-mods button");
        }
    }

    /**
     * (Currently selected module, last selected ship with a fleet member attached)
     * (null, null) if not inside the refit screen
     */
    public Pair<ShipAPI, ShipAPI> getSelectedShip(UIPanelAPI coreUI) {
        if (!this.insideRefitScreen) {
            return new Pair<>(null, null);
        }

        ShipAPI ship;
        try {
            UIPanelAPI currentTab = (UIPanelAPI) ReflectionUtils.invoke("getCurrentTab", coreUI, new Object[]{}, null, null);
            UIPanelAPI refitPanel = (UIPanelAPI) ReflectionUtils.invoke("getRefitPanel", currentTab, new Object[]{}, null, null);
            UIPanelAPI shipDisplay = (UIPanelAPI) ReflectionUtils.invoke("getShipDisplay", refitPanel, new Object[]{}, null, null);
            ship = (ShipAPI) ReflectionUtils.invoke("getShip", shipDisplay, new Object[]{}, null, null);
        } catch (Exception e) {
            return new Pair<>(null, null);
        }

        if (ship != null && ship.getFleetMember() != null && ship.getFleetMember().getShipName() != null) {
            this.lastSelectedRealShip = ship;
            return new Pair<>(ship, ship);
        }
        return new Pair<>(ship, this.lastSelectedRealShip);
    }
}
