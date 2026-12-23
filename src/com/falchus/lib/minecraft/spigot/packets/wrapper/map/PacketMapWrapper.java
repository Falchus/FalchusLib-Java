package com.falchus.lib.minecraft.spigot.packets.wrapper.map;

import java.util.Set;

import com.falchus.lib.minecraft.spigot.packets.wrapper.PacketWrapper;
import com.falchus.lib.utils.reflection.wrappers.Field;

import lombok.NonNull;
import lombok.experimental.FieldDefaults;

@FieldDefaults(makeFinal = true)
class PacketMapWrapper extends PacketWrapper implements PacketMap {
	
	Field scale;

	PacketMapWrapper(@NonNull Object handle, @NonNull Set<String> names) {
		super(handle, names);
		
		scale = getFirstField(
			"scale",
			"b"
		);
	}

	@Override
	public byte getScale() {
		return getFieldValue(scale);
	}
	
	@Override
	public void setScale(byte scale) {
		setField(this.scale, scale);
	}
}
