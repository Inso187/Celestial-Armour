package me.sin.ca;

import me.sin.ca.nbt.NBTItem;
import me.sin.ca.particle.ParticleEffects;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class Set {

    boolean enabled;
    String activated_msg;
    String deactivated_msg;

    Integer damage_dealt;
    Integer damage_taken;

    Particle death;
    Particle kill;
    Particle constant;

    Integer constat_particles;

    Sound death_sound;
    Sound kill_sound;

    ItemStack helmet;
    ItemStack chest;
    ItemStack leggs;
    ItemStack boots;

    Core p;
    String name;

    public Set(String name, Core p){

        this.p = p;
        this.name = name;

        YamlConfiguration cnf = p.getCnf();
        String key = "sets." + name + ".";

        enabled = cnf.getBoolean(key + "enabled");

        activated_msg = cnf.getString(key + "activated-msg");
        deactivated_msg = cnf.getString(key + "deactivated-msg");

        damage_dealt = cnf.getInt(key + "damage-dealt");
        damage_taken = cnf.getInt(key + "damage-taken");

        String kill_splitted[] = cnf.getString(key + "Particles.kill").split(":");
        String death_splitted[] = cnf.getString(key + "Particles.death").split(":");

        kill = new Particle(cnf.getBoolean(key + "Particles.kill-enabled"), ParticleEffects.valueOf(kill_splitted[0]), Double.valueOf(kill_splitted[1]), Integer.valueOf(kill_splitted[2]));
        death = new Particle(cnf.getBoolean(key + "Particles.death-enabled"), ParticleEffects.valueOf(death_splitted[0]), Double.valueOf(death_splitted[1]), Integer.valueOf(death_splitted[2]));

        String ksound_splitted[] = cnf.getString(key + "Sounds.kill").split(":");
        String dsound_splitted[] = cnf.getString(key + "Sounds.death").split(":");

        kill_sound = new Sound(cnf.getBoolean(key + "Sounds.kill-enabled"), org.bukkit.Sound.valueOf(ksound_splitted[0]), Integer.valueOf(ksound_splitted[1]));
        death_sound = new Sound(cnf.getBoolean(key + "Sounds.death-enabled"), org.bukkit.Sound.valueOf(dsound_splitted[0]), Integer.valueOf(dsound_splitted[1]));

        boolean constant_enable = cnf.getBoolean(key + "Particles.constant-enabled");
        String constant_particle_splitted[] = cnf.getString(key + "Particles.constant").split(":");
        constat_particles = Integer.valueOf(constant_particle_splitted[0]);
        constant = new Particle(constant_enable,(ParticleEffects.valueOf(constant_particle_splitted[1])), Double.valueOf(constant_particle_splitted[2]), Integer.valueOf(constant_particle_splitted[3]));

        String copykey = key;
        for(String type : cnf.getConfigurationSection(key + "armor").getKeys(false)) {
            key = copykey + "armor." + type + ".";
            System.out.println(key);
            Material mat = Material.valueOf(cnf.getString(key + "type"));
            ItemStack item = new ItemStack(mat);
            ItemMeta meta = item.getItemMeta();

            meta.setDisplayName(c(cnf.getString(key + "name")));
            List<String> uncLore = cnf.getStringList(key + "lore");
            List<String> lore = new ArrayList<>();
            uncLore.forEach(s -> lore.add(c(s)));
            meta.setLore(lore);
            item.setItemMeta(meta);

            List<String> enchants = cnf.getStringList(key + "enchants");
            for (String sr : enchants) {

                String splitted[] = sr.split(":");
                Integer level = Integer.valueOf(splitted[1]);
                item.addUnsafeEnchantment(Enchantment.getByName(splitted[0]), level);
            }
            NBTItem nbt = new NBTItem(item);
            nbt.setString(name, name);
            item = nbt.getItem();


            if(type.equalsIgnoreCase("helmet")){
                helmet = item;
            } else if(type.equalsIgnoreCase("chestplate")){
                chest = item;
            } else if(type.equalsIgnoreCase("leggings")){
                leggs = item;
            } else if(type.equalsIgnoreCase("boots")){
                boots = item;
            }

        }
    }
    String c(String tc){
        return ChatColor.translateAlternateColorCodes('&', tc);
    }

    public boolean isEnabled() {
        return enabled;
    }

    public Integer getDamage_dealt() {
        return damage_dealt;
    }

    public Integer getDamage_taken() {
        return damage_taken;
    }

    public ItemStack getBoots() {
        return boots;
    }

    public ItemStack getChest() {
        return chest;
    }

    public Particle getDeath() {
        return death;
    }

    public ItemStack getHelmet() {
        return helmet;
    }

    public ItemStack getLeggs() {
        return leggs;
    }

    public Particle getKill() {
        return kill;
    }

    public Sound getDeath_sound() {
        return death_sound;
    }

    public Sound getKill_sound() {
        return kill_sound;
    }

    public String getActivated_msg() {
        return activated_msg;
    }

    public String getDeactivated_msg() {
        return deactivated_msg;
    }

    public Particle getConstant() {
        return constant;
    }

    public Integer getConstat_particles() {
        return constat_particles;
    }
}
