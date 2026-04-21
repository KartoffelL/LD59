package io.github.kartoffell.resonatesensitive;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.physics.box2d.*;
import io.github.kartoffell.*;

public class Splitter extends InterestingEntityObject implements RSensitive {
    public Splitter(float x, float y, float w, float h) {
        super(EntitySystem.newEntity(x, y, Main.DEPTH_ENTITIES, 1, 1, Main.that.TILESET_ENTITIES, "Prism0", true));
    }

    ShapeRenderer playerEffects = new ShapeRenderer();

    @Override
    public boolean configurePhysics(FixtureDef fixtureDef) {
        super.configurePhysics(fixtureDef);
        fixtureDef.density = 0.06f;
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
        var res = new PolygonShape();
        float a = (float) (0.5*Math.sqrt(3));
        res.set(new float[] {-0.5f, -a*.5f, 0.5f, -a*.5f, 0, a*.5f});
        return res;
    }


    final float c = (float) Math.cos(Math.toRadians(120));
    final float s = (float) Math.sin(Math.toRadians(120));
    final float c2 = (float) Math.cos(Math.toRadians(-120));
    final float s2 = (float) Math.sin(Math.toRadians(-120));
    @Override
    public void preview(consum com, float x, float y, float dx, float dy, float dst) {
        {
            float dxx = -(dx*c2-dy*s2);
            float dyy = -(dx*s2+dy*c2);
            com.addLine(pos().x+w()*.5f, pos().y+h()*.5f, dxx, dyy);
        }
        {
            float dxx = -(dx*c-dy*s);
            float dyy = -(dx*s+dy*c);
            com.addLine(pos().x+w()*.5f, pos().y+h()*.5f, dxx, dyy);
        }
    }

    @Override
    public void targeted(ResonanceEntity entity) {
        var res = entity.resonance.clone();
        res.manifold.volume *= 0.5f;
        {
            float dxx = -(entity.dx*c2-entity.dy*s2);
            float dyy = -(entity.dx*s2+entity.dy*c2);
            level.emitResonance(pos().x+w()*.5f, pos().y+h()*.5f, dxx, dyy, entity.remDst, res);
        }
        {
            float dxx = -(entity.dx*c-entity.dy*s);
            float dyy = -(entity.dx*s+entity.dy*c);
            level.emitResonance(pos().x+w()*.5f, pos().y+h()*.5f, dxx, dyy, entity.remDst, res);
        }
     }

    @Override
    public void preTargeted(ResonanceEntity entity) {

    }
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
