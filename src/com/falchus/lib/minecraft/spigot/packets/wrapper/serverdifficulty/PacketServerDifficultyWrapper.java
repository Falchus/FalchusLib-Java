package com.falchus.lib.minecraft.spigot.packets.wrapper.serverdifficulty;

import java.util.Set;

import com.falchus.lib.minecraft.spigot.packets.wrapper.PacketWrapper;
import com.falchus.lib.utils.reflection.wrappers.Field;

import lombok.NonNull;
import lombok.experimental.FieldDefaults;

@FieldDefaults(makeFinal = true)
class PacketServerDifficultyWrapper extends PacketWrapper {
	
	Field difficulty;
	Field locked;

	PacketServerDifficultyWrapper(@NonNull Object handle, @NonNull Set<String> names) {
		super(handle, names);
		
		difficulty = getFirstField(
			"difficulty",
			"a"
		);
		locked = getFirstField(
			"locked",
			"b"
		);
	}

	/**
	 * @return EnumDifficulty
	 */
	public Object getDifficulty() {
		return getFieldValue(difficulty);
	}
	
	/**
	 * @param difficulty	EnumDifficulty
	 */
	public void setDifficulty(Object difficulty) {
		setField(this.difficulty, difficulty);
	}

	public boolean isLocked() {
		return getFieldValue(locked);
	}
	
	public void setLocked(boolean locked) {
		setField(this.locked, locked);
	}
}
