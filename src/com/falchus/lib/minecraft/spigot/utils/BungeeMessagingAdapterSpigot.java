package com.falchus.lib.minecraft.spigot.utils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerRegisterChannelEvent;
import org.bukkit.event.player.PlayerUnregisterChannelEvent;
import org.bukkit.plugin.messaging.PluginMessageListener;

import com.falchus.lib.minecraft.spigot.FalchusLibMinecraftSpigot;
import com.falchus.lib.minecraft.utils.Server;
import com.falchus.lib.minecraft.utils.messaging.BungeeMessaging;
import com.falchus.lib.minecraft.utils.messaging.BungeeMessagingAdapter;
import com.google.common.io.ByteArrayDataInput;
import com.google.common.io.ByteArrayDataOutput;
import com.google.common.io.ByteStreams;

import lombok.NonNull;

public class BungeeMessagingAdapterSpigot implements BungeeMessagingAdapter, Listener, PluginMessageListener {
	
	private static final FalchusLibMinecraftSpigot plugin = FalchusLibMinecraftSpigot.getInstance();
	
	private static boolean available;
	
	private static final List<Server> servers = new ArrayList<>();
	
	public BungeeMessagingAdapterSpigot() {
		Bukkit.getPluginManager().registerEvents(this, plugin);
		plugin.getServer().getMessenger().registerIncomingPluginChannel(plugin, BungeeMessaging.channel, this);
		plugin.getServer().getMessenger().registerOutgoingPluginChannel(plugin, BungeeMessaging.channel);
	}
	
	@EventHandler(priority = EventPriority.MONITOR)
	public void onPlayerRegisterChannel(PlayerRegisterChannelEvent event) {
		if (available) return;
		if (!BungeeMessaging.channel.equals(event.getChannel())) return;
		
		ByteArrayDataOutput out = ByteStreams.newDataOutput();
		out.writeUTF("Ping");
		event.getPlayer().sendPluginMessage(plugin, BungeeMessaging.channel, out.toByteArray());
	}
	
	@EventHandler(priority = EventPriority.MONITOR)
	public void onPlayerUnregisterChannel(PlayerUnregisterChannelEvent event) {
		if (!BungeeMessaging.channel.equals(event.getChannel())) return;
		if (Bukkit.getOnlinePlayers().size() <= 1) {
			available = false;
			
			servers.clear();
		}
	}
	
	@Override
	public void onPluginMessageReceived(String channel, Player player, byte[] message) {
		if (!BungeeMessaging.channel.equals(channel)) return;
		ByteArrayDataInput in = ByteStreams.newDataInput(message);
		switch (in.readUTF()) {
			case "Pong":
				available = true;
				break;

			case "Servers": {
				int count = in.readInt();
				servers.clear();
				for (int i = 0; i < count; i++) {
					servers.add(new Server(in.readUTF(), in.readInt()));
				}
				break;
			}
			case "ServerRegister":
			case "ServerPlayerCount": {
				String name = in.readUTF();
				servers.removeIf(server -> server.name().equals(name));
				servers.add(new Server(name));
				break;
			}
			case "ServerUnregister": {
				String name = in.readUTF();
				in.readInt();
				servers.removeIf(server -> server.name().equals(name));
				break;
			}

			default:
				break;
		}
	}

	@Override
	public void execute(@NonNull String command) {
		broadcast("Execute", command);
	}
	
	@Override
	public void connect(@NonNull UUID uuid, @NonNull String server) {
		Player player = Bukkit.getPlayer(uuid);
		if (player == null) return;
		
		ByteArrayDataOutput out = ByteStreams.newDataOutput();
		out.writeUTF("Connect");
		out.writeUTF(server);
		player.sendPluginMessage(plugin, "BungeeCord", out.toByteArray());
	}
	
	@Override
	public List<Server> getServers() {
		return Collections.unmodifiableList(servers);
	}
	
	@Override
	public void broadcast(@NonNull String action, @NonNull String name) {
		if (!available) return;
		
		Player player = Bukkit.getOnlinePlayers().stream().findFirst().orElse(null);
		if (player == null) return;
		
		ByteArrayDataOutput out = ByteStreams.newDataOutput();
		out.writeUTF(action);
		out.writeUTF(name);
		player.sendPluginMessage(plugin, BungeeMessaging.channel, out.toByteArray());
	}
	
	@Override
	public boolean isAvailable() {
		return available;
	}
}
