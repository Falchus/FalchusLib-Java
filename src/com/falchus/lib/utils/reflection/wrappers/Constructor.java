package com.falchus.lib.utils.reflection.wrappers;

import java.lang.reflect.InvocationTargetException;

import com.falchus.lib.utils.wrapper.Wrapper;

import lombok.Lombok;

public class Constructor<T> extends Wrapper<java.lang.reflect.Constructor<T>> {

	public Constructor(java.lang.reflect.Constructor<T> ctor) {
		super(ctor);
		ctor.setAccessible(true);
	}
	
	public T newInstance(Object... args) {
		try {
			return (T) handle.newInstance(args);
		} catch (InvocationTargetException e) {
			throw Lombok.sneakyThrow(e.getCause());
		} catch (ReflectiveOperationException e) {
			throw new RuntimeException(e);
		}
	}
}
