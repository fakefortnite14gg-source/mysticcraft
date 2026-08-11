package com.simpleac.anticheat;

import com.simpleac.anticheat.checks.AutoClickerCheck;
import com.simpleac.anticheat.checks.CombatCheck;
import com.simpleac.anticheat.checks.ElytraCheck;
import com.simpleac.anticheat.checks.FastBreakCheck;
import com.simpleac.anticheat.checks.FastConsumeCheck;
import com.simpleac.anticheat.checks.InventoryCheck;
import com.simpleac.anticheat.checks.KnockbackCheck;
import com.simpleac.anticheat.checks.MovementCheck;
import com.simpleac.anticheat.checks.NoFallCheck;
import com.simpleac.anticheat.checks.NoSlowCheck;
import com.simpleac.anticheat.checks.RotationCheck;
import com.simpleac.anticheat.checks.ScaffoldCheck;
import com.simpleac.anticheat.checks.TimerCheck;
import org.bukkit.plugin.java.JavaPlugin;

public class SimpleAntiCheat extends JavaPlugin {

    private ViolationManager violationManager;
    private BanManager banManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        this.violationManager = new ViolationManager(this);
        this.banManager = new BanManager(this);

        // Register checks
        getServer().getPluginManager().registerEvents(new MovementCheck(this), this);
        getServer().getPluginManager().registerEvents(new CombatCheck(this), this);
        getServer().getPluginManager().registerEvents(new NoFallCheck(this), this);
        getServer().getPluginManager().registerEvents(new FastBreakCheck(this), this);
        getServer().getPluginManager().registerEvents(new AutoClickerCheck(this), this);
        getServer().getPluginManager().registerEvents(new ScaffoldCheck(this), this);
        getServer().getPluginManager().registerEvents(new TimerCheck(this), this);
        getServer().getPluginManager().registerEvents(new RotationCheck(this), this);
        getServer().getPluginManager().registerEvents(new NoSlowCheck(this), this);
        getServer().getPluginManager().registerEvents(new FastConsumeCheck(this), this);
        getServer().getPluginManager().registerEvents(new KnockbackCheck(this), this);
        getServer().getPluginManager().registerEvents(new ElytraCheck(this), this);
        getServer().getPluginManager().registerEvents(new InventoryCheck(this), this);
        getServer().getPluginManager().registerEvents(new BanLoginListener(this), this);

        // Register commands
        if (getCommand("ac") != null) {
            getCommand("ac").setExecutor(new AntiCheatCommand(this));
        }
        if (getCommand("ban") != null) {
            getCommand("ban").setExecutor(new BanCommand(this));
        }
        if (getCommand("tempban") != null) {
            getCommand("tempban").setExecutor(new TempBanCommand(this));
        }
        if (getCommand("kick") != null) {
            getCommand("kick").setExecutor(new KickCommand(this));
        }
        if (getCommand("unban") != null) {
            getCommand("unban").setExecutor(new UnbanCommand(this));
        }
        if (getCommand("banlist") != null) {
            getCommand("banlist").setExecutor(new BanListCommand(this));
        }

        // Periodically decay violation levels
        long decayIntervalTicks = getConfig().getLong("settings.decay-interval-seconds", 10) * 20L;
        getServer().getScheduler().runTaskTimer(this, () -> violationManager.decayAll(),
                decayIntervalTicks, decayIntervalTicks);

        getLogger().info(getPluginName() + " has been enabled.");
    }

    @Override
    public void onDisable() {
        getLogger().info(getPluginName() + " has been disabled.");
    }

    public ViolationManager getViolationManager() {
        return violationManager;
    }

    public BanManager getBanManager() {
        return banManager;
    }

    /**
     * The display name used in log messages, chat alerts, kick/ban messages and commands.
     * Configurable via "settings.plugin-name" in config.yml, without needing to rebuild the
     * plugin. Falls back to the technical name from plugin.yml if not set or blank.
     */
    public String getPluginName() {
        String configured = getConfig().getString("settings.plugin-name", "");
        if (configured == null || configured.isBlank()) {
            return getDescription().getName();
        }
        return configured;
    }
}
