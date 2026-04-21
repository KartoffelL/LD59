package io.github.kartoffell;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.AudioDevice;
import com.badlogic.gdx.utils.Disposable;
import io.github.kartoffell.audio.FrequencyResonator;
import org.apache.commons.math3.transform.DftNormalization;
import org.apache.commons.math3.transform.TransformType;

import java.nio.FloatBuffer;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.stream.Stream;

public class ResonanceManager implements Disposable {

    public static final float BASE_FREQUENCY = Resonances.getFrequencyOfNote(-9);


    public static int SAMPLING_RATE = -1;
    public static Consumer<FloatBuffer> PCM_PLAYBACK;

    public static Consumer<ResonanceManager> START_RESONANCE_THREAD = null;





    public static int getColor(float note) {
        return HSBtoRGB(note/12, 1, 1);
    }

    public static void startResonanceThread(final ResonanceManager manager) {
        if(START_RESONANCE_THREAD != null) {
            START_RESONANCE_THREAD.accept(manager);
        }else {
            {
                SAMPLING_RATE = 44100;
                final AudioDevice device = Gdx.audio.newAudioDevice(SAMPLING_RATE, true);
//                final AudioRecorder recorder = Gdx.audio.newAudioRecorder(22050, true);
                PCM_PLAYBACK = (dat)->{
                    if(dat.hasRemaining())
                        device.writeSamples(dat.array(), dat.position(), dat.remaining());
                };
                var thread = new Thread(() -> {
                    while (true)
                        manager.update();
                });
                thread.setDaemon(true);
                thread.start();
            }
        }
    }

    public static int BUFFER_SIZE = 8_192/2; // ~0,17s of audio/2

    @Override
    public void dispose() {

    }

    public static abstract class Resonator {
        protected abstract BiConsumer<FloatBuffer, FloatBuffer> fillinData(BiConsumer<FloatBuffer, FloatBuffer> stream);
//        public float frequency() {
//            throw new IllegalStateException();
//        }
        public abstract Resonator clone();
    }

    /**
     * operates on frequency/time
     */
    public static abstract class Module {
        public abstract BiConsumer<FloatBuffer, FloatBuffer> applyAudible(BiConsumer<FloatBuffer, FloatBuffer> c);
    }

    /**
     * operates on amplitude/time
     */
    public static abstract class PostProcess {
        public abstract BiConsumer<FloatBuffer, FloatBuffer> applyAudible(BiConsumer<FloatBuffer, FloatBuffer> buffer, int offset, int totalSamples);
    }

    public static class Resonance {

        public static class ResonanceManifold extends PostProcess {
            public float easeIn = 0.2f;
            public float easeOut = 0.02f;
            public float change = -0.05f;
            public float volume = 0.2f;


            @Override
            public BiConsumer<FloatBuffer, FloatBuffer> applyAudible(BiConsumer<FloatBuffer, FloatBuffer> buffer, int remOffset, int totalSamples) {
                return buffer.andThen((r, _)->{ //Ignore complex part
                    for(int i = 0; i < BUFFER_SIZE; i++) {
                        float time = (float) (totalSamples+i)/SAMPLING_RATE;
                        float l = (float) (totalSamples+remOffset)/SAMPLING_RATE;
                        float mul = Math.max(Math.min(time/easeIn, Math.min(1+(time-easeIn)*change, 1-(time-l)/easeOut)), 0)*volume;
                        r.array()[i] *= mul;
                    }
                });
            }

            @Override
            public ResonanceManifold clone() {
                ResonanceManifold res = new ResonanceManifold();
                res.volume = volume;
                res.easeIn = easeIn;
                res.easeOut = easeOut;
                res.change = change;
                return res;
            }
        }
        public Resonator resonator;
        public List<Module> modules = new ArrayList<>();
        public List<PostProcess> post = new ArrayList<>();
        public ResonanceManifold manifold;
        Resonance parent;
        float note;

        public Resonance(Resonator re) {
            this.resonator = re;
            manifold = new ResonanceManifold();
            if(re instanceof FrequencyResonator f)
                note = f.note();
        }
        Resonance(Resonance re) {
            this.parent = re;
        }

        public BiConsumer<FloatBuffer, FloatBuffer> soundStream(BiConsumer<FloatBuffer, FloatBuffer> b) {
            if(this.parent != null) {
                var d = this.parent.soundStream(b);
                for(var m : modules)
                    d = m.applyAudible(d);
                return d;
            }
            var dat = resonator.fillinData(b);
            for(var m : modules)
                dat = m.applyAudible(dat);
            return dat;
        }
        public BiConsumer<FloatBuffer, FloatBuffer> soundStreamP(BiConsumer<FloatBuffer, FloatBuffer> b, int offset, int totalSamples) {
            if(this.parent != null)
                this.parent.soundStreamP(b, offset, totalSamples);
            for(var m : post)
                b = m.applyAudible(b, offset, totalSamples);
            return manifold.applyAudible(b, offset, totalSamples);
        }

        public Resonance clone() {
            var res = new Resonance(resonator.clone());
            res.modules.addAll(modules);
            res.post.addAll(this.post);
            res.manifold = manifold.clone();
            res.note = note;

            return res;
        }
//        public Resonance dervitive() {
//            var res = new Resonance(this);
//            res.manifold = manifold.clone();
//            res.resonator = resonator.clone();
//            res.note = note;
//            return res;
//        }

        /**
         * Returns a userdata-frequency value
         */
        public float note() {
            return note;
        }

        public void note(float note) {
            this.note = note;
        }
    }

    private static class RingBuff<T> {
        T[] d;
        int d_;
        public RingBuff(T[] d) {
            this.d = d;
        }
        public T get() {
            var res = d[d_];
            d_++;
            if(d_ == d.length)
                d_ = 0;
            return res;
        }
    }

    private final FloatBuffer intermd = FloatBuffer.allocate(BUFFER_SIZE);
    final FloatBuffer intermdC = FloatBuffer.allocate(BUFFER_SIZE);
//    private final RingBuff<FloatBuffer> pingpongC = new RingBuff<>(new FloatBuffer[]{FloatBuffer.allocate(BUFFER_SIZE), FloatBuffer.allocate(BUFFER_SIZE)});
    private final RingBuff<FloatBuffer> pingpongCol = new RingBuff<>(new FloatBuffer[]{FloatBuffer.allocate(BUFFER_SIZE), FloatBuffer.allocate(BUFFER_SIZE)});


    public void play(Set<Map.Entry<int[], Resonance>> entries) {
//        final var pingC = pingpongC.get();
        final var pingCC = pingpongCol.get();
//        Arrays.fill(pingC.array(), 0);
        Arrays.fill(pingCC.array(), 0);
        entries.forEach((rara)->{
            var resonance = rara.getValue();
            var offset = rara.getKey();
            final var d = resonance.soundStream((_, _)->{})
                .andThen((rr, c)->{ //Transform
                    FastFourierTransformer.transformInPlace(new float[][] {rr.array(), c.array()}, DftNormalization.STANDARD, TransformType.INVERSE);
                });
            final var d2 = resonance.soundStreamP(d, offset[0], offset[1]);
            Arrays.fill(intermd.array(), 0);
            Arrays.fill(intermdC.array(), 0);
            d2.accept(intermd, intermdC);
            add(pingCC, intermd, BUFFER_SIZE*1f);
            offset[1] += BUFFER_SIZE;
            if(offset[0] < 0)
                offset[1] = Integer.MIN_VALUE;
            offset[0] -= BUFFER_SIZE;
        });
        var ar = pingCC.array();
        for (int i = 0; i < pingCC.capacity(); i++) {
            var d = ar[i];
            float signum = Math.signum(d);
            ar[i] = signum*(1-1/(Math.abs(d)+1));
        }
        PCM_PLAYBACK.accept(pingCC);
    }
    public static void add(FloatBuffer res, FloatBuffer add, float mul) {
        var ba = res.array();
        var a = add.array();
        for(int i = res.position(); i < res.limit(); i++)
            ba[i] += a[i]*mul;
    }
    public void update() {
        var set = active.entrySet();
        play(set);
        set.removeIf((a)->{
            final var v= a.getKey();
            return v[1] == Integer.MIN_VALUE;
        });
    }
    ConcurrentHashMap<int[], Resonance> active = new ConcurrentHashMap<>();

//    public int[] start(Resonance r) {
//        return start(r, Float.NaN);
//    }
    public void stopAll(Resonance r) {
        active.entrySet().removeIf((a)->a.getValue()==r);
    }
    public void stop(int[] v) {
        active.remove(v);
    }
    public int[] start(Resonance r, float time) {
        var a = new int[] {(int) (time*SAMPLING_RATE), 0};
        active.put(a, r);
        return a;
    }

    public Collection<Resonance> getActive() {
        return active.values();
    }

//    public void playSoundStream(Stream<FloatBuffer[]> fb, float x) {
//        fb = fb.peek((a)-> {
//            FastFourierTransformer.transformInPlace(new float[][] {a[0].array(), a[1].array()}, DftNormalization.STANDARD, TransformType.INVERSE);
//        });
//        fb.map((a)->a[0]).forEachOrdered(PCM_PLAYBACK);
//    }

    public static int HSBtoRGB(float hue, float saturation, float brightness) {
        int r = 0, g = 0, b = 0;
        if (saturation == 0) {
            r = g = b = (int) (brightness * 255.0f + 0.5f);
        } else {
            float h = (hue - (float)Math.floor(hue)) * 6.0f;
            float f = h - (float)java.lang.Math.floor(h);
            float p = brightness * (1.0f - saturation);
            float q = brightness * (1.0f - saturation * f);
            float t = brightness * (1.0f - (saturation * (1.0f - f)));
            switch ((int) h) {
                case 0:
                    r = (int) (brightness * 255.0f + 0.5f);
                    g = (int) (t * 255.0f + 0.5f);
                    b = (int) (p * 255.0f + 0.5f);
                    break;
                case 1:
                    r = (int) (q * 255.0f + 0.5f);
                    g = (int) (brightness * 255.0f + 0.5f);
                    b = (int) (p * 255.0f + 0.5f);
                    break;
                case 2:
                    r = (int) (p * 255.0f + 0.5f);
                    g = (int) (brightness * 255.0f + 0.5f);
                    b = (int) (t * 255.0f + 0.5f);
                    break;
                case 3:
                    r = (int) (p * 255.0f + 0.5f);
                    g = (int) (q * 255.0f + 0.5f);
                    b = (int) (brightness * 255.0f + 0.5f);
                    break;
                case 4:
                    r = (int) (t * 255.0f + 0.5f);
                    g = (int) (p * 255.0f + 0.5f);
                    b = (int) (brightness * 255.0f + 0.5f);
                    break;
                case 5:
                    r = (int) (brightness * 255.0f + 0.5f);
                    g = (int) (p * 255.0f + 0.5f);
                    b = (int) (q * 255.0f + 0.5f);
                    break;
            }
        }
        return 0xff000000 | (r << 16) | (g << 8) | (b << 0);
    }


}
