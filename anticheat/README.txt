SimpleAntiCheat - Build & Installation Guide
=============================================

Prerequisites:
- Java 21 (JDK) installed
- Maven installed (https://maven.apache.org/download.cgi)

Steps:
1. Extract the "anticheat" folder.
2. Open a terminal/command line inside the "anticheat" folder.
3. Run:

       mvn clean package

4. The finished file will then be at:

       target/SimpleAntiCheat.jar

5. Copy this .jar into the "plugins" folder of your Paper/Spigot server
   (1.21.x) and restart the server.

Features:
- Speed check (unrealistic movement speed)
- Fly check (staying airborne too long without reason)
- NoFall check (fall damage manipulation)
- Reach/Killaura check (attack range too large / wrong look angle)
- FastBreak check (blocks broken unrealistically fast)
- AutoClicker check (unnaturally high, sustained click rate)
- Scaffold check (bridging faster than legitimately possible)
- Timer check (client sending movement updates faster than vanilla allows)
- Rotation check (impossible look angles / invalid pitch or yaw)
- NoSlow check (ignoring the movement slowdown while blocking/eating/drinking)
- FastConsume check (eating/drinking faster than the vanilla animation allows)
- Knockback check (ignoring or shrinking knockback after taking damage)
- ElytraFly check (unrealistic gliding speed)
- FastInventory check (macro/bot-driven inventory click spam)
- Automatic decay of violation levels (no permanent "punishment")
- Configurable thresholds in config.yml
- Configurable plugin display name (settings.plugin-name in config.yml) - used
  in log messages, chat alerts, kick/ban messages and commands, no rebuild needed
- Admin command: /ac reload | /ac status <player>
- Built-in ban system: /ban, /tempban, /kick, /unban (persisted in bans.yml,
  banned players are rejected on login)
- Permissions: simpleac.admin, simpleac.bypass, simpleac.alerts,
  simpleac.ban, simpleac.tempban, simpleac.kick

Note on effectiveness:
This plugin covers the most common, simple cheats. Against modern,
well-hidden cheat clients, dedicated solutions like Grim, Vulcan or
NoCheatPlus (sometimes combined) offer better protection, since they
use significantly more checks and packet analysis.
