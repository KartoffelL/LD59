package io.github.kartoffell;

import java.util.function.Consumer;

public class SmoothValue {

    public static class VibratingValue {
        /**
         *
         * @param a decrease speed
         * @param b increase speed
         * @param min
         * @param max
         * @param frequency in hz
         */
        public VibratingValue(float a, float b, float min, float max, float frequency) {
            val = new SmoothValue(a, b, min, max);
            this.frequency = frequency;
        }
        public SmoothValue val;
        public float frequency = 1;
        float t = 0;
        public float get(float delta, boolean i) {
            t += delta;
            var g = val.get(delta, i);
            if(g == 0)
                return 0;
            return (float) (g*Math.sin(t*Math.TAU*frequency*g));
        }

        public boolean isMax() {
            return val.isMax();
        }
        public boolean isMin() {
            return val.isMin();
        }
    }


    public float val;
    public float a = 0.1f, b = 0.1f, max = 2, min = 0.5f;
    public Consumer<Boolean> hit = null;
    private boolean h1 = false, h2 = false;

    /**
     *
     * @param a decrease speed
     * @param b increase speed
     * @param min
     * @param max
     */
    public SmoothValue(float a, float b, float min, float max) {
        val = min;
        this.a = a;
        this.b = b;
        this.min = min;
        this.max = max;
    }

    public float get(float delta, boolean i) {
        if(!i) {
            val = Math.max(min, val - delta * a);
            if(val == min && hit != null){
                if(h1) {
                    hit.accept(i);
                    h1 = false;
                }} else h1 = true;
        }else {
            val = Math.min(max, val + delta * b);
            if(val == max && hit != null){
                if(h2) {
                    hit.accept(i);
                    h2 = false;
                }} else h2 = true;
        }
         return val;
    }

    public boolean isMax() {
        return val == max;
    }
    public boolean isMin() {
        return val == min;
    }

}
