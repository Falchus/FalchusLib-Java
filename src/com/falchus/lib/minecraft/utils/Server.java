package com.falchus.lib.minecraft.utils;

import lombok.NonNull;

public record Server(@NonNull String name, int players) {
	
	public Server(@NonNull String name) {
		this(name, 0);
	}
}
