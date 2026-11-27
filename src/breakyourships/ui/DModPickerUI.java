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
import java.util.ArrayList;
import java.util.List;

public class DModPickerUI extends BaseCustomUIPanelPlugin implements ooOO.o {
    public static Logger log = Global.getLogger(DModPickerUI.class);
    private final ShipAPI ship;
    private final UIPanelAPI coreUI;
    private final UIPanelAPI refitPanel;
    private final UIPanelAPI shipPanel;
    private final List<String> dModsToRemove = new ArrayList<>();
    private final List<String> dModsToAdd = new ArrayList<>();
    private ButtonAPI repairAllBtn;
    private ButtonAPI resetBtn;
    private ButtonAPI confirmBtn;
    private ButtonAPI cancelBtn;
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
        // D-mod actions info START
        CustomPanelAPI infoPanel = this.mainPanel.createCustomPanel(this.shipOpDisplay.getWidth() - 29f, this.shipStatsDisplay.getHeight() + 17f, this);
        TooltipMakerAPI infoRow1Elem = infoPanel.createUIElement(infoPanel.getWidth(), 42f, false);
        UIComponentAPI test = infoRow1Elem.addLabelledValue("D-mods Removed", Misc.getWithDGS(0), Misc.getBasePlayerColor(), Misc.getHighlightColor(), infoRow1Elem.getWidthSoFar(), 0f);
        test.getPosition().setWidth(infoPanel.getWidth() / 2f);
        UIComponentAPI test2 = infoRow1Elem.addLabelledValue("Parts Used", Misc.getWithDGS(0), Misc.getBasePlayerColor(), Misc.getHighlightColor(), infoRow1Elem.getWidthSoFar(), 0f);
        test2.getPosition().setWidth(infoPanel.getWidth() / 2f);
        test2.getPosition().rightOfTop(test, 0f);
        infoPanel.addUIElement(infoRow1Elem).inTMid(0f).setHeight(42f);
        TooltipMakerAPI infoRow2Elem = infoPanel.createUIElement(infoPanel.getWidth(), 42f, false);
        test = infoRow2Elem.addLabelledValue("D-mods Added", Misc.getWithDGS(0), Misc.getBasePlayerColor(), Misc.getHighlightColor(), infoRow2Elem.getWidthSoFar(), 0f);
        test.getPosition().setWidth(infoPanel.getWidth() / 2f);
        test2 = infoRow2Elem.addLabelledValue("CR Lost", Misc.getWithDGS(0), Misc.getBasePlayerColor(), Misc.getHighlightColor(), infoRow2Elem.getWidthSoFar(), 0f);
        test2.getPosition().setWidth(infoPanel.getWidth() / 2f);
        test2.getPosition().rightOfTop(test, 0f);
        infoPanel.addUIElement(infoRow2Elem).belowMid(infoRow1Elem, 10f).setHeight(42f);
        TooltipMakerAPI infoRow3Elem = infoPanel.createUIElement(infoPanel.getWidth(), 200f, false);
        infoRow3Elem.addLabelledValue("Domain-grade parts remaining", Misc.getWithDGS(0), Misc.getBasePlayerColor(), Misc.getHighlightColor(), infoRow3Elem.getWidthSoFar(), 0f);
        infoPanel.addUIElement(infoRow3Elem).belowMid(infoRow2Elem, 10f).setHeight(42f);

        TooltipMakerAPI infoButtonsElem = infoPanel.createUIElement(infoPanel.getWidth(), 25f, false);
        infoButtonsElem.setButtonFontOrbitron20();
        this.repairAllBtn = infoButtonsElem.addButton("Repair All", "action_repair_all", Misc.getBasePlayerColor(), Misc.getDarkPlayerColor(), Alignment.MID, CutStyle.TL_BR, 146f, 25f, 0f);
        this.repairAllBtn.setShortcut(Keyboard.KEY_R, false);
        this.repairAllBtn.getPosition().setXAlignOffset(2f);
        this.resetBtn = infoButtonsElem.addButton("Reset", "action_reset", Misc.getBasePlayerColor(), Misc.getDarkPlayerColor(), Alignment.MID, CutStyle.TL_BR, 146f, 25f, 0f);
        this.resetBtn.setShortcut(Keyboard.KEY_T, false);
        this.resetBtn.getPosition().rightOfTop(this.repairAllBtn, 3f);
        this.confirmBtn = infoButtonsElem.addButton("Confirm", "action_confirm", Misc.getBasePlayerColor(), Misc.getDarkPlayerColor(), Alignment.MID, CutStyle.TL_BR, 146f, 25f, 0f);
        this.confirmBtn.setShortcut(Keyboard.KEY_G, true);
        this.confirmBtn.getPosition().belowRight(this.repairAllBtn, 3f);
        this.cancelBtn = infoButtonsElem.addButton("Cancel", "action_cancel", Misc.getBasePlayerColor(), Misc.getDarkPlayerColor(), Alignment.MID, CutStyle.TL_BR, 146f, 25f, 0f);
        this.cancelBtn.setShortcut(Keyboard.KEY_Q, true);
        this.cancelBtn.getPosition().rightOfTop(this.confirmBtn, 3f);
        LabelAPI tempLabel = infoButtonsElem.addPara("Once confirmed, these changes will take effect immediately.", Misc.getGrayColor(), 0f);
        tempLabel.getPosition().belowLeft(this.confirmBtn, 10f);
        infoPanel.addUIElement(infoButtonsElem).inBMid(0f).setHeight(93f);

        this.shipStatsDisplay.addComponent(infoPanel).relativeTo2(modsWidget, 1f, 1f, -1f, -1f, -5f, 0f);
        // D-mod costs data END

        mainElem.addCustomDoNotSetPosition(this.shipStatsDisplay).getPosition().belowRight(this.shipOpDisplay, 3f);
        // Ship stats display END

        this.mainPanel.addUIElement(mainElem);

        updateInfoAndButtons();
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

    @Override
    public void processInput(List<InputEventAPI> events) {
        for (InputEventAPI event : events) {
            if (event.isMouseEvent() && event.getEventValue() == MouseEvent.BUTTON1) {
                event.consume();
                return;
            }
            if (event.isKeyboardEvent() && event.getEventValue() == Keyboard.KEY_ESCAPE) {
                resetVariant();
                dismissUI();
            }
        }
    }

    @Override
    public void buttonPressed(Object buttonId) {
        ShipVariantAPI variant = this.ship.getVariant();

        if (buttonId instanceof HullModSpecAPI hullModSpec) {
            String hullmodId = hullModSpec.getId();
            DModManager.setDHull(variant);
            if (variant.hasHullMod(hullmodId) && !this.dModsToRemove.contains(hullmodId) && !this.dModsToAdd.contains(hullmodId)) {
                DModManager.removeDMod(variant, hullmodId);
                this.dModsToRemove.add(hullmodId);
            } else if (!variant.hasHullMod(hullmodId) && this.dModsToRemove.contains(hullmodId) && !this.dModsToAdd.contains(hullmodId)) {
                variant.removeSuppressedMod(hullmodId);
                variant.addPermaMod(hullmodId);
                this.dModsToRemove.remove(hullmodId);
            } else if (variant.hasHullMod(hullmodId) && this.dModsToAdd.contains(hullmodId) && !this.dModsToRemove.contains(hullmodId)) {
                DModManager.removeDMod(variant, hullmodId);
                this.dModsToAdd.remove(hullmodId);
            } else if (!variant.hasHullMod(hullmodId) && !this.dModsToAdd.contains(hullmodId) && !this.dModsToRemove.contains(hullmodId)) {
                variant.removeSuppressedMod(hullmodId);
                variant.addPermaMod(hullmodId);
                this.dModsToAdd.add(hullmodId);
            }
        } else if (buttonId == "action_repair_all") {
            DModManager.setDHull(variant);
            if (!this.dModsToAdd.isEmpty()) {
                for (String hullmodId : this.dModsToAdd) {
                    DModManager.removeDMod(variant, hullmodId);
                }
                this.dModsToAdd.clear();
            }
            for (String hullmodId : variant.getHullMods()) {
                HullModSpecAPI hullModSpec = Global.getSettings().getHullModSpec(hullmodId);
                if (hullModSpec.hasTag(Tags.HULLMOD_DMOD)) {
                    this.dModsToRemove.add(hullModSpec.getId());
                }
            }
            for (String hullmodId : this.dModsToRemove) {
                DModManager.removeDMod(variant, hullmodId);
            }
        } else if (buttonId == "action_reset") {
            DModManager.setDHull(variant);
            for (String hullmodId : this.dModsToRemove) {
                variant.removeSuppressedMod(hullmodId);
                variant.addPermaMod(hullmodId);
            }
            this.dModsToRemove.clear();
            for (String hullmodId : this.dModsToAdd) {
                DModManager.removeDMod(variant, hullmodId);
            }
            this.dModsToAdd.clear();
            resetVariant();
        } else if (buttonId == "action_confirm") {
            ReflectionUtils.invoke("saveCurrentVariant", this.refitPanel, new Object[]{}, null, 0);
            dismissUI();
        } else if (buttonId == "action_cancel") {
            resetVariant();
            dismissUI();
        }

        syncUIWithVariant();
        updateInfoAndButtons();
    }

    public void updateInfoAndButtons() {
        ShipVariantAPI variant = this.ship.getVariant();
        this.repairAllBtn.setEnabled(DModManager.getNumDMods(variant) > 0);
        this.confirmBtn.setEnabled(!this.dModsToRemove.isEmpty() || !this.dModsToAdd.isEmpty());
        this.resetBtn.setEnabled(!this.dModsToRemove.isEmpty() || !this.dModsToAdd.isEmpty() || this.origNumCaps != variant.getNumFluxCapacitors() || this.origNumVents != variant.getNumFluxVents());
    }

    public void dismissUI() {
        this.dModsToRemove.clear();
        this.dModsToAdd.clear();
        this.coreUI.removeComponent(this.mainPanel);
    }

    public void resetVariant() {
        ShipVariantAPI variant = this.ship.getVariant();
        DModManager.setDHull(variant);
        for (String hullmodId : this.dModsToRemove) {
            variant.removeSuppressedMod(hullmodId);
            variant.addPermaMod(hullmodId);
        }
        this.dModsToRemove.clear();
        for (String hullmodId : this.dModsToAdd) {
            DModManager.removeDMod(variant, hullmodId);
        }
        this.dModsToAdd.clear();
        variant.setNumFluxCapacitors(this.origNumCaps);
        variant.setNumFluxVents(this.origNumVents);
        syncUIWithVariant();
    }

    public CustomPanelAPI getMainPanel() {
        return this.mainPanel;
    }

    @Override
    public void notifyRefitVariantChanged() {
        syncUIWithVariant();
        updateInfoAndButtons();
    }

    public void syncUIWithVariant() {
        ShipVariantAPI variant = this.ship.getVariant();
        ReflectionUtils.invoke("syncWithCurrentVariant", this.refitPanel, new Object[]{}, null, 0);
        ReflectionUtils.invoke("syncWithVariant", this.shipOpDisplay, new Object[]{variant}, null, 1);
        ReflectionUtils.invoke("syncWithVariant", this.shipStatsDisplay, new Object[]{variant}, null, 1);
    }
}
