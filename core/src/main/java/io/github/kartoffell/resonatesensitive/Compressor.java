package io.github.kartoffell.resonatesensitive;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.CircleShape;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.Shape;
import io.github.kartoffell.*;
import io.github.kartoffell.audio.FrequencyChangeModule;
import io.github.kartoffell.audio.FrequencyResonator;

public class Compressor extends InterestingEntityObject implements RSensitive {
    public Compressor(float x, float y, float w, float h) {
        super(EntitySystem.newEntity(x, y, Main.DEPTH_ENTITIES, 1, 1, Main.that.TILESET_ENTITIES, "Crystal0", true));
    }

    int amount;

    ShapeRenderer playerEffects = new ShapeRenderer();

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
        amount = properties.get("compress", 3, int.class);
    }


    @Override
    public void preview(consum com, float x, float y, float dx, float dy, float dst) {
        com.addLine(entity.position().x+ entity.width()*.5f, entity.position().y+ entity.height()*.5f, dx, dy);
    }

    @Override
    public void targeted(ResonanceEntity entity) {
        var rr = entity.resonance.clone();
        rr.modules.add(new FrequencyChangeModule(-amount));
        rr.note(rr.note()+amount);
        level.emitResonance(this.entity.position().x+ this.entity.width()*.5f, this.entity.position().y+ this.entity.height()*.5f, entity.dx, entity.dy, entity.remDst, rr);
    }

    @Override
    public void preTargeted(ResonanceEntity entity) {

    }
    SmoothValue.VibratingValue vibration = new SmoothValue.VibratingValue(1, 1, 0, 0.5f, 5);
    @Override
    public void update(float delta) {
        super.update(delta);
    }

    @Override
    public void dispose() {
        super.dispose();
        playerEffects.dispose();
    }
}
