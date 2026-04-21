package io.github.kartoffell;

import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector4;
import com.badlogic.gdx.physics.box2d.*;
import com.badlogic.gdx.utils.Disposable;

public class EntityObject implements drawable, Disposable {
    public EntitySystem.Entity entity;
    public Fixture fixture; //Fixture, body,,... are managed by the level
    public Body body;
    public Level level;

    public EntityObject(EntitySystem.Entity entity) {
        this.entity = entity;
    }

    public void update(float delta) {
        if(body == null)
            return;
        var pos = body.getPosition();
        entity.position().x = pos.x-w()*.5f;
        entity.position().y = pos.y-h()*.5f;
        entity.position().w = (float) Math.toDegrees(body.getAngle());
    }

    public boolean configurePhysics(FixtureDef fixtureDef) {
        fixtureDef.density = 1;
        fixtureDef.friction = 0.4f;
        fixtureDef.restitution = 0.2f; // Make it bounce a little bit
        return true;
    }

    public void configurePhysicsBody(Body body) {

    }

    public Shape createPhysicShape() {
        var res = new CircleShape();
        res.setRadius(0.5f);
        return res;
    }

    @Override
    public float getHeight() {
        return entity.position().z;
    }

    @Override
    public void draw(SpriteBatch batch, Camera camera) {

    }

    @Override
    public void dispose() {

    }

    public Vector4 pos() {
        return entity.position();
    }
    public float w() {
        return entity.width();
    }
    public float h() {
        return entity.height();
    }

    public void configure(MapProperties properties) {

    }

    public void destroyFixture() {

    }
}
