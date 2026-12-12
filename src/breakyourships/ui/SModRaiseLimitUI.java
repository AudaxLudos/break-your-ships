package breakyourships.ui;

import breakyourships.ui.plugins.BackgroundPlugin;
import breakyourships.utils.ReflectionUtils;
import breakyourships.utils.UIUtils;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.BaseCustomUIPanelPlugin;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipVariantAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.input.InputEventAPI;
import com.fs.starfarer.api.ui.*;
import com.fs.starfarer.api.util.Misc;
import org.lwjgl.input.Keyboard;
import org.lwjgl.util.vector.Vector2f;

import java.awt.*;
import java.util.List;

public class SModRaiseLimitUI extends BaseCustomUIPanelPlugin {
    private final CustomPanelAPI mainPanel;
    private final ShipAPI ship;
    private final UIPanelAPI coreUI;
    private final UIPanelAPI refitPanel;
    private final UIPanelAPI shipDisplay;
    private final UIPanelAPI designDisplay;

    public SModRaiseLimitUI(ShipAPI ship, UIPanelAPI coreUI) {
        this.ship = ship;
        this.coreUI = coreUI;
        this.refitPanel = UIUtils.getRefitUI();
        this.shipDisplay = UIUtils.getShipDisplay();
        this.designDisplay = UIUtils.getRefitDesignDisplay();

        BackgroundPlugin bgPlugin = new BackgroundPlugin();
        bgPlugin.setConsumeEvents(true);
        bgPlugin.setBackgroundColor(new Color(0, 0, 0, 170));
        bgPlugin.setHasTexBorder(true);
        this.mainPanel = Global.getSettings().createCustom(550f, 180f, bgPlugin);
        CustomPanelAPI contentPanel = this.mainPanel.createCustomPanel(550f, 180f, this);
        TooltipMakerAPI contentElem = contentPanel.createUIElement(550f - 20f, 180f - 30f, false);
        contentElem.setParaInsigniaLarge();
        contentElem.addPara("Increasing the s-mod limit of this ship by %s will cost you %s story points and will not grant any bonus experience.", 0f,
                new Color[]{Misc.getHighlightColor(), Misc.getStoryOptionColor(), Misc.getStoryOptionColor()},
                Misc.getWithDGS(1), Misc.getWithDGS(getStoryPointCost(ship.getVariant())), "story points");
        contentElem.setParaSmallInsignia();
        contentElem.addPara("Each time the s-mod limit is raised, the story point cost of the next upgrade doubles.", 10f, Misc.getStoryOptionColor(), "story point");
        contentElem.addPara("You have %s story points.", 10f, Misc.getStoryOptionColor(), Misc.getWithDGS(Global.getSector().getPlayerStats().getStoryPoints()), "story points");
        contentPanel.addUIElement(contentElem).inMid();
        TooltipMakerAPI buttonsElem = contentPanel.createUIElement(320f, 25f, false);
        buttonsElem.setButtonFontOrbitron20();
        ButtonAPI tempBtn = buttonsElem.addButton("Confirm", "action_confirm", Misc.getBasePlayerColor(), Misc.getDarkPlayerColor(), Alignment.MID, CutStyle.TL_BR, 150f, 25f, 0f);
        buttonsElem.addButton("Cancel", "action_cancel", Misc.getBasePlayerColor(), Misc.getDarkPlayerColor(), Alignment.MID, CutStyle.TL_BR, 150f, 25f, 0f).getPosition().rightOfTop(tempBtn, 10f);
        contentPanel.addUIElement(buttonsElem).inBR(10f, 10f).setHeight(25f);
        this.mainPanel.addComponent(contentPanel);
    }

    public static String getVariantCustomTag(ShipVariantAPI variant) {
        String tag = "";
        if (!variant.getTags().isEmpty()) {
            for (String t : variant.getTags()) {
                if (t.contains("bys_max_smod_limit")) {
                    tag = t;
                    break;
                }
            }
        }

        if (tag.isEmpty()) {
            tag = "bys_max_smod_limit:0";
            variant.addTag(tag);
        }

        return tag;
    }

    public static int getStoryPointCost(ShipVariantAPI variant) {
        String tag = getVariantCustomTag(variant);
        int maxSModLimit = Integer.parseInt(tag.replaceAll("[^0-9]", ""));
        ++maxSModLimit;

        return Math.round((float) Math.pow(2, maxSModLimit));
    }

    public static void increaseSModLimit(ShipVariantAPI variant) {
        String tag = getVariantCustomTag(variant);
        int maxSModLimit = Integer.parseInt(tag.replaceAll("[^0-9]", ""));
        ++maxSModLimit;

        variant.removeTag(tag);
        variant.addTag("bys_max_smod_limit:" + maxSModLimit);
    }

    public static void installSModTracker(ShipVariantAPI variant) {
        if (!variant.hasHullMod("bys_overclocked")) {
            variant.addPermaMod("bys_overclocked", false);
        }
    }

    public static boolean canAffordStoryPointsCost(ShipVariantAPI variant) {
        return Global.getSector().getPlayerStats().getStoryPoints() >= getStoryPointCost(variant);
    }

    public static int getMaxSModLimit(FleetMemberAPI fleetMember) {
        String tag = "";
        if (fleetMember == null) {
            return 0;
        }
        ShipVariantAPI variant = fleetMember.getVariant();
        if (variant != null) {
            tag = getVariantCustomTag(variant);
        }

        int maxSModLimit = 0;
        if (!tag.isEmpty()) {
            maxSModLimit = Integer.parseInt(tag.replaceAll("[^0-9]", ""));
        }

        return maxSModLimit;
    }

    @Override
    public void buttonPressed(Object buttonId) {
        if (buttonId == "action_confirm") {
            ShipVariantAPI variant = this.ship.getVariant();
            Global.getSoundPlayer().playSound("ui_char_spent_story_point", 1f, 1f, Global.getSoundPlayer().getListenerPos(), new Vector2f());
            Global.getSector().getPlayerStats().spendStoryPoints(getStoryPointCost(variant), true, null, true, 0f, null);
            increaseSModLimit(variant);
            installSModTracker(variant);

            Global.getSector().getPlayerFleet().getFleetData().setSyncNeeded();
            Global.getSector().getPlayerFleet().getFleetData().syncIfNeeded();
            ReflectionUtils.invoke("saveCurrentVariant", this.refitPanel, new Object[]{}, null, 0);
            ReflectionUtils.invoke("syncWithCurrentVariant", this.refitPanel, new Object[]{}, null, 0);
            ReflectionUtils.invoke("setForceSetMemberNextCall", this.refitPanel, new Object[]{true}, null, 0);
            ReflectionUtils.invoke("setFleetMember", this.shipDisplay, new Object[]{this.ship.getFleetMember()}, null, 1);
            ReflectionUtils.invoke("setFleetMember", this.designDisplay, new Object[]{this.ship.getFleetMember()}, null, 1);
            ReflectionUtils.invoke("setForceSetMemberNextCall", this.refitPanel, new Object[]{false}, null, 0);
            ReflectionUtils.invoke("syncWithCurrentVariant", this.refitPanel, new Object[]{}, null, 0);

            // Vanilla code does this but may not be needed at all
            Global.getSector().getPlayerFleet().getFleetData().setSyncNeeded();
            Global.getSector().getPlayerFleet().getFleetData().syncIfNeeded();
            ReflectionUtils.invoke("syncWithCurrentVariant", this.refitPanel, new Object[]{}, null, 0);

            dismissUI();
        } else if (buttonId == "action_cancel") {
            dismissUI();
        }
    }

    @Override
    public void processInput(List<InputEventAPI> events) {
        for (InputEventAPI event : events) {
            if (event.isKeyboardEvent() && event.getEventValue() == Keyboard.KEY_ESCAPE) {
                dismissUI();
            }
        }
    }

    public void dismissUI() {
        this.coreUI.removeComponent(this.mainPanel);
    }

    public CustomPanelAPI getMainPanel() {
        return this.mainPanel;
    }
}
