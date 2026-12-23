package com.falchus.lib.minecraft.spigot.packets.wrapper.camera;

import java.util.Set;

import com.falchus.lib.minecraft.spigot.packets.wrapper.PacketWrapper;
import com.falchus.lib.utils.reflection.wrappers.Field;

import lombok.NonNull;
import lombok.experimental.FieldDefaults;

@FieldDefaults(makeFinal = true)
class PacketCameraWrapper extends PacketWrapper implements PacketCamera {
	
	Field cameraId;

	PacketCameraWrapper(@NonNull Object handle, @NonNull Set<String> names) {
		super(handle, names);
		
		cameraId = getFirstField(
			"cameraId",
			"a"
		);
	}

	@Override
	public int getCameraId() {
		return getFieldValue(cameraId);
	}
	
	@Override
	public void setCameraId(int cameraId) {
		setField(this.cameraId, cameraId);
	}
}
