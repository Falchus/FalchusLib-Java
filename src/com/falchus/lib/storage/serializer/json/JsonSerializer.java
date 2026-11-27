package com.falchus.lib.storage.serializer.json;

import com.falchus.lib.interfaces.Mapper;
import com.falchus.lib.storage.serializer.Serializer;
import com.falchus.lib.utils.JsonUtils;
import com.google.gson.Gson;

abstract class JsonSerializer<T, U> implements Mapper<T, U>, Serializer<T> {
	
	static final Gson gson = JsonUtils.gson;
}
