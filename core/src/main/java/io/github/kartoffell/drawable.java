package io.github.kartoffell;

import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public interface drawable {

    float getHeight();

    void draw(SpriteBatch batch, Camera camera);


}

