package com.falchus.lib.utils.reflection.wrappers;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Modifier;

import com.falchus.lib.utils.wrapper.Wrapper;

import lombok.AccessLevel;
import lombok.Lombok;
import lombok.NonNull;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Field extends Wrapper<java.lang.reflect.Field> {
	
	boolean isStatic;
	MethodHandle getter;
	MethodHandle setter;
	
	public Field(java.lang.reflect.Field field) {
		super(field);
		field.setAccessible(true);
		isStatic = Modifier.isStatic(field.getModifiers());
		try {
			MethodHandles.Lookup lookup = MethodHandles.lookup();
			getter = lookup.unreflectGetter(field);
			setter = unreflectSetter(lookup, field);
		} catch (IllegalAccessException e) {
			throw new RuntimeException(e);
		}
	}
	
	@SuppressWarnings("unchecked")
	public <T> T get(Object instance) {
		try {
			return (T) (isStatic ? getter.invoke() : getter.invoke(instance));
		} catch (Throwable t) {
			throw Lombok.sneakyThrow(t);
		}
	}
	
	public <T> T get() {
		return get((Object) null);
	}
	
	public <T> T get(Object instance, @NonNull Class<T> type) {
		return type.cast(get(instance));
	}
	
	public <T> T get(@NonNull Class<T> type) {
		return get((Object) null, type);
	}
	
	public void set(Object instance, Object value) {
		try {
			if (setter != null) {
				if (isStatic) {
					setter.invoke(value);
				} else {
					setter.invoke(instance, value);
				}
			} else {
				handle.set(instance, value);
			}
		} catch (Throwable t) {
			throw Lombok.sneakyThrow(t);
		}
	}
	
	public void set(Object value) {
		set(null, value);
	}
	
	public Class<?> getType() {
		return handle.getType();
	}
	
	private static MethodHandle unreflectSetter(MethodHandles.Lookup lookup, java.lang.reflect.Field field) {
		try {
			return lookup.unreflectSetter(field);
		} catch (IllegalAccessException e) {
			return null;
		}
	}
}
