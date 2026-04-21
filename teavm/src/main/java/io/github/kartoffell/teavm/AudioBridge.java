package io.github.kartoffell.teavm;

import org.teavm.jso.JSBody;
import org.teavm.jso.JSExport;
import org.teavm.jso.typedarrays.ArrayBufferView;
import org.teavm.jso.typedarrays.Float32Array;

import java.nio.FloatBuffer;
import java.util.function.Supplier;

public class AudioBridge {

    // === Public API ===
    public static int SAMPLING_RATE = -1;

    /**
     * Java provides next PCM chunk when JS requests it.
     * MUST return quickly (no blocking here).
     */
//    public static Supplier<FloatBuffer> ON_PCM_PLAYBACK;

    // Internal ring buffer (Java side queue)
//    private static final int RING_SIZE = 1 << 16;
//    private static final float[] ring = new float[RING_SIZE];
//    private static volatile int read = 0;
//    private static volatile int write = 0;

    // =========================
    // INITIALISATION
    // =========================


    private static Supplier<FloatBuffer> fb;
    public static void init(Supplier<FloatBuffer> fbf) {
        fb = fbf;
        SAMPLING_RATE = getSampleRate();
//        registerPullCallback();
        initAudioWorklet();
    }

    // =========================
    // PUBLIC WRITE API (like AudioDevice)
    // =========================

//    public static void writeSamples(FloatBuffer buffer) throws InterruptedException {
//        pushToRing(buffer.array(), buffer.remaining(), buffer.position());
//
//    }

    // =========================
    // RING BUFFER (Java side)
    // =========================

//    private static void pushToRing(float[] data, int len, int start) throws InterruptedException {
//        IO.println("pushing... " + len);
//        {
//            IO.println("pushing data...");
//            for (int i = start; i < len; i++) {
//                int next = (write + 1) & (RING_SIZE - 1);
//
//                // drop if full (prevents blocking main thread)
//
//                    while (next == read) {
//                        IO.println("buffer end. waiting till space is free");
//                        synchronized (ring) {
//                            ring.wait();
//                        }
//                    }
//
//                ring[write] = data[i];
//                write = next;
//            }
//        }
//    }

//    static FloatBuffer buff = null;
//    static Float32Array arr = Float32Array.fromJavaArray(new float[0]);
    @JSExport
    public static Float32Array pull() {
//        IO.println("pulling..");
//        if (read == write) return 0f;
//        float v = ring[read];
//        synchronized (ring) {
//            read = (read + 1) & (RING_SIZE - 1);
//            ring.notifyAll();
//            IO.println("pulled data, space is ready");
//            return v;
//        }
//        if(arr.getLength() != dataSize) {
//            arr = Float32Array.fromJavaArray(new float[dataSize]);
//            IO.println("Allocated new array");
//        }
//        if(buff == null)
//            buff = fb.get();
//        for(int i = 0;i < dataSize;) {
//            int dst = Math.min(buff.remaining(), dataSize);
//            for(int l = i; l < i+dst; l++)
//                arr.set(l, buff.get());
////            buff.position(buff.position()+dst);
//            i += dst;
//            if(!buff.hasRemaining()) {
//                buff = fb.get(); //Get new buffer
//                IO.println("New Buffer " + buff);
//            }
//        }
//        IO.println("Buffer " + buff.position()+"/"+buff.limit());
//        return arr;
        var b = fb.get();
        return Float32Array.fromJavaArray(b.array());
    }

    // =========================
    // JS INTEROP
    // =========================

    @JSBody(script = """
        if (!window._audioCtx) {
            window._audioCtx =
                new (window.AudioContext || window.webkitAudioContext)();
        }

        const ctx = window._audioCtx;
        const WORKLET_SOURCE = "class PCMProcessor extends AudioWorkletProcessor {process(inp,outputs,par){const o=outputs[0];if(!o)return true;const out=o[0];for(let i=0;i<out.length;i++){if(!this._buf||this._off>=this._buf.length){this._buf=this._queue.shift()||null;this._off=0;if(this._queue.length<1 && this._pending < 1){this.port.postMessage({type:\\"pull\\",size:out.length});this._pending++;}}out[i]=this._buf?this._buf[this._off++]||0:0;}return true;} constructor() {super();this._pending=0;this._buf=null;this._queue=[];this._off = 0;this.port.onmessage = (e) => {if (e.data.type === \\"pcm\\") {this._queue.push(e.data.buffer);this._pending--;}};}}registerProcessor('pcm-processorka', PCMProcessor);";

       const blob = new Blob([WORKLET_SOURCE], { type: 'application/javascript' });

                   ctx.audioWorklet.addModule(URL.createObjectURL(blob))
                       .then(() => {
                           const node = new AudioWorkletNode(ctx, 'pcm-processorka', {outputChannelCount: [1]});
                           node.port.onmessage = (e) => {
                                   if (e.data.type === "pull") {
                                       const fn = AudioBridge.pull;
                                       let pcm = fn ? fn() : null;
                                       node.port.postMessage({
                                           type: "pcm",
                                           buffer: pcm || new Float32Array(e.data.size)
                                       });
                                   }
                               };
                           node.connect(ctx.destination);
                       })
            .catch(e => console.error("AudioWorklet failed:", e));
    """)
    private static native void initAudioWorklet();

//    @JSBody(script = """
//        globalThis.__pcmPull = AudioBridge.pullFromRing;
//    """)
//    private static native void registerPullCallback();

    @JSBody(script = """
        return (new (window.AudioContext || window.webkitAudioContext)()).sampleRate;
    """)
    private static native int getSampleRate();
}
