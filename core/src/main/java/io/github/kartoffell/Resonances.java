package io.github.kartoffell;

import io.github.kartoffell.audio.FrequencyResonator;
import io.github.kartoffell.audio.WhiteNoiseResonator;

import java.nio.FloatBuffer;
import java.util.function.BiConsumer;
import java.util.stream.Stream;

public class Resonances {

    public static final float A = 440;

//    public static float binGet(int bin) {
//        return bin*ResonanceManager.SAMPLING_RATE*ResonanceManager.BUFFER_SIZE;
//    }
//    public static float FrequencyOfNoteGet(float frequency) {
//        return (float) (Math.log(frequency/A)/Math.log(2)*12f);
//    }

    public static int getBin(float frequency) {
        return (int) (frequency/ResonanceManager.SAMPLING_RATE*ResonanceManager.BUFFER_SIZE);
    }
    public static float getFrequencyOfNote(float note) {
        return (float) (A* Math.pow(2, note/12f));
    }

    public static ResonanceManager.Resonance DESTROY;
    public static ResonanceManager.Resonance DOOR_OPEN;
    public static ResonanceManager.Resonance DOOR_CLOSE;
    public static void init() {
        DESTROY = new ResonanceManager.Resonance(new WhiteNoiseResonator());
        DOOR_OPEN = new ResonanceManager.Resonance(new WhiteNoiseResonator());
        DOOR_CLOSE = new ResonanceManager.Resonance(new WhiteNoiseResonator());
    }



//    //Phases are compilcated
//    @Deprecated
//    public static class OvertoneFrequencyResonator extends FrequencyResonator {
//        protected int overtones = 4;
//        protected float overtoneStrength = 0.5f;
//        public void setOvertones(int overtones) {
//            this.overtones = overtones;
//        }
//        @Override
//        protected BiConsumer<FloatBuffer, FloatBuffer> fillinData(BiConsumer<FloatBuffer, FloatBuffer> stream) {
//            if(bin < 0) setNote(0);
//            return stream.andThen((r, c)->{
//                r.clear();
//                for(int i = 1; i < overtones; i++) {
//                    if(r.capacity() <= bin)
//                        break;
//                    r.put(bin*i, strength*overtoneStrength/i);
//                    c.put(bin*i, strength*overtoneStrength/i);
//                }
//            });
//        }
//    }




}
