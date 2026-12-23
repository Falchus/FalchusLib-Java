package com.falchus.lib.events;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import com.falchus.lib.events.listener.Listener;

@FunctionalInterface
public interface EventExecutor {

	void execute(Event event);

	static EventExecutor create(Listener listener, Method method) {
		method.setAccessible(true);
		boolean isStatic = Modifier.isStatic(method.getModifiers());
		return event -> {
			try {
				if (isStatic) {
					method.invoke(null, event);
				} else {
					method.invoke(listener, event);
				}
			} catch (Exception e) {
				throw new RuntimeException(e);
			}
		};
	}
}
