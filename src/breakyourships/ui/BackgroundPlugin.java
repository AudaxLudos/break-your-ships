package breakyourships.ui;

import breakyourships.utils.UIUtils;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.BaseCustomUIPanelPlugin;
import com.fs.starfarer.api.input.InputEventAPI;
import com.fs.starfarer.api.ui.PositionAPI;

import java.awt.*;
import java.util.List;

public class BackgroundPlugin extends BaseCustomUIPanelPlugin {
    private PositionAPI position;
    private boolean fullscreen = true;
    private boolean consumeEvents = false;
    private boolean hasBackground = true;
    private Color backgroundColor = Color.MAGENTA;

    @Override
    public void positionChanged(PositionAPI position) {
        this.position = position;
    }

    @Override
    public void renderBelow(float alphaMult) {
        float x = 0f;
        float y = 0f;
        float width = Global.getSettings().getScreenWidth();
        float height = Global.getSettings().getScreenHeight();
        if (!this.fullscreen && this.position != null) {
            x = this.position.getX();
            y = this.position.getY();
            width = this.position.getWidth();
            height = this.position.getHeight();
        }

        if (this.hasBackground) {
            UIUtils.renderQuad(x, y, width, height, this.backgroundColor, alphaMult);
        }
    }

    @Override
    public void processInput(List<InputEventAPI> events) {
        for (InputEventAPI event : events) {
            if (this.consumeEvents) {
                event.consume();
            }
        }
    }

    public void setFullscreen(boolean fullscreen) {
        this.fullscreen = fullscreen;
    }

    public void setConsumeEvents(boolean consumeEvents) {
        this.consumeEvents = consumeEvents;
    }

    public void setHasBackground(boolean hasBackground) {
        this.hasBackground = hasBackground;
    }

    public void setBackgroundColor(Color backgroundColor) {
        this.backgroundColor = backgroundColor;
    }
}
