package com.mythmoderation.rules;

import com.mythmoderation.MythModeration;

import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Manages server rules that players must follow.
 * Rules can be viewed in-game with /rules and edited via GUI or web panel.
 */
public class RulesManager {

    private final MythModeration plugin;
    private final List<Rule> rules = new CopyOnWriteArrayList<>();

    public RulesManager(MythModeration plugin) {
        this.plugin = plugin;
    }

    public void initialize() {
        createTable();
        loadRules();

        // If no rules exist, create defaults
        if (rules.isEmpty()) {
            createDefaultRules();
        } else if (hasLegacyDefaultRules()) {
            replaceLegacyDefaultRules();
        } else {
            appendMissingOriginAscendantsRules();
        }
    }

    private void createTable() {
        try {
            String sql;
            if (plugin.getDatabaseManager().isMySQL()) {
                sql = """
                    CREATE TABLE IF NOT EXISTS mythmoderation_rules (
                        id INT PRIMARY KEY AUTO_INCREMENT,
                        rule_order INT NOT NULL DEFAULT 0,
                        title VARCHAR(255) NOT NULL,
                        description TEXT,
                        category VARCHAR(64),
                        enabled BOOLEAN DEFAULT TRUE,
                        created_at BIGINT,
                        updated_at BIGINT,
                        ai_description TEXT,
                        ai_language VARCHAR(10),
                        translations TEXT
                    )
                """;
            } else {
                sql = """
                    CREATE TABLE IF NOT EXISTS mythmoderation_rules (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        rule_order INTEGER NOT NULL DEFAULT 0,
                        title VARCHAR(255) NOT NULL,
                        description TEXT,
                        category VARCHAR(64),
                        enabled BOOLEAN DEFAULT TRUE,
                        created_at BIGINT,
                        updated_at BIGINT,
                        ai_description TEXT,
                        ai_language VARCHAR(10),
                        translations TEXT
                    )
                """;
            }
            plugin.getDatabaseManager().update(sql);
            migrateSchema();
        } catch (SQLException e) {
            plugin.logError("Failed to create rules table", e);
        }
    }

    private void migrateSchema() {
        // Add AI columns to existing tables (safe to run multiple times)
        try {
            plugin.getDatabaseManager().update("ALTER TABLE mythmoderation_rules ADD COLUMN ai_description TEXT");
        } catch (SQLException ignored) { /* Column already exists */ }
        try {
            plugin.getDatabaseManager().update("ALTER TABLE mythmoderation_rules ADD COLUMN ai_language VARCHAR(10)");
        } catch (SQLException ignored) { /* Column already exists */ }
        try {
            plugin.getDatabaseManager().update("ALTER TABLE mythmoderation_rules ADD COLUMN translations TEXT");
        } catch (SQLException ignored) { /* Column already exists */ }
    }

    private void loadRules() {
        rules.clear();
        try {
            plugin.getDatabaseManager().query("""
                SELECT * FROM mythmoderation_rules ORDER BY rule_order ASC
            """, rs -> {
                while (rs.next()) {
                    Rule rule = new Rule();
                    rule.setId(rs.getInt("id"));
                    rule.setOrder(rs.getInt("rule_order"));
                    rule.setTitle(rs.getString("title"));
                    rule.setDescription(rs.getString("description"));
                    rule.setCategory(rs.getString("category"));
                    rule.setEnabled(rs.getBoolean("enabled"));
                    rule.setCreatedAt(rs.getLong("created_at"));
                    rule.setUpdatedAt(rs.getLong("updated_at"));
                    rule.setAiDescription(rs.getString("ai_description"));
                    rule.setAiLanguage(rs.getString("ai_language"));
                    rule.setTranslations(rs.getString("translations"));
                    rules.add(rule);
                }
                return null;
            });
            plugin.getLogger().info("Loaded " + rules.size() + " server rules.");
        } catch (SQLException e) {
            plugin.logError("Failed to load rules", e);
        }
    }

    private void createDefaultRules() {
        List<Rule> defaults = getOriginAscendantsRules();

        for (Rule rule : defaults) {
            saveRule(rule);
        }

        plugin.getLogger().info("Created " + defaults.size() + " default server rules.");
    }

    private List<Rule> getOriginAscendantsRules() {
        return List.of(
            new Rule(1, "Server Rules & Enforcement", """
                Rules apply to all platforms, including In-Game, Discord, Forums, Signs, Books, Items, Skins, Builds, and Usernames.
                All rules are enforced under PG-13 standards, not PG.
                Rules are interpreted and enforced at Staff discretion.
                Claiming ignorance, intent, permission, friendship, or technicality is not a valid defense.
                Severe violations may result in immediate permanent punishment without appeal.
                Discord TOS applies to the Discord Server.
                """.stripIndent().trim(), "General"),
            new Rule(2, "Language & Content", """
                All content must remain PG-13 appropriate.
                Prohibited: slurs, hate speech, discriminatory or derogatory terms; threats, glorification of death, self-harm, or extreme violence; sexual, fetish, or explicit content; political, religious, or extremist advocacy; obscene, vulgar, or sexually suggestive references.
                Attempts to bypass through spacing, symbols, abbreviations, phonetics, partial censoring, or implication are prohibited.
                Applies to usernames, skins, capes, signs, books, item names, lore, builds, and cosmetics.
                """.stripIndent().trim(), "General"),
            new Rule(3, "Chat Conduct & Spam", """
                Spam includes repeated messages, symbols, characters, emojis, or copy-pasted text; excessive capitalization or character stretching; non-English messages intended to disrupt or bypass moderation; repeated death messages, RIP notices, or baiting; and flooding chat with trade requests, jokes, or commands.
                Staff determine what constitutes spam. If your message negatively affects chat readability or experience, it may be punished.
                """.stripIndent().trim(), "Chat"),
            new Rule(4, "External Content & Intellectual Property", """
                Players may not post, display, distribute, or reference external content, including advertisements, URLs, QR codes, server IPs, social media, products, services, political, religious, or adult content.
                Copyrighted material is not permitted, even if you claim ownership, have permission, it is publicly available, non-commercial, or credited.
                Staff do not verify permissions or licenses. If it resembles copyrighted material, it may be removed or punished.
                """.stripIndent().trim(), "General"),
            new Rule(5, "Trading & Economy", """
                Scamming includes false promises, misleading pricing, item swapping, exploiting mechanics, latency, or trust, and claiming misunderstanding after completion.
                All trades are final unless reversed by Staff.
                """.stripIndent().trim(), "General"),
            new Rule(6, "Unfair Gameplay & Modifications", """
                Any modification, client, tool, method, behavior, exploit, glitch, or abuse that provides any advantage beyond unmodified vanilla Minecraft is prohibited, regardless of intent, awareness, accessibility, or availability.
                Disallowed: hacked or modified clients; X-ray, tracers, ore-finding, or visibility features; mods, shaders, texture packs, or settings used to bypass intended visibility; auto-clickers, macros, scripts, bots, or automation; AFK machines or unattended progress methods; exploits, glitches, bugs, or unintended mechanics; and attempting to test, reproduce, or demonstrate exploits or glitches.
                Any discovered bug, glitch, or exploit must be stopped immediately and reported to Staff. Continued use or benefit is punishable.
                """.stripIndent().trim(), "Gameplay"),
            new Rule(7, "Traps, Teleports & Forced Damage", """
                Players may not create any situation that causes unavoidable harm, death, or loss at warps, teleports, spawn, markets, or public access points.
                Indirect methods such as fluids, entities, pistons, physics, and timing traps are included.
                """.stripIndent().trim(), "Gameplay"),
            new Rule(8, "Harassment, Targeting & Privacy", """
                Harassment includes repeated or targeted behavior that negatively impacts another player, including following, targeting, provoking, or continuing interaction after being told to stop.
                Bounties, PvP eligibility, or outlaw status do not override this rule.
                Players may not share, request, hint at, or investigate personal or private information.
                Staff may act without screenshots if behavior is observed or verified through logs.
                """.stripIndent().trim(), "General"),
            new Rule(9, "Staff Interaction", """
                Staff are to be treated with respect and neutrality.
                Players may not ask Staff for favors, items, immunity, or exceptions, persistently argue moderation decisions, or DM, ping, or contact Staff outside approved support channels.
                Exceptions: emergency issues, official tickets, and pre-existing conversations initiated by Staff.
                Friendship with Staff does not grant privileges or permit private moderation discussions.
                """.stripIndent().trim(), "General"),
            new Rule(10, "Griefing & Environmental Abuse", """
                Griefing includes unauthorized alteration of land, structures, or environments, including adjacent or bordering chunks, visible town areas, fluid spread, fire, explosions, and entity abuse.
                Indirect griefing is treated the same as direct griefing.
                """.stripIndent().trim(), "Gameplay"),
            new Rule(11, "Town Borders & Buffer Zones", """
                A 16-block protected buffer zone exists around all towns.
                Within this zone, players may not place or break blocks, modify terrain, fluids, redstone, or entities, or use indirect mechanics to affect the town.
                Intent is irrelevant. If an action affects the buffer zone, it is a violation.
                """.stripIndent().trim(), "Gameplay"),
            new Rule(12, "Names, Labels & Impersonation", """
                Players may not use any name, label, or identifier that is inappropriate, impersonates another player, or uses another player's username, nickname, or recognizable identity without consent.
                Consent disputes are resolved by Staff. Staff decisions override claims of permission.
                """.stripIndent().trim(), "General"),
            new Rule(13, "Alternate Accounts", """
                Alternate accounts may not be used to evade punishments, gain unfair advantages, harass, scout, or bypass restrictions.
                All accounts associated with abuse may be punished simultaneously.
                """.stripIndent().trim(), "General")
        );
    }

    private boolean hasLegacyDefaultRules() {
        List<String> legacyTitles = List.of(
            "Be Respectful", "No Cheating", "No Griefing", "No Spam",
            "Listen to Staff", "No Inappropriate Content", "English in Global Chat", "Report Issues"
        );
        return rules.size() == legacyTitles.size()
            && rules.stream().map(Rule::getTitle).toList().containsAll(legacyTitles);
    }

    private void replaceLegacyDefaultRules() {
        for (Rule rule : new ArrayList<>(rules)) {
            deleteRule(rule.getId()).join();
        }
        rules.clear();
        createDefaultRules();
        plugin.getLogger().info("Replaced legacy default rules with OriginAscendants server rules.");
    }

    private void appendMissingOriginAscendantsRules() {
        List<String> existingTitles = rules.stream()
            .map(Rule::getTitle)
            .map(String::toLowerCase)
            .toList();
        int nextOrder = rules.stream().mapToInt(Rule::getOrder).max().orElse(0) + 1;
        int added = 0;

        for (Rule rule : getOriginAscendantsRules()) {
            if (existingTitles.contains(rule.getTitle().toLowerCase())) continue;
            rule.setOrder(nextOrder++);
            saveRule(rule).join();
            added++;
        }

        if (added > 0) {
            plugin.getLogger().info("Added " + added + " missing OriginAscendants server rules.");
        }
    }

    public List<Rule> getRules() {
        return new ArrayList<>(rules);
    }

    public List<Rule> getEnabledRules() {
        return rules.stream()
                .filter(Rule::isEnabled)
                .sorted(Comparator.comparingInt(Rule::getOrder))
                .toList();
    }

    public Rule getRule(int id) {
        return rules.stream()
                .filter(r -> r.getId() == id)
                .findFirst()
                .orElse(null);
    }

    public CompletableFuture<Rule> saveRule(Rule rule) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                if (rule.getId() == 0) {
                    // Insert new rule - get the generated ID
                    var conn = plugin.getDatabaseManager().getDataSource().getConnection();
                    try (var stmt = conn.prepareStatement("""
                        INSERT INTO mythmoderation_rules (rule_order, title, description, category, enabled, created_at, updated_at, ai_description, ai_language, translations)
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """, Statement.RETURN_GENERATED_KEYS)) {
                        stmt.setInt(1, rule.getOrder());
                        stmt.setString(2, rule.getTitle());
                        stmt.setString(3, rule.getDescription());
                        stmt.setString(4, rule.getCategory());
                        stmt.setBoolean(5, rule.isEnabled());
                        stmt.setLong(6, rule.getCreatedAt());
                        stmt.setLong(7, rule.getUpdatedAt());
                        stmt.setString(8, rule.getAiDescription());
                        stmt.setString(9, rule.getAiLanguage());
                        stmt.setString(10, rule.getTranslations());
                        stmt.executeUpdate();

                        var rs = stmt.getGeneratedKeys();
                        if (rs.next()) {
                            rule.setId(rs.getInt(1));
                        }
                    }
                    conn.close();
                    rules.add(rule);
                } else {
                    // Update existing rule
                    plugin.getDatabaseManager().update("""
                        UPDATE mythmoderation_rules SET rule_order = ?, title = ?, description = ?, category = ?,
                        enabled = ?, updated_at = ?, ai_description = ?, ai_language = ?, translations = ?
                        WHERE id = ?
                    """, rule.getOrder(), rule.getTitle(), rule.getDescription(),
                        rule.getCategory(), rule.isEnabled(), System.currentTimeMillis(),
                        rule.getAiDescription(), rule.getAiLanguage(), rule.getTranslations(),
                        rule.getId());

                    // Update in cache
                    rules.removeIf(r -> r.getId() == rule.getId());
                    rules.add(rule);
                }

                // Sort rules by order
                rules.sort(Comparator.comparingInt(Rule::getOrder));

                // Broadcast update to web panel
                broadcastRulesUpdate();

                return rule;
            } catch (SQLException e) {
                plugin.logError("Failed to save rule", e);
                return null;
            }
        });
    }

    public CompletableFuture<Boolean> deleteRule(int id) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                plugin.getDatabaseManager().update("DELETE FROM mythmoderation_rules WHERE id = ?", id);
                rules.removeIf(r -> r.getId() == id);
                broadcastRulesUpdate();
                return true;
            } catch (SQLException e) {
                plugin.logError("Failed to delete rule", e);
                return false;
            }
        });
    }

    public CompletableFuture<Void> reorderRules(List<Integer> orderedIds) {
        return CompletableFuture.runAsync(() -> {
            try {
                for (int i = 0; i < orderedIds.size(); i++) {
                    int id = orderedIds.get(i);
                    int newOrder = i + 1;
                    plugin.getDatabaseManager().update(
                            "UPDATE mythmoderation_rules SET rule_order = ?, updated_at = ? WHERE id = ?",
                            newOrder, System.currentTimeMillis(), id
                    );

                    Rule rule = getRule(id);
                    if (rule != null) {
                        rule.setOrder(newOrder);
                    }
                }
                rules.sort(Comparator.comparingInt(Rule::getOrder));
                broadcastRulesUpdate();
            } catch (SQLException e) {
                plugin.logError("Failed to reorder rules", e);
            }
        });
    }

    private void broadcastRulesUpdate() {
        if (plugin.getWebPanelServer() != null) {
            plugin.getWebPanelServer().broadcastRulesUpdate(getRules());
        }
    }

    public void reload() {
        loadRules();
    }
}
