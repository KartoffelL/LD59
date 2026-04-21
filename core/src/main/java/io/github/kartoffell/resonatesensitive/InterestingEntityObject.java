package io.github.kartoffell.resonatesensitive;

import io.github.kartoffell.EntityObject;
import io.github.kartoffell.EntitySystem;
import io.github.kartoffell.Main;

public class InterestingEntityObject extends EntityObject {
    public InterestingEntityObject(EntitySystem.Entity entity) {
        super(entity);
    }

    @Override
    public void update(float delta) {
        super.update(delta);
        if(level.random.nextInt(15)==0)
            level.getParticleSystem().addParticle(pos().x+w()*.5f+level.random.nextFloat(-w(), w()), pos().y+h()*.5f+level.random.nextFloat(-h(), h()), 0.05f, 0.05f,
                level.random.nextFloat(-0.1f, 0.1f), level.random.nextFloat(-0.1f, 0.1f), Main.DEPTH_LAYERS_SUB+0.1f,
                23/255f, 18/255f, 4/255f, 0.5f,
                0, 0, 0, 0.5f,  2);
    }
}
