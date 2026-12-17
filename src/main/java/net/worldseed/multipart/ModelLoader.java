package net.worldseed.multipart;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.worldseed.multipart.animations.FrameProvider;

import java.io.*;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class ModelLoader {
    protected static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    // domboss: concurrent maps. Models are created on several instance threads (one arena per party).
    private static final Map<String, JsonObject> loadedAnimations = new java.util.concurrent.ConcurrentHashMap<>();
    private static final Map<String, JsonObject> loadedModels = new java.util.concurrent.ConcurrentHashMap<>();

    // <Model> -> <Bone/Animation>
    private static final Map<String, Map<String, FrameProvider>> interpolationTranslateCache = new java.util.concurrent.ConcurrentHashMap<>();
    private static final Map<String, Map<String, FrameProvider>> interpolationRotateCache = new java.util.concurrent.ConcurrentHashMap<>();
    private static final Map<String, Map<String, FrameProvider>> interpolationScaleCache = new java.util.concurrent.ConcurrentHashMap<>();

    public static void clearCache() {
        interpolationTranslateCache.clear();
        interpolationRotateCache.clear();
        interpolationScaleCache.clear();
        loadedAnimations.clear();
        loadedModels.clear();
    }

    public static synchronized JsonObject loadAnimations(String toLoad) {
        if (loadedAnimations.containsKey(toLoad))
            return loadedAnimations.get(toLoad);

        JsonObject loadedAnimations1;

        try {
            loadedAnimations1 = GSON
                    .fromJson(
                            new InputStreamReader(Files.newInputStream(ModelEngine.getAnimationPath(toLoad))),
                            JsonObject.class
                    );
        } catch (IOException e) {
            e.printStackTrace();
            loadedAnimations1 = null;
        }

        loadedAnimations.put(toLoad, loadedAnimations1);
        return loadedAnimations1;
    }

    public static synchronized JsonObject loadModel(String id) {
        if (loadedModels.containsKey(id))
            return loadedModels.get(id);

        JsonObject loadedModel1;
        try {
            loadedModel1 = GSON.fromJson(new InputStreamReader(Files.newInputStream(ModelEngine.getGeoPath(id))), JsonObject.class);
        } catch (IOException e) {
            e.printStackTrace();
            loadedModel1 = null;
        }

        loadedModels.put(id, loadedModel1);
        return loadedModel1;
    }

    public static void addToTranslationCache(String key, String model, FrameProvider val) {
        interpolationTranslateCache.computeIfAbsent(model, k -> new java.util.concurrent.ConcurrentHashMap<>()).put(key, val);
    }

    public static void addToRotationCache(String key, String model, FrameProvider val) {
        interpolationRotateCache.computeIfAbsent(model, k -> new java.util.concurrent.ConcurrentHashMap<>()).put(key, val);
    }

    public static void addToScaleCache(String key, String model, FrameProvider val) {
        interpolationScaleCache.computeIfAbsent(model, k -> new java.util.concurrent.ConcurrentHashMap<>()).put(key, val);
    }

    public static FrameProvider getCacheRotation(String key, String model) {
        Map<String, FrameProvider> m = interpolationRotateCache.get(model);
        if (m == null) return null;
        return m.get(key);
    }

    public static FrameProvider getCacheTranslation(String key, String model) {
        Map<String, FrameProvider> m = interpolationTranslateCache.get(model);
        if (m == null) return null;
        return m.get(key);
    }

    public static FrameProvider getCacheScale(String modelName, String s) {
        Map<String, FrameProvider> m = interpolationScaleCache.get(modelName);
        if (m == null) return null;
        return m.get(s);
    }

    public static Map<String, JsonObject> parseAnimations(String animationString) {
        Map<String, JsonObject> res = new LinkedHashMap<>();

        JsonObject animations = GSON.fromJson(new StringReader(animationString), JsonObject.class);
        for (Map.Entry<String, JsonElement> animation : animations.get("animations").getAsJsonObject().entrySet()) {
            res.put(animation.getKey(), animation.getValue().getAsJsonObject());
        }

        return res;
    }

    public enum AnimationType {
        ROTATION, SCALE, TRANSLATION
    }
}
