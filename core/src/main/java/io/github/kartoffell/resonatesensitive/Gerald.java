package io.github.kartoffell.resonatesensitive;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.physics.box2d.*;
import io.github.kartoffell.*;

import java.util.Random;

public class Gerald extends EntityObject implements RSensitive {
    public Gerald(float x, float y, float w, float h) {
        super(EntitySystem.newEntity(x, y, Main.DEPTH_ENTITIES, 1, 1, Main.that.TILESET_ENTITIES, "Gerald1", true));
    }

    public static final float WALK_SPEED = 1;

    ShapeRenderer playerEffects = new ShapeRenderer();
    boolean targeted = false;
    SmoothValue interaction = new SmoothValue(1, 1, 0, 1);


    @Override
    public boolean configurePhysics(FixtureDef fixtureDef) {
        super.configurePhysics(fixtureDef);
        fixtureDef.density = 0.001f;
        fixtureDef.restitution = 0;
        fixtureDef.friction = 0.002f;
        return true;
    }

    @Override
    public void configurePhysicsBody(Body body) {
        super.configurePhysicsBody(body);
        body.setAngularDamping(15);
        body.setLinearDamping(15);
        body.setType(BodyDef.BodyType.DynamicBody);
    }

    @Override
    public Shape createPhysicShape() {
        var res = new CircleShape();
        res.setRadius(0.5f);
        return res;
    }


    @Override
    public void preview(consum com, float x, float y, float dx, float dy, float dst) {
        if(targeted)
            return;
//        com.addLine(entity.position().x+ entity.width()*.5f, entity.position().y+ entity.height()*.5f, dy, dx);
//        com.addLine(entity.position().x+ entity.width()*.5f, entity.position().y+ entity.height()*.5f, -dy, -dx);
    }

    @Override
    public void targeted(ResonanceEntity entity) {
        if(targeted)
            return;
//        level.emitResonance(this.entity.position().x+ this.entity.width()*.5f, this.entity.position().y+ this.entity.height()*.5f, entity.dy, entity.dx, entity.remDst, entity.resonance);
//        level.emitResonance(this.entity.position().x+ this.entity.width()*.5f, this.entity.position().y+ this.entity.height()*.5f, -entity.dy, -entity.dx, entity.remDst, entity.resonance);
        targeted = true;
    }

    @Override
    public void preTargeted(ResonanceEntity entity) {

    }
    SmoothValue.VibratingValue vibration = new SmoothValue.VibratingValue(1, 1, 0, 1, 5);
    Random r = new Random();
    float dx = pos().x, dy = pos().y;
    float pdx = pos().x, pdy = pos().y;
    float t = 0;
    boolean aasd = false;
    @Override
    public void update(float delta) {
        super.update(delta);
        t += delta;
        if(t > 0.7) {
            aasd = !aasd;
            entity.rinfo().texture = entity.set().forName("Gerald"+(aasd?'1':'2'));
            t = 0;
        }
        boolean nearPlayer = false;
        if(level.hasPlayer()) {
            var pl = level.getPlayer();
            try {
                level.getWorld().rayCast((fixture1, point, normal, fraction) -> {
                    var body = fixture1.getBody();
                    var a = level.getForBody(body);
                    if(a == pl) {//Sees
                        pdx = pl.pos().x+pl.w()*.5f;
                        pdy = pl.pos().y+pl.h()*.5f;
                        return -1;
                    }
                    throw new UnwindException(null);
                }, pos().x+w()*.5f, pos().y+h()*0.5f, pl.pos().x+pl.w()*.5f, pl.pos().y+pl.h()*.5f);
                dx = pdx;
                dy = pdy;
                if((dx-pos().x)*(dx-pos().x)+(dy-pos().y)*(dy-pos().y) < 2)
                    nearPlayer = true;
//                pl.getEffects().add((a)->{
//                    a.line(pos().x+w()*.5f, pos().y+h()*0.5f, pl.pos().x+pl.w()*.5f, pl.pos().y+pl.h()*.5f);
//                });
            } catch(UnwindException e) {}
//            pl.getEffects().add((a)->{
//                a.line(pos().x, pos().y, pl.pos().x, pl.pos().y);
//            });
        }
        float mdx = dx-pos().x;
        float mdy = dy-pos().y;
        float dst = (float) Math.sqrt(mdx*mdx+mdy*mdy);
        mdx /= dst;
        mdy /= dst;
        if ((mdx != 0 || mdy != 0) && dst > 1) {
            body.applyForceToCenter(mdx * delta * WALK_SPEED, mdy * delta * WALK_SPEED, true);
        }
        float v = interaction.get(delta, targeted||nearPlayer);
        float vib = vibration.get(delta, targeted||nearPlayer);
//        this.entity.rinfo().a = 1-v;
        this.entity.rinfo().xoff = vib*0.2f;
        this.entity.rinfo().scalex = v*0.2f;
        this.entity.rinfo().scaley = v*0.2f;

        if(interaction.isMax()) {
            level.removeEntity(this);
            Main.that.getResonanceManager().start(Resonances.DESTROY, 0.05f);
            if(nearPlayer) {
                Main.that.killPlayer();
            }
            level.getParticleSystem().addParticleSplash(pos().x+w()*.5f, pos().y+h()*.5f, 1, 10, 0.5f, Main.DEPTH_ENTITIES+0.1f, 0, 0, 0, 1, 1);
        }

    }

    @Override
    public void dispose() {
        super.dispose();
        playerEffects.dispose();
    }
}
