package com.falchus.lib.minecraft.spigot.packets.wrapper.steervehicle;

import java.util.Set;

import com.falchus.lib.minecraft.spigot.packets.wrapper.PacketWrapper;
import com.falchus.lib.utils.reflection.wrappers.Field;

import lombok.NonNull;
import lombok.experimental.FieldDefaults;

@FieldDefaults(makeFinal = true)
class PacketSteerVehicleWrapper extends PacketWrapper implements PacketSteerVehicle {
	
	Field sideways;
	Field forward;
	Field jumping;
	Field sneaking;

	PacketSteerVehicleWrapper(@NonNull Object handle, @NonNull Set<String> names) {
		super(handle, names);
		sideways = getFirstField(
			"xxa",
			"a"
		);
		forward = getFirstField(
			"zza",
			"b"
		);
		jumping = getFirstField(
			"isJumping",
			"c"
		);
		sneaking = getFirstField(
			"isSneaking",
			"d"
		);
	}
	
	@Override
	public float getSideways() {
		return getFieldValue(sideways);
	}
	
	@Override
	public void setSideways(float sideways) {
		setField(this.sideways, sideways);
	}
	
	@Override
	public float getForward() {
		return getFieldValue(forward);
	}
	
	@Override
	public void setForward(float forward) {
		setField(this.forward, forward);
	}
	
	@Override
	public boolean isJumping() {
		return getFieldValue(jumping);
	}
	
	@Override
	public void setJumping(boolean jumping) {
		setField(this.jumping, jumping);
	}
	
	@Override
	public boolean isSneaking() {
		return getFieldValue(sneaking);
	}
	
	@Override
	public void setSneaking(boolean sneaking) {
		setField(this.sneaking, sneaking);
	}
}
