package com.falchus.lib.utils.reflection.wrappers;

import java.lang.reflect.InvocationTargetException;

import com.falchus.lib.utils.wrapper.Wrapper;

import lombok.Lombok;

public class Method extends Wrapper<java.lang.reflect.Method> {
	
	public Method(java.lang.reflect.Method method) {
		super(method);
		method.setAccessible(true);
	}
	
	public Object invoke(Object instance, Object... args) {
		try {
			return handle.invoke(instance, args);
		} catch (InvocationTargetException e) {
			throw Lombok.sneakyThrow(e.getCause());
		} catch (ReflectiveOperationException e) {
			throw new RuntimeException(e);
		}
	}
}
