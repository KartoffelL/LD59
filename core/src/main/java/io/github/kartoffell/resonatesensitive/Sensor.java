package io.github.kartoffell.resonatesensitive;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.CircleShape;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.Shape;
import io.github.kartoffell.*;

public class Sensor extends InterestingEntityObject implements RSensitive {
    public Sensor(float x, float y, float w, float h) {
        super(EntitySystem.newEntity(x, y, Main.DEPTH_ENTITIES, 1, 1, Main.that.TILESET_ENTITIES, "Sensor0", true));
    }

    ShapeRenderer playerEffects = new ShapeRenderer();
    int channel;
    boolean userDat;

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
        channel = properties.get("channel", 0, int.class);
    }



    @Override
    public void preview(consum com, float x, float y, float dx, float dy, float dst) {

    }

    @Override
    public void previewDecoration(Decorator decorator, float x, float y, float dx, float dy) {
        decorator.draw((render)->{
            render.getColor().set(ResonanceManager.getColor(channel));
            render.set(ShapeRenderer.ShapeType.Line);
            render.circle(pos().x+w()*.5f, pos().y+h()*.5f, 0.8f);
        });
    }
    boolean active = true;
    SmoothValue activeV = new SmoothValue(500, 1, 0, 8);
    @Override
    public void targeted(ResonanceEntity entity) {
        level.invokeChannel(channel, userDat);
        active = true;
    }

    @Override
    public void preTargeted(ResonanceEntity entity) {

    }

    @Override
    public void update(float delta) {
        super.update(delta);
        var v = activeV.get(delta, active);
        entity.rinfo().r = v;
        if(activeV.isMax()) {
            active = false;
            activeV.val = 0; //Reset
            level.invokeChannel(channel, !userDat);
        }
    }

    @Override
    public void dispose() {
        super.dispose();
        playerEffects.dispose();
    }
}
