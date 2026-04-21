package io.github.kartoffell.audio;

import io.github.kartoffell.ResonanceManager;

import java.nio.FloatBuffer;
import java.util.function.BiConsumer;
import static io.github.kartoffell.Resonances.*;

public class FrequencyChangeModule extends ResonanceManager.Module {
    public float note = 0;

    public FrequencyChangeModule() {}

    public FrequencyChangeModule(float note) {
        setNote(note);
    }

    public void setNote(float note) {
        this.note = note;
    }

    private float[] tmp = new float[0];
    @Override
    public BiConsumer<FloatBuffer, FloatBuffer> applyAudible(BiConsumer<FloatBuffer, FloatBuffer> c) {
        return c.andThen((r, i)->{
            var arr = r.array();
            if(tmp.length != arr.length)
                tmp = new float[arr.length];
            double factor = Math.pow(2.0, note / 12.0);

            for (int k = 0; k < arr.length; k++) {
                double newIndex = k * factor;

                int i0 = (int)Math.floor(newIndex);
                int i1 = i0 + 1;

                double frac = newIndex - i0;

                if (i0 >= 0 && i1 < arr.length) {
                    tmp[i0] += (float) (arr[k] * (1 - frac));
                    tmp[i1] += (float) (arr[k] * frac);
                }
            }

            System.arraycopy(tmp, 0, arr, 0, arr.length);
//            var arr = r.array();
//            if(amount > 0) { //getting lower
//                for(int l = amount; l < r.capacity(); l++) {
//                    arr[l-amount] = arr[l];
//                }
//                for(int l = 0; l < amount; l++) {
//                    arr[r.capacity()-l-1] = 0;
//                }
//            } else if(amount < 0) { //getting higher
//                for(int l = r.capacity()-1; l >= -amount; l--) {
//                    arr[l] = arr[l+amount];
//                }
//                for(int l = 0; l < -amount; l++) {
//                    arr[l] = 0;
//                }
//            }
        });
    }
}
