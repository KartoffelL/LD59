package io.github.kartoffell;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Graphics;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.Cursor;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector4;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.ScreenUtils;
import io.github.kartoffell.ui.Button;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class Menues {

    public Level SPLASH_MENU;
    public Runnable SPLASH_MENU_EXIT;
    {
        SPLASH_MENU = Level.createMenuLevel();

        var button = new Button(new Texture("splashImage.png"), 0, 0, Main.CAMERA_WIDTH, Main.CAMERA_HEIGHT) {
            @Override
            public void click() {
                if(isTransitioning)
                    return;
                SPLASH_MENU_EXIT.run();
                transition(MAIN_MENU, 1/Main.MENU_TRANSITION_TIME, 1/Main.MENU_TRANSITION_TIME);
            }

        };
        SPLASH_MENU.addEntity(button);
    }

    public Level MAIN_MENU;
    {
        MAIN_MENU = Level.createMenuLevel();

        var button = new Button(new Texture("button_startGame.png"), Main.CAMERA_WIDTH/2-4, Main.CAMERA_HEIGHT/2-2, 8, 3) {
            @Override
            public void click() {
                if(isTransitioning)
                    return;
                if(Main.UNLOCKED_LEVELS.size() == 1)
                    Main.that.startGame(Main.UNLOCKED_LEVELS.iterator().next());
                else
                    transition(LEVEL_MENU, 1/Main.MENU_TRANSITION_TIME, 1/Main.MENU_TRANSITION_TIME);
            }
        };
        MAIN_MENU.addEntity(button);
    }

    public Level LEVEL_MENU;
    {
        LEVEL_MENU = Level.createMenuLevel();
        final float padding = 0.2f;
        float width = 1;
        float height = 1;
        float x = padding;
        float y = padding+(padding+height)*3;
        for(final var levelN : Main.LEVELS) {
            var button = new Button(new Texture(levelN+"-button.png"), x, y, width, height) {
                @Override
                public void click() {
                    if(isTransitioning)
                        return;
                    Main.that.startGame(levelN);
                }
                @Override
                public void update(float delta) {
                    super.update(delta);
                    if(Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE) && !isTransitioning)
                        transition(MAIN_MENU, 1/Main.MENU_TRANSITION_TIME, 1/Main.MENU_TRANSITION_TIME);
                    if(Main.UNLOCKED_LEVELS.contains(levelN))
                        isDisabled = false;
                }
            };
            if(!Main.UNLOCKED_LEVELS.contains(levelN))
                button.setDisabled(true);
            LEVEL_MENU.addEntity(button);
            x += width+padding;
        }
    }

    public Level END_MENU;
    {
        END_MENU = Level.createMenuLevel();

        var button = new Button(new Texture("artwork.png"), 0, 0, Main.CAMERA_WIDTH, Main.CAMERA_HEIGHT) {
            @Override
            public void click() {
                if(isTransitioning)
                    return;
                screenOverlay.set(1, 1, 1, 0);
                transition(MAIN_MENU, 0.2f, 0.1f);
            }

        };
        END_MENU.addEntity(button);
    }



    SmoothValue val = new SmoothValue(3, 3, 0, 1);
    boolean isTransitioning = false;
    SpriteBatch batch;
    private Level currentLevel = null;
    public static float MOUSE_WORLD_Y = 0;
    public static float MOUSE_WORLD_X = 0;
    {
        batch = new SpriteBatch();
    }

    public void transition(final Level menu, float aa, float bb) {
        if(isTransitioning)
            return;
        isTransitioning = true;
        val.a = aa;
        val.b = bb;
        val.hit = (a)->{
            isTransitioning = false;
            screenOverlay.set(0, 0, 0, 0);
            if(a) {
                val.hit = null;
                setLevel(menu, false);
                IO.println("SET LEVEL");
            } else  {
                screenOverlay.set(0, 0, 0, 0);
                IO.println("RESET SCREENOVERLAY");
            }
        };
    }
    public void transition(final Runnable menu, float aa, float bb) {
        if(isTransitioning)
            return;
        if(!val.isMin())
            return;
        isTransitioning = true;
        val.a = aa;
        val.b =bb;
        val.hit = (a)->{
            val.hit = null;
            isTransitioning = false;
            menu.run();
            screenOverlay.set(0, 0, 0, 0);
        };
    }

    public boolean isTransitioning() {
        return isTransitioning;
    }

    public Vector4 screenOverlay = new Vector4();

    ArrayList<drawable> drawables = new ArrayList<>();

    boolean fullscreen = false;
    int fullscreenN = 0;
    int fullscreenW, fullscreenH;
    public void draw() {
        Gdx.graphics.setSystemCursor(Cursor.SystemCursor.Arrow);
        if(nmenu != null){
            if(this.disposeLevel && currentLevel != null)
                currentLevel.dispose();
            currentLevel = nmenu;
            this.disposeLevel = nwDisposeLevel;
            nmenu = null;
        }
        if(currentLevel.isDisposed())
            throw new IllegalStateException("Running with disposed world??");
        final float width = Gdx.graphics.getWidth();
        final float height = Gdx.graphics.getHeight();
        final float siz = Math.min(width* Main.ASPECT_RATIO, height);
        int fwidth = (int) (siz/ Main.ASPECT_RATIO);
        int fheight = (int) (siz);

        float delta = Gdx.graphics.getDeltaTime();
        if (currentLevel != null)
            currentLevel.update(delta);
        ScreenUtils.clear(0, 0, 0, 1f);
        Gdx.graphics.getGL20().glViewport((int) (width / 2f - fwidth / 2f), (int) (height / 2f - fheight / 2f), fwidth, fheight);

        batch.begin();
        {
            batch.setTransformMatrix(Main.that.camera.view);
            batch.setProjectionMatrix(Main.that.camera.projection);
            drawables.clear();
            MOUSE_WORLD_X = (Gdx.input.getX() - (width / 2f - fwidth / 2f)) / fwidth * Main.CAMERA_WIDTH;
            MOUSE_WORLD_Y = ((height - Gdx.input.getY()) - (height / 2f - fheight / 2f)) / fheight * Main.CAMERA_HEIGHT;
            if (currentLevel != null)
                currentLevel.collect(drawables);
            drawables.sort((a, b) -> (int) Math.signum(a.getHeight() - b.getHeight()));
            drawables.forEach((a) -> {
                a.draw(batch, Main.that.camera);
                if(!batch.isDrawing())
                    batch.begin();
            }); //batch may be reset
        }
        batch.end();
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        Main.that.effectsRenderer.begin(ShapeRenderer.ShapeType.Filled);
        {
            Main.that.effectsRenderer.setTransformMatrix(Main.that.camera.view);
            Main.that.effectsRenderer.setProjectionMatrix(Main.that.camera.projection);
            Main.that.effectsRenderer.setColor(screenOverlay.x, screenOverlay.y, screenOverlay.z, Math.max(val.get(delta, isTransitioning), screenOverlay.w));
            Main.that.effectsRenderer.rect(-1000, -1000, 2000, 2000);
        }
        Main.that.effectsRenderer.end();
        batch.begin();
        {
            batch.setTransformMatrix(Main.that.cameraStatic.view);
            batch.draw(Main.that.TEXTURE_VIGNATTE, 0, 0, Main.CAMERA_WIDTH, Main.CAMERA_HEIGHT);
        }
        batch.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
//        if (currentLevel != null && currentLevel.world != null)
//            Main.that.debugRenderer.render(currentLevel.world, Main.that.camera.combined);

        if(Gdx.input.isKeyJustPressed(Input.Keys.F11) && fullscreenN > 0) {
            fullscreenN = -20;
            fullscreen = !fullscreen;
            Gdx.graphics.setUndecorated(fullscreen);
            var displayMode = Gdx.graphics.getDisplayMode();
            if(fullscreen) {
                fullscreenW = Gdx.graphics.getWidth();
                fullscreenH = Gdx.graphics.getHeight();
                Gdx.graphics.setWindowedMode(displayMode.width, displayMode.height);
            } else  {
                Gdx.graphics.setWindowedMode(fullscreenW, fullscreenH);
            }
        }
        else
            fullscreenN++;

    }
    boolean disposeLevel = false;
    boolean nwDisposeLevel = false;
    Level nmenu = null;
    public void setLevel(Level menu, boolean disposeLevel) {
        if(menu == currentLevel)
            throw new IllegalStateException("Cannot set to same level!");
        if(menu.isDisposed())
            throw new IllegalStateException("Cannot set disposed world!");
        this.nmenu = menu;
        this.nwDisposeLevel = disposeLevel;
    }

    public Level getCurrentLevel() {
        return currentLevel;
    }
}
