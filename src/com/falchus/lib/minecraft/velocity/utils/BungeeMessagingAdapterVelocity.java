package com.falchus.lib.minecraft.velocity.utils;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import com.falchus.lib.minecraft.utils.Server;
import com.falchus.lib.minecraft.utils.messaging.BungeeMessaging;
import com.falchus.lib.minecraft.utils.messaging.BungeeMessagingAdapter;
import com.falchus.lib.minecraft.velocity.FalchusLibMinecraftVelocity;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.DisconnectEvent;
import com.velocitypowered.api.event.connection.PluginMessageEvent;
import com.velocitypowered.api.event.connection.PluginMessageEvent.ForwardResult;
import com.velocitypowered.api.event.player.ServerConnectedEvent;
import com.velocitypowered.api.event.proxy.server.ServerRegisteredEvent;
import com.velocitypowered.api.event.proxy.server.ServerUnregisteredEvent;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ServerConnection;
import com.velocitypowered.api.proxy.messages.MinecraftChannelIdentifier;
import com.velocitypowered.api.proxy.server.RegisteredServer;

import lombok.NonNull;

public class BungeeMessagingAdapterVelocity implements BungeeMessagingAdapter {
	
	private static final FalchusLibMinecraftVelocity plugin = FalchusLibMinecraftVelocity.getInstance();
	
	private static final MinecraftChannelIdentifier channel = MinecraftChannelIdentifier.from(BungeeMessaging.channel);
	
	public BungeeMessagingAdapterVelocity() {
		plugin.getProxy().getChannelRegistrar().register(channel);
		plugin.getProxy().getEventManager().register(plugin, this);
	}

	@Subscribe
	public void onPluginMessage(PluginMessageEvent event) {
		if (!channel.equals(event.getIdentifier())) return;
		if (!(event.getSource() instanceof ServerConnection connection)) return;
		
		event.setResult(ForwardResult.handled());
		
		try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(event.getData()))) {
			switch (in.readUTF()) {
				case "Ping": {
					ByteArrayOutputStream pongBytes = new ByteArrayOutputStream();
					DataOutputStream pongOut = new DataOutputStream(pongBytes);
					pongOut.writeUTF("Pong");
					connection.sendPluginMessage(channel, pongBytes.toByteArray());
					
					ByteArrayOutputStream serversBytes = new ByteArrayOutputStream();
					DataOutputStream serversOut = new DataOutputStream(serversBytes);
					Collection<RegisteredServer> servers = plugin.getProxy().getAllServers();
					serversOut.writeUTF("Servers");
					serversOut.writeInt(servers.size());
					for (RegisteredServer server : servers) {
						serversOut.writeUTF(server.getServerInfo().getName());
						serversOut.writeInt(server.getPlayersConnected().size());
					}
					connection.sendPluginMessage(channel, serversBytes.toByteArray());
					break;
				}
				case "Execute":
					execute(in.readUTF());
					break;
					
				default:
					break;
			}
		} catch (Exception e) {}
	}
	
	@Subscribe
	public void onServerRegistered(ServerRegisteredEvent event) {
		sendServer("ServerRegister", event.registeredServer());
	}
	
	@Subscribe
	public void onServerUnregistered(ServerUnregisteredEvent event) {
		sendServer("ServerUnregister", event.unregisteredServer());
	}
	
	@Subscribe
	public void onServerConnected(ServerConnectedEvent event) {
		sendServer("ServerPlayerCount", event.getServer());
		event.getPreviousServer().ifPresent(server -> sendServer("ServerPlayerCount", server));
	}

	@Subscribe
	public void onDisconnect(DisconnectEvent event) {
		event.getPlayer().getCurrentServer().ifPresent(connection -> {
			RegisteredServer server = connection.getServer();
			sendServer("ServerPlayerCount", server, server.getPlayersConnected().size() - 1);
		});
	}
	
	@Override
	public void execute(@NonNull String command) {
		plugin.getProxy().getCommandManager().executeAsync(plugin.getProxy().getConsoleCommandSource(), command);
	}
	
	@Override
	public void connect(@NonNull UUID uuid, @NonNull String server) {
		Player player = plugin.getProxy().getPlayer(uuid).orElse(null);
		if (player == null) return;
		
		plugin.getProxy().getServer(server).ifPresent(s -> player.createConnectionRequest(s).fireAndForget());
	}
	
	@Override
	public List<Server> getServers() {
		return plugin.getProxy().getAllServers().stream()
				.map(server -> new Server(server.getServerInfo().getName(), server.getPlayersConnected().size()))
				.toList();
	}
	
	@Override
	public void broadcast(@NonNull String action, @NonNull String name) {
		try {
			ByteArrayOutputStream bytes = new ByteArrayOutputStream();
			DataOutputStream out = new DataOutputStream(bytes);
			out.writeUTF(action);
			out.writeUTF(name);
			byte[] data = bytes.toByteArray();
			for (RegisteredServer server : plugin.getProxy().getAllServers()) {
				server.sendPluginMessage(channel, data);
			}
		} catch (Exception ignored) {}
	}
	
	@Override
	public boolean isAvailable() {
		return true;
	}
	
	private void sendServer(@NonNull String action, @NonNull RegisteredServer server, int players) {
		try {
			ByteArrayOutputStream bytes = new ByteArrayOutputStream();
			DataOutputStream out = new DataOutputStream(bytes);
			out.writeUTF(action);
			out.writeUTF(server.getServerInfo().getName());
			out.writeInt(Math.max(0, players));
			byte[] data = bytes.toByteArray();
			for (RegisteredServer servers : plugin.getProxy().getAllServers()) {
				servers.sendPluginMessage(channel, data);
			}
		} catch (Exception ignored) {}
	}
	
	private void sendServer(@NonNull String action, @NonNull RegisteredServer server) {
		sendServer(action, server, server.getPlayersConnected().size());
	}
}
