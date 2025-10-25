package com.example.scheduler.utils;

import com.example.scheduler.model.Priority;
import com.example.scheduler.model.Task;
import com.google.gson.*;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Utility class for JSON serialization/deserialization using Gson.
 */
public class JsonUtil {
    
    private final Gson gson;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public JsonUtil() {
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .create();
    }

    /**
     * Convert task list to JSON string.
     */
    public String toJson(List<Task> tasks) {
        return gson.toJson(tasks);
    }

    /**
     * Convert JSON string to task list.
     */
    public List<Task> fromJson(String json) {
        Type listType = new TypeToken<List<Task>>(){}.getType();
        return gson.fromJson(json, listType);
    }

    /**
     * Adapter for LocalDateTime serialization.
     */
    private static class LocalDateTimeAdapter implements JsonSerializer<LocalDateTime>, JsonDeserializer<LocalDateTime> {
        
        @Override
        public JsonElement serialize(LocalDateTime dateTime, Type type, JsonSerializationContext context) {
            return new JsonPrimitive(dateTime.format(FORMATTER));
        }

        @Override
        public LocalDateTime deserialize(JsonElement json, Type type, JsonDeserializationContext context) 
                throws JsonParseException {
            return LocalDateTime.parse(json.getAsString(), FORMATTER);
        }
    }
}
