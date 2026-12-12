package breakyourships.ui.plugins;

import breakyourships.utils.UIUtils;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.BaseCustomUIPanelPlugin;
import com.fs.starfarer.api.input.InputEventAPI;
import com.fs.starfarer.api.ui.PositionAPI;

import java.awt.*;
import java.util.List;

public class BackgroundPlugin extends BaseCustomUIPanelPlugin {
    private PositionAPI position;
    private boolean consumeEvents = false;

    private boolean hasBackground = true;
    private boolean backgroundFullscreen = true;
    private boolean backgroundAdditive = false;
    private Color backgroundColor = Color.MAGENTA;

    private boolean hasBorder = false;
    private boolean borderFullscreen = false;
    private boolean drawTopBorder = true;
    private boolean drawBottomBorder = true;
    private boolean drawLeftBorder = true;
    private boolean drawRightBorder = true;
    private Color borderColor = Color.MAGENTA;

    private boolean hasTexBorder = false;
    private boolean texBorderFullscreen = false;
    private boolean texBorderAdditive = true;
    private String texBorderId = "ui_border1";
    private Color texBorderColor = Color.WHITE;

    @Override
    public void positionChanged(PositionAPI position) {
        this.position = position;
    }

    @Override
    public void render(float alphaMult) {
        float x = 0f;
        float y = 0f;
        float width = Global.getSettings().getScreenWidth();
        float height = Global.getSettings().getScreenHeight();

        if (this.hasBorder) {
            if (!this.borderFullscreen && this.position != null) {
                x = this.position.getX();
                y = this.position.getY();
                width = this.position.getWidth();
                height = this.position.getHeight();
            }
            UIUtils.renderBorder(x, y, width, height, 1f, this.borderColor, 1f,
                    this.drawTopBorder, this.drawBottomBorder, this.drawLeftBorder, this.drawRightBorder);
        }

        if (this.hasTexBorder) {
            if (!this.texBorderFullscreen && this.position != null) {
                x = this.position.getX();
                y = this.position.getY();
                width = this.position.getWidth();
                height = this.position.getHeight();
            }
            UIUtils.renderTexturedBorder(x, y, width, height, this.texBorderColor, alphaMult, this.texBorderAdditive, this.texBorderId);
        }
    }

    @Override
    public void renderBelow(float alphaMult) {
        float x = 0f;
        float y = 0f;
        float width = Global.getSettings().getScreenWidth();
        float height = Global.getSettings().getScreenHeight();

        if (this.hasBackground) {
            if (!this.backgroundFullscreen && this.position != null) {
                x = this.position.getX();
                y = this.position.getY();
                width = this.position.getWidth();
                height = this.position.getHeight();
            }
            if (this.backgroundAdditive) {
                UIUtils.renderQuadAdditive(x, y, width, height, this.backgroundColor, alphaMult);
            } else {
                UIUtils.renderQuad(x, y, width, height, this.backgroundColor, alphaMult);
            }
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

    public void setConsumeEvents(boolean consumeEvents) {
        this.consumeEvents = consumeEvents;
    }

    public void setHasBackground(boolean hasBackground) {
        this.hasBackground = hasBackground;
    }

    public void setBackgroundFullscreen(boolean backgroundFullscreen) {
        this.backgroundFullscreen = backgroundFullscreen;
    }

    public void setBackgroundColor(Color backgroundColor) {
        this.backgroundColor = backgroundColor;
    }

    /**
     * Draw the background with additive blending (brightens what's underneath, like vanilla button glows).
     */
    public void setBackgroundAdditive(boolean backgroundAdditive) {
        this.backgroundAdditive = backgroundAdditive;
    }

    public void setHasBorder(boolean hasBorder) {
        this.hasBorder = hasBorder;
    }

    public void setBorderFullscreen(boolean borderFullscreen) {
        this.borderFullscreen = borderFullscreen;
    }

    public void setDrawTopBorder(boolean drawTopBorder) {
        this.drawTopBorder = drawTopBorder;
    }

    public void setDrawBottomBorder(boolean drawBottomBorder) {
        this.drawBottomBorder = drawBottomBorder;
    }

    public void setDrawLeftBorder(boolean drawLeftBorder) {
        this.drawLeftBorder = drawLeftBorder;
    }

    public void setDrawRightBorder(boolean drawRightBorder) {
        this.drawRightBorder = drawRightBorder;
    }

    public void setBorderColor(Color borderColor) {
        this.borderColor = borderColor;
    }

    public void setHasTexBorder(boolean hasTexBorder) {
        this.hasTexBorder = hasTexBorder;
    }

    public void setTexBorderFullscreen(boolean texBorderFullscreen) {
        this.texBorderFullscreen = texBorderFullscreen;
    }

    public void setTexBorderAdditive(boolean texBorderAdditive) {
        this.texBorderAdditive = texBorderAdditive;
    }

    public void setTexBorderId(String texBorderId) {
        this.texBorderId = texBorderId;
    }

    public void setTexBorderColor(Color texBorderColor) {
        this.texBorderColor = texBorderColor;
    }
}
