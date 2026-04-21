package io.github.kartoffell;

import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.maps.MapRenderer;
import com.badlogic.gdx.maps.tiled.*;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector4;
import com.badlogic.gdx.physics.box2d.*;
import com.badlogic.gdx.utils.Disposable;
import io.github.kartoffell.resonatesensitive.ChannelReceiver;
import io.github.kartoffell.resonatesensitive.Decorator;
import io.github.kartoffell.resonatesensitive.RSensitive;
import io.github.kartoffell.resonatesensitive.Resonator;

import java.util.*;
import java.util.function.Consumer;

public class Level implements Disposable, drawSystem {



    public static final String GROUND_LAYER = "layer1";
    public static final String GROUND_LAYER_LIDAR = "layer1lidar";
    public static final String OBJECT_LAYER = "object1";

    public static Level createMenuLevel() {
        final var currentLevel = new Level();
        currentLevel.addEntity(new EntityObject(EntitySystem.newEntity(0, 0, 0, 0, 0, null, null, false)) {
            @Override
            public boolean configurePhysics(FixtureDef fixtureDef) {
                return false;
            }

            @Override
            public void update(float delta) {
                super.update(delta);
                Main.that.camera.position.set(Main.CAMERA_WIDTH/2, Main.CAMERA_HEIGHT/2, 0);
                Main.that.camera.up.set(0, 1, 0);
                Main.that.camera.update();
            }
        });
        return currentLevel;
    }

    public static Level createGameLevel(String levelName) {
        TiledMap map = new TmxMapLoader().load(levelName);
        final var currentLevel = new Level(map);
        var layer = (TiledMapTileLayer)map.getLayers().get(GROUND_LAYER);
        var layerLidar = (TiledMapTileLayer)map.getLayers().get(GROUND_LAYER_LIDAR);
        var objectLayer = map.getLayers().get(OBJECT_LAYER);
        currentLevel.setMainGround( layer, layerLidar); //Has to be a tiled map layer
        if(objectLayer != null) {
            IO.println(objectLayer.getClass() + " " + objectLayer.getName());
            var ob = objectLayer.getObjects();
            IO.println("..with " + ob.getCount() + " objects!");
            ob.forEach((a)->{
                for(int i = 0; i < Main.ENTITIES.length; i++) {
                    var props = a.getProperties();
                    if(Main.ENTITIESN[i].equalsIgnoreCase(a.getName())) {
                        IO.println("Loaded " + a.getName() + " " + a.getColor() + " " + a.getOpacity() + " " + a.getProperties());
                        float h = (float)props.get("height")/layer.getTileHeight();
                        float w = (float)props.get("width")/layer.getTileWidth();
                        if(h == 0)
                            h = 1;
                        if(w == 0)
                            w = 1;
                        var entity = Main.ENTITIES[i].g((float)props.get("x")/layer.getTileWidth(), (float)props.get("y")/layer.getTileHeight(), w, h);
                        entity.pos().x += entity.w()*.5f;
                        entity.pos().y += entity.h()*.5f;
                        entity.pos().w = props.get("rotation", 0f, float.class);
                        entity.configure(props);
                        currentLevel.addEntity(entity);
                        if(entity instanceof PlayerEntity pl)
                            currentLevel.player = pl;
                        return;
                    }
                }
                IO.println("Unknown Entity " + a.getName() + "("+a+")");
            });
        }
        currentLevel.addEntity(new EntityObject(EntitySystem.newEntity(0, 0, 2, 0, 0, null, null, false)) {
            float time = 0;

            @Override
            public void update(float delta) {
                time += delta;
                if(level.random.nextInt(20)==0) {
                    float a = level.random.nextFloat(0.2f, 0.9f);
                    level.getParticleSystem().addParticle(level.random.nextFloat(0, layer.getWidth()), level.random.nextFloat(0, layer.getHeight()), 0.05f, 0.05f,
                        level.random.nextFloat(-0.1f, 0.1f), level.random.nextFloat(-0.1f, 0.1f), Main.DEPTH_LAYERS_SUB+0.1f,
                        0.8f, 0.8f, 0.8f, a,
                        0, 0, 0, a-0.2f,  2);
                }
            }

            @Override
            public void draw(SpriteBatch batch, Camera camera) {
                Main.that.FONT.draw(batch, Float.toString(time), 0, 0);
            }
        });

//        currentLevel.addEntity(new PlayerEntity(5, 5, Main.that.camera));
        return currentLevel;
    }



    EntitySystem entitySystem;
    ParticleSystem particleSystem;
    TileSystem tileSystem;
    World world;
    PlayerEntity player;

//    TileSystem.TileMap mainGround;
    List<Fixture> bodies = new ArrayList<>();
    Body body;
    boolean dispose = false;

    public Level(TiledMap map) {
        tileSystem = new TileSystem(map);
        entitySystem = new EntitySystem();
        particleSystem = new ParticleSystem();
        world = new World(new Vector2(0, 0), true);
    }

    public Level() {
        tileSystem = null;
        entitySystem = new EntitySystem();
        particleSystem = new ParticleSystem();
        world = new World(new Vector2(0, 0), true);
    }

    public void setMainGround(TiledMapTileLayer map, TiledMapTileLayer lidar) {
        if (body != null) {
            for (Fixture fixture : bodies) {
                body.destroyFixture(fixture);
            }
            world.destroyBody(body);
            bodies.clear();
        }
//        mainGround = map;
        // First we create a body definition
        BodyDef bodyDef = new BodyDef();
        // We set our body to dynamic, for something like ground which doesn't move we would set it to StaticBody
        bodyDef.type = BodyDef.BodyType.StaticBody;
        // Set our body's starting position in the world
        bodyDef.position.set(0, 0);
        var body = world.createBody(bodyDef);
        // Create a circle shape and set its radius to 6
        var v = new Vector2();
        for (int x = 0; x < map.getWidth(); x++) {
            for (int y = 0; y < map.getHeight(); y++) {
//                var ind = map.data()[x * map.height() + y];
                var cell = map.getCell(x, y);
                if (cell != null) {
                    PolygonShape circle = new PolygonShape();
                    v.set(x + 0.5f, y + 0.5f);
                    circle.setAsBox(0.5f, 0.5f, v, 0);
                    FixtureDef fixtureDef = new FixtureDef();
                    fixtureDef.shape = circle;
                    fixtureDef.density = 0.5f;
                    fixtureDef.friction = 0.4f;
                    fixtureDef.restitution = 0.0f; // No bounce
                    Fixture fixture = body.createFixture(fixtureDef);
                    bodies.add(fixture);
                    circle.dispose();
                }
                if(lidar != null) {
                    cell = lidar.getCell(x, y);
                    if (cell != null) {
                        PolygonShape circle = new PolygonShape();
                        v.set(x + 0.5f, y + 0.5f);
                        circle.setAsBox(0.5f, 0.5f, v, 0);
                        FixtureDef fixtureDef = new FixtureDef();
                        fixtureDef.shape = circle;
                        fixtureDef.density = 0.5f;
                        fixtureDef.friction = 0.4f;
                        fixtureDef.restitution = 0.0f; // No bounce
                        Fixture fixture = body.createFixture(fixtureDef);
                        var dat = fixture.getFilterData();
                        dat.categoryBits |= 8; //LIDAR TILES
                        fixture.setFilterData(dat);
                        bodies.add(fixture);
                        circle.dispose();
                    }
                }
            }
        }
    }

    List<EntityObject> toAdd = new ArrayList<>();
    List<EntityObject> toRemove = new ArrayList<>();
    List<EntityObject> entities = new ArrayList<>();
    Map<Body, EntityObject> lookup = new HashMap<>();
    public final Random random = new Random();

    public EntityObject addEntity(EntityObject entity) {
        toAdd.add(entity);
        return entity;
    }

    public EntityObject addEntity(EntitySystem.Entity entity) {
        var res = new EntityObject(entity);
        toAdd.add(res);
        return res;
    }

    public void removeEntity(EntityObject entity) {
        toRemove.add(entity);
    }

    //        HashMap<EntitySystem.Entity, Fixture> entityBodies = new HashMap<>();
    public void update(float delta) {
        if(dispose)
            throw new IllegalArgumentException("Level is disposed!");
        for (var entity : toRemove) {
            lookup.remove(entity.body);
            if (entity.fixture != null) {
                var b = entity.fixture;
                var bo = b.getBody();
                bo.destroyFixture(b);
                entity.destroyFixture();
                world.destroyBody(bo);
            }
            entitySystem.entities.remove(entity.entity);
            entities.remove(entity);
            entity.dispose();
        }
        toRemove.clear();
        for (var entity : toAdd) {
            entitySystem.entities.add(entity.entity);

            // Create a circle shape and set its radius to 6
            Shape circle = entity.createPhysicShape();

            // Create a fixture definition to apply our shape to
            FixtureDef fixtureDef = new FixtureDef();
            fixtureDef.shape = circle;
            if(entity.configurePhysics(fixtureDef)) {
                // First we create a body definition
                BodyDef bodyDef = new BodyDef();
                // We set our body to dynamic, for something like ground which doesn't move we would set it to StaticBody
                bodyDef.type = BodyDef.BodyType.DynamicBody;
                // Set our body's starting position in the world
                bodyDef.position.set(entity.entity.position().x, entity.entity.position().y);
                bodyDef.angle = (float) Math.toRadians(entity.pos().w);
                var body = world.createBody(bodyDef);


                // Create our fixture and attach it to the body
                entity.fixture = body.createFixture(fixtureDef);
                entity.body = body;
                entity.configurePhysicsBody(body);
            }
            // Remember to dispose of any shapes after you're done with them!
            // BodyDef and FixtureDef don't need disposing, but shapes do.
            circle.dispose();
            entities.add(entity);
            entity.level = this;
            lookup.put(entity.body, entity);
        }
        toAdd.clear();
        entities.forEach((a) -> {
            a.update(delta);
        });
        world.step(delta, 6, 2);
    }

    public EntityObject getForBody(Body body) {
        return lookup.get(body);
    }

    public ResonanceEntity emitResonance(float x, float y, float dx, float dy, float remLength, final ResonanceManager.Resonance resonance) {
        if(resonance.manifold.volume < 0.08) //Too quiet!
            return null;
        try {
            fire(x, y, dx, dy, (x1, y1, x2, y2, inf, _) -> { //RSensitive only returns when sensitiveawaare
                EntityObject hit = null;
                if(inf.hbody != null) {//Collided with an entity?
                    hit = getForBody(inf.hbody);
//                    if((inf.hfixture.getFilterData().categoryBits&8) != 0) //LIDAR
                    particleSystem.addParticle(x2, y2, 0.1f, 0.1f, 0, 0, 5, 1, 0, 0, 1, 1, 0, 1, 0, 5);
                }
                float dst = (float) Math.sqrt((x1-x2)*(x1-x2)+(y1-y2)*(y1-y2));
                var entity = new ResonanceEntity(x1,y1,(x2-x1)/dst, (y2-y1)/dst, inf.normal.x, inf.normal.y, dst, remLength-dst, resonance, hit);
                addEntity(entity);
                throw new UnwindException(entity);
            }, 1, remLength, false, null);
        } catch (UnwindException e) {
            return (ResonanceEntity) e.getO();
        }
        return null;
    }


    @FunctionalInterface
    public interface accept {
        void accept(float x1, float y1, float x2, float y2, fireInfo info, RSensitive target);
    }
    public static class fireInfo implements RayCastCallback{
        Vector2 remStart = new Vector2();
        Vector2 remNearest = new Vector2();
        float remNearestDst = Float.MAX_VALUE;
        Vector2 normal = new Vector2();
        float fraction = Float.NaN;
        Body hbody = null;
        Fixture hfixture = null;
        @Override
        public float reportRayFixture(Fixture fixture, Vector2 point, Vector2 normal, float fraction) {
            if((fixture.getFilterData().categoryBits&4) != 0)
                return -1; //Ignore whole fixture
            float dst = remStart.dst2(point);
            if(dst < remNearestDst) {
                this.remNearest.set(point);
                this.normal.set(normal);
                this.fraction = fraction;
                remNearestDst = dst;
                hbody = fixture.getBody();
                hfixture = fixture;
            }
            return 1;
        }
    }
    public static final float RAY_MIN_DST = 0.1f;
    private final fireInfo info = new fireInfo();
    public void fire(float x, float y, float dx, float dy, accept lineConsumer, int max, float remLength, boolean rSensitiveAware, Decorator decorator) {
//        float remLength = RAY_LENGTH;
        float remDx = dx;
        float remDy = dy;
        info.remStart.set(x, y);  //entity.position().x+entity.width()/2, entity.position().y+entity.height()/2
        info.remNearest.set(0, 0);
        info.normal.set(0,0);
        info.remNearestDst = Float.MAX_VALUE;
        info.fraction = Float.NaN;
        for(int i = 0; i < max; i++) {
            info.fraction = Float.NaN;
            info.hbody = null;
            if(remLength < RAY_MIN_DST)
                break;
            raycast(info.remStart.x, info.remStart.y, info.remStart.x+remDx*remLength, info.remStart.y+remDy*remLength);
//            Main.that.renderer.setColor(Color.CYAN);
//            Main.that.renderer.line(remStart.x, remStart.y, remStart.x+remDx*remLength, remStart.y+remDy*remLength);
            if(!Float.isNaN(info.fraction)) {
                float dst = remLength*info.fraction;
                if(remLength <= 0 || dst < RAY_MIN_DST) {
//                    Main.that.renderer.setColor(Color.CYAN);
//                    Main.that.renderer.line(remStart.x, remStart.y, remStart.x+remDx*remLength, remStart.y+remDy*remLength);
                    lineConsumer.accept(info.remStart.x, info.remStart.y, info.remStart.x+remDx*remLength, info.remStart.y+remDy*remLength, info, null);
                    break;
                }
//                Main.that.renderer.setColor(Color.YELLOW);
//                Main.that.renderer.line(remStart.x, remStart.y, remStart.x+remDx*dst, remStart.y+remDy*dst);
                if(info.hbody != null && rSensitiveAware) {
                    if (getForBody(info.hbody) instanceof RSensitive rsn) { //If hit a RSensitive, break loop and branch out.
                        lineConsumer.accept(info.remStart.x, info.remStart.y, info.remStart.x+remDx*dst, info.remStart.y+remDy*dst, info, rsn);
                        float finalRemLength = remLength;
                        if(decorator != null)
                            rsn.previewDecoration(decorator, info.remStart.x, info.remStart.y, remDx, remDy);
                        rsn.preview((xx, yy, dxx, dyy)->{ //If Rsensitive actually branches out
                            fire(xx, yy, dxx, dyy, lineConsumer, max-1, finalRemLength -dst, true, decorator);
                        }, info.remStart.x, info.remStart.y, remDx, remDy, dst, info.normal.x, info.normal.y);
                    }
                    else
                        lineConsumer.accept(info.remStart.x, info.remStart.y, info.remStart.x+remDx*dst, info.remStart.y+remDy*dst, info, null);
                }
                if(rSensitiveAware) //tiles are disregarded
                    break;
                lineConsumer.accept(info.remStart.x, info.remStart.y, info.remStart.x+remDx*dst, info.remStart.y+remDy*dst, info, null);
                float dot = remDx * info.normal.x + remDy * info.normal.y;
                float reflX = remDx - 2 * dot * info.normal.x;
                float reflY = remDy - 2 * dot * info.normal.y;
                remDx = reflX;
                remDy = reflY;
                info.remStart.set(info.remNearest);
                info.remNearestDst = Float.MAX_VALUE;
                remLength -= dst;
            } else {
                lineConsumer.accept(info.remStart.x, info.remStart.y, info.remStart.x+remDx*remLength, info.remStart.y+remDy*remLength, info, null);
//                Main.that.renderer.setColor(Color.RED);
//                Main.that.renderer.line(remStart.x, remStart.y, remStart.x+remDx*remLength, remStart.y+remDy*remLength);
                break;
            }
        }
    }
    private void raycast(float x1, float y1, float x2, float y2) {
        world.rayCast(info, x1, y1, x2, y2);
    }

    public void invokeChannel(int channell, boolean userdat) {
        IO.println("Channell " + channell + " " + userdat);
        forEachEntity((a)->{
            if(a instanceof ChannelReceiver r) r.receive(channell, userdat);
        });
    }

    public List<EntityObject> getEntities() {
        return entities;
    }
    public void forEachEntity(Consumer<EntityObject> consumer) {
        entities.forEach(consumer);
    }

    @Override
    public void dispose() {
        if(tileSystem != null)
            tileSystem.dispose();
        entitySystem.dispose();
        particleSystem.dispose();
        world.dispose();
        world = null;
        particleSystem = null;
        entities = null;
        tileSystem = null;
        dispose = true;
    }

    public boolean isDisposed() {
        return dispose;
    }

    @Override
    public void collect(Collection<drawable> drawables) {
        if(tileSystem != null)
            tileSystem.collect(drawables);
        entitySystem.collect(drawables);
        particleSystem.collect(drawables);
        drawables.addAll(entities);
    }

    public boolean hasPlayer() {
        return player != null;
    }

    public PlayerEntity getPlayer() {
        return player;
    }

    public World getWorld() {
        return world;
    }

    public EntitySystem getEntitySystem() {
        return entitySystem;
    }

    public ParticleSystem getParticleSystem() {
        return particleSystem;
    }

    public List<EntityObject> getToRemove() {
        return toRemove;
    }
}
