package io.github.kartoffell.resonatesensitive;

import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;
import io.github.kartoffell.*;

public class Door extends InterestingEntityObject implements RSensitive, ChannelReceiver{
    public Door(float x, float y, float w, float h) {
        super(EntitySystem.newEntity(x, y, Main.DEPTH_ENTITIES, 1, 2, Main.that.TILESET_ENTITIES, "Doora0", true));
    }

    boolean isOpen = false;
    int channell = 0;
    int variant;

    Fixture openFixtureA, openFixtureB;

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
        {
            {
                var boxA = new PolygonShape();
                boxA.setAsBox(0.5f, 0.25f, new Vector2(0, -0.75f), 0);
                FixtureDef fixtureDef = new FixtureDef();
                fixtureDef.shape = boxA;
                openFixtureA = body.createFixture(fixtureDef);
            }
            {
                var boxB = new PolygonShape();
                boxB.setAsBox(0.5f, 0.25f, new Vector2(0, 0.75f), 0);
                FixtureDef fixtureDef = new FixtureDef();
                fixtureDef.shape = boxB;
                openFixtureA = body.createFixture(fixtureDef);
            }
        }
        body.setType(BodyDef.BodyType.StaticBody);
        setFixtures(isOpen);
    }

    @Override
    public Shape createPhysicShape() {
        var res = new PolygonShape();
        res.setAsBox(0.5f, 1);
        return res;
    }

    @Override
    public void configure(MapProperties properties) {
        channell = properties.get("channel", 0, int.class);
        isOpen = properties.get("Open", false, boolean.class);
        variant = properties.get("variant", 1, int.class);
        entity.rinfo().texture = entity.set().forName("Door"+(char)('a'+variant-1)+(isOpen?'1':'0'));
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
    public void receive(int channell, boolean u) {
        if(this.channell == channell) {
            this.isOpen = !this.isOpen;
            setFixtures(this.isOpen);
            entity.rinfo().texture = entity.set().forName("Door"+(char)('a'+variant-1)+(isOpen?'1':'0'));
            Main.that.getResonanceManager().start(Resonances.DESTROY, 0.05f);
        }
    }


    SmoothValue.VibratingValue vibration = new SmoothValue.VibratingValue(1, 1, 0, 0.5f, 5);
    @Override
    public void update(float delta) {
        super.update(delta);
//        float v = interaction.get(delta, targeted);
//        float vib = vibration.get(delta, targeted);
////        this.entity.rinfo().a = 1-v;
//        this.entity.rinfo().xoff = vib*0.1f;
//
//        if(interaction.isMax()) {
//            level.removeEntity(this);
//            Main.that.getResonanceManager().start(Resonances.DESTROY, 0.05f);
//        }
    }

    @Override
    public void dispose() {
        super.dispose();
    }

    public void setFixtures(boolean open) {
        if(open) {
            var d = fixture.getFilterData();
            d.categoryBits = 0;
            d.maskBits = 0;
            fixture.setFilterData(d);
        } else {
            var d = fixture.getFilterData();
            d.categoryBits = 1;
            d.maskBits = (short) 0xFFFF;;
            fixture.setFilterData(d);
        }
    }

    @Override
    public void destroyFixture() {
        body.destroyFixture(openFixtureA);
        body.destroyFixture(openFixtureB);
    }
}
