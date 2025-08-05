package me.sin.ca;

import me.sin.ca.ArmorEquip.ArmorEquipEvent;
import me.sin.ca.nbt.NBTItem;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

public class Listener implements org.bukkit.event.Listener {
    Core p;

    public Listener(Core p) {
        this.p = p;
        p.getServer().getPluginManager().registerEvents(this, p);
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent event) {

        if (event.getDamager() instanceof Player) {

            if (event.getEntity() instanceof Player) {

                Player victim = (Player) event.getEntity();
                Player damager = (Player) event.getDamager();

                for (String key : p.sets.keySet()) {

                    if (hasFullSet(key, damager)) {

                        Set set = p.sets.get(key);
                        int dam_plus = set.getDamage_dealt();
                        double dam = (event.getDamage() / 100 * dam_plus) + event.getDamage();
                        event.setDamage(dam);


                    } else if (hasFullSet(key, victim)) {

                        Set set = p.sets.get(key);
                        int dam_minus = set.getDamage_taken();
                        double dam = event.getDamage() - (event.getDamage() / 100 * dam_minus);
                        event.setDamage(dam);

                    }

                }


            }

        }

    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {

        if (event.getEntity().getKiller() instanceof Player && event.getEntity() instanceof Player) {


            Player killer = event.getEntity().getKiller();
            Player victim = event.getEntity();

            for (String key : p.sets.keySet()) {

                if (hasFullSet(key, killer)) {

                    Set set = p.sets.get(key);
                    set.getKill().play(victim.getLocation());
                    set.getKill_sound().play(victim.getLocation());


                } else if (hasFullSet(key, victim)) {

                    Set set = p.sets.get(key);
                    Bukkit.broadcastMessage("PLAYED");
                    set.getDeath().play(victim.getLocation());
                    set.getDeath_sound().play(victim.getLocation());

                }

            }


        }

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

    @EventHandler
    public void onArmorEquip(ArmorEquipEvent event) {

        new BukkitRunnable() {
            @Override
            public void run() {

                for (String key : p.sets.keySet()) {

                    if (hasFullSet(key, event.getPlayer())) {

                        p.controller.add(event.getPlayer().getUniqueId(), p.sets.get(key));

                        event.getPlayer().sendMessage(ChatColor.translateAlternateColorCodes('&', p.sets.get(key).getActivated_msg()));

                    }
                }

            }
        }.runTaskLater(p, 3);
    }
}
