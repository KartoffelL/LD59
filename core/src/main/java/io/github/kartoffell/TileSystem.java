package io.github.kartoffell;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapRenderer;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.renderers.OrthoCachedTiledMapRenderer;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.maps.tiled.tiles.AnimatedTiledMapTile;
import com.badlogic.gdx.math.Frustum;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TiledDrawable;
import com.badlogic.gdx.utils.Disposable;

import java.util.*;
import java.util.function.BiFunction;

public class TileSystem implements Disposable, drawSystem{

    public static TileSet load(String name) {
        var image = Gdx.files.internal(name+".png");
        var meta = Gdx.files.internal(name+".txt");
        var metaData = meta.readString().split("\n");
        var map = new HashMap<String, Short>();
        TileSet.TileEntry[] entries = new TileSet.TileEntry[metaData.length];
        int ind = 0;
        for(var e : metaData) {
            var dat = e.trim().split("\\s+");
            final var nam = dat[4].trim();
            final var x = Integer.parseInt(dat[0].trim());
            final var y = Integer.parseInt(dat[1].trim());
            final var width = Integer.parseInt(dat[2].trim());
            final var height = Integer.parseInt(dat[3].trim());
//            final var frames = dat.length>5?Integer.parseInt(dat[4].trim()):1;
            map.put(nam, (short) ind);
            entries[ind] = new TileSet.TileEntry(x, y, width, height, 1);
            ind++;
        }
        IO.println("Loaded tileset " + map.keySet());
        return new TileSet(new TextureRegion(new Texture(image)), map, entries);
    }

//    @Override
//    public void collect(Collection<drawable> drawables) {
////        var d = Main.DEPTH_LAYERS_START;
////        for(int i = 0; i < layers.size(); i++) {
////            layers.get(i).depth[0] = d;
////            d += Main.DEPTH_LAYERS_INCREMENT;
////        }
////        drawables.addAll(layers);
//    }

    public record TileSet(TextureRegion texture, HashMap<String, Short> entryNames, TileEntry[] entries) {
        public record TileEntry(int x, int y, int width, int height, int frameCount) {

        }

        public TileEntry forName(String name) {
            if(!entryNames.containsKey(name))
                throw new IllegalArgumentException("Entry " + name  + " not found!");
            return entries[entryNames.get(name)];
        }

    }
//
//    public static TileMap createFilled(int width, int height, TileSet set, String tile) {
//        short tileI = set.entryNames.get(tile);
//        var dat = new short[width*height];
//        Arrays.fill(dat, tileI);
//        return new TileMap(set, width, height, new float[1], dat);
//    }
//
//    public record TileMap(TileSet set, int width, int height, float[] depth, short[] data) implements drawable {
//
//        public void process(BiFunction<Integer, Integer, Integer> consumer) {
//            for(int x = 0; x < width; x++) {
//                for(int y = 0; y < height; y++) {
//                    var n = consumer.apply(x, y);
//                    if(n == -2)
//                        continue;
//                    data[x*height+y] = (short) (int)n;
//                }
//            }
//        }
//
//
//        @Override
//        public float getHeight() {
//            return depth[0];
//        }
//
//        @Override
//        public void draw(SpriteBatch batch, Camera camera) {
//            for(int x = 0; x < width; x++) {
//                for(int y = 0; y < height; y++) {
//                    var ind = data[x*height+y];
//                    if(ind == -1)
//                        continue;
//                    var entry = set.entries[ind];
//                    float scalx = 1f/set.texture.getRegionWidth();
//                    float scaly = 1f/set.texture.getRegionHeight();
//                    batch.draw(set.texture.getTexture(), x, y, 1, 1, entry.x*scalx, entry.y*scaly, (entry.x+entry.width)*scalx, (entry.y+entry.height)*scaly);
//                }
//            }
//        }
//    }


//    ShapeRenderer renderer;
//    SpriteBatch batch;
//    List<TileMap> layers = new ArrayList<>();
    record layer(float height, TiledMapTileLayer layer, int[] l, OrthogonalTiledMapRenderer renderer) implements drawable {


    @Override
    public float getHeight() {
        return height;
    }

    @Override
    public void draw(SpriteBatch batchO, Camera camer) {
//        camer.combined.
        batchO.end();
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        float i = layer.getTileWidth();
        float iv = 1/i;
        camer.combined.scale(iv, iv, 1);
        var d = Main.CAMERA_RADIUS/2;
        renderer.setView(camer.combined, layer.getTileWidth()*(camer.position.x-d), layer.getTileWidth()*(camer.position.y-d), layer.getTileWidth()*(d)*2, layer.getTileWidth()*(d)*2); //Render all tiles (LD GAME JAM)
        camer.combined.scale(i, i, 1);

        renderer.render(l);
        Gdx.gl.glDisable(GL20.GL_BLEND);

//        AnimatedTiledMapTile.updateAnimationBaseTime();
//        var camera = (OrthographicCamera) camer;
//        batchO.end();
//        var batch = renderer.
//        batch.begin();
////        {
////            float width = camera.viewportWidth * camera.zoom;
////            float height = camera.viewportHeight * camera.zoom;
////            float w = width * Math.abs(camera.up.y) + height * Math.abs(camera.up.x);
////            float h = height * Math.abs(camera.up.y) + width * Math.abs(camera.up.x);
////            float scl = 1f/layer.getTileWidth();
////            camera.combined.scale(scl, 1, 1);
////            renderer.setView(camera.combined, camera.position.x - w / 2, camera.position.y - h / 2, w, h);
////            camera.combined.scale(layer.getTileWidth(), layer.getTileWidth(), layer.getTileWidth());
////        }
//        float iscl = layer.getTileWidth();
//        float scl = 1f/iscl;
//        camera.combined.scale(scl, scl, 1);
//        renderer.setView(camera);
//        renderer.renderMapLayer(layer);
//        camera.combined.scale(iscl, iscl, 1);
//        IO.println(iscl);
//        batch.end();
//        batchO.begin();
    }
}


    OrthogonalTiledMapRenderer renderer;
    TiledMap map;
    List<layer> layers = new ArrayList<>();
    public TileSystem (TiledMap map) {
//        renderer = new ShapeRenderer();
//        batch = new SpriteBatch();
        this.map = map;
        this.renderer = new OrthogonalTiledMapRenderer(map);
        var la = map.getLayers();
        float height = Main.DEPTH_LAYERS_SUB;
        for(int i = 0; i < la.getCount(); i++) {
            if(la.get(i) instanceof TiledMapTileLayer layer) {
                boolean s = layer.getName().equalsIgnoreCase(Level.GROUND_LAYER);
                if (s)
                    height = Main.DEPTH_LAYERS_WALLS;
                layers.add(new layer(height, layer, new int[]{i}, renderer));
                if (s)
                    height = Main.DEPTH_LAYERS_UP;
            }
        }
    }

    @Override
    public void collect(Collection<drawable> drawables) {
        drawables.addAll(layers);
    }

    //    public List<TileMap> getLayers() {
//        return layers;
//    }

    @Override
    public void dispose() {
        map.dispose();
        renderer.dispose();
    }
}
