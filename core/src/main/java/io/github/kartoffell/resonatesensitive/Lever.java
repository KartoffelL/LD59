package io.github.kartoffell.resonatesensitive;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.CircleShape;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.Shape;
import io.github.kartoffell.*;

public class Lever extends InterestingEntityObject implements RSensitive {
    public Lever(float x, float y, float w, float h) {
        super(EntitySystem.newEntity(x, y, Main.DEPTH_ENTITIES, 1, 1, Main.that.TILESET_ENTITIES, "levera0", true));
    }

    ShapeRenderer playerEffects = new ShapeRenderer();
    int channel;
    int variant;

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
        variant = properties.get("variant", 1, int.class);
        channel = properties.get("channel", 0, int.class);
        entity.rinfo().texture = entity.set().forName("lever"+(char)('a'+variant-1)+"0");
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

    SmoothValue val = new SmoothValue(1, 1, 0, 1.5f);
    float r, g, b;
    @Override
    public void targeted(ResonanceEntity entity) {
        if(val.isMax() || val.isMin()) {
            userDat = !userDat;
            var c = new Color(ResonanceManager.getColor(entity.note));
            r = c.r;
            g = c.g;
            b = c.b;
        }
    }

    @Override
    public void preTargeted(ResonanceEntity entity) {

    }

    @Override
    public void update(float delta) {
        super.update(delta);
        val.get(delta, userDat);

    }
    {
        val.hit = (a)->{
            entity.rinfo().texture = entity.set().forName("lever"+(char)('a'+variant-1)+(a?'0':'1'));
            level.invokeChannel(channel, a);
            level.getParticleSystem().addParticleSplash(pos().x+w()*.5f, pos().y+h()*.5f, 1, 10, 1,Main.DEPTH_ENTITIES+0.1f, r, g, b, 1, 1);
        };
    }

    @Override
    public void dispose() {
        super.dispose();
        playerEffects.dispose();
    }
}
