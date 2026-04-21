package io.github.kartoffell;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.controllers.Controllers;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector4;
import com.badlogic.gdx.physics.box2d.*;
import io.github.kartoffell.audio.FrequencyResonator;
import io.github.kartoffell.resonatesensitive.Crystal;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class PlayerEntity extends EntityObject  {

    public static final float RAY_LENGTH = 50;
    public static final int MAX_PREVIEW_BOUNCES = 16;

    public static final float WALK_SPEED = 7;

    public static final float ROTATE_SPEED = 0.00005f;

//    public static final float LASER_FREQUENCY_MAX_DST = 5;
//    public static final float LASER_FREQUENCY_MIN_DST = 1;


    private record line(Vector4 line, boolean[] special) {}
    private final List<line> lines = new ArrayList<>();
    private final List<Consumer<ShapeRenderer>> effects = new ArrayList<>();
    private int lines_ = 0;

    boolean controls = true;

    Camera cam;
//    float camrot = 0;

    ResonanceManager.Resonance resonance; //Player's resonance


    boolean hasLidar = false;

    CooldownAction shoot = new CooldownAction(0.4f);

    SmoothValue exiting = new SmoothValue(0.5f, 0.5f, 0, 1);

    public PlayerEntity(float x, float y, float w, float h) {
        super(EntitySystem.newEntity(x, y, Main.DEPTH_ENTITIES, 0.8f, 0.8f, Main.that.TILESET_ENTITIES, "Gerald1", true));
        this.cam = Main.that.camera;
        this.playerEffects = new ShapeRenderer();
        this.playerEffects.setAutoShapeType(true);
        this.resonance = new ResonanceManager.Resonance(new FrequencyResonator());
    }


    ShapeRenderer playerEffects;

    @Override
    public boolean configurePhysics(FixtureDef fixtureDef) {
        super.configurePhysics(fixtureDef);
        fixtureDef.density = 0.004f;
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
        data.categoryBits = 0x0002;
        fixture.setFilterData(data);

    }

    @Override
    public Shape createPhysicShape() {
        var res = new CircleShape();
        res.setRadius(0.4f);
        return res;
    }


    float t = 0;
    float t2 = 0;
    boolean aasd = false;
    @Override
    public void update(float delta) {
        super.update(delta);
        t += delta;
        t2 += delta;
        if(t > 0.7) {
            aasd = !aasd;
            entity.rinfo().texture = entity.set().forName("Gerald"+(aasd?'1':'2'));
            t = 0;
        }
        if(controls) {
            float mdx = 0;
            float mdy = 0;
            float rd = 0;
            if (Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.UP) || Gdx.input.isKeyPressed(Input.Keys.NUM_8))
                mdy += 1;
            if (Gdx.input.isKeyPressed(Input.Keys.S) || Gdx.input.isKeyPressed(Input.Keys.DOWN) || Gdx.input.isKeyPressed(Input.Keys.NUM_2))
                mdy += -1;
            if (Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.LEFT) || Gdx.input.isKeyPressed(Input.Keys.NUM_4))
                mdx += -1;
            if (Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.RIGHT) || Gdx.input.isKeyPressed(Input.Keys.NUM_6))
                mdx += 1;
            if (Gdx.input.isKeyPressed(Input.Keys.Q) || Gdx.input.isKeyPressed(Input.Keys.NUM_7))
                rd += 1;
            if (Gdx.input.isKeyPressed(Input.Keys.E) || Gdx.input.isKeyPressed(Input.Keys.NUM_9))
                rd += -1;

            float dx = (Gdx.input.getX() - Gdx.graphics.getWidth() * 0.5f)/Gdx.graphics.getWidth()*Main.CAMERA_WIDTH;
            float dy = (Gdx.graphics.getHeight() * 0.5f - Gdx.input.getY())/Gdx.graphics.getHeight()*Main.CAMERA_HEIGHT;

            float mc = MathUtils.cosDeg(-entity.position().w);
            float ms = MathUtils.sinDeg(-entity.position().w);

            float mousedst = (float) Math.sqrt(dx * dx + dy * dy);
            if (dx != 0 || dy != 0) {
                dx *= Main.CAMERA_WIDTH;
                dy *= Main.CAMERA_HEIGHT;
                float mousedst2 = (float) Math.sqrt(dx * dx + dy * dy);
                dx /= mousedst2;
                dy /= mousedst2;
            }

            var dx_ = dx;
            var dy_ = dy;
            dx = ms * dy_ + mc * dx_;
            dy = mc * dy_ - ms * dx_;
            final var dx_final = dx;
            final var dy_final = dy;
            if ((dx != 0 || dy != 0)) {
                final float resonateStrngt = mousedst*2-5;
//                IO.println(resonateStrngt);
                if (Gdx.input.isButtonPressed(Input.Buttons.LEFT)) {
                    lines_ = 0;
                    if (shoot.tryConsume()) {
                        var c = resonance;
                        ((FrequencyResonator) c.resonator).setNote(resonateStrngt);
                        c.note(resonateStrngt);
                        level.emitResonance(entity.position().x + entity.width() / 2, entity.position().y + entity.height() / 2, dx, dy, RAY_LENGTH, c);
                    }
                }
                if (Gdx.input.isButtonPressed(Input.Buttons.RIGHT)) {
                    lines_ = 0;
                    if(t2 > 0.3 || !hasLidar) {
                        for (int i = 0; i < (hasLidar ? 18 : 1); i++) {
                            float cs = (float) Math.cos(Math.toRadians(20 * i));
                            float sn = (float) Math.sin(Math.toRadians(20 * i));
                            float _dx = dx * cs - dy * sn;
                            float _dy = dx * sn + dy * cs;
                            level.fire(entity.position().x + entity.width() / 2, entity.position().y + entity.height() / 2, _dx, _dy, (x1, y1, x2, y2, inf, rSensitive) -> {
                                lines_++;
                                if (lines_ > lines.size())
                                    lines.add(new line(new Vector4(), new boolean[1]));
                                lines.get(lines_ - 1).line.set(x1, y1, x2, y2);
                                lines.get(lines_ - 1).special[0] = rSensitive != null;
                                //                    if((inf.hfixture.getFilterData().categoryBits&8) != 0) //LIDAR
                                level.particleSystem.addParticle(x2, y2, 0.1f, 0.1f, 0, 0, 5, 1, 0, 0, 1, 1, 0, 1, 0, 5);
                            }, MAX_PREVIEW_BOUNCES, RAY_LENGTH, true, effects::add);
                            effects.add((renderer) -> {
                                float xx = entity.position().x + entity.width() / 2;
                                float yy = entity.position().y + entity.height() / 2;
                                renderer.getColor().set(ResonanceManager.getColor(resonateStrngt) | 0x000000FF);
                                renderer.rectLine(xx, yy, xx + dx_final * 1, yy + dy_final * 1, 1 / ResonanceEntity.getLaserDuration(resonateStrngt) / 7 / 7);
                            });
                        }
                        t2 = 0;
                    }
                } else lines_ = 0;
            }

            var mdx_ = mdx;
            var mdy_ = mdy;
            mdx = ms * mdy_ + mc * mdx_;
            mdy = mc * mdy_ - ms * mdx_;

            if (mdx != 0 || mdy != 0) {
                float l = (float) Math.sqrt(mdx * mdx + mdy * mdy);
                mdx /= l;
                mdy /= l;
            }

            if (mdx != 0 || mdy != 0) {
                body.applyForceToCenter(mdx * delta * WALK_SPEED, mdy * delta * WALK_SPEED, true);
                if(level.random.nextBoolean())
                    level.getParticleSystem().addParticle(pos().x+w()*.5f+level.random.nextFloat(-0.1f, 0.1f), pos().y+h()*.5f+level.random.nextFloat(-0.1f, 0.1f), 0.05f, 0.05f,
                        level.random.nextFloat(-0.1f, 0.1f), level.random.nextFloat(-0.1f, 0.1f), Main.DEPTH_LAYERS_SUB+0.1f,
                        23/255f, 18/255f, 4/255f, 0.5f,
                        0, 0, 0, 0.5f,  2);
            }
            if (rd != 0) {
                body.applyAngularImpulse(rd * ROTATE_SPEED, true);
            }
            cam.position.set(entity.position().x + w()*.5f, entity.position().y + h()*.5f, 0);
//        float rdd = (float) (entity.position().w-camrot);
//        cam.rotate(rdd, 0, 0, 1);
//        camrot += rdd;
            cam.up.set(0, 1, 0);
            cam.rotate(entity.position().w, 0, 0, 1);
            cam.update(true);

            {
                shoot.update(delta);
            }
            if (Gdx.input.isKeyJustPressed(Input.Keys.K)) {
//            level.addEntity(new Crystal(Menues.MOUSE_WORLD_X+entity.position().x-Main.CAMERA_WIDTH/2, Menues.MOUSE_WORLD_Y+entity.position().y-Main.CAMERA_HEIGHT/2));
                level.addEntity(Main.ENTITIES[indx].g(Menues.MOUSE_WORLD_X + entity.position().x - Main.CAMERA_WIDTH / 2, Menues.MOUSE_WORLD_Y + entity.position().y - Main.CAMERA_HEIGHT / 2, -1, -1));
            }
            if (Gdx.input.isKeyJustPressed(Input.Keys.L)) {
                indx++;
                if (indx == Main.ENTITIES.length)
                    indx = 0;
                IO.println(Main.ENTITIESN[indx]);
            }
            if (Gdx.input.isKeyJustPressed(Input.Keys.P)) {
                indx--;
                if (indx == -1)
                    indx = Main.ENTITIES.length - 1;
                IO.println(Main.ENTITIESN[indx]);
            }
            if (Gdx.input.isKeyJustPressed(Input.Keys.U)) {
                level.particleSystem.addParticle(pos().x, pos().y, 1, 1, 0, 1, 5, 1, 0, 0, 1, 1, 0, 1, 1, 5);
            }
            var e = exiting.get(delta, Gdx.input.isKeyPressed(Input.Keys.ESCAPE));
            {
                Main.that.menues.screenOverlay.w = e;
                if (exiting.isMax()) {
                    Main.that.menues.transition(Main.that.menues.MAIN_MENU, 1, 1);
                }
            }
        }
    }
    int indx = 0;


    SmoothValue.VibratingValue pulsing = new SmoothValue.VibratingValue(0, 0, 1, 1, 1);
    @Override
    public void draw(SpriteBatch batch, Camera camera) {
        batch.end();
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        playerEffects.begin(ShapeRenderer.ShapeType.Line);
        playerEffects.setProjectionMatrix(camera.projection);
        playerEffects.setTransformMatrix(camera.view);
        {
            for (int i = 0; i < lines_; i++) {
                var l = lines.get(i);
                if(l.special[0]) {
                    var p = pulsing.get(Gdx.graphics.getDeltaTime(), false);
                    playerEffects.setColor(Color.ORANGE.r, Color.ORANGE.g, Color.ORANGE.b, p*.4f+.7f);
                } else playerEffects.setColor(1, 1, 1, 0.5f);
                playerEffects.line(l.line.x, l.line.y, l.line.z, l.line.w);
            }
            for (Consumer<ShapeRenderer> effect : effects) {
                effect.accept(playerEffects);
            }
            effects.clear();
        }
        playerEffects.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    public List<Consumer<ShapeRenderer>> getEffects() {
        return effects;
    }

    public void enableControls(boolean a) {
        controls = a;
    }

    @Override
    public void configure(MapProperties properties) {
        super.configure(properties);
        hasLidar = properties.get("hasLidar", false, boolean.class);
    }
}
