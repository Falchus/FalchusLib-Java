package com.falchus.lib.minecraft.spigot.packets.wrapper.spectate;

import java.util.Set;
import java.util.UUID;

import com.falchus.lib.minecraft.spigot.packets.wrapper.PacketWrapper;
import com.falchus.lib.utils.reflection.wrappers.Field;

import lombok.NonNull;
import lombok.experimental.FieldDefaults;

@FieldDefaults(makeFinal = true)
class PacketSpectateWrapper extends PacketWrapper implements PacketSpectate {
	
	Field uuid;

	PacketSpectateWrapper(@NonNull Object handle, @NonNull Set<String> names) {
		super(handle, names);
		
		uuid = getFirstField(
			"uuid",
			"a"
		);
	}

	@Override
	public UUID getUUID() {
		return getFieldValue(uuid);
	}
	
	@Override
	public void setUUID(int uuid) {
		setField(this.uuid, uuid);
	}
}
