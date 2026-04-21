package io.github.kartoffell;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.g2d.ParticleEffect;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Disposable;

import java.math.BigInteger;
import java.nio.FloatBuffer;
import java.util.BitSet;
import java.util.Collection;
import java.util.HashMap;
import java.util.Random;

public class ParticleSystem implements Disposable, drawSystem{

    public static int PARTICLE_SIZE = 4+2+4+4+1+1; //position+color+time+duration
    static class layer implements drawable{
        int activeCount, total = 0;
        FloatBuffer particles;
        final float height;
        BitSet set;
        ShapeRenderer renderer = new ShapeRenderer();

        layer(float height) {
            this.height = height;
            resize(16);
        }

        @Override
        public float getHeight() {
            return height;
        }

        @Override
        public void draw(SpriteBatch batch, Camera camera) {
            batch.end();
            renderer.begin(ShapeRenderer.ShapeType.Filled);
            renderer.setTransformMatrix(camera.view);
            renderer.setProjectionMatrix(camera.projection);
            float delta = Gdx.graphics.getDeltaTime();
            for(int i = 0; i < set.size(); i++) {
                if(!set.get(i))
                    continue;
                int in = i*PARTICLE_SIZE;
                if(particles.get(in+14) > particles.get(in+15)) {
                    set.clear(i);
                    activeCount--;
                    continue;
                }
                float p = particles.get(in+14)/particles.get(in+15);
                float pp = 1-p;
                renderer.setColor(particles.get(in+6)*p+particles.get(in+10)*pp, particles.get(in+7)*p+particles.get(in+11)*pp, particles.get(in+8)*p+particles.get(in+12)*pp, particles.get(in+9)*p+particles.get(in+13)*pp);
                particles.put(in+0, particles.get(in+0)+particles.get(in+4)*delta);
                particles.put(in+1, particles.get(in+1)+particles.get(in+5)*delta);
                float w = particles.get(in+2);
                float h = particles.get(in+3);
                renderer.rect(particles.get(in+0)-w*.5f, particles.get(in+1)-h*0.5f, w,h);

                particles.put(in+14, particles.get(in+14)+delta);
            }
            renderer.end();
        }
        public void addParticle(float x, float y, float w, float h, float vx, float vy, float r, float g, float b, float a, float rr, float rg, float rb, float ra, float duration) {
            if(activeCount == total)
                resize(500);
            int indx = set.nextClearBit(0);
            setParticle(indx, x, y, w, h, vx, vy, r, g, b, a, rr, rg, rb, ra, 0, duration);
            set.set(indx);
            activeCount++;
        }
        public void setParticle(int indx, float x, float y, float w, float h, float vx, float vy, float r, float g, float b, float a, float rr, float rg, float rb, float ra, float time, float duration) {
            indx *= PARTICLE_SIZE;
            particles.put(indx, x);
            particles.put(indx+1, y);
            particles.put(indx+2, w);
            particles.put(indx+3, h);
            particles.put(indx+4, vx);
            particles.put(indx+5, vy);
            particles.put(indx+6, r);
            particles.put(indx+7, g);
            particles.put(indx+8, b);
            particles.put(indx+9, a);
            particles.put(indx+10, rr);
            particles.put(indx+11, rg);
            particles.put(indx+12, rb);
            particles.put(indx+13, ra);
            particles.put(indx+14, time);
            particles.put(indx+15, duration);
        }
        public void resize(int increment) {
            IO.println("resize " + total );
            total += increment;
            var oldp = particles;
            var olds = set;
            particles = FloatBuffer.allocate(total*PARTICLE_SIZE);
            set = new BitSet(total);
            if(olds != null) {
                set.or(olds);
                particles.put(oldp);
            }
        }
    }
    HashMap<Float, layer> layers = new HashMap<>();

    public void addParticle(float x, float y, float w, float h, float vx, float vy, float height, float r, float g, float b, float a, float rr, float rg, float rb, float ra, float duration) {
        if(!layers.containsKey(height))
            layers.put(height, new layer(height));
        layers.get(height).addParticle(x, y, w, h, vx, vy, r, g, b, a, rr, rg, rb, ra, duration);
    }
    Random random = new Random();
    public void addParticleSplash(float x, float y, float radius, int amount, float speed, float height, float r, float g, float b, float a, float time) {
        for(int i = 0; i < amount; i++) {
            var dst = random.nextFloat(radius);
            var rot = random.nextFloat((float) Math.TAU);
            float xx = MathUtils.cos(rot);
            float yy = MathUtils.sin(rot);
            addParticle(x, y, 0.08f, 0.08f, xx*dst*speed, yy*dst*speed, height,  0, 0, 0, 0, r, g, b, a, ((radius-dst)/radius+1)*time);
        }
    }

    @Override
    public void dispose() {

    }

    @Override
    public void collect(Collection<drawable> drawables) {
        drawables.addAll(layers.values());
    }
}
