package breakyourships.utils;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignUIAPI;
import com.fs.starfarer.api.campaign.CoreUIAPI;
import com.fs.starfarer.api.campaign.InteractionDialogAPI;
import com.fs.starfarer.api.ui.UIPanelAPI;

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
}
