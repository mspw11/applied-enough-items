package com.astra.aei.config;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

import com.astra.aei.AppliedEnoughItems;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.neoforged.fml.loading.FMLPaths;

/**
 * Persists the chosen sort order in {@code config/applied_enough_items-client.json}.
 * <p>
 * Deliberately not a {@code ModConfigSpec}: the only way to change the order is
 * the sort button inside the terminal, so listing it in the mod config screen
 * would just offer a second, redundant way to set the same value. Keeping it in
 * a plain file also means no config-screen refresh is needed after switching.
 */
public final class SortOrderStore {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static final String FILE_NAME = AppliedEnoughItems.MODID + "-client.json";
    private static final String KEY = "sortOrder";

    private static volatile CustomSortOrder current = CustomSortOrder.JEI;
    private static volatile boolean loaded;

    /**
     * The sort order to use. Safe to call from rendering code: the file is read
     * once, on the first call.
     */
    public static CustomSortOrder get() {
        if (!loaded) {
            load();
        }
        return current;
    }

    /**
     * Switches to another order and writes it to disk straight away.
     */
    public static void set(CustomSortOrder order) {
        if (order == null) {
            return;
        }

        if (!loaded) {
            load();
        }

        current = order;
        save(order);
    }

    private static synchronized void load() {
        if (loaded) {
            return;
        }
        loaded = true;

        Path file = file();
        if (!Files.isRegularFile(file)) {
            return;
        }

        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
            if (json.has(KEY)) {
                current = CustomSortOrder.byName(json.get(KEY).getAsString());
            }
        } catch (Exception e) {
            AppliedEnoughItems.LOGGER.warn("Could not read sort order from {}, using {}.", file, current, e);
        }
    }

    private static void save(CustomSortOrder order) {
        Path file = file();
        JsonObject json = new JsonObject();
        json.addProperty(KEY, order.name().toLowerCase(Locale.ROOT));

        try {
            Files.createDirectories(file.getParent());
            try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                GSON.toJson(json, writer);
            }
        } catch (IOException e) {
            AppliedEnoughItems.LOGGER.warn("Could not save sort order to {}.", file, e);
        }
    }

    private static Path file() {
        return FMLPaths.CONFIGDIR.get().resolve(FILE_NAME);
    }

    private SortOrderStore() {
    }
}
