package me.sin.ca;

import org.bukkit.Bukkit;
import org.bukkit.Location;

import me.sin.ca.particle.ParticleEffects;

public class Particle {
    boolean enabled;
    ParticleEffects effect;
    double speed;
    int amount;
    public Particle(boolean enabled, ParticleEffects effect, double speed, Integer amount){

        this.amount = amount;
        this.effect = effect;
        this.enabled = enabled;
        this.speed = speed;

    }

    public void play(Location loc){
        if(enabled){

            effect.send(Bukkit.getOnlinePlayers(), loc,0,0,0,this.speed, this.amount);

        }
    }

}
