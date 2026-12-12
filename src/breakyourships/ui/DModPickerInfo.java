package breakyourships.ui;

import breakyourships.ui.tooltips.StringTooltipCreator;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.ShipVariantAPI;
import com.fs.starfarer.api.impl.campaign.DModManager;
import com.fs.starfarer.api.ui.*;
import com.fs.starfarer.api.util.Misc;
import org.lwjgl.input.Keyboard;

public class DModPickerInfo {
    private final DModPickerUI dModPickerUI;
    private final float width;
    private final CustomPanelAPI mainPanel;

    public DModPickerInfo(float width, float height, DModPickerUI dModPickerUI) {
        this.width = width;
        this.dModPickerUI = dModPickerUI;

        this.mainPanel = Global.getSettings().createCustom(this.width, height, this.dModPickerUI);
        createUI();
    }

    public void createUI() {
        ShipVariantAPI variant = this.dModPickerUI.getShip().getVariant();
        int dModsToRemove = this.dModPickerUI.getDModsToRemove().size();
        int dModsToAdd = this.dModPickerUI.getDModsToAdd().size();
        int partsUsed = dModsToRemove * variant.getHullSpec().getPartsPerDmod();
        int partsLeft = DModPickerUI.getAvailableParts() - partsUsed;
        float crUsed = dModsToAdd * 0.2f;
        float crLeft = Math.max(0f, this.dModPickerUI.getShip().getFleetMember().getRepairTracker().getCR() - crUsed);

        TooltipMakerAPI mainRow1Elem = this.mainPanel.createUIElement(this.width, 42f, false);
        UIComponentAPI tempComp1 = mainRow1Elem.addLabelledValue("D-mods Removed", Misc.getWithDGS(dModsToRemove), Misc.getBasePlayerColor(), Misc.getHighlightColor(), this.width / 2f, 0f);
        mainRow1Elem.addTooltipTo(new StringTooltipCreator("The number of d-mods selected to be removed.", 400f), tempComp1, TooltipMakerAPI.TooltipLocation.LEFT);
        UIComponentAPI tempComp2 = mainRow1Elem.addLabelledValue("Parts Used", Misc.getWithDGS(partsUsed), Misc.getBasePlayerColor(), Misc.getHighlightColor(), this.width / 2f, 0f);
        mainRow1Elem.addTooltipTo(new StringTooltipCreator("Amount of Domain-grade parts that will be used to remove the selected d-mods.", 400f), tempComp2, TooltipMakerAPI.TooltipLocation.LEFT);
        tempComp2.getPosition().rightOfTop(tempComp1, 0f);
        this.mainPanel.addUIElement(mainRow1Elem).inTMid(0f).setHeight(42f);

        TooltipMakerAPI mainRow2Elem = this.mainPanel.createUIElement(this.width, 42f, false);
        tempComp1 = mainRow2Elem.addLabelledValue("D-mods Added", Misc.getWithDGS(dModsToAdd), Misc.getBasePlayerColor(), Misc.getHighlightColor(), this.width / 2f, 0f);
        mainRow2Elem.addTooltipTo(new StringTooltipCreator("The number of d-mods selected to be added.", 400f), tempComp1, TooltipMakerAPI.TooltipLocation.LEFT);
        tempComp2 = mainRow2Elem.addLabelledValue("CR Lost", Misc.getWithDGS(crUsed * 100f) + "%", Misc.getBasePlayerColor(), Misc.getHighlightColor(), this.width / 2f, 0f);
        mainRow2Elem.addTooltipTo(new StringTooltipCreator("Amount of Combat readiness lost due to the affects of adding new d-mods.", 400f), tempComp2, TooltipMakerAPI.TooltipLocation.LEFT);
        tempComp2.getPosition().rightOfTop(tempComp1, 0f);
        this.mainPanel.addUIElement(mainRow2Elem).belowMid(mainRow1Elem, 10f).setHeight(42f);

        TooltipMakerAPI mainRow3Elem = this.mainPanel.createUIElement(this.mainPanel.getWidth(), 42f, false);
        tempComp1 = mainRow3Elem.addLabelledValue("Domain-grade parts remaining", Misc.getWithDGS(partsLeft), Misc.getBasePlayerColor(), Misc.getHighlightColor(), this.width, 0f);
        mainRow3Elem.addTooltipTo(new StringTooltipCreator("Domain-grade parts available in your fleet's cargo and in local storage.", 400f), tempComp1, TooltipMakerAPI.TooltipLocation.LEFT);
        this.mainPanel.addUIElement(mainRow3Elem).belowMid(mainRow2Elem, 10f);

        TooltipMakerAPI mainRow4Elem = this.mainPanel.createUIElement(this.mainPanel.getWidth(), 42f, false);
        tempComp1 = mainRow4Elem.addLabelledValue("Combat readiness remaining", Misc.getWithDGS(crLeft * 100f) + "%", Misc.getBasePlayerColor(), Misc.getHighlightColor(), this.width, 0f);
        mainRow4Elem.addTooltipTo(new StringTooltipCreator("Remaining Combat readiness the ship has, can never go below 0% and can continue to add more d-mods at 0% CR.", 400f), tempComp1, TooltipMakerAPI.TooltipLocation.LEFT);
        this.mainPanel.addUIElement(mainRow4Elem).belowMid(mainRow3Elem, 10f);

        TooltipMakerAPI mainRow5Elem = this.mainPanel.createUIElement(this.mainPanel.getWidth(), 42f, false);
        tempComp1 = mainRow5Elem.addLabelledValue("Max d-mods", DModManager.getNumDMods(variant) + " / " + DModManager.MAX_DMODS_FROM_COMBAT, Misc.getBasePlayerColor(), Misc.getHighlightColor(), this.width, 0f);
        mainRow5Elem.addTooltipTo(new StringTooltipCreator("Max d-mods that can exist on a ship.", 400f), tempComp1, TooltipMakerAPI.TooltipLocation.LEFT);
        this.mainPanel.addUIElement(mainRow5Elem).belowMid(mainRow4Elem, 10f);

        TooltipMakerAPI mainRow6Elem = this.mainPanel.createUIElement(this.width, 0f, false);
        mainRow6Elem.setButtonFontOrbitron20();
        ButtonAPI repairAllBtn = mainRow6Elem.addButton("Repair All", "action_repair_all", Misc.getBasePlayerColor(), Misc.getDarkPlayerColor(), Alignment.MID, CutStyle.TL_BR, 146f, 25f, 0f);
        repairAllBtn.setShortcut(Keyboard.KEY_R, false);
        repairAllBtn.getPosition().setXAlignOffset(2f);
        ButtonAPI resetBtn = mainRow6Elem.addButton("Reset", "action_reset", Misc.getBasePlayerColor(), Misc.getDarkPlayerColor(), Alignment.MID, CutStyle.TL_BR, 146f, 25f, 0f);
        resetBtn.setShortcut(Keyboard.KEY_T, false);
        resetBtn.getPosition().rightOfTop(repairAllBtn, 3f);
        ButtonAPI confirmBtn = mainRow6Elem.addButton("Confirm", "action_confirm", Misc.getBasePlayerColor(), Misc.getDarkPlayerColor(), Alignment.MID, CutStyle.TL_BR, 146f, 25f, 0f);
        confirmBtn.setShortcut(Keyboard.KEY_G, true);
        confirmBtn.getPosition().belowRight(repairAllBtn, 3f);
        ButtonAPI cancelBtn = mainRow6Elem.addButton("Cancel", "action_cancel", Misc.getBasePlayerColor(), Misc.getDarkPlayerColor(), Alignment.MID, CutStyle.TL_BR, 146f, 25f, 0f);
        cancelBtn.setShortcut(Keyboard.KEY_Q, true);
        cancelBtn.getPosition().rightOfTop(confirmBtn, 3f);
        LabelAPI tempLabel = mainRow6Elem.addPara("Once confirmed, these changes will take effect immediately.", Misc.getGrayColor(), 0f);
        tempLabel.getPosition().belowLeft(confirmBtn, 10f);
        this.mainPanel.addUIElement(mainRow6Elem).inBMid(0f).setHeight(93f);

        repairAllBtn.setEnabled(DModManager.getNumDMods(variant) > 0);
        confirmBtn.setEnabled(dModsToRemove > 0 || dModsToAdd > 0);
        resetBtn.setEnabled(dModsToRemove > 0 || dModsToAdd > 0 || this.dModPickerUI.getOrigNumCaps() != variant.getNumFluxCapacitors() || this.dModPickerUI.getOrigNumVents() != variant.getNumFluxVents());
    }

    public void recreateUI() {
        this.mainPanel.getPosition().setSuspendRecompute(true);
        for (UIComponentAPI comp : this.mainPanel.getChildrenCopy2()) {
            this.mainPanel.removeComponent(comp);
        }
        createUI();
        this.mainPanel.getPosition().setSuspendRecompute(false);
    }

    public CustomPanelAPI getMainPanel() {
        return this.mainPanel;
    }
}
