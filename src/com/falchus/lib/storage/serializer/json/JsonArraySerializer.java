package com.falchus.lib.storage.serializer.json;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import com.falchus.lib.utils.JsonUtils;
import com.google.gson.JsonArray;
import com.google.gson.JsonParser;

public class JsonArraySerializer<T> extends JsonSerializer<T, JsonArray> {
	
	@Override
	public String serialize(T value) {
		return to(value).toString();
	}
	
	@Override
	public T deserialize(String content) {
		if (content == null || content.isBlank()) {
			return from(new JsonArray());
		}
		return from(JsonParser.parseString(content).getAsJsonArray());
	}
	
	@Override
	public JsonArray to(T value) {
		return JsonUtils.toJsonArray((Collection<?>) value);
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public T from(JsonArray json) {
		return (T) new ArrayList<>(gson.fromJson(json, List.class));
	}
}
