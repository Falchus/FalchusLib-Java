package com.falchus.lib.minecraft.spigot.listeners;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import com.falchus.lib.minecraft.spigot.FalchusLibMinecraftSpigot;
import com.falchus.lib.minecraft.spigot.events.player.PlayerPacketInEvent;
import com.falchus.lib.minecraft.spigot.packets.wrapper.use.PacketUseEntity;
import com.falchus.lib.minecraft.spigot.task.SpigotTask;
import com.falchus.lib.minecraft.spigot.wrapper.world.entity.Entity;

public class EntityPlayerListener implements Listener {

	private static final FalchusLibMinecraftSpigot plugin = FalchusLibMinecraftSpigot.getInstance();
	
	public final Map<UUID, Entity> players = new HashMap<>();
	public final Map<UUID, Consumer<Player>> actions = new HashMap<>();
	
	public EntityPlayerListener() {
		Bukkit.getPluginManager().registerEvents(this, plugin);
	}
	
	@EventHandler
	public void onPlayerPacketIn(PlayerPacketInEvent event) {
		if (!(event.getPacket() instanceof PacketUseEntity packet)) return;
		if (packet.getAction() != PacketUseEntity.Action.INTERACT_AT && packet.getAction() != PacketUseEntity.Action.ATTACK) return;
		
		for (Map.Entry<UUID, Entity> entry : players.entrySet()) {
			if (entry.getValue().getId() != packet.getEntityId()) continue;
			Consumer<Player> action = actions.get(entry.getKey());
			if (action == null) return;
			
			event.setCancelled(true);
			SpigotTask.of(() -> action.accept(event.getPlayer())).run();
			break;
		}
	}
}
