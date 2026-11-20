package breakyourships.ui;

import breakyourships.utils.ReflectionUtils;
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
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

import java.awt.*;
import java.util.List;

public class DModPickerPanel extends BaseCustomUIPanelPlugin implements ooOO.o {
    public static final float SCREEN_WIDTH = Global.getSettings().getScreenWidth();
    public static final float SCREEN_HEIGHT = Global.getSettings().getScreenHeight();
    private final CustomPanelAPI mainPanel;
    private final ShipAPI ship;
    private final UIPanelAPI refitPanel;
    private final UIPanelAPI shipPanel;
    private final UIPanelAPI shipStatsPanel;
    private int numCaps = 0;
    private int numVents = 0;


    public DModPickerPanel(ShipAPI ship, UIPanelAPI refitPanel, UIPanelAPI modsPanel, UIPanelAPI shipPanel) {
        this.ship = ship;
        this.refitPanel = refitPanel;
        this.shipPanel = shipPanel;

        float width = this.refitPanel.getWidth();
        float height = this.refitPanel.getHeight();

        BackgroundPlugin bgPlugin = new BackgroundPlugin();
        bgPlugin.setBackgroundColor(new Color(0, 0, 0, 210));
        this.mainPanel = Global.getSettings().createCustom(width, height, bgPlugin);
        TooltipMakerAPI mainElem = this.mainPanel.createUIElement(width, height, false);

        // D-mod picker display START
        CustomPanelAPI tableHeaderPanel = this.mainPanel.createCustomPanel(702f, 20f, null);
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

        CustomPanelAPI tableBodyPanel = this.mainPanel.createCustomPanel(702f, 500f, null);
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
            label = col3Elem.addPara(Misc.getWithDGS(dMod.getCostFor(ship.getHullSize())), Misc.getHighlightColor(), 0f);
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

        // Ship stats display START
        HullVariantSpec variant = (HullVariantSpec) ReflectionUtils.invoke("getCurrentVariant", shipPanel, new Object[]{}, null, null);
        this.numCaps = variant.getNumFluxCapacitors();
        this.numVents = variant.getNumFluxVents();
        this.shipStatsPanel = (UIPanelAPI) ReflectionUtils.INSTANCE.instantiate(modsPanel.getClass(), refitPanel);
        ReflectionUtils.invoke("syncWithVariant", this.shipStatsPanel, new Object[]{variant}, null, 1);
        ReflectionUtils.invoke("syncWithVariant", this.shipStatsPanel, new Object[]{variant}, null, 1);
        // Default reflection invoke call doesn't seem to work here
        ReflectionUtils.INSTANCE.getMethod("setDelegate", ooOO.class, null, null, null).invoke(shipStatsPanel, this);
        UIPanelAPI modsWidget = (UIPanelAPI) ReflectionUtils.invoke("getMods", this.shipStatsPanel, new Object[]{}, null, null);
        modsWidget.setOpacity(0f); // Hide hullmods list and buttons
        mainElem.addCustomDoNotSetPosition(this.shipStatsPanel).getPosition().inTR(-2f, 36f);
        // Ship stats display END

        this.mainPanel.addUIElement(mainElem).setXAlignOffset(-5f).setYAlignOffset(-3f);
    }

    @Override
    public void renderBelow(float alphaMult) {
        // float x = 0f;
        // float y = 0f;
        // float height = SCREEN_HEIGHT;
        // float width = SCREEN_WIDTH;
        // Color color = new Color(0, 0, 0, 255);
        // GL11.glDisable(GL11.GL_TEXTURE_2D);
        // GL11.glEnable(GL11.GL_BLEND);
        // GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        //
        // GL11.glColor4ub((byte) color.getRed(),
        //         (byte) color.getGreen(),
        //         (byte) color.getBlue(),
        //         (byte) (color.getAlpha() * 0.5f));
        //
        // GL11.glBegin(GL11.GL_QUADS);
        // {
        //     GL11.glVertex2f(x, y);
        //     GL11.glVertex2f(x, y + height);
        //     GL11.glVertex2f(x + width, y + height);
        //     GL11.glVertex2f(x + width, y);
        // }
        // GL11.glEnd();
    }

    @Override
    public void processInput(List<InputEventAPI> events) {
        for (InputEventAPI event : events) {
            if (event.getEventValue() == Keyboard.KEY_ESCAPE) {
                dismissUI();
            }
            event.consume();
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
        hullVariantSpec.setNumFluxCapacitors(this.numCaps);
        hullVariantSpec.setNumFluxVents(this.numVents);
        syncUIWithVariant();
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
        ReflectionUtils.invoke("syncWithVariant", this.refitPanel, new Object[]{hullVariantSpec}, null, 1);
        ReflectionUtils.invoke("syncWithVariant", this.shipStatsPanel, new Object[]{hullVariantSpec}, null, 1);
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
