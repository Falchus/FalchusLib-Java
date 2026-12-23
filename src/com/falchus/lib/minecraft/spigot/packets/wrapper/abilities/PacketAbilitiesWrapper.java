package com.falchus.lib.minecraft.spigot.packets.wrapper.abilities;

import java.util.Set;

import com.falchus.lib.minecraft.spigot.packets.wrapper.PacketWrapper;
import com.falchus.lib.utils.reflection.wrappers.Field;

import lombok.NonNull;
import lombok.experimental.FieldDefaults;

@FieldDefaults(makeFinal = true)
class PacketAbilitiesWrapper extends PacketWrapper implements PacketAbilities {
	
	Field flying;

	PacketAbilitiesWrapper(@NonNull Object handle, @NonNull Set<String> names) {
		super(handle, names);
		
		flying = getFirstField(
			"isFlying",
			"b"
		);
	}

	@Override
	public boolean isFlying() {
		return getFieldValue(flying);
	}
	
	@Override
	public void setFlying(boolean isFlying) {
		setField(this.flying, isFlying);
	}
}
