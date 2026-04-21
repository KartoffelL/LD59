package io.github.kartoffell.resonatesensitive;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.CircleShape;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.Shape;
import io.github.kartoffell.*;
import io.github.kartoffell.audio.FrequencyResonator;

public class Resonator extends InterestingEntityObject implements RSensitive {
    public Resonator(float x, float y, float w, float h) {
        super(EntitySystem.newEntity(x, y, Main.DEPTH_ENTITIES, 1, 1, Main.that.TILESET_ENTITIES, "Crystal0", true));
    }

    ShapeRenderer playerEffects = new ShapeRenderer();
    ResonanceManager.Resonance resonance = new ResonanceManager.Resonance(new FrequencyResonator());

    @Override
    public boolean configurePhysics(FixtureDef fixtureDef) {
        super.configurePhysics(fixtureDef);
        fixtureDef.density = 0.03f;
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
    public void preview(consum com, float x, float y, float dx, float dy, float dst) {

    }

    @Override
    public void targeted(ResonanceEntity entity) {

    }

    @Override
    public void preTargeted(ResonanceEntity entity) {

    }
    SmoothValue.VibratingValue vibration = new SmoothValue.VibratingValue(1, 1, 1, 1, 0.5f);
    CooldownAction cad = new CooldownAction(2);
    @Override
    public void update(float delta) {
        super.update(delta);
        cad.update(delta);
        var f = vibration.get(delta, false);
        ((FrequencyResonator)resonance.resonator).setNote(f*4);
        if(cad.tryConsume()) {
            level.emitResonance(pos().x+w()*.5f, pos().y+h()*.5f, (float) Math.cos(pos().w), (float) Math.sin(pos().w), 35, resonance);
        }
    }

    @Override
    public void dispose() {
        super.dispose();
        playerEffects.dispose();
    }
}
