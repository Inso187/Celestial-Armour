package me.sin.ca;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import sin.listeners.others.Colour;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class Cmd implements CommandExecutor {
    Core pl;
    public Cmd(Core p){
        p.getCommand("celestialarmor").setExecutor(this);
        this.pl = p;
    }

    @Override
    public boolean onCommand(CommandSender commandSender, Command command, String s, String[] args) {
    	
    	FileConfiguration config = getConfig();

        if(args.length == 0){

            commandSender.sendMessage(Colour.format("&a&l[CelestialArmor] &a/celestialarmor <give/reload> <player> <set>"));
            commandSender.sendMessage(Colour.format("&a&l[CelestialArmor] &a/celestialarmor reload &8- &7Reload the plugin"));
            return true;

        } else if(args.length == 1){

            if(args[0].equalsIgnoreCase("reload")){

                pl.getServer().getPluginManager().disablePlugin(pl);
                pl.getServer().getPluginManager().enablePlugin(pl);
                commandSender.sendMessage(Colour.format(config.getString("plugin-reloaded")));
                return true;
            }

        } else if(args.length == 3){
            if(args[0].equalsIgnoreCase("give")) {

                Player p = Bukkit.getPlayer(args[1]);
                if(p == null){

                    commandSender.sendMessage(c(Colour.format(config.getString("unknown-player"))));
                    return true;

                }
                if(pl.sets.containsKey(args[2])){

                    Set set = pl.sets.get(args[2]);

                    int freelosts = 0;
                    for(ItemStack item : p.getInventory().getContents()){
                        if(item != null && !item.getType().equals(Material.AIR)){
                            freelosts++;
                        }
                    }
                    HashMap<Integer, ItemStack> items = new HashMap<>();
                    items.put(0, set.getBoots());
                    items.put(1, set.getLeggs());
                    items.put(2, set.getChest());
                    items.put(3, set.getHelmet());
                    if(freelosts >= 4){

                        p.getInventory().addItem(set.getBoots());
                        p.getInventory().addItem(set.getLeggs());
                        p.getInventory().addItem(set.getChest());
                        p.getInventory().addItem(set.getHelmet());

                    } else{

                        for(int i = 0; freelosts > i;i++){

                            p.getInventory().addItem(items.get(i));
                            items.remove(i);

                        }
                        for(int key : items.keySet()){

                            p.getLocation().getWorld().dropItem(p.getLocation(), items.get(key));

                        }

                        p.sendMessage(c(Colour.format(config.getString("received-set")).replace("%set%", set.name)));

                    }


                } else{

                    commandSender.sendMessage(Colour.format(config.getString("received-set")));
                    return true;

                }
            }

        }

        return true;
    }
    private FileConfiguration getConfig() {
		// TODO Auto-generated method stub
		return null;
	}

	String c(String string){
        return ChatColor.translateAlternateColorCodes('&', string);
    }
}
