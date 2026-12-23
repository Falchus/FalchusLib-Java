package com.falchus.lib.minecraft.spigot.packets.wrapper.explosion;

import java.util.Set;

import com.falchus.lib.minecraft.spigot.packets.wrapper.PacketWrapper;
import com.falchus.lib.utils.reflection.wrappers.Field;

import lombok.NonNull;
import lombok.experimental.FieldDefaults;

@FieldDefaults(makeFinal = true)
class PacketExplosionWrapper extends PacketWrapper implements PacketExplosion {
	
	Field radius;

	PacketExplosionWrapper(@NonNull Object handle, @NonNull Set<String> names) {
		super(handle, names);
		
		radius = getFirstField(
			"radius",
			"power",
			"d"
		);
	}

	@Override
	public float getRadius() {
		return getFieldValue(radius);
	}
	
	@Override
	public void setRadius(float radius) {
		setField(this.radius, radius);
	}
}
