package breakyourships;

import com.fs.starfarer.api.BaseModPlugin;

public class ModPlugin extends BaseModPlugin {
    @Override
    public void onApplicationLoad() {
        throw new RuntimeException("Mod is working");
    }
}
