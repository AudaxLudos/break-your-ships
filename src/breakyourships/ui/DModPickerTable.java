package breakyourships.ui;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CustomUIPanelPlugin;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.loading.HullModSpecAPI;
import com.fs.starfarer.api.ui.*;
import com.fs.starfarer.api.util.Misc;

import java.awt.*;

public class DModPickerTable {
    private final ShipAPI ship;
    private final CustomPanelAPI mainPanel;
    private final TooltipMakerAPI mainElem;

    public DModPickerTable(float width, float height, ShipAPI ship, CustomUIPanelPlugin plugin) {
        this.ship = ship;
        BackgroundPlugin bgPlugin = new BackgroundPlugin();
        bgPlugin.setFullscreen(false);
        bgPlugin.setHasBackground(false);
        bgPlugin.setHasBorder(true);
        bgPlugin.setDrawTopBorder(false);
        bgPlugin.setBorderColor(Misc.getDarkPlayerColor());
        this.mainPanel = Global.getSettings().createCustom(width, height, bgPlugin);
        this.mainElem = this.mainPanel.createUIElement(width, height, false);

        CustomPanelAPI tableHeaderPanel = this.mainPanel.createCustomPanel(width, 20f, plugin);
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
        this.mainElem.addCustom(tableHeaderPanel, 0f).getPosition().setXAlignOffset(-5f);

        CustomPanelAPI tableBodyPanel = this.mainPanel.createCustomPanel(width, height - 20f - 3f, null);
        TooltipMakerAPI tableBodyElem = tableBodyPanel.createUIElement(width, height - 20f - 3f, true);
        for (HullModSpecAPI dMod : DModPickerUI.getModifiableDMods(ship.getVariant(), true)) {
            CustomPanelAPI rowPanel = tableBodyPanel.createCustomPanel(width, 36f, plugin);
            TooltipMakerAPI rowButtonElem = rowPanel.createUIElement(width, 36f, false);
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
            String spritePath = "graphics/ui/buttons/lock20.png";
            Color color = Misc.getHighlightColor();
            if (!this.ship.getVariant().hasHullMod(dMod.getId())) {
                color = Misc.getStoryOptionColor();
            }
            ImagePlugin imgPlugin = new ImagePlugin(spritePath, color);
            CustomPanelAPI imagePanel = rowPanel.createCustomPanel(120f, 36f, imgPlugin);
            col4Elem.addCustom(imagePanel, 0f);
            col4Elem.getPosition().rightOfTop(col3Elem, 0f);
            rowPanel.addUIElement(col4Elem);

            tableBodyElem.addCustom(rowPanel, 0f);
        }
        tableBodyPanel.addUIElement(tableBodyElem).inMid();
        this.mainElem.addCustom(tableBodyPanel, 3f);

        this.mainPanel.addUIElement(this.mainElem);
    }

    public CustomPanelAPI getMainPanel() {
        return this.mainPanel;
    }
}
