package me.sin.ca;

import me.sin.ca.ArmorEquip.ArmorListener;
import me.sin.ca.ArmorEquip.MainHandListener;
import me.sin.ca.nbt.NBTItem;
import sin.listeners.others.*;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.util.HashMap;
import java.util.UUID;

public class Core extends JavaPlugin {
    YamlConfiguration cnf;
    HashMap<String, Set> sets = new HashMap<>();
    Controller controller;
    @Override
    public void onEnable(){

        File cnf_file = new File(getDataFolder(), "config.yml");
        if(!getDataFolder().exists()){
            getDataFolder().mkdirs();
        }

        if(!cnf_file.exists()){

            saveResource("config.yml", true);

        }

        cnf = YamlConfiguration.loadConfiguration(cnf_file);

        for(String name : cnf.getConfigurationSection("sets").getKeys(false)){

            sets.put(name, new Set(name, this));

        }
        new Listener(this);
        new Cmd(this);
        getServer().getPluginManager().registerEvents(new ArmorListener(), this);
        getServer().getPluginManager().registerEvents(new MainHandListener(), this);
        controller = new Controller(this);
        
        Bukkit.getConsoleSender().sendMessage(Colour.format("&a&l[CelestialArmor] &a&nEnabled&a!"));
    }

    @Override
    public void onDisable() {

        controller.task.cancel();
        controller.armorTask.cancel();
        
        Bukkit.getConsoleSender().sendMessage(Colour.format("&a&l[CelestialArmor] &c&nDisabled&c!"));
    }

    public YamlConfiguration getCnf() {
        return cnf;
    }
    public class Controller{
        Core p;
        public Controller(Core p ){

            this.p = p;
            start();
            startArmorCheck();
            for(Player pl : Bukkit.getOnlinePlayers()){

                for(String key : p.sets.keySet()){

                    if(hasFullSet(key, pl)){

                        add(pl.getUniqueId(), p.sets.get(key));

                    }

                }

            }

        }

        HashMap<UUID, Integer> times = new HashMap<>();
        HashMap<UUID, Set> sets = new HashMap<>();
        BukkitTask task;
        BukkitTask armorTask;

        public void remove(UUID uuid){

            times.remove(uuid);
            sets.remove(uuid);

        }

        public void add(UUID uuid, Set set){

            Bukkit.broadcastMessage(set.constat_particles.toString());

            times.put(uuid, set.constat_particles);
            sets.put(uuid, set);

        }

        public void start(){

            task = new BukkitRunnable(){
                @Override
                public void run() {

                    HashMap<UUID, Integer> copyTimes = times;
                    HashMap<UUID, Set> sets_copy = sets;
                    for(UUID uuid : copyTimes.keySet()) {


                        Player p = Bukkit.getPlayer(uuid);
                        if (p == null) {

                            remove(uuid);
                            continue;

                        }


                        Set set = sets_copy.get(uuid);

                        if(!hasFullSet(set.name, p)){

                            continue;

                        }
                        int secs = copyTimes.get(uuid);
                        secs--;
                        if(secs == 0){

                            times.put(uuid, set.getConstat_particles());
                            set.constant.play(p.getLocation());
                            continue;

                        } else{
                            set.constant.play(p.getLocation());
                            times.put(uuid, secs);

                        }

                    }

                }
            }.runTaskTimer(p, 0, 20);

        }
        public boolean hasFullSet(String key, Player p) {
            ItemStack helmet = p.getInventory().getHelmet();
            ItemStack chest = p.getInventory().getChestplate();
            ItemStack leggs = p.getInventory().getLeggings();
            ItemStack boots = p.getInventory().getBoots();
            if (helmet != null && chest != null && leggs != null && boots != null) {

                if (helmet.getType() != Material.AIR && chest.getType() != Material.AIR && leggs.getType() != Material.AIR && boots.getType() != Material.AIR) {

                    if (hasKey(helmet, key) && hasKey(chest, key) && hasKey(leggs, key) && hasKey(boots, key)) {

                        return true;

                    } else {
                        return false;
                    }

                } else {
                    return false;
                }

            } else {
                return false;
            }
        }

        public boolean hasKey(ItemStack item, String key) {
            NBTItem nbt = new NBTItem(item);
            if (nbt.hasKey(key)) {
                return true;
            } else {
                return false;
            }
        }
        public void startArmorCheck(){

            armorTask = new BukkitRunnable(){
                @Override
                public void run() {
                    for(Player pl : Bukkit.getOnlinePlayers()){

                        for(String key : p.sets.keySet()){

                            if(hasFullSet(key, pl)){

                                add(pl.getUniqueId(), p.sets.get(key));

                            }

                        }

                    }
                }
            }.runTaskTimer(p, 0, 40);

        }
    }
}
