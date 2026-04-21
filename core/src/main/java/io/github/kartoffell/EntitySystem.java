package io.github.kartoffell;

import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.*;
import com.badlogic.gdx.physics.box2d.Box2D;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Disposable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Vector;
import java.util.function.Consumer;

public class EntitySystem implements Disposable, drawSystem{


    public static class renderingInfo {
        public float xoff, yoff, scalex=0, scaley=0;
        public float r=1, g=1, b=1, a=1;
        public boolean flipX, flipY;
        public TileSystem.TileSet.TileEntry texture;
        boolean doorFix;
    }

    //x y height rot
    public record Entity(TileSystem.TileSet set, TileSystem.TileSet.TileEntry entry, Vector4 position, float width, float height, renderingInfo rinfo) implements drawable{

        public boolean hit(float xx, float yy) {
            return xx > position.x && xx < (position.x+width) && yy > position.y && yy < (position.y+height);
        }
        @Override
        public float getHeight() {
            return position.z;
        }

        @Override
        public void draw(SpriteBatch batch, Camera camera) {
            if(set == null || entry == null)
                return;
            if(rinfo != null) {
//                float scalx = 1f/set.texture().getRegionWidth();
//                float scaly = 1f/set.texture().getRegionHeight();
//                float radius = (float) Math.sqrt((width+rinfo.scalex)*(width+rinfo.scalex)+(height+rinfo.scaley)*(height+rinfo.scaley));
                batch.setColor(rinfo.r, rinfo.g, rinfo.b, rinfo.a);
//                batch.draw(set.texture().getTexture(), position.x, position.y, width, height, entry.x(), entry.y(), entry.width(), entry.height(), false, false);
                final var entry = rinfo.texture != null ? rinfo.texture : entry();
//                batch.draw(set.texture().getTexture(), position.x+rinfo.xoff-MathUtils.cosDeg(position.w+45)/2*radius+0.5f*width-rinfo.scalex, position.y+rinfo.yoff-MathUtils.sinDeg(position.w+45)/2*radius+0.5f*height-rinfo.scaley, (float) 0, (float) 0, width+rinfo.scalex*2, height+rinfo.scaley*2,
//                    1F, 1F, position.w, entry.x(), entry.y(), entry.width(), entry.height(), rinfo.flipX, rinfo.flipY);
                float drawWidth = width + rinfo.scalex * 2;
                float drawHeight = height + rinfo.scaley * 2;

                float originX = drawWidth / 2f;
                float originY = drawHeight / 2f;

                batch.draw(
                    set.texture().getTexture(),
                    position.x + rinfo.xoff - rinfo.scalex,
                    position.y + rinfo.yoff - rinfo.scaley,
                    originX,
                    originY,
                    drawWidth,
                    drawHeight,
                    1f,
                    1f,
                    position.w,
                    entry.x(),
                    entry.y(),
                    entry.width(),
                    entry.height(),
                    rinfo.flipX,
                    rinfo.flipY
                );
            } else {
//                float scalx = 1f/set.texture().getRegionWidth();
//                float scaly = 1f/set.texture().getRegionHeight();
                float radius = (float) Math.sqrt(width*width+height*height);
                batch.draw(set.texture().getTexture(), position.x-MathUtils.cosDeg(position.w+45)/2*radius+0.5f*width, position.y-MathUtils.sinDeg(position.w+45)/2*radius+0.5f*height, (float) 0, (float) 0, width, height, 1F,
                    1F, position.w, entry.x(), entry.y(), entry.width(), entry.height(), false, false);
            }


        }
    }

    List<Entity> entities = new ArrayList<>();

    public EntitySystem() {

    }

    public static Entity newEntity(float x, float y, float depth, float width, float height, TileSystem.TileSet set, String name, boolean rinfo) {
        return new Entity(set, set == null ? null : set.entries()[set.entryNames().get(name)], new Vector4(x, y, depth, 0), width, height, rinfo ? new renderingInfo() : null);
    }

    @Override
    public void dispose() {

    }

    @Override
    public void collect(Collection<drawable> drawables) {
        drawables.addAll(entities);
    }
}
