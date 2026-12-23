package com.falchus.lib.events;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import com.falchus.lib.events.listener.Listener;

import lombok.Lombok;

@FunctionalInterface
public interface EventExecutor {

	void execute(Event event);

	static EventExecutor create(Listener listener, Method method) {
		method.setAccessible(true);
		Class<?> clazz = method.getParameterTypes()[0];
		boolean isStatic = Modifier.isStatic(method.getModifiers());
		MethodHandle handle;
		try {
			MethodHandle h = MethodHandles.lookup().unreflect(method);
			handle = (isStatic ? h : h.bindTo(listener)).asType(MethodType.methodType(void.class, Event.class));
		} catch (IllegalAccessException e) {
			throw new RuntimeException(e);
		}
		return event -> {
			if (!clazz.isInstance(event)) return;
			try {
				handle.invokeExact(event);
			} catch (Throwable t) {
				throw Lombok.sneakyThrow(t);
			}
		};
	}
}
