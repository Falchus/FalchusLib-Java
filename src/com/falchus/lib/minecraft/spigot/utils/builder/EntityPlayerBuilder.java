package com.falchus.lib.minecraft.spigot.utils.builder;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import com.falchus.lib.minecraft.spigot.FalchusLibMinecraftSpigot;
import com.falchus.lib.minecraft.spigot.packets.wrapper.entity.PacketEntity;
import com.falchus.lib.minecraft.spigot.packets.wrapper.entity.WrappedPacketOutEntityHeadRotation;
import com.falchus.lib.minecraft.spigot.packets.wrapper.entity.WrappedPacketOutEntityTeleport;
import com.falchus.lib.minecraft.spigot.task.SpigotTask;
import com.falchus.lib.minecraft.spigot.utils.PlayerUtils;
import com.falchus.lib.minecraft.spigot.utils.ServerUtils;
import com.falchus.lib.minecraft.spigot.utils.WorldUtils;
import com.falchus.lib.minecraft.spigot.utils.version.VersionProvider;
import com.falchus.lib.minecraft.spigot.wrapper.SpigotWrapper;
import com.falchus.lib.minecraft.spigot.wrapper.world.entity.Entity;
import com.falchus.lib.utils.builder.ClassInstanceBuilder;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;

import lombok.Getter;
import lombok.NonNull;

@Getter
public class EntityPlayerBuilder {
	
	private static final FalchusLibMinecraftSpigot plugin = FalchusLibMinecraftSpigot.getInstance();
	
	private String name = "";
	private UUID uuid = UUID.randomUUID();
	private String skinValue;
	private String skinSignature;
	private boolean invisible = false;
	private Location location;
	private boolean lookAtPlayer = false;
	
	public EntityPlayerBuilder setName(@NonNull String name) {
		this.name = name;
		return this;
	}
	
	public EntityPlayerBuilder setUUID(@NonNull UUID uuid) {
		this.uuid = uuid;
		return this;
	}
	
	public EntityPlayerBuilder setSkin(@NonNull String skinValue, @NonNull String skinSignature) {
		this.skinValue = skinValue;
		this.skinSignature = skinSignature;
		return this;
	}
	
	public EntityPlayerBuilder setInvisible(boolean invisible) {
		this.invisible = invisible;
		return this;
	}
	
	public EntityPlayerBuilder setLocation(@NonNull Location location) {
		this.location = location;
		return this;
	}
	
	/**
	 * Registers a callback to be executed when a player interacts with this EntityPlayer.
	 */
	public EntityPlayerBuilder withInteractListener(@NonNull Consumer<Player> onPlayerInteract) {
		plugin.getEntityPlayerListener().actions.put(uuid, onPlayerInteract);
		return this;
	}
	
	/**
	 * Makes the EntityPlayer look at the player.
	 */
	public EntityPlayerBuilder lookAtPlayer(boolean lookAtPlayer) {
		this.lookAtPlayer = lookAtPlayer;
		return this;
	}
	
	// TODO: cross-version support
	/**
	 * Builds and returns the final EntityPlayer.
	 */
	public Object build() {
		try {
			Object server = ServerUtils.getMcServer();
			
			Object world = WorldUtils.getWorldServer(location != null ? location.getWorld() : Bukkit.getWorlds().getFirst());
			
			GameProfile profile = new GameProfile(uuid, name);
			if (skinValue != null && skinSignature != null) {
				profile.getProperties().put("textures", new Property("textures", skinValue, skinSignature));
			}

			Object playerInteractManager = new ClassInstanceBuilder(
				VersionProvider.get().getPlayerInteractManager()
			).withParams(
				Map.of(
					VersionProvider.get().getWorld(),
					world
				)
			).build();

			Entity entityPlayer = SpigotWrapper.wrap(new ClassInstanceBuilder(
				VersionProvider.get().getEntityPlayer()
			).withParams(
				Map.of(
					VersionProvider.get().getMinecraftServer(),
					server
				),
				Map.of(
					VersionProvider.get().getWorldServer(),
					world
				),
				Map.of(
					GameProfile.class,
					profile
				),
				Map.of(
					VersionProvider.get().getPlayerInteractManager(),
					playerInteractManager
				)
			).build());
			
			if (location != null) {
				entityPlayer.setLocation(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
			}
			entityPlayer.setInvisible(invisible);
			
			plugin.getEntityPlayerListener().players.put(uuid, entityPlayer);
			
			if (lookAtPlayer) {
				Location base = location != null ? location.clone() : null;
				new SpigotTask() {
					@Override
					protected void onRun(int tick) {
						if (base == null || base.getWorld() == null) {
							end();
							return;
						}
						
						Player nearest = null;
						double nearestDist = Double.MAX_VALUE;
						for (Player player : base.getWorld().getPlayers()) {
						    double dist = player.getLocation().distanceSquared(base);
						    if (dist < nearestDist) {
						        nearestDist = dist;
						        nearest = player;
						    }
						}
						if (nearest == null) return;
						
			            Location from = base.clone().add(0, 1.62, 0);
			            Location to = nearest.getLocation().clone().add(0, 1.62, 0);
			            double dx = to.getX() - from.getX();
			            double dy = to.getY() - from.getY();
			            double dz = to.getZ() - from.getZ();
			            double xz = Math.sqrt(dx * dx + dz * dz);

			            float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
			            float pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.max(0.01, xz)));
			            entityPlayer.setLocation(base.getX(), base.getY(), base.getZ(), yaw, pitch);
			            
			            PacketEntity headPacket = new WrappedPacketOutEntityHeadRotation(entityPlayer, (byte) (yaw * 256.0F / 360.0F));
			            PacketEntity teleportPacket = new WrappedPacketOutEntityTeleport(entityPlayer);
			            
			            double viewDistance = Bukkit.getViewDistance() * Bukkit.getViewDistance();
			            for (Player player : base.getWorld().getPlayers()) {
			                if (player.getLocation().distanceSquared(base) <= viewDistance) {
			                	PlayerUtils.sendPacket(player, headPacket);
			                	PlayerUtils.sendPacket(player, teleportPacket);
			                }
			            }
					}
				}.runTimer(100, TimeUnit.MILLISECONDS);
			}
			return entityPlayer;
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}
}
