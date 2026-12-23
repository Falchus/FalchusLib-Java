package com.falchus.lib.minecraft.spigot.packets.wrapper.removeentityeffect;

import java.util.Set;

import com.falchus.lib.minecraft.spigot.packets.wrapper.PacketWrapper;
import com.falchus.lib.utils.reflection.wrappers.Field;

import lombok.NonNull;
import lombok.experimental.FieldDefaults;

@FieldDefaults(makeFinal = true)
class PacketRemoveEntityEffectWrapper extends PacketWrapper implements PacketRemoveEntityEffect {
	
	Field entityId;

	PacketRemoveEntityEffectWrapper(@NonNull Object handle, @NonNull Set<String> names) {
		super(handle, names);
		
		entityId = getFirstField(
			"entityId",
			"a"
		);
	}

	@Override
	public int getEntityId() {
		return getFieldValue(entityId);
	}
	
	@Override
	public void setEntityId(int entityId) {
		setField(this.entityId, entityId);
	}
}
