package breakyourships.ui.plugins;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.BaseCustomUIPanelPlugin;
import com.fs.starfarer.api.graphics.SpriteAPI;
import com.fs.starfarer.api.ui.PositionAPI;

import java.awt.*;

public class ImagePlugin extends BaseCustomUIPanelPlugin {
    private final String spritePath;
    private final Color color;
    private PositionAPI position;
    private Float spriteWidth;
    private Float spriteHeight;

    public ImagePlugin(String spritePath, Color color) {
        this.spritePath = spritePath;
        this.color = color;
    }

    public ImagePlugin(String spritePath, float spriteWidth, float spriteHeight, Color color) {
        this.spritePath = spritePath;
        this.spriteWidth = spriteWidth;
        this.spriteHeight = spriteHeight;
        this.color = color;
    }

    @Override
    public void positionChanged(PositionAPI position) {
        this.position = position;
    }

    @Override
    public void render(float alphaMult) {
        float x = this.position.getX();
        float y = this.position.getY();
        float centerX = this.position.getCenterX();
        float centerY = this.position.getCenterY();

        // UIUtils.renderQuad(x, y, this.position.getWidth(), this.position.getHeight(), Color.MAGENTA, 1f);

        SpriteAPI sprite = Global.getSettings().getSprite(this.spritePath);
        if (this.spriteWidth != null) {
            sprite.setWidth(this.spriteWidth);
        }
        if (this.spriteHeight != null) {
            sprite.setHeight(this.spriteHeight);
        }
        sprite.setColor(this.color);
        sprite.renderAtCenter(centerX, centerY);
    }
}
