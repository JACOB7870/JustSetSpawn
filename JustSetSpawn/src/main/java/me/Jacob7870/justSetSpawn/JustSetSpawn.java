package me.Jacob7870.justSetSpawn;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public class JustSetSpawn extends JavaPlugin implements CommandExecutor, Listener {

    private String customCommand = "spawn";

    @Override
    public void onEnable() {
        // Sicherstellen, dass die Config existiert
        File configFile = new File(getDataFolder(), "config.yml");
        if (!configFile.exists()) {
            saveDefaultConfig();
        }

        customCommand = getConfig().getString("custom-command", "spawn");

        getCommand("setspawn").setExecutor(this);
        getCommand("spawnedit").setExecutor(this);

        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) return true;
        Player player = (Player) sender;

        if (cmd.getName().equalsIgnoreCase("setspawn")) {
            if (!player.hasPermission("justspawn.admin")) return true;
            Location loc = player.getLocation();
            if (args.length >= 3) {
                try {
                    loc = new Location(player.getWorld(), Double.parseDouble(args[0]), Double.parseDouble(args[1]), Double.parseDouble(args[2]), player.getLocation().getYaw(), player.getLocation().getPitch());
                } catch (NumberFormatException e) {
                    player.sendMessage("§cInvalid coordinates!");
                    return true;
                }
            }
            getConfig().set("spawn-location", loc);
            saveConfig();
            player.sendMessage("§aSpawn point set!");
            return true;
        }

        if (cmd.getName().equalsIgnoreCase("spawnedit")) {
            if (!player.hasPermission("justspawn.admin")) return true;
            if (args.length == 0) {
                player.sendMessage("§cUsage: /spawnedit <name>");
                return true;
            }
            customCommand = args[0].replace("/", "");
            getConfig().set("custom-command", customCommand);
            saveConfig();
            player.sendMessage("§aThe teleport command is now: §e/" + customCommand);
            return true;
        }
        return true;
    }

    @EventHandler
    public void onCommandPreprocess(PlayerCommandPreprocessEvent event) {
        String message = event.getMessage().substring(1);
        String cmd = message.split(" ")[0];

        if (cmd.equalsIgnoreCase(customCommand)) {
            event.setCancelled(true);
            Player player = event.getPlayer();
            Location spawnLoc = getConfig().getLocation("spawn-location");

            if (spawnLoc == null) {
                player.sendMessage("§cNo spawn set yet!");
                return;
            }

            player.teleport(spawnLoc);
            player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0f, 1.0f);
            player.sendMessage("§aYou teleported to " + customCommand + "!");
        }
    }
}