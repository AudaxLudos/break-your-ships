package breakyourships.ui;

import breakyourships.ui.plugins.BackgroundPlugin;
import breakyourships.ui.plugins.ImagePlugin;
import breakyourships.ui.tooltips.DModStatusTooltipCreator;
import breakyourships.ui.tooltips.DModTooltipCreator;
import breakyourships.ui.tooltips.StringTooltipCreator;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.ShieldAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipHullSpecAPI;
import com.fs.starfarer.api.combat.ShipVariantAPI;
import com.fs.starfarer.api.impl.campaign.DModManager;
import com.fs.starfarer.api.impl.campaign.ids.Tags;
import com.fs.starfarer.api.loading.HullModSpecAPI;
import com.fs.starfarer.api.ui.*;
import com.fs.starfarer.api.util.Misc;

import java.awt.*;
import java.util.List;

public class DModPickerTable {
    private final float width;
    private final float height;
    private final ShipAPI ship;
    private final DModPickerUI dModPickerUI;
    private final CustomPanelAPI mainPanel;
    private final CustomPanelAPI tableBodyPanel;
    private TooltipMakerAPI tableBodyElem;
    private float lastYScrollerOffset = 0f;

    public DModPickerTable(float width, float height, ShipAPI ship, DModPickerUI dModPickerUI) {
        this.width = width;
        this.height = height;
        this.ship = ship;
        this.dModPickerUI = dModPickerUI;
        BackgroundPlugin bgPlugin = new BackgroundPlugin();
        bgPlugin.setFullscreen(false);
        bgPlugin.setHasBackground(false);
        bgPlugin.setHasBorder(true);
        bgPlugin.setDrawTopBorder(false);
        bgPlugin.setDrawRightBorder(false);
        bgPlugin.setBorderColor(Misc.getDarkPlayerColor());
        this.mainPanel = Global.getSettings().createCustom(width, height, bgPlugin);
        TooltipMakerAPI mainElem = this.mainPanel.createUIElement(width, height, false);

        CustomPanelAPI tableHeaderPanel = this.mainPanel.createCustomPanel(width, 20f, dModPickerUI);
        TooltipMakerAPI tableHeaderCol1Elem = tableHeaderPanel.createUIElement(300f, 20f, false);
        ButtonAPI tempBtn = tableHeaderCol1Elem.addAreaCheckbox("Hullmod", "sort_hullmod", Misc.getBasePlayerColor(), Misc.getDarkPlayerColor(), Misc.getBrightPlayerColor(), 300f, 20f, 0f);
        CustomPanelAPI tempSortIcon = this.mainPanel.createCustomPanel(20f, 20f, new ImagePlugin("graphics/ui/buttons/arrow_down2.png", 15f, 15f, Misc.getBasePlayerColor()));
        UIComponentAPI tempComp = tableHeaderCol1Elem.addCustomDoNotSetPosition(tempSortIcon);
        tempComp.getPosition().overlap2(tempBtn.getPosition());
        tempComp.getPosition().inRMid(-2f);
        tableHeaderCol1Elem.addTooltipTo(new StringTooltipCreator("The name of the hullmod."), tempBtn, TooltipMakerAPI.TooltipLocation.BELOW);
        tableHeaderPanel.addUIElement(tableHeaderCol1Elem);

        TooltipMakerAPI tableHeaderCol2Elem = tableHeaderPanel.createUIElement(200f, 20f, false);
        tempBtn = tableHeaderCol2Elem.addAreaCheckbox("Design type", "sort_design_type", Misc.getBasePlayerColor(), Misc.getDarkPlayerColor(), Misc.getBrightPlayerColor(), 200f, 20f, 0f);
        tableHeaderCol2Elem.addTooltipTo(new StringTooltipCreator("The originator of the design (such as a corporation or a faction), or, for more common designs, its general classification."), tempBtn, TooltipMakerAPI.TooltipLocation.BELOW);
        tableHeaderPanel.addUIElement(tableHeaderCol2Elem).rightOfTop(tableHeaderCol1Elem, 3f);

        TooltipMakerAPI tableHeaderCol3Elem = tableHeaderPanel.createUIElement(73f, 20f, false);
        tempBtn = tableHeaderCol3Elem.addAreaCheckbox("Parts", "sort_parts", Misc.getBasePlayerColor(), Misc.getDarkPlayerColor(), Misc.getBrightPlayerColor(), 73f, 20f, 0f);
        tableHeaderCol3Elem.addTooltipTo(new StringTooltipCreator("The number of parts required to remove the d-mod from the current ship."), tempBtn, TooltipMakerAPI.TooltipLocation.BELOW);
        tableHeaderPanel.addUIElement(tableHeaderCol3Elem).rightOfTop(tableHeaderCol2Elem, 3f);

        TooltipMakerAPI tableHeaderCol4Elem = tableHeaderPanel.createUIElement(120f, 20f, false);
        tempBtn = tableHeaderCol4Elem.addAreaCheckbox("Status", "sort_status", Misc.getBasePlayerColor(), Misc.getDarkPlayerColor(), Misc.getBrightPlayerColor(), 120f, 20f, 0f);
        tempSortIcon = this.mainPanel.createCustomPanel(20f, 20f, new ImagePlugin("graphics/ui/buttons/arrow_down2.png", 15f, 15f, Misc.getBasePlayerColor()));
        tempComp = tableHeaderCol4Elem.addCustomDoNotSetPosition(tempSortIcon);
        tempComp.getPosition().overlap2(tempBtn.getPosition());
        tempComp.getPosition().inRMid(-2f);
        tableHeaderCol4Elem.addTooltipTo(new DModStatusTooltipCreator(), tempBtn, TooltipMakerAPI.TooltipLocation.BELOW);
        tableHeaderPanel.addUIElement(tableHeaderCol4Elem).rightOfTop(tableHeaderCol3Elem, 3f);

        mainElem.addCustom(tableHeaderPanel, 0f).getPosition().setXAlignOffset(-5f);

        this.tableBodyPanel = this.mainPanel.createCustomPanel(width, height - 20f - 3f, null);
        createTableUI();
        mainElem.addCustom(this.tableBodyPanel, 3f);

        this.mainPanel.addUIElement(mainElem);
    }

    public void createTableUI() {
        List<String> dModsToRemove = this.dModPickerUI.getDModsToRemove();
        List<String> dModsToAdd = this.dModPickerUI.getDModsToAdd();
        ShipVariantAPI variant = this.ship.getVariant();
        boolean auto = Misc.isAutomated(variant);
        boolean civ = variant.getHullSpec().getHints().contains(ShipHullSpecAPI.ShipTypeHints.CIVILIAN);
        boolean phase = variant.getHullSpec().isPhase();
        boolean peakTime = variant.getHullSpec().getNoCRLossTime() < 10000;
        boolean shields = variant.getHullSpec().getDefenseType() == ShieldAPI.ShieldType.FRONT || variant.getHullSpec().getDefenseType() == ShieldAPI.ShieldType.OMNI;

        this.tableBodyElem = this.tableBodyPanel.createUIElement(this.width, this.height - 20f - 3f, true);
        for (HullModSpecAPI dMod : DModPickerUI.getAllDMods()) {
            String spritePath = "graphics/ui/buttons/lock20.png";
            Color color = Misc.getHighlightColor();
            if (dModsToRemove.contains(dMod.getId())) {
                spritePath = "graphics/ui/buttons/unlocked20.png";
            }
            if (dModsToAdd.contains(dMod.getId())) {
                color = Misc.getBasePlayerColor();
            }
            if (!variant.hasHullMod(dMod.getId()) && !dModsToRemove.contains(dMod.getId()) && !dModsToAdd.contains(dMod.getId())) {
                spritePath = "graphics/ui/buttons/unlocked20.png";
                color = Misc.getBasePlayerColor();
            }
            if (dMod.hasTag(Tags.HULLMOD_FIGHTER_BAY_DAMAGE) && variant.getHullSpec().getFighterBays() <= 0) {
                color = Misc.getNegativeHighlightColor();
            }
            if (dMod.hasTag(Tags.HULLMOD_DAMAGE_PHASE) && !variant.getHullSpec().isPhase()) {
                color = Misc.getNegativeHighlightColor();
            }
            if (dMod.hasTag(Tags.HULLMOD_CARRIER_ALWAYS) && !variant.isCarrier()) {
                color = Misc.getNegativeHighlightColor();
            }
            if (dMod.hasTag(Tags.HULLMOD_DAMAGE_STRUCT) && DModManager.getNumDMods(variant, Tags.HULLMOD_DAMAGE_STRUCT) > 0 && !dModsToAdd.contains(dMod.getId()) && !variant.hasHullMod(dMod.getId())) {
                color = Misc.getNegativeHighlightColor();
            }
            if (!peakTime && dMod.hasTag(Tags.HULLMOD_PEAK_TIME)) {
                color = Misc.getNegativeHighlightColor();
            }
            if (phase && dMod.hasTag(Tags.HULLMOD_NOT_PHASE)) {
                color = Misc.getNegativeHighlightColor();
            }
            if (auto && dMod.hasTag(Tags.HULLMOD_NOT_AUTO)) {
                color = Misc.getNegativeHighlightColor();
            }
            if (civ && dMod.hasTag(Tags.HULLMOD_NOT_CIV)) {
                color = Misc.getNegativeHighlightColor();
            }
            if (!civ && dMod.hasTag(Tags.HULLMOD_CIV_ONLY)) {
                color = Misc.getNegativeHighlightColor();
            }
            if (!shields && dMod.hasTag(Tags.HULLMOD_REQ_SHIELDS)) {
                color = Misc.getNegativeHighlightColor();
            }
            if (DModManager.getNumDMods(variant) >= DModManager.MAX_DMODS_FROM_COMBAT && !variant.hasHullMod(dMod.getId())) {
                color = Misc.getNegativeHighlightColor();
            }
            int partsTotal = DModPickerUI.getAvailableParts();
            int partsUsed = dModsToRemove.size() * variant.getHullSpec().getPartsPerDmod();
            int partsRemaining = partsTotal - partsUsed;
            if (partsRemaining - variant.getHullSpec().getPartsPerDmod() < 0 && !dModsToRemove.contains(dMod.getId()) && !dModsToAdd.contains(dMod.getId()) && variant.hasHullMod(dMod.getId())) {
                color = Misc.getNegativeHighlightColor();
            }

            CustomPanelAPI rowPanel = this.tableBodyPanel.createCustomPanel(this.width - 8f, 36f, this.dModPickerUI);
            TooltipMakerAPI rowButtonElem = rowPanel.createUIElement(this.width - 8f, 36f, false);
            ButtonAPI tempBtn = rowButtonElem.addButton("", dMod, Misc.getDarkPlayerColor(), new Color(0, 0, 0, 0), Alignment.MID, CutStyle.NONE, this.width - 8f, 36f, 0f);
            if (color == Misc.getNegativeHighlightColor()) {
                tempBtn.highlight();
                tempBtn.setHighlightBrightness(0.8f);
                tempBtn.setEnabled(false);
            }
            rowButtonElem.addTooltipTo(new DModTooltipCreator(dMod, this.ship), tempBtn, TooltipMakerAPI.TooltipLocation.RIGHT);
            rowPanel.addUIElement(rowButtonElem).setXAlignOffset(-1f);

            TooltipMakerAPI col1Elem = rowPanel.createUIElement(300f, 36f, false);
            TooltipMakerAPI colName = col1Elem.beginImageWithText(dMod.getSpriteName(), 32f);
            colName.addPara(dMod.getDisplayName(), color, 0f);
            col1Elem.addImageWithText(0f);
            rowPanel.addUIElement(col1Elem).setXAlignOffset(1f).setYAlignOffset(-2f);

            TooltipMakerAPI col2Elem = rowPanel.createUIElement(200f, 36f, false);
            LabelAPI label = col2Elem.addPara("---", Misc.getGrayColor(), 0f);
            label.setAlignment(Alignment.MID);
            label.getPosition().setSize(200f, 36f);
            col2Elem.getPosition().rightOfTop(col1Elem, 0f);
            rowPanel.addUIElement(col2Elem);

            TooltipMakerAPI col3Elem = rowPanel.createUIElement(73f, 36f, false);
            label = col3Elem.addPara(Misc.getWithDGS(this.ship.getHullSpec().getPartsPerDmod()), Misc.getHighlightColor(), 0f);
            label.setAlignment(Alignment.MID);
            label.getPosition().setSize(73f, 36f);
            col3Elem.getPosition().rightOfTop(col2Elem, 0f);
            rowPanel.addUIElement(col3Elem);

            TooltipMakerAPI col4Elem = rowPanel.createUIElement(120f, 36f, false);
            ImagePlugin imgPlugin = new ImagePlugin(spritePath, color);
            CustomPanelAPI imagePanel = rowPanel.createCustomPanel(120f, 36f, imgPlugin);
            col4Elem.addCustom(imagePanel, 0f);
            col4Elem.getPosition().rightOfTop(col3Elem, 0f);
            rowPanel.addUIElement(col4Elem);

            this.tableBodyElem.addCustom(rowPanel, 0f);
        }
        this.tableBodyPanel.addUIElement(this.tableBodyElem);

        this.tableBodyElem.getExternalScroller().getPosition().setWidth(this.width + 5f);
        this.tableBodyElem.getExternalScroller().setYOffset(this.lastYScrollerOffset);
    }

    public void recreateTableUI() {
        this.tableBodyPanel.getPosition().setSuspendRecompute(true);
        this.tableBodyPanel.removeComponent(this.tableBodyElem.getExternalScroller());
        createTableUI();
        this.tableBodyPanel.getPosition().setSuspendRecompute(false);
    }

    public void updateLastYScrollerOffset() {
        this.lastYScrollerOffset = this.tableBodyElem.getExternalScroller().getYOffset();
    }

    public CustomPanelAPI getMainPanel() {
        return this.mainPanel;
    }
}
