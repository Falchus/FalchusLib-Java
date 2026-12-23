package com.falchus.lib.events;

import java.lang.reflect.InvocationTargetException;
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
		return event -> {
			if (!clazz.isInstance(event)) return;
			try {
				if (isStatic) {
					method.invoke(null, event);
				} else {
					method.invoke(listener, event);
				}
			} catch (InvocationTargetException e) {
				throw Lombok.sneakyThrow(e.getCause());
			} catch (Exception e) {
				throw new RuntimeException(e);
			}
		};
	}
}
