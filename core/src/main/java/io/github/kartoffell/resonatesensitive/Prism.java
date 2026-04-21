package io.github.kartoffell.resonatesensitive;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.physics.box2d.*;
import io.github.kartoffell.EntityObject;
import io.github.kartoffell.EntitySystem;
import io.github.kartoffell.Main;
import io.github.kartoffell.ResonanceEntity;

public class Prism extends InterestingEntityObject implements RSensitive {
    public Prism(float x, float y, float w, float h) {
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
        body.setType(BodyDef.BodyType.StaticBody);
    }

    @Override
    public Shape createPhysicShape() {
        var res = new CircleShape();
        res.setRadius(0.5f);
        return res;
    }


    final float c = (float) Math.cos(Math.toRadians(30+128));
    final float s = (float) Math.sin(Math.toRadians(30+128));
    final float c2 = (float) Math.cos(Math.toRadians(-30-128));
    final float s2 = (float) Math.sin(Math.toRadians(-30-128));
    final float c3 = (float) Math.cos(Math.toRadians(60+128));
    final float s3 = (float) Math.sin(Math.toRadians(60+128));
    final float c4 = (float) Math.cos(Math.toRadians(-60-128));
    final float s4 = (float) Math.sin(Math.toRadians(-60-128));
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
        {
            float dxx = -(dx*c3-dy*s3);
            float dyy = -(dx*s3+dy*c3);
            com.addLine(pos().x+w()*.5f, pos().y+h()*.5f, dxx, dyy);
        }
        {
            float dxx = -(dx*c4-dy*s4);
            float dyy = -(dx*s4+dy*c4);
            com.addLine(pos().x+w()*.5f, pos().y+h()*.5f, dxx, dyy);
        }
    }

    @Override
    public void targeted(ResonanceEntity entity) {
        var res = entity.resonance.clone();
//        res.manifold.volume *= 0.24f;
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
        {
            float dxx = -(entity.dx*c3-entity.dy*s3);
            float dyy = -(entity.dx*s3+entity.dy*c3);
            level.emitResonance(pos().x+w()*.5f, pos().y+h()*.5f, dxx, dyy, entity.remDst, res);
        }
        {
            float dxx = -(entity.dx*c4-entity.dy*s4);
            float dyy = -(entity.dx*s4+entity.dy*c4);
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
