package com.falchus.lib.minecraft.spigot.packets.wrapper.gamestatechange;

import java.util.Set;

import com.falchus.lib.minecraft.spigot.packets.wrapper.PacketWrapper;
import com.falchus.lib.utils.reflection.wrappers.Field;

import lombok.NonNull;
import lombok.experimental.FieldDefaults;

@FieldDefaults(makeFinal = true)
class PacketGameStateChangeWrapper extends PacketWrapper implements PacketGameStateChange {
	
	Field param;

	PacketGameStateChangeWrapper(@NonNull Object handle, @NonNull Set<String> names) {
		super(handle, names);
		
		param = getFirstField(
			"param",
			"c"
		);
	}

	@Override
	public float getParam() {
		return getFieldValue(param);
	}
	
	@Override
	public void setParam(float param) {
		setField(this.param, param);
	}
}
