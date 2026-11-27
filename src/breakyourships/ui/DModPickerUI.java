package breakyourships.ui;

import breakyourships.utils.ReflectionUtils;
import breakyourships.utils.UIUtils;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.BaseCustomUIPanelPlugin;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipVariantAPI;
import com.fs.starfarer.api.impl.campaign.DModManager;
import com.fs.starfarer.api.impl.campaign.ids.Tags;
import com.fs.starfarer.api.input.InputEventAPI;
import com.fs.starfarer.api.loading.HullModSpecAPI;
import com.fs.starfarer.api.ui.*;
import com.fs.starfarer.api.util.Misc;
import com.fs.starfarer.coreui.refit.ooOO;
import com.fs.starfarer.loading.specs.HullVariantSpec;
import org.apache.log4j.Logger;
import org.lwjgl.input.Keyboard;

import java.awt.*;
import java.awt.event.MouseEvent;
import java.util.List;

public class DModPickerUI extends BaseCustomUIPanelPlugin implements ooOO.o {
    public static Logger log = Global.getLogger(DModPickerUI.class);
    private final ShipAPI ship;
    private final UIPanelAPI coreUI;
    private final UIPanelAPI refitPanel;
    private final UIPanelAPI shipPanel;
    private CustomPanelAPI mainPanel;
    private UIPanelAPI shipOpDisplay;
    private UIPanelAPI shipStatsDisplay;
    private int origNumCaps = 0;
    private int origNumVents = 0;

    public DModPickerUI(ShipAPI ship, UIPanelAPI coreUI, UIPanelAPI refitPanel) {
        this.ship = ship;
        this.coreUI = coreUI;
        this.refitPanel = refitPanel;
        this.shipPanel = UIUtils.getShipDisplay();
        if (this.shipPanel == null) {
            log.error("Failed to get refit ship display");
            return;
        }

        float width = this.refitPanel.getWidth();
        float height = this.refitPanel.getHeight();
        HullVariantSpec variant = (HullVariantSpec) ReflectionUtils.invoke("getCurrentVariant", this.shipPanel, new Object[]{}, null, null);
        if (variant == null) {
            log.error("Failed to get refit ship variant");
            return;
        }
        this.origNumCaps = variant.getNumFluxCapacitors();
        this.origNumVents = variant.getNumFluxVents();

        BackgroundPlugin bgPlugin = new BackgroundPlugin();
        bgPlugin.setConsumeEvents(true);
        bgPlugin.setBackgroundColor(new Color(0, 0, 0, 210));
        this.mainPanel = Global.getSettings().createCustom(width, height, bgPlugin);
        TooltipMakerAPI mainElem = this.mainPanel.createUIElement(width, height, false);

        DModPickerTable dModPickerTable = new DModPickerTable(702f, 531f, this.ship, this);
        mainElem.addCustom(dModPickerTable.getMainPanel(), 0f);

        // Ship OP display Start
        UIPanelAPI origShipOpPanel = UIUtils.getShipOpDisplay();
        if (origShipOpPanel == null) {
            return;
        }
        this.shipOpDisplay = (UIPanelAPI) ReflectionUtils.INSTANCE.instantiate(origShipOpPanel.getClass(), refitPanel);
        if (this.shipOpDisplay == null) {
            log.error("Failed to get refit ship ordinance points display");
            return;
        }
        ReflectionUtils.invoke("syncWithVariant", this.shipOpDisplay, new Object[]{variant}, null, 1);
        ReflectionUtils.invoke("syncWithVariant", this.shipOpDisplay, new Object[]{variant}, null, 1);
        mainElem.addCustomDoNotSetPosition(this.shipOpDisplay).getPosition().rightOfTop(dModPickerTable.getMainPanel(), 10f);
        // Ship OP display Start

        // Ship stats display START
        UIPanelAPI origShipModsPanel = UIUtils.getShipStatsDisplay();
        if (origShipModsPanel == null) {
            log.error("Failed to get refit ship stats display");
            return;
        }
        this.shipStatsDisplay = (UIPanelAPI) ReflectionUtils.INSTANCE.instantiate(origShipModsPanel.getClass(), refitPanel);
        if (this.shipStatsDisplay == null) {
            return;
        }
        ReflectionUtils.invoke("syncWithVariant", this.shipStatsDisplay, new Object[]{variant}, null, 1);
        ReflectionUtils.invoke("syncWithVariant", this.shipStatsDisplay, new Object[]{variant}, null, 1);
        // Default reflection invoke call doesn't seem to work here
        ReflectionUtils.ReflectedMethod method = ReflectionUtils.INSTANCE.getMethod("setDelegate", ooOO.class, null, null, null);
        if (method == null) {
            log.error("Failed to set ship stats updater script");
            return;
        }
        method.invoke(this.shipStatsDisplay, this);
        UIPanelAPI modsWidget = (UIPanelAPI) ReflectionUtils.invoke("getMods", this.shipStatsDisplay, new Object[]{}, null, null);
        if (modsWidget == null) {
            log.error("Failed to get refit ship mods display");
            return;
        }
        modsWidget.setOpacity(0f); // Hide hullmods list and buttons
        mainElem.addCustomDoNotSetPosition(this.shipStatsDisplay).getPosition().belowRight(this.shipOpDisplay, 3f);
        // Ship stats display END

        this.mainPanel.addUIElement(mainElem);
    }

    @Override
    public void processInput(List<InputEventAPI> events) {
        for (InputEventAPI event : events) {
            if (event.isMouseEvent() && event.getEventValue() == MouseEvent.BUTTON1) {
                event.consume();
                return;
            }
            if (event.isKeyboardEvent() && event.getEventValue() == Keyboard.KEY_ESCAPE) {
                dismissUI();
            }
        }
    }

    @Override
    public void buttonPressed(Object buttonId) {
        syncUIWithVariant();
    }

    public void dismissUI() {
        resetVariant();
        this.coreUI.removeComponent(this.mainPanel);
    }

    public void resetVariant() {
        HullVariantSpec hullVariantSpec = (HullVariantSpec) ReflectionUtils.invoke("getCurrentVariant", this.shipPanel, new Object[]{}, null, null);
        if (hullVariantSpec != null) {
            hullVariantSpec.setNumFluxCapacitors(this.origNumCaps);
            hullVariantSpec.setNumFluxVents(this.origNumVents);
            syncUIWithVariant();
        }
    }

    public CustomPanelAPI getMainPanel() {
        return this.mainPanel;
    }

    @Override
    public void notifyRefitVariantChanged() {
        syncUIWithVariant();
    }

    public void syncUIWithVariant() {
        Object hullVariantSpec = ReflectionUtils.invoke("getCurrentVariant", this.shipPanel, new Object[]{}, null, null);
        ReflectionUtils.invoke("syncWithCurrentVariant", this.refitPanel, new Object[]{}, null, 0);
        ReflectionUtils.invoke("syncWithVariant", this.shipOpDisplay, new Object[]{hullVariantSpec}, null, 1);
        ReflectionUtils.invoke("syncWithVariant", this.shipStatsDisplay, new Object[]{hullVariantSpec}, null, 1);
    }

    public static List<HullModSpecAPI> getModifiableDMods(ShipVariantAPI variant, boolean canAddDestroyedMods) {
        List<HullModSpecAPI> modifiableDMods = DModManager.getModsWithTags(Tags.HULLMOD_DAMAGE);
        if (canAddDestroyedMods) {
            modifiableDMods.addAll(DModManager.getModsWithTags(Tags.HULLMOD_DESTROYED_ALWAYS));
        }

        DModManager.removeUnsuitedMods(variant, modifiableDMods);

        if (DModManager.getNumDMods(variant, Tags.HULLMOD_DAMAGE_STRUCT) > 0) {
            modifiableDMods = DModManager.getModsWithoutTags(modifiableDMods, Tags.HULLMOD_DAMAGE_STRUCT);
        }
        if (variant.getHullSpec().getFighterBays() > 0) {
            modifiableDMods.addAll(DModManager.getModsWithTags(Tags.HULLMOD_FIGHTER_BAY_DAMAGE));
        }
        if (variant.getHullSpec().isPhase()) {
            modifiableDMods.addAll(DModManager.getModsWithTags(Tags.HULLMOD_DAMAGE_PHASE));
        }
        if (variant.isCarrier()) {
            modifiableDMods.addAll(DModManager.getModsWithTags(Tags.HULLMOD_CARRIER_ALWAYS));
        }

        return modifiableDMods;
    }
}
