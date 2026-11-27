package com.falchus.lib.storage.serializer.json;

import java.util.HashMap;
import java.util.Map;

import com.falchus.lib.utils.JsonUtils;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class JsonObjectSerializer<T> extends JsonSerializer<T, JsonObject> {
	
	@Override
	public String serialize(T value) {
		return to(value).toString();
	}
	
	@Override
	public T deserialize(String content) {
		if (content == null || content.isBlank()) {
			return from(new JsonObject());
		}
		return from(JsonParser.parseString(content).getAsJsonObject());
	}
	
	@Override
	public JsonObject to(T value) {
		return JsonUtils.toJsonObject((Map<?, ?>) value);
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public T from(JsonObject json) {
		return (T) new HashMap<>(gson.fromJson(json, Map.class));
	}
}
