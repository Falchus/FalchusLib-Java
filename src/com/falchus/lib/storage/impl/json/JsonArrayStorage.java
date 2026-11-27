package com.falchus.lib.storage.impl.json;

import java.nio.file.Path;

import com.falchus.lib.storage.serializer.Serializer;
import com.google.gson.JsonArray;

public class JsonArrayStorage extends JsonStorage {

	public JsonArrayStorage(Serializer<?> serializer, Path folder, String fileName) {
		super(serializer, folder, fileName, new JsonArray().toString());
	}
}
