package com.falchus.lib.utils.wrapper;

import java.util.List;
import java.util.Set;

import com.falchus.lib.utils.reflection.ReflectionUtils;
import com.falchus.lib.utils.reflection.wrappers.*;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class Wrapper<T> implements IWrapper<T> {

	@NonNull protected T handle;
	
	protected Field getField(@NonNull String name) {
		return ReflectionUtils.getField(handle, name);
	}
	
	protected Field getFirstField(@NonNull String... names) {
		return ReflectionUtils.getFirstField(handle, names);
	}
	
	protected <U> U getFieldValue(@NonNull Field field) {
		return field.get(handle);
	}
	
	protected <U> U getFieldValue(@NonNull Field field, @NonNull Class<U> type) {
		return field.get(handle, type);
	}
	
	protected void setField(@NonNull Field field, Object value) {
		field.set(handle, value);
	}
	
	protected void setFirstField(Object value, @NonNull String... names) {
		getFirstField(names).set(handle, value);
	}
	
	protected Method getMethod(@NonNull String name, Class<?>... params) {
		return ReflectionUtils.getMethod(handle, name, params);
	}
	
	protected Method getFirstMethod(List<Class<?>> params, @NonNull String... names) {
		return ReflectionUtils.getFirstMethod(handle, params, names);
	}
	
	protected Constructor<?> getConstructor(Class<?>... params) {
		return ReflectionUtils.getConstructor(handle, params);
    }
	
	protected Constructor<?> getFirstConstructor(Set<List<Class<?>>> params) {
		return ReflectionUtils.getFirstConstructor(handle, params);
	}
}
