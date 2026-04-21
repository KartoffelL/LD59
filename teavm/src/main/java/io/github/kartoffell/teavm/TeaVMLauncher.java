package io.github.kartoffell.teavm;

import com.badlogic.gdx.Gdx;
import com.github.xpenatan.gdx.teavm.backends.web.WebApplicationConfiguration;
import com.github.xpenatan.gdx.teavm.backends.web.WebApplication;
import io.github.kartoffell.Main;
import io.github.kartoffell.ResonanceManager;

import java.nio.FloatBuffer;

/**
 * Launches the TeaVM/HTML application.
 */
public class TeaVMLauncher {
    public static void main(String[] args) {

        WebApplicationConfiguration config = new WebApplicationConfiguration("canvas");
        //// If width and height are each greater than 0, then the app will use a fixed size.
        //config.width = 640;
        //config.height = 480;
        //// If width and height are both 0, then the app will use all available space.
        config.width = 0;
        config.height = 0;
        { //Sound recording/playback
            ResonanceManager.START_RESONANCE_THREAD = (manager)->{
                final FloatBuffer[] dat = new FloatBuffer[1];
                ResonanceManager.PCM_PLAYBACK = (a)->{
                    dat[0] = a;
                    dat[0].clear();
                };
                AudioBridge.init(()->{
//                    IO.println("requested update");
                    manager.update(); //Create new data
                    return dat[0]; //Send it to worklet
                });
                ResonanceManager.SAMPLING_RATE = AudioBridge.SAMPLING_RATE;
            };
        }
        new WebApplication(new Main(), config);
    }
}
