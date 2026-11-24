package breakyourships.utils;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignUIAPI;
import com.fs.starfarer.api.campaign.CoreUIAPI;
import com.fs.starfarer.api.campaign.InteractionDialogAPI;
import com.fs.starfarer.api.ui.UIPanelAPI;
import org.lwjgl.opengl.GL11;

import java.awt.*;

public class UIUtils {
    public static UIPanelAPI getCoreUI() {
        CampaignUIAPI campaignUI = Global.getSector().getCampaignUI();
        InteractionDialogAPI dialog = campaignUI.getCurrentInteractionDialog();

        CoreUIAPI core;
        if (dialog == null) {
            core = (CoreUIAPI) ReflectionUtils.get("core", campaignUI, null);
        } else {
            core = (CoreUIAPI) ReflectionUtils.invoke("getCoreUI", dialog, new Object[]{}, null, null);
        }

        return core == null ? null : (UIPanelAPI) core;
    }

    public static UIPanelAPI getRefitUI() {
        UIPanelAPI coreUI = getCoreUI();
        if (coreUI == null) {
            return null;
        }

        UIPanelAPI currentTab = (UIPanelAPI) ReflectionUtils.invoke("getCurrentTab", coreUI, new Object[]{}, null, null);
        if (currentTab == null) {
            return null;
        }

        return (UIPanelAPI) ReflectionUtils.invoke("getRefitPanel", currentTab, new Object[]{}, null, null);
    }

    public static UIPanelAPI getRefitDesignDisplay() {
        UIPanelAPI refitUI = getRefitUI();
        if (refitUI == null) {
            return null;
        }

        return (UIPanelAPI) ReflectionUtils.invoke("getDesignDisplay", refitUI, new Object[]{}, null, null);
    }

    public static UIPanelAPI getShipDisplay() {
        UIPanelAPI refitUI = getRefitUI();
        if (refitUI == null) {
            return null;
        }
        return (UIPanelAPI) ReflectionUtils.invoke("getShipDisplay", refitUI, new Object[]{}, null, null);
    }

    public static UIPanelAPI getShipOpDisplay() {
        UIPanelAPI refitUI = getRefitUI();
        if (refitUI == null) {
            return null;
        }
        return (UIPanelAPI) ReflectionUtils.invoke("getOpDisplay", refitUI, new Object[]{}, null, null);
    }

    public static UIPanelAPI getShipStatsDisplay() {
        UIPanelAPI refitUI = getRefitUI();
        if (refitUI == null) {
            return null;
        }
        return (UIPanelAPI) ReflectionUtils.invoke("getModDisplay", refitUI, new Object[]{}, null, null);
    }

    public static UIPanelAPI getShipModsDisplay() {
        UIPanelAPI shipStatsDisplay = getShipStatsDisplay();
        if (shipStatsDisplay == null) {
            return null;
        }
        return (UIPanelAPI) ReflectionUtils.invoke("getMods", shipStatsDisplay, new Object[]{}, null, null);
    }

    public static void renderQuad(float x, float y, float width, float height, Color color, float alphaMult) {
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);

        GL11.glColor4ub((byte) color.getRed(),
                (byte) color.getGreen(),
                (byte) color.getBlue(),
                (byte) (color.getAlpha() * alphaMult));

        GL11.glBegin(GL11.GL_QUADS);
        {
            GL11.glVertex2f(x, y);
            GL11.glVertex2f(x, y + height);
            GL11.glVertex2f(x + width, y + height);
            GL11.glVertex2f(x + width, y);
        }
        GL11.glEnd();
    }
}
