package com.mythmoderation.discord;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mythmoderation.MythModeration;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.io.File;

public class DiscordManager {
    public enum Category { BANS, TEMPBANS, MUTES, TEMPMUTES, WARNINGS, KICKS, REPORTS, REPORT_RESOLUTIONS, REVOCATIONS }

    private final MythModeration plugin;
    private final HttpClient client;
    private boolean enabled;
    private String webhookUrl = "";

    public DiscordManager(MythModeration plugin) {
        this.plugin = plugin;
        this.client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
        reload();
    }

    public void reload() {
        File file = new File(plugin.getDataFolder(), "discord.yml");
        if (!file.exists()) plugin.saveResource("discord.yml", false);
        FileConfiguration config = YamlConfiguration.loadConfiguration(file);
        enabled = config.getBoolean("enabled", false);
        webhookUrl = config.getString("webhook-url", "").trim();
    }

    public boolean isCategoryEnabled(Category category) {
        if (!enabled || webhookUrl.isEmpty()) return false;
        File file = new File(plugin.getDataFolder(), "discord.yml");
        FileConfiguration config = YamlConfiguration.loadConfiguration(file);
        return config.getBoolean("notifications." + category.name().toLowerCase(java.util.Locale.ROOT), true);
    }

    public void send(Category category, String title, String playerName, String staffName,
                     String reason, String duration, String caseId) {
        if (!isCategoryEnabled(category)) return;
        JsonObject payload = new JsonObject();
        payload.addProperty("username", "MythModeration");
        JsonArray embeds = new JsonArray();
        JsonObject embed = new JsonObject();
        embed.addProperty("title", title);
        embed.addProperty("color", 0x5865F2);
        JsonArray fields = new JsonArray();
        addField(fields, "Player", playerName, true);
        addField(fields, "Staff", staffName == null ? "Console" : staffName, true);
        addField(fields, "Reason", reason == null ? "No reason specified" : reason, false);
        if (duration != null) addField(fields, "Duration", duration, true);
        if (caseId != null) addField(fields, "Case ID", caseId, true);
        embed.add("fields", fields);
        embed.addProperty("timestamp", Instant.now().toString());
        embeds.add(embed);
        payload.add("embeds", embeds);

        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            try {
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(webhookUrl))
                        .header("Content-Type", "application/json")
                        .timeout(Duration.ofSeconds(10))
                        .POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
                        .build();
                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() < 200 || response.statusCode() >= 300) {
                    plugin.getLogger().warning("Discord webhook returned HTTP " + response.statusCode());
                }
            } catch (Exception e) {
                plugin.getLogger().warning("Discord webhook delivery failed: " + e.getClass().getSimpleName());
            }
        });
    }

    private void addField(JsonArray fields, String name, String value, boolean inline) {
        JsonObject field = new JsonObject();
        field.addProperty("name", name);
        field.addProperty("value", value);
        field.addProperty("inline", inline);
        fields.add(field);
    }
}
