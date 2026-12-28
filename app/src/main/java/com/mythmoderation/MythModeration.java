package com.mythmoderation;

import com.mythmoderation.automod.AutomodManager;
import com.mythmoderation.automod.api.AutomodAPI;
import com.mythmoderation.commands.CommandManager;
import com.mythmoderation.config.ConfigManager;
import com.mythmoderation.config.lang.LanguageManager;
import com.mythmoderation.database.DatabaseManager;
import com.mythmoderation.license.LicenseManager;
import com.mythmoderation.gui.GuiManager;
import com.mythmoderation.hooks.HookManager;
import com.mythmoderation.listeners.ListenerManager;
import com.mythmoderation.proxy.ProxyManager;
import com.mythmoderation.punishment.PunishmentManager;
import com.mythmoderation.punishment.PunishmentScheduler;
import com.mythmoderation.punishment.TemplateManager;
import com.mythmoderation.reports.ReportManager;
import com.mythmoderation.replay.ReplayManager;
import com.mythmoderation.replay.block.BlockLogManager;
import com.mythmoderation.replay.block.FakeBlockManager;
import com.mythmoderation.replay.entity.EntityLogManager;
import com.mythmoderation.log.ActivityLogManager;
import com.mythmoderation.staff.StaffChatManager;
import com.mythmoderation.staff.StaffSettingsManager;
import com.mythmoderation.staff.VanishManager;
import com.mythmoderation.vanish.api.VanishAPI;
import com.mythmoderation.vanish.api.VanishEventFilter;
import com.mythmoderation.util.DebugWebhook;
import com.mythmoderation.util.Msg;
import com.mythmoderation.util.UpdateChecker;
import com.mythmoderation.util.VersionUtil;
import com.mythmoderation.watchlist.WatchlistManager;
import com.mythmoderation.webpanel.HybridPanelServer;
import com.mythmoderation.webpanel.debug.WebPanelDebugger;
import net.kyori.adventure.text.Component;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.logging.Level;

public final class MythModeration extends JavaPlugin {

    private static MythModeration instance;

    private ConfigManager configManager;
    private LanguageManager languageManager;
    private DatabaseManager databaseManager;
    private PunishmentManager punishmentManager;
    private PunishmentScheduler punishmentScheduler;
    private AutomodManager automodManager;
    private com.mythmoderation.hooks.anticheat.AnticheatManager anticheatManager;
    private com.mythmoderation.hooks.moderation.ModerationHookManager moderationHookManager;
    private GuiManager guiManager;
    private StaffChatManager staffChatManager;
    private com.mythmoderation.staff.FreezeManager freezeManager;
    private ReportManager reportManager;
    private com.mythmoderation.discord.DiscordManager discordManager;
    private VanishManager vanishManager;
    private VanishAPI vanishAPI;
    private AutomodAPI automodAPI;
    private com.mythmoderation.disguise.DisguiseManager disguiseManager;
    private com.mythmoderation.staff.StaffModeManager staffModeManager;
    private com.mythmoderation.geoip.GeoIPManager geoIPManager;
    private WatchlistManager watchlistManager;
    private com.mythmoderation.player.PlayerProfileManager playerProfileManager;
    private ProxyManager proxyManager;
    private com.mythmoderation.web.WebAuthManager webAuthManager;
    private HybridPanelServer hybridPanelServer;
    private HookManager hookManager;
    private CommandManager commandManager;
    private ListenerManager listenerManager;
    private ReplayManager replayManager;
    private BlockLogManager blockLogManager;
    private FakeBlockManager fakeBlockManager;
    private EntityLogManager entityLogManager;
    private ActivityLogManager activityLogManager;
    private TemplateManager templateManager;
    private com.mythmoderation.monitor.ServerStatusManager serverStatusManager;
    private com.mythmoderation.monitor.PerformanceSettingsManager performanceSettingsManager;
    private com.mythmoderation.monitor.TpsThrottleManager tpsThrottleManager;
    private com.mythmoderation.monitor.MemoryManager memoryManager;
    private StaffSettingsManager staffSettingsManager;
    private com.mythmoderation.resourcepack.ResourcePackManager resourcePackManager;
    private com.mythmoderation.rules.RulesManager rulesManager;
    private com.mythmoderation.rules.RuleAcceptanceManager ruleAcceptanceManager;
    private com.mythmoderation.rules.CodeOfConductManager codeOfConductManager;
    private com.mythmoderation.ai.AIClient aiClient;
    private com.mythmoderation.ai.AIModerationManager aiModerationManager;
    private com.mythmoderation.security.RaidProtectionManager raidProtectionManager;
    private com.mythmoderation.automod.AfkManager afkManager;
    private DebugWebhook debugWebhook;
    private WebPanelDebugger webPanelDebugger;
    private com.mythmoderation.util.GitHubAutoUpdater githubAutoUpdater;
    private com.mythmoderation.alert.AlertManager alertManager;
    private com.mythmoderation.evidence.EvidenceManager evidenceManager;
    private com.mythmoderation.evidence.EvidenceSelectionManager evidenceSelectionManager;
    private com.mythmoderation.portal.AuthSessionManager authSessionManager;
    private com.mythmoderation.identity.ServerIdentity serverIdentity;
    private com.mythmoderation.gateway.GatewayClient gatewayClient;
    private com.mythmoderation.permissions.PermissionManager permissionManager;
    private LicenseManager licenseManager;

    // Lockdown state
    private boolean globalLockdown = false;
    private boolean localLockdown = false;

    @Override
    public void onEnable() {
        instance = this;
        long startTime = System.currentTimeMillis();

        // Print ASCII art banner
        printBanner();

        logStartup("Initializing MythModeration v" + getDescription().getVersion());
        logStartup("Running on " + VersionUtil.getFormattedVersion());

        // Initialize cross-platform message utility (must be before any managers)
        Msg.init(this);

        // Initialize configuration
        logStartup("Loading configuration...");
        this.configManager = new ConfigManager(this);
        if (!configManager.load()) {
            getLogger().severe("Failed to load configuration! Disabling plugin.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        // Initialize debug webhook (after config is loaded)
        this.debugWebhook = new DebugWebhook(this);
        debugWebhook.setWebhookUrl(configManager.getSettings().getDebugWebhookUrl());

        // Initialize language manager
        logStartup("Loading language files...");
        this.languageManager = new LanguageManager(this);
        languageManager.load();

        // Initialize database
        logStartup("Connecting to database...");
        this.databaseManager = new DatabaseManager(this);
        if (!databaseManager.initialize()) {
            getLogger().severe("Failed to initialize database! Disabling plugin.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        // Initialize server identity (unique persistent ID for this server)
        logStartup("Initializing server identity...");
        this.serverIdentity = new com.mythmoderation.identity.ServerIdentity(this);
        serverIdentity.initialize();

        // Initialize license system (for dev builds)
        logStartup("Initializing license system...");
        this.licenseManager = new LicenseManager(this);
        boolean licenseValid = licenseManager.init().join(); // Block until validation completes
        if (!licenseValid) {
            // License validation failed - plugin will be disabled by LicenseManager
            return;
        }

        // Initialize hook manager (connects to other plugins)
        logStartup("Initializing plugin hooks...");
        this.hookManager = new HookManager(this);
        hookManager.initialize();

        // Register PlaceholderAPI expansion if available
        if (getServer().getPluginManager().getPlugin("PlaceholderAPI") != null) {
            logStartup("Registering PlaceholderAPI expansion...");
            try {
                new com.mythmoderation.integrations.MythModerationPlaceholders(this).register();
                logStartup("PlaceholderAPI expansion registered successfully!");
            } catch (Exception e) {
                getLogger().warning("Failed to register PlaceholderAPI expansion: " + e.getMessage());
            }
        }

        // Initialize built-in permission system
        logStartup("Initializing permission system...");
        this.permissionManager = new com.mythmoderation.permissions.PermissionManager(this);
        permissionManager.initialize();

        // Initialize core managers
        logStartup("Initializing punishment system...");
        this.punishmentManager = new PunishmentManager(this);
        this.punishmentScheduler = new PunishmentScheduler(this);
        punishmentScheduler.start();

        logStartup("Initializing automod system...");
        this.automodManager = new AutomodManager(this);
        automodManager.load();
        this.automodAPI = new AutomodAPI(this);

        // Register anticheat automod rules (now that AutomodManager is ready)
        if (hookManager != null && hookManager.getAnticheatManager() != null) {
            for (String acName : hookManager.getAnticheatManager().getEnabledAnticheats()) {
                var hook = hookManager.getAnticheatManager().getHook(acName);
                if (hook != null) {
                    automodManager.registerAnticheatRules(hook.getName(), hook.getVersion());
                }
            }
        }

        logStartup("Initializing AFK manager...");
        this.afkManager = new com.mythmoderation.automod.AfkManager(this);
        getServer().getPluginManager().registerEvents(afkManager, this);
        afkManager.start();

        // Note: AnticheatManager is already initialized in HookManager.initialize()
        // Use hookManager.getAnticheatManager() instead of creating a duplicate
        this.anticheatManager = hookManager.getAnticheatManager();

        logStartup("Initializing moderation plugin integrations...");
        this.moderationHookManager = new com.mythmoderation.hooks.moderation.ModerationHookManager(this);
        moderationHookManager.initialize();

        logStartup("Initializing GUI system...");
        this.guiManager = new GuiManager(this);

        logStartup("Initializing resource pack...");
        this.resourcePackManager = new com.mythmoderation.resourcepack.ResourcePackManager(this);
        resourcePackManager.initialize();

        logStartup("Initializing staff features...");
        this.staffChatManager = new StaffChatManager(this);
        this.freezeManager = new com.mythmoderation.staff.FreezeManager(this);
        this.reportManager = new ReportManager(this);
        this.discordManager = new com.mythmoderation.discord.DiscordManager(this);
        this.vanishManager = new VanishManager(this);
        this.vanishAPI = new VanishAPI(this);
        getServer().getPluginManager().registerEvents(new VanishEventFilter(this, vanishAPI), this);
        this.disguiseManager = new com.mythmoderation.disguise.DisguiseManager(this);
        this.staffModeManager = new com.mythmoderation.staff.StaffModeManager(this);
        this.staffSettingsManager = new StaffSettingsManager(this);
        this.alertManager = new com.mythmoderation.alert.AlertManager(this);

        logStartup("Initializing GeoIP system...");
        this.geoIPManager = new com.mythmoderation.geoip.GeoIPManager(this);
        geoIPManager.initialize();

        logStartup("Initializing watchlist...");
        this.watchlistManager = new WatchlistManager(this);

        logStartup("Initializing rules system...");
        this.rulesManager = new com.mythmoderation.rules.RulesManager(this);
        rulesManager.initialize();

        logStartup("Initializing rule acceptance tracking...");
        this.ruleAcceptanceManager = new com.mythmoderation.rules.RuleAcceptanceManager(this);
        ruleAcceptanceManager.initialize();

        logStartup("Initializing Code of Conduct...");
        this.codeOfConductManager = new com.mythmoderation.rules.CodeOfConductManager(this);
        codeOfConductManager.initialize();

        logStartup("Initializing AI client...");
        this.aiClient = new com.mythmoderation.ai.AIClient(this);
        aiClient.start();

        logStartup("Initializing AI moderation...");
        this.aiModerationManager = new com.mythmoderation.ai.AIModerationManager(this);
        aiModerationManager.initialize();
        aiModerationManager.start();

        logStartup("Initializing raid protection...");
        this.raidProtectionManager = new com.mythmoderation.security.RaidProtectionManager(this);
        raidProtectionManager.initialize();
        raidProtectionManager.start();

        logStartup("Initializing replay system...");
        this.blockLogManager = new BlockLogManager(this);
        this.fakeBlockManager = new FakeBlockManager(this);
        this.entityLogManager = new EntityLogManager(this);
        this.replayManager = new ReplayManager(this);
        replayManager.start();

        logStartup("Initializing activity log system...");
        this.activityLogManager = new ActivityLogManager(this);
        activityLogManager.initialize();

        logStartup("Initializing evidence system...");
        // Apply evidence max file size from config
        com.mythmoderation.evidence.Evidence.setMaxFileSizeMB(configManager.getSettings().getEvidenceMaxFileSizeMb());
        this.evidenceManager = new com.mythmoderation.evidence.EvidenceManager(this);
        evidenceManager.initialize();
        this.evidenceSelectionManager = new com.mythmoderation.evidence.EvidenceSelectionManager(this);
        evidenceSelectionManager.initialize();

        logStartup("Initializing player auth session manager...");
        this.authSessionManager = new com.mythmoderation.portal.AuthSessionManager(this);
        authSessionManager.setSessionExpiryHours(configManager.getSettings().getPlayerPortalSessionExpiryHours());
        authSessionManager.initialize();

        logStartup("Initializing server status monitor...");
        this.serverStatusManager = new com.mythmoderation.monitor.ServerStatusManager(this);
        if (configManager.getSettings().isServerStatusEnabled()) {
            serverStatusManager.start();
        }

        logStartup("Initializing performance settings manager...");
        this.performanceSettingsManager = new com.mythmoderation.monitor.PerformanceSettingsManager(this);
        performanceSettingsManager.initialize();

        logStartup("Initializing TPS throttle system...");
        this.tpsThrottleManager = new com.mythmoderation.monitor.TpsThrottleManager(this);
        tpsThrottleManager.createTable();
        tpsThrottleManager.start();

        logStartup("Initializing memory management system...");
        this.memoryManager = new com.mythmoderation.monitor.MemoryManager(this);
        memoryManager.start();

        logStartup("Initializing template system...");
        this.templateManager = new TemplateManager(this);
        templateManager.load();

        logStartup("Initializing player profiles...");
        this.playerProfileManager = new com.mythmoderation.player.PlayerProfileManager(this);
        playerProfileManager.initialize();

        // Initialize proxy support if enabled
        if (configManager.getSettings().isProxyEnabled()) {
            logStartup("Initializing proxy support...");
            this.proxyManager = new ProxyManager(this);
            proxyManager.initialize();
        }

        // Initialize web authentication manager
        logStartup("Initializing web authentication...");
        this.webAuthManager = new com.mythmoderation.web.WebAuthManager(this);
        webAuthManager.initialize();

        // Initialize web panel server if enabled (single port for HTTP + WebSocket)
        if (configManager.getSettings().isWebPanelEnabled()) {
            startDedicatedPanelServer();

            // Initialize web panel debugger after panel server is created
            if (hybridPanelServer != null) {
                logStartup("Initializing web panel debugger...");
                this.webPanelDebugger = new WebPanelDebugger(this);
            }
        }

        // Initialize gateway client if enabled (connects to gateway.mythmoderation.net)
        if (configManager.getSettings().isGatewayEnabled()) {
            logStartup("Initializing gateway client...");
            this.gatewayClient = new com.mythmoderation.gateway.GatewayClient(this);
            // Connect gateway to panel server for handling requests
            if (hybridPanelServer == null) {
                logStartup("Creating panel server for gateway message handling...");
                // Create HybridPanelServer on port 0 (won't actually bind - just for gateway message handling)
                this.hybridPanelServer = new HybridPanelServer(this, 0);
                // Don't call start() - we just need the message handler functionality
            }
            gatewayClient.setMessageHandler(hybridPanelServer);
            gatewayClient.start();
        } else {
            logStartup("Gateway disabled (opt-out mode) - panel only accessible via direct IP:port");
        }

        // Register commands
        logStartup("Registering commands...");
        this.commandManager = new CommandManager(this);
        commandManager.registerAll();

        // Register listeners
        logStartup("Registering event listeners...");
        this.listenerManager = new ListenerManager(this);
        listenerManager.registerAll();

        // Check for updates (Modrinth)
        if (configManager.getSettings().isUpdateCheckerEnabled()) {
            new UpdateChecker(this).checkAsync();
        }

        // Check for GitHub updates and auto-download
        this.githubAutoUpdater = new com.mythmoderation.util.GitHubAutoUpdater(this);
        if (configManager.getSettings().isGithubAutoUpdateEnabled()) {
            logStartup("Checking GitHub for updates...");
            githubAutoUpdater.checkAsync();
            githubAutoUpdater.schedulePeriodicCheck(); // Check every 24 hours
        }

        long endTime = System.currentTimeMillis();
        logStartup("MythModeration enabled successfully in " + (endTime - startTime) + "ms!");

        // Dev Build Tester advertisement to Discord webhook
        if (debugWebhook != null && debugWebhook.isEnabled()) {
            debugWebhook.success("★ Dev Build Tester Applications are now open! Apply at: https://discord.com/channels/1131588549892907089/1309211930665156668 | Discord: https://discord.gg/jQGMhKA5m6");
        }
    }

    @Override
    public void onDisable() {
        logStartup("Disabling MythModeration...");

        // Stop license manager
        if (licenseManager != null) {
            licenseManager.shutdown();
        }

        // Stop gateway client
        if (gatewayClient != null) {
            gatewayClient.stop();
        }

        // Stop web panel debugger
        if (webPanelDebugger != null) {
            webPanelDebugger.shutdown();
        }

        // Stop web panel server
        if (hybridPanelServer != null) {
            hybridPanelServer.stop();
        }

        // Shutdown web authentication
        if (webAuthManager != null) {
            webAuthManager.shutdown();
        }

        // Stop replay system
        if (replayManager != null) {
            replayManager.stop();
        }

        // Stop activity log system
        if (activityLogManager != null) {
            activityLogManager.shutdown();
        }

        // Stop evidence system
        if (evidenceManager != null) {
            evidenceManager.shutdown();
        }

        // Stop evidence selection manager
        if (evidenceSelectionManager != null) {
            evidenceSelectionManager.shutdown();
        }

        // Stop auth session manager
        if (authSessionManager != null) {
            authSessionManager.shutdown();
        }

        // Stop punishment scheduler
        if (punishmentScheduler != null) {
            punishmentScheduler.stop();
        }

        // Stop AFK manager
        if (afkManager != null) {
            afkManager.stop();
        }

        // Stop raid protection
        if (raidProtectionManager != null) {
            raidProtectionManager.stop();
        }

        // Stop AI moderation
        if (aiModerationManager != null) {
            aiModerationManager.stop();
        }

        // Stop AI client
        if (aiClient != null) {
            aiClient.shutdown();
        }

        // Stop performance managers
        if (memoryManager != null) {
            memoryManager.stop();
        }
        if (tpsThrottleManager != null) {
            tpsThrottleManager.stop();
        }
        if (performanceSettingsManager != null) {
            performanceSettingsManager.stop();
        }
        if (serverStatusManager != null) {
            serverStatusManager.stop();
        }

        // Close database connections
        if (databaseManager != null) {
            databaseManager.shutdown();
        }

        // Unhook from other plugins
        if (hookManager != null) {
            hookManager.shutdown();
        }

        // Note: AnticheatManager shutdown is handled by HookManager.shutdown()

        // Cleanup disguise manager
        if (disguiseManager != null) {
            disguiseManager.cleanup();
        }

        // Cleanup staff mode manager
        if (staffModeManager != null) {
            staffModeManager.cleanup();
        }

        // Shutdown GeoIP manager
        if (geoIPManager != null) {
            geoIPManager.shutdown();
        }

        // Shutdown debug webhook
        if (debugWebhook != null) {
            debugWebhook.success("[MythModeration] Plugin disabled.");
            debugWebhook.shutdown();
        }

        // Close cross-platform message utility
        Msg.close();

        instance = null;
        getLogger().info("MythModeration disabled.");
    }

    public void reload() {
        getLogger().info("Reloading MythModeration...");

        // Reload configuration
        configManager.load();
        languageManager.load();
        automodManager.load();

        // Handle gateway client based on new config
        if (configManager.getSettings().isGatewayEnabled()) {
            if (gatewayClient == null) {
                // Gateway was disabled, now enabled - create new client
                this.gatewayClient = new com.mythmoderation.gateway.GatewayClient(this);
                // Connect gateway to panel server for handling requests
                if (hybridPanelServer != null) {
                    gatewayClient.setMessageHandler(hybridPanelServer);
                }
                gatewayClient.start();
            } else {
                // Gateway was already enabled - reconnect to apply any config changes
                gatewayClient.reconnect();
            }
        } else {
            // Gateway disabled - stop client if running
            if (gatewayClient != null) {
                gatewayClient.stop();
                gatewayClient = null;
            }
        }

        // Re-register anticheat automod rules (cleared during automodManager.load())
        if (hookManager != null && hookManager.getAnticheatManager() != null) {
            for (String acName : hookManager.getAnticheatManager().getEnabledAnticheats()) {
                var hook = hookManager.getAnticheatManager().getHook(acName);
                if (hook != null) {
                    automodManager.registerAnticheatRules(hook.getName(), hook.getVersion());
                }
            }
        }

        // Reload vanish API whitelist
        if (vanishAPI != null) {
            vanishAPI.reload();
        }

        // Update debug webhook URL
        if (debugWebhook != null) {
            debugWebhook.setWebhookUrl(configManager.getSettings().getDebugWebhookUrl());
        }

        // Stop existing web panel services
        if (webPanelDebugger != null) {
            webPanelDebugger.shutdown();
            webPanelDebugger = null;
        }
        if (hybridPanelServer != null) {
            hybridPanelServer.stop();
            hybridPanelServer = null;
        }

        // Restart web panel if enabled
        if (configManager.getSettings().isWebPanelEnabled()) {
            startDedicatedPanelServer();

            // Reinitialize web panel debugger
            if (hybridPanelServer != null) {
                this.webPanelDebugger = new WebPanelDebugger(this);
            }
        }

        getLogger().info("MythModeration reloaded successfully!");
    }

    private void startDedicatedPanelServer() {
        int port = configManager.getSettings().getWebPanelPort();
        logStartup("Starting web panel server on port " + port + "...");
        this.hybridPanelServer = new HybridPanelServer(this, port);
        hybridPanelServer.start();
    }

    private void printBanner() {
        // ANSI color codes for console
        String DARK_BLUE = "\u001B[34m";
        String LIGHT_BLUE = "\u001B[36m";
        String GRAY = "\u001B[90m";
        String WHITE = "\u001B[97m";
        String RESET = "\u001B[0m";

        // Slanted ASCII art for "MythModeration"
        String[] banner = {
            "",
            DARK_BLUE + "    __  ___          __              " + LIGHT_BLUE + "_ __",
            DARK_BLUE + "   /  |/  /___  ____/ /__  ________ " + LIGHT_BLUE + "| |/ /",
            DARK_BLUE + "  / /|_/ / __ \\/ __  / _ \\/ ___/ _ \\" + LIGHT_BLUE + "|   / ",
            DARK_BLUE + " / /  / / /_/ / /_/ /  __/ /  /  __/" + LIGHT_BLUE + "/   |  ",
            DARK_BLUE + "/_/  /_/\\____/\\__,_/\\___/_/   \\___/" + LIGHT_BLUE + "/_/|_|  ",
            "",
            RESET + "           Advanced Moderation for Minecraft",
            "",
            GRAY + "   © 2026 MythModeration & ADF Industries",
            GRAY + "   Version: " + WHITE + getDescription().getVersion(),
            "",
            GRAY + "   Discord:",
            GRAY + "   - MythModeration: " + LIGHT_BLUE + "https://discord.gg/jQGMhKA5m6",
            GRAY + "   - ADF Industries: " + LIGHT_BLUE + "https://discord.gg/qWpcRmDW2P",
            "",
            WHITE + "   ★ Dev Build Tester Applications Now Open!",
            GRAY + "   Apply: " + LIGHT_BLUE + "https://discord.com/channels/1131588549892907089/1309211930665156668",
            GRAY + "   Discord: " + LIGHT_BLUE + "https://discord.gg/jQGMhKA5m6",
            ""
        };

        for (String line : banner) {
            getServer().getConsoleSender().sendMessage(line + RESET);
        }
    }

    private void logStartup(String message) {
        getLogger().info(message);
        // Send success messages to webhook (plugin startup messages are success)
        if (debugWebhook != null && debugWebhook.isEnabled()) {
            debugWebhook.success("[MythModeration] " + message);
        }
    }

    public void logDebug(String message) {
        if (configManager != null && configManager.getSettings().isDebugMode()) {
            getLogger().info("[DEBUG] " + message);
            // Send debug messages to webhook
            if (debugWebhook != null && debugWebhook.isEnabled()) {
                debugWebhook.debug("[DEBUG] " + message);
            }
        }
    }

    public void logError(String message, Throwable throwable) {
        getLogger().log(Level.SEVERE, message, throwable);
        // Send error messages to webhook
        if (debugWebhook != null && debugWebhook.isEnabled()) {
            String errorMsg = message;
            if (throwable != null) {
                errorMsg += ": " + throwable.getMessage();
            }
            debugWebhook.error("[ERROR] " + errorMsg);
        }
    }

    // Getters for all managers
    public static MythModeration getInstance() {
        return instance;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public LanguageManager getLanguageManager() {
        return languageManager;
    }

    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }

    public PunishmentManager getPunishmentManager() {
        return punishmentManager;
    }

    public PunishmentScheduler getPunishmentScheduler() {
        return punishmentScheduler;
    }

    public AutomodManager getAutomodManager() {
        return automodManager;
    }

    public com.mythmoderation.automod.AfkManager getAfkManager() {
        return afkManager;
    }

    public com.mythmoderation.hooks.anticheat.AnticheatManager getAnticheatManager() {
        return anticheatManager;
    }

    public com.mythmoderation.hooks.moderation.ModerationHookManager getModerationHookManager() {
        return moderationHookManager;
    }

    public GuiManager getGuiManager() {
        return guiManager;
    }

    public StaffChatManager getStaffChatManager() {
        return staffChatManager;
    }

    public com.mythmoderation.staff.FreezeManager getFreezeManager() {
        return freezeManager;
    }

    public ReportManager getReportManager() {
        return reportManager;
    }

    public com.mythmoderation.discord.DiscordManager getDiscordManager() {
        return discordManager;
    }

    public VanishManager getVanishManager() {
        return vanishManager;
    }

    public VanishAPI getVanishAPI() {
        return vanishAPI;
    }

    public AutomodAPI getAutomodAPI() {
        return automodAPI;
    }

    public com.mythmoderation.disguise.DisguiseManager getDisguiseManager() {
        return disguiseManager;
    }

    public com.mythmoderation.staff.StaffModeManager getStaffModeManager() {
        return staffModeManager;
    }

    public com.mythmoderation.geoip.GeoIPManager getGeoIPManager() {
        return geoIPManager;
    }

    public WatchlistManager getWatchlistManager() {
        return watchlistManager;
    }

    public com.mythmoderation.rules.RulesManager getRulesManager() {
        return rulesManager;
    }

    public com.mythmoderation.rules.RuleAcceptanceManager getRuleAcceptanceManager() {
        return ruleAcceptanceManager;
    }

    public com.mythmoderation.rules.CodeOfConductManager getCodeOfConductManager() {
        return codeOfConductManager;
    }

    public com.mythmoderation.ai.AIClient getAIClient() {
        return aiClient;
    }

    public com.mythmoderation.ai.AIModerationManager getAiModerationManager() {
        return aiModerationManager;
    }

    public com.mythmoderation.security.RaidProtectionManager getRaidProtectionManager() {
        return raidProtectionManager;
    }

    public com.mythmoderation.player.PlayerProfileManager getPlayerProfileManager() {
        return playerProfileManager;
    }

    public ProxyManager getProxyManager() {
        return proxyManager;
    }

    public com.mythmoderation.web.WebAuthManager getWebAuthManager() {
        return webAuthManager;
    }

    public HybridPanelServer getWebPanelServer() {
        return hybridPanelServer;
    }

    public WebPanelDebugger getWebPanelDebugger() {
        return webPanelDebugger;
    }

    public com.mythmoderation.util.GitHubAutoUpdater getGitHubAutoUpdater() {
        return githubAutoUpdater;
    }

    public HookManager getHookManager() {
        return hookManager;
    }

    public CommandManager getCommandManager() {
        return commandManager;
    }

    public com.mythmoderation.commands.admin.MxCommand getMxCommand() {
        return commandManager != null ? commandManager.getMxCommand() : null;
    }

    public ListenerManager getListenerManager() {
        return listenerManager;
    }

    public ReplayManager getReplayManager() {
        return replayManager;
    }

    public ActivityLogManager getActivityLogManager() {
        return activityLogManager;
    }

    public com.mythmoderation.evidence.EvidenceManager getEvidenceManager() {
        return evidenceManager;
    }

    public com.mythmoderation.evidence.EvidenceSelectionManager getEvidenceSelectionManager() {
        return evidenceSelectionManager;
    }

    public com.mythmoderation.portal.AuthSessionManager getAuthSessionManager() {
        return authSessionManager;
    }

    public com.mythmoderation.identity.ServerIdentity getServerIdentity() {
        return serverIdentity;
    }

    public com.mythmoderation.gateway.GatewayClient getGatewayClient() {
        return gatewayClient;
    }

    public com.mythmoderation.permissions.PermissionManager getPermissionManager() {
        return permissionManager;
    }

    public BlockLogManager getBlockLogManager() {
        return blockLogManager;
    }

    public FakeBlockManager getFakeBlockManager() {
        return fakeBlockManager;
    }

    public EntityLogManager getEntityLogManager() {
        return entityLogManager;
    }

    public TemplateManager getTemplateManager() {
        return templateManager;
    }

    public StaffSettingsManager getStaffSettingsManager() {
        return staffSettingsManager;
    }

    public com.mythmoderation.alert.AlertManager getAlertManager() {
        return alertManager;
    }

    public com.mythmoderation.resourcepack.ResourcePackManager getResourcePackManager() {
        return resourcePackManager;
    }

    public com.mythmoderation.monitor.ServerStatusManager getServerStatusManager() {
        return serverStatusManager;
    }

    public com.mythmoderation.monitor.PerformanceSettingsManager getPerformanceSettingsManager() {
        return performanceSettingsManager;
    }

    public com.mythmoderation.monitor.TpsThrottleManager getTpsThrottleManager() {
        return tpsThrottleManager;
    }

    public com.mythmoderation.monitor.MemoryManager getMemoryManager() {
        return memoryManager;
    }

    public LicenseManager getLicenseManager() {
        return licenseManager;
    }

    public Component getPrefix() {
        return languageManager.getPrefix();
    }

    // Lockdown methods
    public boolean isGlobalLockdown() {
        return globalLockdown;
    }

    public void setGlobalLockdown(boolean lockdown) {
        this.globalLockdown = lockdown;
    }

    public boolean isLocalLockdown() {
        return localLockdown;
    }

    public void setLocalLockdown(boolean lockdown) {
        this.localLockdown = lockdown;
    }

    /**
     * Broadcast a message to all players with a specific permission
     */
    public void broadcastToPermission(com.mythmoderation.config.lang.MessageKey messageKey, String permission, String... placeholders) {
        Component message = languageManager.get(messageKey, placeholders);
        for (org.bukkit.entity.Player player : getServer().getOnlinePlayers()) {
            if (player.hasPermission(permission)) {
                Msg.send(player, message);
            }
        }
        // Also send to console
        Msg.send(getServer().getConsoleSender(), message);
    }
}
