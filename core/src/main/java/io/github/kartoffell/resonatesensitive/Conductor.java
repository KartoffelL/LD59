package io.github.kartoffell.resonatesensitive;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.CircleShape;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.Shape;
import io.github.kartoffell.*;

import java.nio.channels.Channel;

public class Conductor extends InterestingEntityObject implements RSensitive {

    public static final int CONDUCTOR_NOT_LINKED = -500;

    public Conductor(float x, float y, float w, float h) {
        super(EntitySystem.newEntity(x, y, Main.DEPTH_ENTITIES, 1, 1, Main.that.TILESET_ENTITIES, "Conductora0", true));
    }

    ShapeRenderer playerEffects = new ShapeRenderer();
    boolean targeted = false, charged = false;
    ResonanceManager.Resonance targetedR;
    float tdx, tdy, tremLen;
    int sends = 0, receives = 0;
    int variant;
    SmoothValue interaction = new SmoothValue(1, 1, 0, 1);

    @Override
    public boolean configurePhysics(FixtureDef fixtureDef) {
        super.configurePhysics(fixtureDef);
        fixtureDef.density = 0.1f;
        fixtureDef.restitution = 0;
        fixtureDef.friction = 0.002f;
        return true;
    }

    @Override
    public void configurePhysicsBody(Body body) {
        super.configurePhysicsBody(body);
        body.setAngularDamping(15);
        body.setLinearDamping(15);
    }

    @Override
    public Shape createPhysicShape() {
        var res = new CircleShape();
        res.setRadius(0.7f);
        return res;
    }

    @Override
    public void configure(MapProperties properties) {
        variant = properties.get("variant", 0, int.class);
        sends = properties.get("sendchannel", CONDUCTOR_NOT_LINKED, int.class);
        receives = properties.get("recievechannel", CONDUCTOR_NOT_LINKED, int.class);
        IO.println("Setup conductor to receive " + receives  + " and send " + sends);
    }


    @Override
    public void preview(consum com, float x, float y, float dx, float dy, float dst) {
        if(targeted)
            return;
//        com.addLine(entity.position().x+ entity.width()*.5f, entity.position().y+ entity.height()*.5f, dy, dx);
//        com.addLine(entity.position().x+ entity.width()*.5f, entity.position().y+ entity.height()*.5f, -dy, -dx);
        level.forEachEntity((ent)->{
            if(ent instanceof Conductor other) {
                if(other.receives == this.sends && other != this) {
                    com.addLine(other.pos().x+other.w()*.5f, other.pos().y+other.h()*.5f, dx, dy);
                }
            }
        });
    }

    @Override
    public void targeted(ResonanceEntity entity) {
        if(targeted)
            return;
        if(sends == CONDUCTOR_NOT_LINKED)
            return;
//        level.emitResonance(this.entity.position().x+ this.entity.width()*.5f, this.entity.position().y+ this.entity.height()*.5f, entity.dy, entity.dx, entity.remDst, entity.resonance);
//        level.emitResonance(this.entity.position().x+ this.entity.width()*.5f, this.entity.position().y+ this.entity.height()*.5f, -entity.dy, -entity.dx, entity.remDst, entity.resonance);
        targetedR = entity.resonance;
        targeted = true;
        tdx = entity.dx;
        tdy = entity.dy;
        tremLen = entity.remDst;
    }

    @Override
    public void preTargeted(ResonanceEntity entity) {

    }
    float cdx, cdy, cremLen;
    ResonanceManager.Resonance r;
    public void setCharged(int channel, ResonanceManager.Resonance rr, float dx, float dy, float cremLen) {
        if(receives == CONDUCTOR_NOT_LINKED)
            return;
        if(receives == channel) {
            charged = true;
            cdx = dx;
            cdy = dy;
            r = rr;
            this.cremLen = cremLen;
        }
    }
    SmoothValue.VibratingValue vibration = new SmoothValue.VibratingValue(1, 1, 0, 0.5f, 5);
    @Override
    public void update(float delta) {
        super.update(delta);
        float v = interaction.get(delta, targeted);
        float vib = vibration.get(delta, charged);
//        this.entity.rinfo().a = 1-v;
        this.entity.rinfo().xoff = vib*0.1f;

        if(interaction.isMax()) {
            level.forEachEntity((ent)->{
                if(ent instanceof Conductor other) {
                    if(other != this)
                        other.setCharged(sends, targetedR, tdx, tdy, tremLen);
//                    IO.println("Conductor send charged! " + sends);
                }
            });
            targeted = false;
        }
        if(vibration.isMax()) {
            level.emitResonance(pos().x+w()*.5f, pos().y+h()*.5f, cdx, cdy, cremLen, r);
            charged = false;
        }
    }

    @Override
    public void dispose() {
        super.dispose();
        playerEffects.dispose();
    }
}
