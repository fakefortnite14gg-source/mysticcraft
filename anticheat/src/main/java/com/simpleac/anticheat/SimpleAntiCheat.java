package com.simpleac.anticheat;

import com.simpleac.anticheat.checks.CombatCheck;
import com.simpleac.anticheat.checks.FastBreakCheck;
import com.simpleac.anticheat.checks.MovementCheck;
import com.simpleac.anticheat.checks.NoFallCheck;
import org.bukkit.plugin.java.JavaPlugin;

public class SimpleAntiCheat extends JavaPlugin {

    private ViolationManager violationManager;
    private BanManager banManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        this.violationManager = new ViolationManager(this);
        this.banManager = new BanManager(this);

        // Checks registrieren
        getServer().getPluginManager().registerEvents(new MovementCheck(this), this);
        getServer().getPluginManager().registerEvents(new CombatCheck(this), this);
        getServer().getPluginManager().registerEvents(new NoFallCheck(this), this);
        getServer().getPluginManager().registerEvents(new FastBreakCheck(this), this);
        getServer().getPluginManager().registerEvents(new BanLoginListener(this), this);

        // Befehle registrieren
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

        // Violation-Level regelmäßig abklingen lassen
        long decayIntervalTicks = getConfig().getLong("settings.decay-interval-seconds", 10) * 20L;
        getServer().getScheduler().runTaskTimer(this, () -> violationManager.decayAll(),
                decayIntervalTicks, decayIntervalTicks);

        getLogger().info("SimpleAntiCheat wurde aktiviert.");
    }

    @Override
    public void onDisable() {
        getLogger().info("SimpleAntiCheat wurde deaktiviert.");
    }

    public ViolationManager getViolationManager() {
        return violationManager;
    }

    public BanManager getBanManager() {
        return banManager;
    }
}
