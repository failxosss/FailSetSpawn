package cz.failxos.failsetspawn;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

public final class FailSetSpawn extends JavaPlugin implements Listener {
    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, this::rescuePlayers, 1L, 1L);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Tenhle příkaz použij ve hře.");
            return true;
        }

        if (args.length != 0) {
            player.sendMessage("Použití: /" + label);
            return true;
        }

        if (command.getName().equals("setspawn")) {
            Location location = player.getLocation();
            if (location.getY() < 0) {
                player.sendMessage("Spawn nastav na Y = 0 nebo výš.");
                return true;
            }

            getConfig().set("spawn.world", location.getWorld().getName());
            getConfig().set("spawn.x", location.getX());
            getConfig().set("spawn.y", location.getY());
            getConfig().set("spawn.z", location.getZ());
            getConfig().set("spawn.yaw", location.getYaw());
            getConfig().set("spawn.pitch", location.getPitch());
            saveConfig();
            player.sendMessage("Spawn byl nastaven na tvoji aktuální pozici.");
            return true;
        }

        Location spawn = getSpawn();
        if (spawn == null) {
            player.sendMessage("Spawn zatím není nastavený nebo jeho svět není načtený.");
        } else if (teleport(player, spawn)) {
            player.sendMessage("Byl jsi teleportován na spawn.");
        } else {
            player.sendMessage("Teleport na spawn se nezdařil.");
        }
        return true;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onFirstJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (player.hasPlayedBefore()) {
            return;
        }

        getServer().getScheduler().runTask(this, () -> {
            Location spawn = getSpawn();
            if (player.isOnline() && spawn != null) {
                teleport(player, spawn);
            }
        });
    }

    private void rescuePlayers() {
        Location spawn = getSpawn();
        if (spawn == null) {
            return;
        }

        boolean allWorlds = getConfig().getBoolean("void-rescue-all-worlds");
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.isDead() || (!allWorlds && !player.getWorld().equals(spawn.getWorld()))) {
                continue;
            }

            if (player.getLocation().getY() < 0) {
                teleport(player, spawn);
            }
        }
    }

    private Location getSpawn() {
        String worldName = getConfig().getString("spawn.world");
        World world = worldName == null ? null : Bukkit.getWorld(worldName);
        if (world == null || !getConfig().contains("spawn.y")) {
            return null;
        }

        double y = getConfig().getDouble("spawn.y");
        if (y < 0) {
            return null;
        }

        return new Location(world, getConfig().getDouble("spawn.x"), y,
                getConfig().getDouble("spawn.z"), (float) getConfig().getDouble("spawn.yaw"),
                (float) getConfig().getDouble("spawn.pitch"));
    }

    private boolean teleport(Player player, Location destination) {
        if (!player.teleport(destination)) {
            return false;
        }

        player.setFallDistance(0);
        return true;
    }
}
