package io.github.kartoffell;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.physics.box2d.*;
import io.github.kartoffell.audio.FrequencyResonator;
import io.github.kartoffell.resonatesensitive.*;

import java.util.*;
import java.util.stream.Stream;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends ApplicationAdapter {

    public static Main that;
    {
        Main.that = this;
    }

    public static final int OFFSET_HIGH_FREQUENCY = 10;
    public static final int OFFSET_LOW_FREQUENCY = -4;


    public static float DEPTH_ENTITIES = 0.5f;
    public static float DEPTH_BASE = 0;
    public static float DEPTH_LAYERS_SUB = -1;
    public static float DEPTH_LAYERS_WALLS = 0.7f;
    public static float DEPTH_LAYERS_UP = 1;

    public static final float CAMERA_WIDTH = 20;
    public static final float CAMERA_HEIGHT = 15;

    public static final int CAMERA_RADIUS = (int) Math.sqrt(Main.CAMERA_WIDTH*Main.CAMERA_WIDTH+Main.CAMERA_HEIGHT*Main.CAMERA_HEIGHT)+1;


    public static final float ASPECT_RATIO = CAMERA_HEIGHT/CAMERA_WIDTH;


    public static final float LEVEL_TRANSITION_TIME = 1f;
    public static final float MENU_TRANSITION_TIME = 0.2f;


    public TileSystem.TileSet TILESET_ENTITIES;



//    public TileSystem.TileSet.TileEntry CRYSTAL_ENTRY;
//    public TileSystem.TileSet.TileEntry RESONATOR_ENTRY;
//    public TileSystem.TileSet.TileEntry CONDUCTOR_ENTRY;
//    public TileSystem.TileSet.TileEntry DOOR_ENTRY;
//    public TileSystem.TileSet.TileEntry METAL_WALL_ENTRY;
//    public TileSystem.TileSet.TileEntry PLASTC_WALL_ENTRY;
//    public TileSystem.TileSet.TileEntry CLEAN_CAPASITOR_ENTRY;
//    public TileSystem.TileSet.TileEntry BROKEN_CAPASITOR_ENTRY;
//    public TileSystem.TileSet.TileEntry PRISM_ENTRY_ENTRY;
//    public TileSystem.TileSet.TileEntry LOUDSPEAKER_ENTRY;
//    public TileSystem.TileSet.TileEntry SPLITTER_ENTRY;
//    public TileSystem.TileSet.TileEntry STRETCHER_ENTRY;
//    public TileSystem.TileSet.TileEntry COMPRESSOR_ENTRY;
//    public TileSystem.TileSet.TileEntry GLASS_ENTRY;
//    public TileSystem.TileSet.TileEntry STAINED_GLASS_ENTRY;
//    public TileSystem.TileSet.TileEntry LED_ENTRY;
//    public TileSystem.TileSet.TileEntry LIGHT_SENSOR_ENTRY;

    public Texture TEXTURE_NOT_FOUND;

    public Texture TEXTURE_BUTTON;

    public Texture TEXTURE_VIGNATTE;

    public BitmapFont FONT;

    public Sound SOUND_CRYSTAL_BREAK;
    public Music MUSIC;

    public OrthographicCamera camera, cameraStatic; //Player camera

    public interface cnstr {
        EntityObject g(float x, float y, float w, float h);
    }

    public static String EXIT_LEVEL_NAME = "level/finish";

    public static final cnstr[] ENTITIES = new cnstr[] {PlasticWall::new, MetallWall::new, ShieldWall::new, GlassWall::new, Crystal::new, Resonator::new, Compressor::new, Stretcher::new, Splitter::new, Sensor::new, Conductor::new, Door::new, Loudspeaker::new, PlayerEntity::new, LevelExit::new, Prism::new, Gerald::new, Lever::new, MassiveGeraldchasesequencecrowdguy::new, SignalSaver::new};
    public static final String[] ENTITIESN = new String[] {"PlasticWall", "MetallWall", "ShieldWall", "GlassWall", "Crystal", "Resonator", "Compressor", "Stretcher", "Splitter", "Sensor", "Conductor", "Door", "Loudspeaker", "Player", "LevelExit", "Prism", "Gerald", "Lever", "MassiveGeraldchasesequencecrowdguy", "SignalSaver"};

    public static final String[] LEVELS = new String[] {"level/Sandbox", "level/Level1", "level/Level2", "level/Level3", "level/Level4", "level/Level5", "level/Level7"};

    public static final Set<String> UNLOCKED_LEVELS = new HashSet<>();
    static {
//        UNLOCKED_LEVELS.addAll(Stream.of(LEVELS).toList());
        UNLOCKED_LEVELS.add(LEVELS[1]);
    }


//    VfxManager vfxManager; //Not compatible with teavm



    {
        Box2D.init();

    }
    Box2DDebugRenderer debugRenderer;
//    ShapeRenderer renderer;

    ResonanceManager resonanceManager;

    ShapeRenderer effectsRenderer;

    Menues menues;
//    public Menues.Menu currentMenu = null;



    @Override
    public void create() {
        camera = new OrthographicCamera(CAMERA_WIDTH, CAMERA_HEIGHT);
        cameraStatic = new OrthographicCamera(CAMERA_WIDTH, CAMERA_HEIGHT);

        camera.position.set(CAMERA_WIDTH/2, CAMERA_HEIGHT/2, 0f);
        camera.update();
        cameraStatic.position.set(CAMERA_WIDTH/2, CAMERA_HEIGHT/2, 0f);
        cameraStatic.update();

        TEXTURE_BUTTON = new Texture("button.png");
        TEXTURE_NOT_FOUND = new Texture("bee_nest_side.png");
        TEXTURE_VIGNATTE = new Texture("vignette.png");

        SOUND_CRYSTAL_BREAK = Gdx.audio.newSound(Gdx.files.internal("crystal_break.mp3"));

        MUSIC = Gdx.audio.newMusic(Gdx.files.internal("prototyp2.mp3"));

        TILESET_ENTITIES =  TileSystem.load("entities");
        FONT = new BitmapFont();
//        CRYSTAL_ENTRY = TILESET_ENTITIES.forName("crystal");
//        RESONATOR_ENTRY = TILESET_ENTITIES.forName("crystal");;
//        CONDUCTOR_ENTRY = TILESET_ENTITIES.forName("crystal");;
//        DOOR_ENTRY = TILESET_ENTITIES.forName("crystal");;
//        METAL_WALL_ENTRY = TILESET_ENTITIES.forName("crystal");;
//        PLASTC_WALL_ENTRY = TILESET_ENTITIES.forName("crystal");;
//        CLEAN_CAPASITOR_ENTRY = TILESET_ENTITIES.forName("crystal");;
//        BROKEN_CAPASITOR_ENTRY = TILESET_ENTITIES.forName("crystal");;
//        PRISM_ENTRY_ENTRY = TILESET_ENTITIES.forName("crystal");;
//        LOUDSPEAKER_ENTRY = TILESET_ENTITIES.forName("crystal");;
//        SPLITTER_ENTRY = TILESET_ENTITIES.forName("crystal");;
//        STRETCHER_ENTRY = TILESET_ENTITIES.forName("crystal");;
//        COMPRESSOR_ENTRY = TILESET_ENTITIES.forName("crystal");;
//        GLASS_ENTRY = TILESET_ENTITIES.forName("crystal");;
//        STAINED_GLASS_ENTRY = TILESET_ENTITIES.forName("crystal");;
//        LED_ENTRY = TILESET_ENTITIES.forName("crystal");;
//        LIGHT_SENSOR_ENTRY = TILESET_ENTITIES.forName("crystal");;

//        vfxManager = new VfxManager(Pixmap.Format.RGBA8888);

//        vfxManager.addEffect(new BloomEffect());

        effectsRenderer = new ShapeRenderer();


//        renderer = new ShapeRenderer();

        debugRenderer  = new Box2DDebugRenderer();

        resonanceManager = new ResonanceManager();

        menues = new Menues();

//        currentMenu = new Menues.Menu();

//        menues.setLevel(Level.createGameLevel());
        menues.setLevel(menues.SPLASH_MENU, false);
        menues.SPLASH_MENU_EXIT = this::onSplashMenuExit; //Setup screen


//        resonanceManager.start(new ResonanceManager.Resonance(new Resonances.FrequencyResonator()));
    }

    public void loadConfig() {
        var pref = Gdx.app.getPreferences("save");
        if(pref.contains("unlocked"))
            pref.putString("ulocked", "");
        var u = pref.getString("unlocked").split(",");
        UNLOCKED_LEVELS.addAll(Arrays.asList(u));
    }
    public void saveConfig() {
        var pref = Gdx.app.getPreferences("save");
        pref.putString("unlocked", String.join(",", UNLOCKED_LEVELS));
    }

    @Override
    public void resize(int width, int height) {
        super.resize(width, height);
    }

    public void onSplashMenuExit() {
        loadConfig();
        MUSIC.setLooping(true);
        MUSIC.setVolume(0.2f);
        MUSIC.play();;
        ResonanceManager.startResonanceThread(resonanceManager);
//        resonanceManager.start(new ResonanceManager.Resonance(new FrequencyResonator(0)), 0.4f);
//        resonanceManager.start(new ResonanceManager.Resonance(new FrequencyResonator(4)), 0.4f);
//        resonanceManager.start(new ResonanceManager.Resonance(new FrequencyResonator(7)), 0.4f);
        Resonances.init();
    }

    public void startGame(String levelName) {
        if(levelName.equalsIgnoreCase(EXIT_LEVEL_NAME)) {
            IO.println("Finished demo... yay!");
            if(!UNLOCKED_LEVELS.contains(levelName)) {
                IO.println("Unlocked sandbox level!");
                UNLOCKED_LEVELS.add(LEVELS[0]);
                saveConfig();
            }
            menues.transition(menues.END_MENU, 0.25f, 0.25f);
            return;
        }
        IO.println("Starting level " + levelName);
        if(!UNLOCKED_LEVELS.contains(levelName)) {
            IO.println("Unlocked that level!");
            UNLOCKED_LEVELS.add(levelName);
            saveConfig();
        }
        menues.transition(()->{
            menues.setLevel(Level.createGameLevel(levelName+".tmx"), true);
        }, 1/LEVEL_TRANSITION_TIME, 1/LEVEL_TRANSITION_TIME);
    }

    public void killPlayer() {
        var level = menues.getCurrentLevel();
        level.getPlayer().enableControls(false);
        menues.screenOverlay.set(1, 0, 0, 0);
        menues.transition(menues.LEVEL_MENU, 1/LEVEL_TRANSITION_TIME, 1/LEVEL_TRANSITION_TIME);

    }


    //    int prevw, prevh;
//    ArrayList<drawable> drawables = new ArrayList<>();
    @Override
    public void render() {
        menues.draw();
////        renderer.begin(ShapeRenderer.ShapeType.Line);
////        renderer.setProjectionMatrix(camera.projection);
////        renderer.setTransformMatrix(camera.view);
////        if(currentLevel != null) {
////            currentLevel.update(delta);
////        }
//
//        final float width = Gdx.graphics.getWidth();
//        final float height = Gdx.graphics.getHeight();
//        final float siz = Math.min(width*ASPECT_RATIO, height);
////        ScreenUtils.clear(0f, 0f, 0f, 1f);
//        int fwidth = (int) (siz/ASPECT_RATIO);
//        int fheight = (int) (siz);
//
//        if(prevh != fheight || prevw != fwidth) {
////            vfxManager.resize(fwidth, fheight);
//            prevh = fheight;
//            prevw = fwidth;
//        }
////        vfxManager.cleanUpBuffers();
////
////        vfxManager.beginInputCapture();
//        { //World
//            ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);
//            Gdx.graphics.getGL20().glViewport((int) (width/2f-fwidth/2f), (int) (height/2f-fheight/2f), fwidth, fheight);
//        }
////        vfxManager.endInputCapture();
////        vfxManager.applyEffects();
////        vfxManager.renderToScreen(0, 0, fwidth, fheight);
////        if(currentLevel != null)
////            debugRenderer.render(currentLevel.world, camera.combined);
////        renderer.end();
    }

    @Override
    public void dispose() {
        TEXTURE_NOT_FOUND.dispose();
//        vfxManager.dispose();
    }

    public Menues getMenues() {
        return menues;
    }

    public ResonanceManager getResonanceManager() {
        return resonanceManager;
    }
}
