package breakyourships.ui;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.BaseCustomUIPanelPlugin;
import com.fs.starfarer.api.graphics.SpriteAPI;
import com.fs.starfarer.api.ui.PositionAPI;

import java.awt.*;

public class ImagePlugin extends BaseCustomUIPanelPlugin {
    private final String spritePath;
    private final Color color;
    private PositionAPI position;

    public ImagePlugin(String spritePath, Color color) {
        this.spritePath = spritePath;
        this.color = color;
    }

    @Override
    public void positionChanged(PositionAPI position) {
        this.position = position;
    }

    @Override
    public void render(float alphaMult) {
        float centerX = this.position.getCenterX();
        float centerY = this.position.getCenterY();
        SpriteAPI sprite = Global.getSettings().getSprite(this.spritePath);
        sprite.setColor(this.color);
        sprite.render(centerX, centerY - sprite.getHeight() / 2f);
    }
}
