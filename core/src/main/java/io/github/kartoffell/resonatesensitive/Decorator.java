package io.github.kartoffell.resonatesensitive;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

import java.util.function.Consumer;

public interface Decorator {
    void draw(Consumer<ShapeRenderer> renderer);
}
