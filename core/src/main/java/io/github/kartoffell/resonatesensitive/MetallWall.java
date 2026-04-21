package io.github.kartoffell.resonatesensitive;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.physics.box2d.*;
import io.github.kartoffell.*;

public class MetallWall extends InterestingEntityObject implements RSensitive {
    public MetallWall(float x, float y, float w, float h) {
        super(EntitySystem.newEntity(x, y, Main.DEPTH_ENTITIES, 1, 1, Main.that.TILESET_ENTITIES, "MetallWall0", true));
    }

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
        body.setType(BodyDef.BodyType.StaticBody);
    }

    @Override
    public Shape createPhysicShape() {
        var res = new PolygonShape();
        res.setAsBox(0.5f, 0.5f);
        return res;
    }


    @Override
    public void preview(consum com, float x, float y, float dx, float dy, float dst, float nx, float ny) {
        float dot = dx * nx + dy * ny;
        float reflX = dx - 2 * dot * nx;
        float reflY = dy - 2 * dot * ny;
        float x2 = x+dx*dst;
        float y2 = y+dy*dst;
        float xx = x2-reflX*0.1f;
        float yy = y2-reflY*0.1f;
        com.addLine(xx, yy, reflX, reflY);
    }

    @Override
    public void targeted(ResonanceEntity entity) {
        float dot = entity.dx * entity.nx + entity.dy * entity.ny;
        float reflX = entity.dx - 2 * dot * entity.nx;
        float reflY = entity.dy - 2 * dot * entity.ny;
        level.emitResonance(entity.x2-reflX*0.1f, entity.y2-reflY*0.1f, reflX, reflY, entity.remDst, entity.resonance);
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
