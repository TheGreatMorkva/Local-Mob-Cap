package com.morkva.localmobcap;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

final class MobCapConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("LocalMobCap");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final int DEFAULT_CAP = 70;
    private static final Map<ResourceLocation, Integer> CAPS = new ConcurrentHashMap<>();
    private static Path configPath;

    private MobCapConfig() {}

    static void loadAndDiscover(ServerStartedEvent event) {
        configPath = event.getServer().getServerDirectory().resolve("config").resolve("localmobcap.json");
        JsonObject json = new JsonObject();
        try {
            Files.createDirectories(configPath.getParent());
            if (Files.exists(configPath)) {
                var parsed = com.google.gson.JsonParser.parseString(Files.readString(configPath));
                if (parsed.isJsonObject()) json = parsed.getAsJsonObject();
            }
        } catch (Exception e) {
            LOGGER.error("Could not read config {}; using defaults", configPath, e);
        }

        CAPS.clear();
        int added = 0;
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            if (type.getCategory() == MobCategory.MISC) continue;
            ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
            if (id == null) continue;
            int cap = json.has(id.toString()) && json.get(id.toString()).isJsonPrimitive()
                    ? json.get(id.toString()).getAsInt() : DEFAULT_CAP;
            if (cap < -1) cap = DEFAULT_CAP;
            CAPS.put(id, cap);
            if (!json.has(id.toString())) added++;
        }
        save();
        LOGGER.info("Discovered {} mob entity types; added {} new entries to {}", CAPS.size(), added, configPath);
    }

    static int getCap(ResourceLocation id) { return CAPS.getOrDefault(id, DEFAULT_CAP); }

    private static void save() {
        if (configPath == null) return;
        JsonObject out = new JsonObject();
        CAPS.entrySet().stream().sorted(Map.Entry.comparingByKey())
                .forEach(e -> out.addProperty(e.getKey().toString(), e.getValue()));
        try { Files.writeString(configPath, GSON.toJson(out)); }
        catch (IOException e) { LOGGER.error("Could not save config {}", configPath, e); }
    }
}
