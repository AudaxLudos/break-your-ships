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

public class DModPickerPanel extends BaseCustomUIPanelPlugin implements ooOO.o {
    public static Logger log = Global.getLogger(DModPickerPanel.class);
    private final ShipAPI ship;
    private final UIPanelAPI refitPanel;
    private final UIPanelAPI shipPanel;
    private CustomPanelAPI mainPanel;
    private UIPanelAPI shipOpDisplay;
    private UIPanelAPI shipStatsDisplay;
    private int origNumCaps = 0;
    private int origNumVents = 0;

    public DModPickerPanel(ShipAPI ship, UIPanelAPI refitPanel) {
        this.ship = ship;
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

        // D-mod picker display START
        CustomPanelAPI tableHeaderPanel = this.mainPanel.createCustomPanel(702f, 20f, this);
        TooltipMakerAPI tableHeaderCol1Elem = tableHeaderPanel.createUIElement(300f, 20f, false);
        tableHeaderCol1Elem.addAreaCheckbox("Hullmod", "sort_hullmod", Misc.getBasePlayerColor(), Misc.getDarkPlayerColor(), Misc.getBrightPlayerColor(), 300f, 20f, 0f);
        tableHeaderPanel.addUIElement(tableHeaderCol1Elem);

        TooltipMakerAPI tableHeaderCol2Elem = tableHeaderPanel.createUIElement(200f, 20f, false);
        tableHeaderCol2Elem.addAreaCheckbox("Design type", "sort_design_type", Misc.getBasePlayerColor(), Misc.getDarkPlayerColor(), Misc.getBrightPlayerColor(), 200f, 20f, 0f);
        tableHeaderPanel.addUIElement(tableHeaderCol2Elem).rightOfTop(tableHeaderCol1Elem, 3f);

        TooltipMakerAPI tableHeaderCol3Elem = tableHeaderPanel.createUIElement(73f, 20f, false);
        tableHeaderCol3Elem.addAreaCheckbox("Parts", "sort_parts", Misc.getBasePlayerColor(), Misc.getDarkPlayerColor(), Misc.getBrightPlayerColor(), 73f, 20f, 0f);
        tableHeaderPanel.addUIElement(tableHeaderCol3Elem).rightOfTop(tableHeaderCol2Elem, 3f);

        TooltipMakerAPI tableHeaderCol4Elem = tableHeaderPanel.createUIElement(120f, 20f, false);
        tableHeaderCol4Elem.addAreaCheckbox("Status", "sort_status", Misc.getBasePlayerColor(), Misc.getDarkPlayerColor(), Misc.getBrightPlayerColor(), 120f, 20f, 0f);
        tableHeaderPanel.addUIElement(tableHeaderCol4Elem).rightOfTop(tableHeaderCol3Elem, 3f);
        mainElem.addCustom(tableHeaderPanel, 0f);

        CustomPanelAPI tableBodyPanel = this.mainPanel.createCustomPanel(702f, 500f, this);
        TooltipMakerAPI tableBodyElem = tableBodyPanel.createUIElement(702f, 500f, true);
        for (HullModSpecAPI dMod : getModifiableDMods(ship.getVariant(), true)) {
            CustomPanelAPI rowPanel = tableBodyPanel.createCustomPanel(702f, 36f, null);
            TooltipMakerAPI rowButtonElem = rowPanel.createUIElement(702f, 36f, false);
            rowButtonElem.addButton("", dMod, new Color(0, 195, 255, 190), new Color(0, 0, 0, 255), Alignment.MID, CutStyle.NONE, width, 36f, 0f);
            rowPanel.addUIElement(rowButtonElem);

            TooltipMakerAPI col1Elem = rowPanel.createUIElement(300f, 36f, false);
            TooltipMakerAPI colName = col1Elem.beginImageWithText(dMod.getSpriteName(), 32f);
            colName.addPara(dMod.getDisplayName(), Misc.getHighlightColor(), 0f);
            col1Elem.addImageWithText(2f).getPosition().setXAlignOffset(7f);
            rowPanel.addUIElement(col1Elem);

            TooltipMakerAPI col2Elem = rowPanel.createUIElement(200f, 36f, false);
            LabelAPI label = col2Elem.addPara("---", Misc.getGrayColor(), 0f);
            label.setAlignment(Alignment.MID);
            label.getPosition().setSize(200f, 36f);
            col2Elem.getPosition().rightOfTop(col1Elem, 0f);
            rowPanel.addUIElement(col2Elem);

            TooltipMakerAPI col3Elem = rowPanel.createUIElement(73f, 36f, false);
            label = col3Elem.addPara(Misc.getWithDGS(ship.getHullSpec().getPartsPerDmod()), Misc.getHighlightColor(), 0f);
            label.setAlignment(Alignment.MID);
            label.getPosition().setSize(73f, 36f);
            col3Elem.getPosition().rightOfTop(col2Elem, 0f);
            rowPanel.addUIElement(col3Elem);

            TooltipMakerAPI col4Elem = rowPanel.createUIElement(120f, 36f, false);
            label = col4Elem.addPara("---", Misc.getHighlightColor(), 0f);
            label.setAlignment(Alignment.MID);
            label.getPosition().setSize(120f, 36f);
            col4Elem.getPosition().rightOfTop(col3Elem, 0f);
            rowPanel.addUIElement(col4Elem);

            tableBodyElem.addCustom(rowPanel, 0f);
        }
        tableBodyPanel.addUIElement(tableBodyElem).inMid();
        mainElem.addCustom(tableBodyPanel, 3f);
        // D-mod picker display END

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
        mainElem.addCustomDoNotSetPosition(this.shipOpDisplay).getPosition().rightOfTop(tableHeaderPanel, 15f);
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

        this.mainPanel.addUIElement(mainElem).setXAlignOffset(-8f).setYAlignOffset(-3f);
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
        this.refitPanel.removeComponent(this.mainPanel);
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

    public List<HullModSpecAPI> getModifiableDMods(ShipVariantAPI variant, boolean canAddDestroyedMods) {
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
