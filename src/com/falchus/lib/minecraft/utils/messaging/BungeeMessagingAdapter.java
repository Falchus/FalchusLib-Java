package com.falchus.lib.minecraft.utils.messaging;

import java.util.List;

import com.falchus.lib.minecraft.utils.Server;

import lombok.NonNull;

public interface BungeeMessagingAdapter {
	
	void execute(@NonNull String command);
	
	void connect(@NonNull String name, @NonNull String server);
	
	List<Server> getServers();
	
	void broadcast(@NonNull String action, @NonNull String name);
	
	boolean isAvailable();
}
