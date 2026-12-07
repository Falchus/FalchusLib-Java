package com.falchus.lib.minecraft.utils.messaging;

import com.falchus.lib.FalchusLib;

import lombok.Setter;
import lombok.experimental.UtilityClass;

@UtilityClass
public class BungeeMessaging {
	
	@Setter private static BungeeMessagingAdapter adapter;
	
	public static final String channel = FalchusLib.nameFull.toLowerCase() + ":bungee";
	
	public static BungeeMessagingAdapter get() {
		if (adapter == null) {
			throw new IllegalStateException("Adapter not set");
		}
		return adapter;
	}
}
