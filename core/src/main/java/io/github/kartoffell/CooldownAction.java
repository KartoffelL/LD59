package io.github.kartoffell;

public class CooldownAction {

    public float cooldown;
    public float cooldownTime;

    public CooldownAction(float cooldown) {
        this.cooldownTime = cooldown;
    }
    public void update(float delta) {
        cooldown-=delta;
    }

    public boolean tryConsume() {
        if(cooldown < 0) {
            cooldown = cooldownTime;
            return true;
        }
        return false;
    }


}
