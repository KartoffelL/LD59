package io.github.kartoffell.audio;

import io.github.kartoffell.ResonanceManager;

import java.nio.FloatBuffer;
import java.util.Random;
import java.util.function.BiConsumer;

import static io.github.kartoffell.Resonances.getBin;
import static io.github.kartoffell.Resonances.getFrequencyOfNote;

public class WhiteNoiseResonator extends ResonanceManager.Resonator {
    protected float strength = 1f;
    protected Random random = new Random();
    protected long seed = random.nextLong();
    protected int lower = 0, upper = ResonanceManager.BUFFER_SIZE;

    public WhiteNoiseResonator(int lower, int upper) {
        setBounds(lower, upper);
    }

    public int getLower() {
        return lower;
    }

    public int getUpper() {
        return upper;
    }

    public void setLower(int lower) {
        this.lower = lower;
    }

    public void setUpper(int upper) {
        this.upper = upper;
    }
    public void setBounds(int lower, int upper) {
        this.lower = lower;
        this.upper = upper;
    }

    public void setSeed(long seed) {
        this.seed = seed;
    }

    public Random getRandom() {
        return random;
    }
    public void setRandom(Random random) {
        this.random = random;
    }

    public void setStrength(float strength) {
        this.strength = strength;
    }
    public WhiteNoiseResonator() {}
    @Override
    protected BiConsumer<FloatBuffer, FloatBuffer> fillinData(BiConsumer<FloatBuffer, FloatBuffer> stream) {
        return stream.andThen((r, c)->{
            r.clear();
//            random.setSeed(seed);
            for(int i = lower; i < Math.min(r.capacity(), upper); i++) {
                r.put(i, random.nextFloat(-strength, strength));
//                c.put(i, random.nextFloat(-strength, strength));
            }
        });
    }

    @Override
    public ResonanceManager.Resonator clone() {
        WhiteNoiseResonator res = new WhiteNoiseResonator();
        res.setSeed(seed);
        res.setBounds(lower, upper);
        res.setStrength(strength);
        return res;
    }
}
