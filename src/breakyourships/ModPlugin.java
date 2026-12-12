package breakyourships;

import breakyourships.listeners.RefitUIListener;
import com.fs.starfarer.api.BaseModPlugin;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.listeners.ListenerManagerAPI;

public class ModPlugin extends BaseModPlugin {
    @Override
    public void onGameLoad(boolean newGame) {
        Settings.load();

        ListenerManagerAPI listenerManager = Global.getSector().getListenerManager();

        if (!listenerManager.hasListenerOfClass(RefitUIListener.class)) {
            listenerManager.addListener(new RefitUIListener(), true);
        }
    }
}
