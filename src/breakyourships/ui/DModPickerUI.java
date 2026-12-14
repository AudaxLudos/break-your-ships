package breakyourships.ui;

import breakyourships.ui.plugins.BackgroundPlugin;
import breakyourships.utils.ReflectionUtils;
import breakyourships.utils.UIUtils;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.combat.ShieldAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipHullSpecAPI;
import com.fs.starfarer.api.combat.ShipVariantAPI;
import com.fs.starfarer.api.impl.campaign.DModManager;
import com.fs.starfarer.api.impl.campaign.ids.Commodities;
import com.fs.starfarer.api.impl.campaign.ids.Tags;
import com.fs.starfarer.api.input.InputEventAPI;
import com.fs.starfarer.api.loading.HullModSpecAPI;
import com.fs.starfarer.api.ui.ButtonAPI;
import com.fs.starfarer.api.ui.CustomPanelAPI;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import com.fs.starfarer.api.ui.UIPanelAPI;
import com.fs.starfarer.api.util.Misc;

import org.apache.log4j.Logger;
import org.lwjgl.input.Keyboard;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class DModPickerUI extends BaseCustomUIPanelPlugin {
    public static final Logger log = Global.getLogger(DModPickerUI.class);
    private final ShipAPI ship;
    private final UIPanelAPI coreUI;
    private final UIPanelAPI refitPanel;
    private final List<String> dModsToRemove = new ArrayList<>();
    private final List<String> dModsToAdd = new ArrayList<>();
    private final List<String> originalDMods;
    private final UIPanelAPI shipDisplay;
    private CustomPanelAPI mainPanel;
    private UIPanelAPI designDisplay;
    private UIPanelAPI shipOpDisplay;
    private UIPanelAPI shipStatsDisplay;
    private DModPickerInfo infoWidget;
    private DModPickerTable tableWidget;
    private int origNumCaps = 0;
    private int origNumVents = 0;

    public DModPickerUI(ShipAPI ship, UIPanelAPI coreUI, UIPanelAPI refitPanel) {
        this.ship = ship;
        this.coreUI = coreUI;
        this.refitPanel = refitPanel;
        this.originalDMods = this.ship.getVariant().getSortedMods().stream().filter(s -> Global.getSettings().getHullModSpec(s).hasTag(Tags.HULLMOD_DMOD)).sorted(String::compareToIgnoreCase).toList();
        this.shipDisplay = UIUtils.getShipDisplay();
        if (this.shipDisplay == null) {
            log.error("Failed to get refit ship display");
            return;
        }
        this.designDisplay = UIUtils.getRefitDesignDisplay();
        if (this.designDisplay == null) {
            log.error("Failed to get refit design display");
            return;
        }

        float width = this.refitPanel.getWidth();
        float height = this.refitPanel.getHeight();
        ShipVariantAPI variant = this.ship.getVariant();
        this.origNumCaps = variant.getNumFluxCapacitors();
        this.origNumVents = variant.getNumFluxVents();

        BackgroundPlugin bgPlugin = new BackgroundPlugin();
        bgPlugin.setConsumeEvents(true);
        bgPlugin.setBackgroundColor(new Color(0, 0, 0, 210));
        this.mainPanel = Global.getSettings().createCustom(width, height, bgPlugin);
        TooltipMakerAPI mainElem = this.mainPanel.createUIElement(width, height, false);

        this.tableWidget = new DModPickerTable(702f, 531f, this.ship, this);
        for (HullModSpecAPI dMod : DModManager.getModsWithTags(Tags.HULLMOD_DMOD)) {
            this.tableWidget.addRow(new DModPickerTableRow(702f, this.ship, dMod, this));
        }
        this.tableWidget.sort("sort_hullmod");
        this.tableWidget.sort("sort_hullmod");
        this.tableWidget.recreateTableUI();
        mainElem.addCustom(this.tableWidget.getMainPanel(), 0f);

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
        mainElem.addCustomDoNotSetPosition(this.shipOpDisplay).getPosition().rightOfTop(this.tableWidget.getMainPanel(), 10f);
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
        // The stats display's delegate interface is obfuscated (and renamed between game versions), so implement
        // it at runtime: its notifyRefitVariantChanged() is forwarded to ours.
        if (!ReflectionUtils.setInterfaceDelegate(this.shipStatsDisplay, "setDelegate", this, "notifyRefitVariantChanged")) {
            log.error("Failed to set ship stats display delegate");
        }
        UIPanelAPI modsWidget = (UIPanelAPI) ReflectionUtils.invoke("getMods", this.shipStatsDisplay, new Object[]{}, null, null);
        if (modsWidget == null) {
            log.error("Failed to get refit ship mods display");
            return;
        }
        modsWidget.setOpacity(0f); // Hide hullmods list and buttons
        // D-mod actions info START
        this.infoWidget = new DModPickerInfo(this.shipOpDisplay.getWidth() - 29f, this.shipStatsDisplay.getHeight() + 17f, this);
        this.shipStatsDisplay.addComponent(this.infoWidget.getMainPanel()).relativeTo2(modsWidget, 1f, 1f, -1f, -1f, -5f, 0f);
        // D-mod actions info END

        mainElem.addCustomDoNotSetPosition(this.shipStatsDisplay).getPosition().belowRight(this.shipOpDisplay, 3f);
        // Ship stats display END

        this.mainPanel.addUIElement(mainElem);
    }

    public static int getAvailableParts() {
        float partsTotal = 0;
        CampaignFleetAPI playerFleet = Global.getSector().getPlayerFleet();
        if (playerFleet != null) {
            partsTotal += playerFleet.getCargo().getCommodityQuantity(Commodities.PARTS);
        }
        InteractionDialogAPI dialog = Global.getSector().getCampaignUI().getCurrentInteractionDialog();
        if (dialog != null) {
            SectorEntityToken marketEntity = Global.getSector().getCampaignUI().getCurrentInteractionDialog().getInteractionTarget();
            if (marketEntity instanceof MarketAPI market) {
                partsTotal += Misc.getStorage(market).getCargo().getCommodityQuantity(Commodities.PARTS);
            }
        }
        return Math.round(partsTotal);
    }

    public static void removeParts(int quantity) {
        CampaignFleetAPI playerFleet = Global.getSector().getPlayerFleet();
        if (playerFleet != null) {
            int i = Math.round(playerFleet.getCargo().getCommodityQuantity("parts"));
            playerFleet.getCargo().removeCommodity(Commodities.PARTS, Math.min(i, quantity));
            quantity -= i;
        }
        if (quantity <= 0) {
            return;
        }
        InteractionDialogAPI dialog = Global.getSector().getCampaignUI().getCurrentInteractionDialog();
        if (dialog != null) {
            SectorEntityToken marketEntity = Global.getSector().getCampaignUI().getCurrentInteractionDialog().getInteractionTarget();
            if (marketEntity instanceof MarketAPI market) {
                int i = Math.round(Misc.getStorage(market).getCargo().getCommodityQuantity(Commodities.PARTS));
                Misc.getStorage(market).getCargo().removeCommodity(Commodities.PARTS, Math.min(i, quantity));
            }
        }
    }

    @Override
    public void processInput(List<InputEventAPI> events) {
        for (InputEventAPI event : events) {
            if (event.isKeyboardEvent() && event.getEventValue() == Keyboard.KEY_ESCAPE) {
                resetVariant();
                dismissUI();
            }
        }
    }

    @Override
    public void buttonPressed(Object buttonId) {
        ShipVariantAPI variant = this.ship.getVariant();

        if (buttonId instanceof String s && s.contains("sort_")) {
            this.tableWidget.sort(s);
            for (ButtonAPI btn : this.tableWidget.getHeaderButtons()) {
                if (btn.getCustomData() == s) {
                    btn.setChecked(false);
                    btn.flash(false, 0f, 0.5f);
                }
            }
        } else if (buttonId instanceof HullModSpecAPI hullModSpec) {
            if (getDModCannotModifyReason(hullModSpec) == null) {
                String hullmodId = hullModSpec.getId();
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
            } else {
                Global.getSector().getCampaignUI().getMessageDisplay().addMessage(getDModCannotModifyReason(hullModSpec), Misc.getNegativeHighlightColor());
            }
        } else if (buttonId == "action_repair_all") {
            for (String hullmodId : this.dModsToAdd) {
                DModManager.removeDMod(variant, hullmodId);
            }
            this.dModsToAdd.clear();
            int partsRemaining = getAvailableParts() - this.dModsToRemove.size() * variant.getHullSpec().getPartsPerDmod();
            for (String hullmodId : this.originalDMods) {
                HullModSpecAPI hullModSpec = Global.getSettings().getHullModSpec(hullmodId);
                if (!this.dModsToRemove.contains(hullmodId) && variant.hasHullMod(hullmodId) && partsRemaining - variant.getHullSpec().getPartsPerDmod() >= 0) {
                    this.dModsToRemove.add(hullModSpec.getId());
                    DModManager.removeDMod(variant, hullmodId);
                    partsRemaining -= variant.getHullSpec().getPartsPerDmod();
                } else {
                    if (partsRemaining - variant.getHullSpec().getPartsPerDmod() < 0) {
                        Global.getSector().getCampaignUI().getMessageDisplay().addMessage("Not enough Domain-grade parts", Misc.getNegativeHighlightColor());
                        break;
                    }
                }
            }
        } else if (buttonId == "action_reset") {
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
            if (DModManager.getNumDMods(variant) > 0) {
                DModManager.setDHull(variant);
            } else {
                ShipHullSpecAPI hullSpec = variant.getHullSpec().getDParentHull();
                if (!variant.getHullSpec().isDefaultDHull() && !variant.getHullSpec().isRestoreToBase()) {
                    hullSpec = variant.getHullSpec().getBaseHull();
                }
                if (hullSpec != null) {
                    variant.setHullSpecAPI(hullSpec);
                    for (String str : variant.getHullMods()) {
                        if (DModManager.getMod(str).hasTag(Tags.HULLMOD_DMOD)) {
                            if (hullSpec.isBuiltInMod(str)) {
                                variant.removePermaMod(str);
                                variant.addSuppressedMod(str);
                                continue;
                            }
                            variant.removePermaMod(str);
                            variant.removeMod(str);
                        }
                    }
                }
            }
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

            removeParts(this.dModsToRemove.size() * variant.getHullSpec().getPartsPerDmod());
            this.ship.getFleetMember().getRepairTracker().applyCREvent(-this.dModsToAdd.size() * 0.2f, "Added new d-mods");

            dismissUI();
            return;
        } else if (buttonId == "action_cancel") {
            resetVariant();
            dismissUI();
            return;
        }

        syncUIWithVariant();
        this.infoWidget.recreateUI();
        this.tableWidget.updateLastYScrollerOffset();
        this.tableWidget.recreateTableUI();
    }

    public String getDModCannotModifyReason(HullModSpecAPI dMod) {
        ShipVariantAPI variant = this.ship.getVariant();
        boolean auto = Misc.isAutomated(variant);
        boolean civ = variant.getHullSpec().getHints().contains(ShipHullSpecAPI.ShipTypeHints.CIVILIAN);
        boolean phase = variant.getHullSpec().isPhase();
        boolean peakTime = variant.getHullSpec().getNoCRLossTime() < 10000;
        boolean shields = variant.getHullSpec().getDefenseType() == ShieldAPI.ShieldType.FRONT || variant.getHullSpec().getDefenseType() == ShieldAPI.ShieldType.OMNI;
        boolean tradeOpen = Global.getSector().getCampaignUI().getCore2().getTradeMode() == CampaignUIAPI.CoreUITradeMode.OPEN;
        boolean docked = ReflectionUtils.invoke("getOther", this.coreUI, new Object[]{}, null, null) instanceof SectorEntityToken s && s.getMarket() != null && !s.getMarket().isPlanetConditionMarketOnly();
        int partsTotal = DModPickerUI.getAvailableParts();
        int partsUsed = this.dModsToRemove.size() * variant.getHullSpec().getPartsPerDmod();
        int partsRemaining = partsTotal - partsUsed - variant.getHullSpec().getPartsPerDmod();

        if (this.originalDMods.contains(dMod.getId()) && variant.hasHullMod(dMod.getId()) && (!tradeOpen || !docked)) {
            return "Must be legally docked at a market to repair d-mods";
        }
        if (DModManager.getNumDMods(variant) >= DModManager.MAX_DMODS_FROM_COMBAT && !variant.hasHullMod(dMod.getId())) {
            return "Maximum amount of d-mods reached";
        }
        if (partsRemaining < 0 && variant.hasHullMod(dMod.getId()) && !this.dModsToAdd.contains(dMod.getId())) {
            return "Not enough Domain-grade parts";
        }
        if (dMod.hasTag(Tags.HULLMOD_FIGHTER_BAY_DAMAGE) && variant.getHullSpec().getFighterBays() <= 0) {
            return "Can only be added on ships with fighter bays";
        }
        if (dMod.hasTag(Tags.HULLMOD_DAMAGE_PHASE) && !variant.getHullSpec().isPhase()) {
            return "Can only be added on phase ships";
        }
        if (dMod.hasTag(Tags.HULLMOD_CARRIER_ALWAYS) && !variant.isCarrier()) {
            return "Ship is not a carrier";
        }
        if (dMod.hasTag(Tags.HULLMOD_DAMAGE_STRUCT) && DModManager.getNumDMods(variant, Tags.HULLMOD_DAMAGE_STRUCT) > 0 && !this.dModsToAdd.contains(dMod.getId()) && !variant.hasHullMod(dMod.getId())) {
            return "Ship already has structural damage";
        }
        if (!peakTime && dMod.hasTag(Tags.HULLMOD_PEAK_TIME)) {
            return "Cannot be added on phase ships";
        }
        if (phase && dMod.hasTag(Tags.HULLMOD_NOT_PHASE)) {
            return "Cannot be added on phase ships";
        }
        if (auto && dMod.hasTag(Tags.HULLMOD_NOT_AUTO)) {
            return "Cannot be added on automated ships";
        }
        if (civ && dMod.hasTag(Tags.HULLMOD_NOT_CIV)) {
            return "Ship is not a civilian ship";
        }
        if (!civ && dMod.hasTag(Tags.HULLMOD_CIV_ONLY)) {
            return "Can only be added on civilian ships";
        }
        if (!shields && dMod.hasTag(Tags.HULLMOD_REQ_SHIELDS)) {
            return "Can only be added on ships with shields";
        }
        return null;
    }

    public void dismissUI() {
        this.dModsToRemove.clear();
        this.dModsToAdd.clear();
        this.coreUI.removeComponent(this.mainPanel);
    }

    public void resetVariant() {
        ShipVariantAPI variant = this.ship.getVariant();
        variant.setNumFluxCapacitors(this.origNumCaps);
        variant.setNumFluxVents(this.origNumVents);
        for (String hullmodId : this.originalDMods) {
            if (!variant.hasHullMod(hullmodId)) {
                variant.addPermaMod(hullmodId, false);
                variant.removeSuppressedMod(hullmodId);
            }
        }
        this.dModsToRemove.clear();
        for (String hullmodId : this.dModsToAdd) {
            DModManager.removeDMod(variant, hullmodId);
        }
        this.dModsToAdd.clear();
        if (DModManager.getNumDMods(variant) > 0) {
            DModManager.setDHull(variant);
        } else {
            ShipHullSpecAPI hullSpec = variant.getHullSpec().getDParentHull();
            if (!variant.getHullSpec().isDefaultDHull() && !variant.getHullSpec().isRestoreToBase()) {
                hullSpec = variant.getHullSpec().getBaseHull();
            }
            if (hullSpec != null) {
                variant.setHullSpecAPI(hullSpec);
                for (String str : variant.getHullMods()) {
                    if (DModManager.getMod(str).hasTag(Tags.HULLMOD_DMOD)) {
                        if (hullSpec.isBuiltInMod(str)) {
                            variant.removePermaMod(str);
                            variant.addSuppressedMod(str);
                            continue;
                        }
                        variant.removePermaMod(str);
                        variant.removeMod(str);
                    }
                }
            }
        }
        syncUIWithVariant();
    }

    /**
     * Called by the vanilla ship stats display when it changes the variant, through the proxy that
     * ReflectionUtils.setInterfaceDelegate() creates in the constructor. The proxy finds this method by name,
     * so keep it public, with no parameters and a void return, and don't rename it.
     */
    @SuppressWarnings("unused")
    public void notifyRefitVariantChanged() {
        syncUIWithVariant();
        this.infoWidget.recreateUI();
    }

    public void syncUIWithVariant() {
        ShipVariantAPI variant = this.ship.getVariant();
        ReflectionUtils.invoke("syncWithCurrentVariant", this.refitPanel, new Object[]{}, null, 0);
        ReflectionUtils.invoke("syncWithVariant", this.shipOpDisplay, new Object[]{variant}, null, 1);
        ReflectionUtils.invoke("syncWithVariant", this.shipStatsDisplay, new Object[]{variant}, null, 1);
    }

    public ShipAPI getShip() {
        return this.ship;
    }

    public CustomPanelAPI getMainPanel() {
        return this.mainPanel;
    }

    public List<String> getDModsToRemove() {
        return this.dModsToRemove;
    }

    public List<String> getDModsToAdd() {
        return this.dModsToAdd;
    }

    public int getOrigNumCaps() {
        return this.origNumCaps;
    }

    public int getOrigNumVents() {
        return this.origNumVents;
    }
}
