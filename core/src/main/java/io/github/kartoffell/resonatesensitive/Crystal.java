package io.github.kartoffell.resonatesensitive;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.physics.box2d.*;
import io.github.kartoffell.*;

public class Crystal extends InterestingEntityObject implements RSensitive {
    public Crystal(float x, float y, float w, float h) {
        super(EntitySystem.newEntity(x, y, Main.DEPTH_ENTITIES, 1, 1, Main.that.TILESET_ENTITIES, "Crystal0", true));
    }

    ShapeRenderer playerEffects = new ShapeRenderer();
    boolean targeted = false;
    SmoothValue interaction = new SmoothValue(1, 1, 0, 1);
    int variant = 0;

    @Override
    public boolean configurePhysics(FixtureDef fixtureDef) {
        super.configurePhysics(fixtureDef);
        fixtureDef.density = 100f;
        fixtureDef.restitution = 0;
        fixtureDef.friction = 0.002f;
        return true;
    }

    @Override
    public void configurePhysicsBody(Body body) {
        super.configurePhysicsBody(body);
        body.setAngularDamping(15);
        body.setLinearDamping(15);
        body.setType(BodyDef.BodyType.StaticBody);
    }

    @Override
    public Shape createPhysicShape() {
        var res = new CircleShape();
        res.setRadius(0.5f);
        return res;
    }

    @Override
    public void configure(MapProperties properties) {
        variant = properties.get("variant", 0, int.class);
        if(variant == 2)
            entity.rinfo().texture = entity.set().forName("Crystalhigh0");
        else if(variant == 3)
            entity.rinfo().texture = entity.set().forName("Crystallow0");
        else
            entity.rinfo().texture = entity.set().forName("Crystal0");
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
        if(variant == 2)  {
            if(entity.note >= Main.OFFSET_HIGH_FREQUENCY)
                targeted = true;
            return;
        } else if(variant == 3)  {
            if(entity.note <= Main.OFFSET_LOW_FREQUENCY)
                targeted = true;
            return;
        }

        targeted = true;
    }


    @Override
    public void preTargeted(ResonanceEntity entity) {

    }
    SmoothValue.VibratingValue vibration = new SmoothValue.VibratingValue(1, 1, 0, 1, 5);
    @Override
    public void update(float delta) {
        super.update(delta);
        interaction.get(delta, targeted);
        this.entity.rinfo().xoff = vibration.get(delta, targeted)*0.2f;

        if(interaction.isMax()) {
            level.removeEntity(this);
            Main.that.getResonanceManager().start(Resonances.DESTROY, 0.05f);
            Main.that.SOUND_CRYSTAL_BREAK.play();
            level.getParticleSystem().addParticleSplash(pos().x+w()*.5f, pos().y+h()*.5f, 1, 30, 0.1f,Main.DEPTH_ENTITIES-0.1f, 1, 1, 1, 1, 7);
        }
    }

    @Override
    public void dispose() {
        super.dispose();
        playerEffects.dispose();
    }
}
