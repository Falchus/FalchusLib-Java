package com.falchus.lib.storage.impl.json;

import java.nio.file.Path;

import com.falchus.lib.storage.serializer.Serializer;
import com.google.gson.JsonObject;

public class JsonObjectStorage extends JsonStorage {

	public JsonObjectStorage(Serializer<?> serializer, Path folder, String fileName) {
		super(serializer, folder, fileName, new JsonObject().toString());
	}
}
