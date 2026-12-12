package breakyourships.ui;

import breakyourships.ui.plugins.BackgroundPlugin;
import breakyourships.ui.plugins.ImagePlugin;
import breakyourships.ui.tooltips.DModTooltipCreator;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.BaseCustomUIPanelPlugin;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.input.InputEventAPI;
import com.fs.starfarer.api.loading.HullModSpecAPI;
import com.fs.starfarer.api.ui.*;
import com.fs.starfarer.api.util.FaderUtil;
import com.fs.starfarer.api.util.Misc;

import java.awt.*;
import java.util.List;

public class DModPickerTableRow extends BaseCustomUIPanelPlugin {
    private final ShipAPI ship;
    private final HullModSpecAPI dMod;
    private final DModPickerUI dModPickerUI;
    private final CustomPanelAPI mainPanel;
    private final LabelAPI nameLabel;
    private final CustomPanelAPI lockedIconPanel;
    private final CustomPanelAPI unlockedIconPanel;
    private final CustomPanelAPI hoverBg;
    private final FaderUtil hoverFader = new FaderUtil(0f, 0.05f, 0.25f);
    private final FaderUtil flashFader = new FaderUtil(0f, 0.01f, 0.3f);
    private boolean mouseOver = false;

    public DModPickerTableRow(float width, ShipAPI ship, HullModSpecAPI dMod, DModPickerUI dModPickerUI) {
        this.ship = ship;
        this.dMod = dMod;
        this.dModPickerUI = dModPickerUI;

        this.mainPanel = Global.getSettings().createCustom(width - 8f, 36f, this);

        TooltipMakerAPI rowButtonElem = this.mainPanel.createUIElement(width - 8f, 36f, false);
        Color transparent = new Color(0, 0, 0, 0);
        ButtonAPI tempBtn = rowButtonElem.addButton("", dMod, new Color(0, 0, 0, 255), transparent, Alignment.MID, CutStyle.NONE, width - 8f, 36f, 0f);
        tempBtn.setGlowBrightness(0f);
        tempBtn.setFlashBrightness(0f);
        tempBtn.setHighlightBrightness(0f);
        tempBtn.setQuickMode(true);
        rowButtonElem.addTooltipTo(new DModTooltipCreator(dMod, this.ship), tempBtn, TooltipMakerAPI.TooltipLocation.RIGHT);
        this.mainPanel.addUIElement(rowButtonElem);

        // Hover/press highlight. Its opacity follows the hover and press faders (see advance()), so it is
        // fully invisible when idle and the refit ship display shows through the table.
        TooltipMakerAPI col0Elem = this.mainPanel.createUIElement(width - 8f, 36f, false);
        BackgroundPlugin testBgPlugin = new BackgroundPlugin();
        testBgPlugin.setBackgroundFullscreen(false);
        testBgPlugin.setBackgroundAdditive(true);
        testBgPlugin.setBackgroundColor(new Color(31, 94, 112, 175));
        this.hoverBg = this.mainPanel.createCustomPanel(width - 8f, 36f, testBgPlugin);
        this.hoverBg.setOpacity(0f);
        col0Elem.addCustom(this.hoverBg, 0f);
        this.mainPanel.addUIElement(col0Elem);

        TooltipMakerAPI col1Elem = this.mainPanel.createUIElement(300f, 36f, false);
        TooltipMakerAPI colName = col1Elem.beginImageWithText(dMod.getSpriteName(), 32f);
        this.nameLabel = colName.addPara(dMod.getDisplayName(), Misc.getTextColor(), 1f);
        col1Elem.addImageWithText(0f).getPosition().setXAlignOffset(7f).setYAlignOffset(-2f);
        this.mainPanel.addUIElement(col1Elem);

        TooltipMakerAPI col2Elem = this.mainPanel.createUIElement(200f, 36f, false);
        LabelAPI label = col2Elem.addPara("---", Misc.getGrayColor(), 0f);
        label.setAlignment(Alignment.MID);
        label.getPosition().setSize(200f, 36f);
        col2Elem.getPosition().rightOfTop(col1Elem, 0f);
        this.mainPanel.addUIElement(col2Elem);

        TooltipMakerAPI col3Elem = this.mainPanel.createUIElement(73f, 36f, false);
        label = col3Elem.addPara(Misc.getWithDGS(this.ship.getHullSpec().getPartsPerDmod()), Misc.getHighlightColor(), 0f);
        label.setAlignment(Alignment.MID);
        label.getPosition().setSize(73f, 36f);
        col3Elem.getPosition().rightOfTop(col2Elem, 0f);
        this.mainPanel.addUIElement(col3Elem);

        TooltipMakerAPI col4Elem = this.mainPanel.createUIElement(120f, 36f, false);
        ImagePlugin tempPlugin = new ImagePlugin("graphics/ui/buttons/lock20.png", Misc.getHighlightColor());
        this.lockedIconPanel = this.mainPanel.createCustomPanel(120f, 36f, tempPlugin);
        this.lockedIconPanel.setOpacity(0f);
        col4Elem.addCustomDoNotSetPosition(this.lockedIconPanel).getPosition().inTL(0f, 0f);
        tempPlugin = new ImagePlugin("graphics/ui/buttons/unlocked20.png", Misc.getHighlightColor());
        this.unlockedIconPanel = this.mainPanel.createCustomPanel(120f, 36f, tempPlugin);
        this.unlockedIconPanel.setOpacity(0f);
        col4Elem.addCustomDoNotSetPosition(this.unlockedIconPanel).getPosition().inTL(0f, 0f);
        col4Elem.getPosition().rightOfTop(col3Elem, 0f);
        this.mainPanel.addUIElement(col4Elem);
    }

    @Override
    public void advance(float amount) {
        if (this.mouseOver) {
            this.hoverFader.fadeIn();
        } else {
            this.hoverFader.fadeOut();
        }
        this.hoverFader.advance(amount);
        if (this.flashFader.isFadedIn()) {
            this.flashFader.fadeOut();
        }
        this.flashFader.advance(amount);
        // Hover glow strength 0.2, click flash 0.3 (tweak these to taste)
        this.hoverBg.setOpacity(Math.min(1f, this.hoverFader.getBrightness() * 0.75f + this.flashFader.getBrightness() * 0.25f));

        if (this.ship.getVariant().hasHullMod(this.dMod.getId())) {
            this.nameLabel.setColor(Misc.getHighlightColor());
            ((ImagePlugin) this.lockedIconPanel.getPlugin()).setColor(Misc.getHighlightColor());
            this.lockedIconPanel.setOpacity(1f);
            this.unlockedIconPanel.setOpacity(0f);
        }
        if (this.dModPickerUI.getDModsToRemove().contains(this.dMod.getId())) {
            this.nameLabel.setColor(Misc.getHighlightColor());
            ((ImagePlugin) this.unlockedIconPanel.getPlugin()).setColor(Misc.getHighlightColor());
            this.unlockedIconPanel.setOpacity(1f);
            this.lockedIconPanel.setOpacity(0f);
        }
        if (!this.ship.getVariant().hasHullMod(this.dMod.getId()) && !this.dModPickerUI.getDModsToRemove().contains(this.dMod.getId())) {
            this.nameLabel.setColor(Misc.getBasePlayerColor());
            ((ImagePlugin) this.unlockedIconPanel.getPlugin()).setColor(Misc.getBasePlayerColor());
            this.unlockedIconPanel.setOpacity(1f);
            this.lockedIconPanel.setOpacity(0f);
        }
        if (this.ship.getVariant().hasHullMod(this.dMod.getId()) && this.dModPickerUI.getDModsToAdd().contains(this.dMod.getId())) {
            this.nameLabel.setColor(Misc.getBasePlayerColor());
            ((ImagePlugin) this.lockedIconPanel.getPlugin()).setColor(Misc.getBasePlayerColor());
            this.lockedIconPanel.setOpacity(1f);
            this.unlockedIconPanel.setOpacity(0f);
        }
        if (this.dModPickerUI.getDModCannotModifyReason(this.dMod) != null && !this.dModPickerUI.getDModsToAdd().contains(this.dMod.getId())) {
            this.nameLabel.setColor(Misc.getNegativeHighlightColor());
            ((ImagePlugin) this.lockedIconPanel.getPlugin()).setColor(Misc.getNegativeHighlightColor());
            ((ImagePlugin) this.unlockedIconPanel.getPlugin()).setColor(Misc.getNegativeHighlightColor());
        }
    }

    @Override
    public void processInput(List<InputEventAPI> events) {
        for (InputEventAPI event : events) {
            this.mouseOver = this.mainPanel.getPosition().containsEvent(event);
        }
    }

    @Override
    public void buttonPressed(Object buttonId) {
        this.flashFader.fadeIn();
        this.dModPickerUI.buttonPressed(buttonId);
    }

    public CustomPanelAPI getMainPanel() {
        return this.mainPanel;
    }

    public HullModSpecAPI getDMod() {
        return this.dMod;
    }
}
