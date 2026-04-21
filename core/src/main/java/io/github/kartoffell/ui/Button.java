package io.github.kartoffell.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.Cursor;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import io.github.kartoffell.*;

import java.util.Currency;

public abstract class Button extends EntityObject {

    public Button(Texture texture, float x, float y,float width, float height) {
        super(EntitySystem.newEntity(x, y, 2, width, height, null, null, false));
//        float sx = (float) texture.getWidth() /2;
//        float sy = (float) texture.getWidth() /2;
        texture_normal = new TextureRegion(texture, 0, 0, 0.5f, 0.5f);
        texture_highlight = new TextureRegion(texture, 0.5f, 0, 1f, 0.5f);
        texture_clicked = new TextureRegion(texture, 0, 0.5f, 0.5f, 1f);
        texture_disabled = new TextureRegion(texture, 0.5f, 0.5f, 1f, 1f);
    }

    public TextureRegion texture_normal;
    public TextureRegion texture_highlight;
    public TextureRegion texture_clicked;
    public TextureRegion texture_disabled;
    public boolean flippedX, flippedY, isDisabled;

    SmoothValue val = new SmoothValue(2, 2, 0, 0.2f);

    boolean cl = false;
    @Override
    public void draw(SpriteBatch batch, Camera camera) {
        var texture = texture_normal;
        boolean hovered = entity.hit(Menues.MOUSE_WORLD_X, Menues.MOUSE_WORLD_Y);
        if(hovered) {
            texture = texture_highlight;
            Gdx.graphics.setSystemCursor(Cursor.SystemCursor.Hand);
        }
        if(hovered&& (Gdx.input.isButtonPressed(0)||Gdx.input.isButtonPressed(1))) {
            texture = texture_clicked;
            Gdx.graphics.setSystemCursor(Cursor.SystemCursor.Crosshair);
        }
        if(isDisabled) {
            texture = texture_disabled;
            if(hovered)
                Gdx.graphics.setSystemCursor(Cursor.SystemCursor.NotAllowed);
        }
        float sizeIncr = val.get(Gdx.graphics.getDeltaTime(), hovered);
        batch.draw(texture, entity.position().x+(flippedX ? entity.width() : 0)-sizeIncr, entity.position().y+(flippedY ? entity.height() : 0)-sizeIncr, entity.width()*(flippedX ? -1 : 1)+sizeIncr*2, entity.height()*(flippedY ? -1 : 1)+sizeIncr*2);
        if(texture == texture_clicked) {
            if(!cl)
                click();
            cl = true;
        } else
            cl = false;
    }


    public void setDisabled(boolean disabled) {
        isDisabled = disabled;
    }

    public boolean isDisabled() {
        return isDisabled;
    }

    @Override
    public boolean configurePhysics(FixtureDef fixtureDef) {
        return false;
    }

    public abstract void click();

}
