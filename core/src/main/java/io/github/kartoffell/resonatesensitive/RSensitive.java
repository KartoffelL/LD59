package io.github.kartoffell.resonatesensitive;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import io.github.kartoffell.ResonanceEntity;
import io.github.kartoffell.ResonanceManager;

import java.util.function.Consumer;

public interface RSensitive {

    interface consum {
        void addLine(float x, float y, float dx, float dy);
    }

    //Incoming -> outcoming of whatever thing this is when a laser hits it
    default void preview(consum com, float x, float y, float dx, float dy, float dst, float nx, float ny) {
        preview(com, x, y, dx, dy, dst);
    }
    default void preview(consum com, float x, float y, float dx, float dy, float dst) {

    }
    default void previewDecoration(Decorator decorator, float x, float y, float dx, float dy) {

    }

//    void hit(ResonanceManager.Resonance resonance);

    void targeted(ResonanceEntity entity);

    void preTargeted(ResonanceEntity entity);

}
