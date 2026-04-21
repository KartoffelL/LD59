package io.github.kartoffell.resonatesensitive;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.physics.box2d.*;
import io.github.kartoffell.*;

import java.util.Random;

public class MassiveGeraldchasesequencecrowdguy extends EntityObject implements RSensitive {

    public static int SIZE = 10;

    public MassiveGeraldchasesequencecrowdguy(float x, float y, float w, float h) {
        super(EntitySystem.newEntity(x, y, Main.DEPTH_LAYERS_UP+0.1f, SIZE ,SIZE, Main.that.TILESET_ENTITIES, "masm0", true));
    }

    public static final float WALK_SPEED = 2.1f;

    ShapeRenderer playerEffects = new ShapeRenderer();
    SmoothValue interaction = new SmoothValue(1, 1, 0, 5);


    @Override
    public boolean configurePhysics(FixtureDef fixtureDef) {
        return false;
    }


    @Override
    public void preview(consum com, float x, float y, float dx, float dy, float dst) {
    }

    @Override
    public void targeted(ResonanceEntity entity) {
    }

    @Override
    public void preTargeted(ResonanceEntity entity) {

    }
    SmoothValue.VibratingValue vibration = new SmoothValue.VibratingValue(1, 1, 0, 5, 5);
    float dx = pos().x, dy = pos().y;
    @Override
    public void update(float delta) {
        super.update(delta);
        if(level.hasPlayer()) {
            var pl = level.getPlayer();
            dx = pl.pos().x+pl.w()*.5f;
            dy = pl.pos().y+pl.h()*.5f;
            IO.println((dx-pos().x)*(dx-pos().x)+(dy-pos().y)*(dy-pos().y));

        }
        float mdx = dx-pos().x-w()*.5f;
        float mdy = dy-pos().y-h()*.5f;
        boolean nearPlayer = mdx*mdx+mdy*mdy <= SIZE*SIZE/4;
        float dst = (float) Math.sqrt(mdx*mdx+mdy*mdy);
        mdx /= dst;
        mdy /= dst;
        if ((mdx != 0 || mdy != 0) && dst > 1) {
            pos().x+= mdx * delta * WALK_SPEED;
            pos().y +=mdy * delta * WALK_SPEED;
        }
        float v = interaction.get(delta, nearPlayer);
        float vib = vibration.get(delta, nearPlayer);
//        this.entity.rinfo().a = 1-v;
        this.entity.rinfo().xoff = vib*0.1f;
        this.entity.rinfo().scalex = v*0.1f;
        this.entity.rinfo().scaley = v*0.1f;

        if(interaction.isMax()) {
            level.removeEntity(this);
            Main.that.getResonanceManager().start(Resonances.DESTROY, 0.05f);
            Main.that.killPlayer();
        }

    }

    @Override
    public void dispose() {
        super.dispose();
        playerEffects.dispose();
    }
}
