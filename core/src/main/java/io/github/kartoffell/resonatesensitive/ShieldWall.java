package io.github.kartoffell.resonatesensitive;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.physics.box2d.*;
import io.github.kartoffell.*;

public class ShieldWall extends InterestingEntityObject implements RSensitive {
    public ShieldWall(float x, float y, float w, float h) {
        super(EntitySystem.newEntity(x, y, Main.DEPTH_ENTITIES, 1, 1, Main.that.TILESET_ENTITIES, "ShieldWall0", true));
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
        var data = new Filter();
        data.maskBits = (short) (0xffff ^ 2);
        fixture.setFilterData(data);
        body.setType(BodyDef.BodyType.StaticBody);
    }

    @Override
    public Shape createPhysicShape() {
        var res = new PolygonShape();
        res.setAsBox(w()*.5f, h()*.5f); //TODO may need halving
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
