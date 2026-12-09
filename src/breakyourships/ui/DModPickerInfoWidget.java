package breakyourships.ui;

import breakyourships.ui.tooltips.StringTooltipCreator;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipVariantAPI;
import com.fs.starfarer.api.impl.campaign.DModManager;
import com.fs.starfarer.api.ui.*;
import com.fs.starfarer.api.util.Misc;
import org.lwjgl.input.Keyboard;

public class DModPickerInfoWidget {
    private final DModPickerUI dModPickerUI;
    private final float width;
    private final CustomPanelAPI mainPanel;
    private TooltipMakerAPI mainRow1Elem;
    private TooltipMakerAPI mainRow2Elem;
    private TooltipMakerAPI mainRow3Elem;
    private TooltipMakerAPI mainRow4Elem;
    private TooltipMakerAPI mainRow5Elem;

    public DModPickerInfoWidget(float width, float height, DModPickerUI dModPickerUI) {
        this.width = width;
        this.dModPickerUI = dModPickerUI;

        this.mainPanel = Global.getSettings().createCustom(this.width, height, this.dModPickerUI);
        createUI();
    }

    public void createUI() {
        ShipAPI ship = this.dModPickerUI.getShip();
        ShipVariantAPI variant = ship.getVariant();
        int dModsToRemoveCount = this.dModPickerUI.getDModsToRemove().size();
        int dModsToAddCount = this.dModPickerUI.getDModsToAdd().size();
        int partsTotal = DModPickerUI.getAvailableParts();
        int partsUsed = dModsToRemoveCount * variant.getHullSpec().getPartsPerDmod();
        int partsRemaining = partsTotal - partsUsed;

        this.mainRow1Elem = this.mainPanel.createUIElement(this.width, 42f, false);
        UIComponentAPI tempComp1 = this.mainRow1Elem.addLabelledValue("D-mods Removed", Misc.getWithDGS(dModsToRemoveCount), Misc.getBasePlayerColor(), Misc.getHighlightColor(), this.width / 2f, 0f);
        this.mainRow1Elem.addTooltipTo(new StringTooltipCreator("The number of d-mods selected to be removed.", 400f), tempComp1, TooltipMakerAPI.TooltipLocation.LEFT);
        UIComponentAPI tempComp2 = this.mainRow1Elem.addLabelledValue("Parts Used", Misc.getWithDGS(partsUsed), Misc.getBasePlayerColor(), Misc.getHighlightColor(), this.width / 2f, 0f);
        this.mainRow1Elem.addTooltipTo(new StringTooltipCreator("Amount of Domain-grade parts that will be used to remove the selected d-mods.", 400f), tempComp2, TooltipMakerAPI.TooltipLocation.LEFT);
        tempComp2.getPosition().rightOfTop(tempComp1, 0f);
        this.mainPanel.addUIElement(this.mainRow1Elem).inTMid(0f).setHeight(42f);

        this.mainRow2Elem = this.mainPanel.createUIElement(this.width, 42f, false);
        tempComp1 = this.mainRow2Elem.addLabelledValue("D-mods Added", Misc.getWithDGS(dModsToAddCount), Misc.getBasePlayerColor(), Misc.getHighlightColor(), this.width / 2f, 0f);
        this.mainRow2Elem.addTooltipTo(new StringTooltipCreator("The number of d-mods selected to be added.", 400f), tempComp1, TooltipMakerAPI.TooltipLocation.LEFT);
        tempComp2 = this.mainRow2Elem.addLabelledValue("CR Lost", Misc.getWithDGS(dModsToAddCount * 20f), Misc.getBasePlayerColor(), Misc.getHighlightColor(), this.width / 2f, 0f);
        this.mainRow1Elem.addTooltipTo(new StringTooltipCreator("Amount of combat-readiness lost due to the affects of adding new d-mods.", 400f), tempComp2, TooltipMakerAPI.TooltipLocation.LEFT);
        tempComp2.getPosition().rightOfTop(tempComp1, 0f);
        this.mainPanel.addUIElement(this.mainRow2Elem).belowMid(this.mainRow1Elem, 10f).setHeight(42f);

        this.mainRow3Elem = this.mainPanel.createUIElement(this.mainPanel.getWidth(), 42f, false);
        tempComp1 = this.mainRow3Elem.addLabelledValue("Domain-grade parts remaining", Misc.getWithDGS(partsRemaining), Misc.getBasePlayerColor(), Misc.getHighlightColor(), this.width, 0f);
        this.mainRow1Elem.addTooltipTo(new StringTooltipCreator("Domain-grade parts available in your fleet's cargo and in local storage.", 400f), tempComp1, TooltipMakerAPI.TooltipLocation.LEFT);
        this.mainPanel.addUIElement(this.mainRow3Elem).belowMid(this.mainRow2Elem, 10f);

        this.mainRow4Elem = this.mainPanel.createUIElement(this.mainPanel.getWidth(), 42f, false);
        tempComp1 = this.mainRow4Elem.addLabelledValue("Max d-mods", DModManager.getNumDMods(variant) + " / " + DModManager.MAX_DMODS_FROM_COMBAT, Misc.getBasePlayerColor(), Misc.getHighlightColor(), this.width, 0f);
        this.mainRow1Elem.addTooltipTo(new StringTooltipCreator("Max d-mods that can exist on a ship.", 400f), tempComp1, TooltipMakerAPI.TooltipLocation.LEFT);
        this.mainPanel.addUIElement(this.mainRow4Elem).belowMid(this.mainRow3Elem, 10f);

        this.mainRow5Elem = this.mainPanel.createUIElement(this.width, 0f, false);
        this.mainRow5Elem.setButtonFontOrbitron20();
        ButtonAPI repairAllBtn = this.mainRow5Elem.addButton("Repair All", "action_repair_all", Misc.getBasePlayerColor(), Misc.getDarkPlayerColor(), Alignment.MID, CutStyle.TL_BR, 146f, 25f, 0f);
        repairAllBtn.setShortcut(Keyboard.KEY_R, false);
        repairAllBtn.getPosition().setXAlignOffset(2f);
        ButtonAPI resetBtn = this.mainRow5Elem.addButton("Reset", "action_reset", Misc.getBasePlayerColor(), Misc.getDarkPlayerColor(), Alignment.MID, CutStyle.TL_BR, 146f, 25f, 0f);
        resetBtn.setShortcut(Keyboard.KEY_T, false);
        resetBtn.getPosition().rightOfTop(repairAllBtn, 3f);
        ButtonAPI confirmBtn = this.mainRow5Elem.addButton("Confirm", "action_confirm", Misc.getBasePlayerColor(), Misc.getDarkPlayerColor(), Alignment.MID, CutStyle.TL_BR, 146f, 25f, 0f);
        confirmBtn.setShortcut(Keyboard.KEY_G, true);
        confirmBtn.getPosition().belowRight(repairAllBtn, 3f);
        ButtonAPI cancelBtn = this.mainRow5Elem.addButton("Cancel", "action_cancel", Misc.getBasePlayerColor(), Misc.getDarkPlayerColor(), Alignment.MID, CutStyle.TL_BR, 146f, 25f, 0f);
        cancelBtn.setShortcut(Keyboard.KEY_Q, true);
        cancelBtn.getPosition().rightOfTop(confirmBtn, 3f);
        LabelAPI tempLabel = this.mainRow5Elem.addPara("Once confirmed, these changes will take effect immediately.", Misc.getGrayColor(), 0f);
        tempLabel.getPosition().belowLeft(confirmBtn, 10f);
        this.mainPanel.addUIElement(this.mainRow5Elem).inBMid(0f).setHeight(93f);

        repairAllBtn.setEnabled(DModManager.getNumDMods(variant) > 0);
        confirmBtn.setEnabled(dModsToRemoveCount > 0 || dModsToAddCount > 0);
        resetBtn.setEnabled(dModsToRemoveCount > 0 || dModsToAddCount > 0 || this.dModPickerUI.getOrigNumCaps() != variant.getNumFluxCapacitors() || this.dModPickerUI.getOrigNumVents() != variant.getNumFluxVents());
    }

    public void recreateUI() {
        this.mainPanel.getPosition().setSuspendRecompute(true);
        if (this.mainRow1Elem != null) {
            this.mainPanel.removeComponent(this.mainRow1Elem);
        }
        if (this.mainRow2Elem != null) {
            this.mainPanel.removeComponent(this.mainRow2Elem);
        }
        if (this.mainRow3Elem != null) {
            this.mainPanel.removeComponent(this.mainRow3Elem);
        }
        if (this.mainRow4Elem != null) {
            this.mainPanel.removeComponent(this.mainRow4Elem);
        }
        if (this.mainRow5Elem != null) {
            this.mainPanel.removeComponent(this.mainRow5Elem);
        }
        createUI();
        this.mainPanel.getPosition().setSuspendRecompute(false);
    }

    public CustomPanelAPI getMainPanel() {
        return this.mainPanel;
    }
}
