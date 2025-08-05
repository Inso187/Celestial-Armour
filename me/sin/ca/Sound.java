package me.sin.ca;

import org.bukkit.Location;

public class Sound {
    boolean enabled;
    org.bukkit.Sound sound;
    Integer volume;

    public Sound(boolean enabled, org.bukkit.Sound sound, Integer volume){

        this.enabled = enabled;
        this.sound = sound;
        this.volume = volume;

    }
    public void play(Location loc){
        if(enabled){

            loc.getWorld().playSound(loc, sound, Float.valueOf((volume/ 10)), 0.1f);

        }
    }
}
