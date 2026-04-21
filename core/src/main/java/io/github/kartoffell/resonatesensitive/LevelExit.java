package io.github.kartoffell.resonatesensitive;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.physics.box2d.*;
import io.github.kartoffell.*;

public class LevelExit extends InterestingEntityObject implements RSensitive {
    public LevelExit(float x, float y, float w, float h) {
        super(EntitySystem.newEntity(x, y, Main.DEPTH_ENTITIES, 1, 1, Main.that.TILESET_ENTITIES, "Exita0", true));
    }

    ShapeRenderer playerEffects = new ShapeRenderer();
    String destination;
    float radius = 1;
    boolean entered = false;
    int variant;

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
    }

    @Override
    public Shape createPhysicShape() {
        var res = new CircleShape();
        res.setRadius(radius);
        return res;
    }

    @Override
    public void configure(MapProperties properties) {
        destination = "level/"+properties.get("location", "", String.class);
        variant = properties.get("variant", 0, int.class);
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
    PlayerEntity pl;
    SmoothValue val = new SmoothValue(1, 1/Main.LEVEL_TRANSITION_TIME, 0, 1);
    float plx, ply;
    @Override
    public void update(float delta) {
        super.update(delta);
        if(level.hasPlayer()) {
            var pl = level.getPlayer();
            float dx = (pl.pos().x+pl.w()*.5f)-(pos().x+w()*.5f);
            float dy = (pl.pos().y+pl.h()*.5f)-(pos().y+h()*.5f);
            if(dx*dx+dy*dy <= radius*radius && !entered) {
                Main.that.startGame(destination);
                pl.enableControls(false);
                this.pl = pl;
                plx = pl.pos().x;
                ply = pl.pos().y;
                entered = true;
            }
        }
        var d = val.get(delta, entered);
        if(entered) {
            pl.pos().x = plx*(d-1)+pos().x*d;
            pl.pos().y = ply*(d-1)+pos().y*d;
            pl.entity.rinfo().scalex = -d*.5f;
            pl.entity.rinfo().scaley = -d*.5f;
            entity.rinfo().scalex = -d*.5f;
            entity.rinfo().scaley = -d*.5f;
        }
    }

    @Override
    public void dispose() {
        super.dispose();
        playerEffects.dispose();
    }
}
