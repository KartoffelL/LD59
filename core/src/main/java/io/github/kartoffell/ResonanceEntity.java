package io.github.kartoffell;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.Colors;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector4;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import io.github.kartoffell.resonatesensitive.RSensitive;

import java.awt.*;

public class ResonanceEntity extends EntityObject{



    public static float getLaserDuration(float note) {
        return Resonances.A/Resonances.getFrequencyOfNote(note)/7;
    }


    public final float x1, x2, y1, y2;
    public final float dx, dy, dst, remDst;
    public final float nx, ny;
    public final ResonanceManager.Resonance resonance;
    public final int[] resplaydat;

    public final float note;
    public final float duration;
    public final EntityObject hit;

    public ResonanceEntity(float x1, float y1, float dx, float dy, float nx, float ny, float dst, float remDst, ResonanceManager.Resonance resonance, EntityObject hit) {
        this.x1 = x1;
        this.x2 = x1+dx*dst;
        this.y1 = y1;
        this.y2 = y1+dy*dst;
        this.dx = dx;
        this.dy = dy;
        this.dst = dst;
        this.remDst = remDst;
        this.nx = nx;
        this.ny = ny;
        super(new EntitySystem.Entity((TileSystem.TileSet) null, (TileSystem.TileSet.TileEntry) null, new Vector4(x1, y1, Main.DEPTH_ENTITIES, MathUtils.atan2(dy, dx)), 0.5f, dst, null));
        this.resonance = resonance;
//        this.resonance.manifold.easeIn = 0.05f;
//        this.resonance.manifold.change = -0.2f;
        this.note = resonance.note();
        this.duration = (float) /*Math.sqrt((x1-x2)*(x1-x2)+(y1-y2)*(y1-y2))**/getLaserDuration(note);
        this.hit = hit;
        resplaydat = Main.that.resonanceManager.start(resonance, duration);
        if(hit instanceof RSensitive e) { //Hit something
            e.preTargeted(this);
        }
    }

    @Override
    public void update(float delta) {
        super.update(delta);
        if(resplaydat[0] <0) {
            level.removeEntity(this);
            if(hit instanceof RSensitive e) { //Hit something
                e.targeted(this);
            }
        }
    }
    float t = 0;
    @Override
    public void draw(SpriteBatch batch, Camera camera) {
        batch.end();
        float p = t/duration;
        Main.that.effectsRenderer.setProjectionMatrix(camera.projection);
        Main.that.effectsRenderer.setTransformMatrix(camera.view);
        Main.that.effectsRenderer.getColor().set(ResonanceManager.getColor(note));
        Main.that.effectsRenderer.begin(ShapeRenderer.ShapeType.Line);
//        float pb = Math.max(p*.6f-0.2f, 0);
//        float pp = Math.min(p*2+0.8f, 1);
        Main.that.effectsRenderer.rectLine(x1/**pb+x1*(1-pb)*/, y1/**pb+y1*(1-pb)*/, x2, y2, (1 - p) /duration/7/7);
        Main.that.effectsRenderer.end();
        t += Gdx.graphics.getDeltaTime();
    }


    @Override
    public boolean configurePhysics(FixtureDef fixtureDef) {
        return false;
    }


}
