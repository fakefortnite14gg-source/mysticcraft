# MysticCraftkitsystem

A production-ready Paper plugin for Minecraft **1.21.11** that implements an
admin-controlled kit system. Admins define exactly what a kit contains;
players may only **sort** the position of the normal items inside their
personal copy of that kit — they can never add, remove, duplicate, or
otherwise alter its contents. Armor and offhand are always fully locked.

## Features

- Admin-defined kit templates with full item data preservation (enchantments,
  lore, custom names, attribute modifiers, potion data, custom model data,
  and any other item meta).
- Players can only rearrange the position of their kit's normal items inside
  a dedicated, protected editor GUI — never add, remove, or duplicate items.
- Armor and offhand are completely locked and cannot be changed by players.
- A dedicated "Kit Editor" GUI blocks every known dupe/exploit vector:
  shift-click, hotbar number-key swaps, double-click, dragging, dropping,
  offhand-swap key, and any interaction with the player's real inventory
  while the editor is open.
- Full SQLite persistence: kits, per-player personal kits, the active
  default/promotion kit, and cooldowns all survive server restarts.
- `/kitresetall` resets **every** stored personal kit — including offline
  players — because it operates directly on the database instead of only
  iterating over currently connected players.
- Asynchronous database writes, in-memory caching, and safe shutdown saving
  to keep the plugin performant.
- Full tab-completion for all admin commands.
- Every player-facing message, GUI title, button, and error is in English,
  fully configurable via `config.yml` (MiniMessage formatting supported,
  including gradients).

## Commands

| Command | Permission | Description |
|---|---|---|
| `/kit` | `mysticcraftkitsystem.kit` | Receive your personal kit (creates one from the default/promotion kit on first use). |
| `/kitedit` | `mysticcraftkitsystem.kit` | Open the Kit Editor GUI to sort the position of your existing kit items. |
| `/kitsetmein` | `mysticcraftkitsystem.admin` | Save your current inventory as the ad-hoc personal kit template. |
| `/kitcreate <name>` | `mysticcraftkitsystem.admin` | Create a new named kit from your current inventory. |
| `/kitdelete <name> [confirm]` | `mysticcraftkitsystem.admin` | Delete a named kit. |
| `/kitsetpromischen <name>` | `mysticcraftkitsystem.admin` | Set a named kit as the active promotion/default kit. |
| `/kitlist [page]` | `mysticcraftkitsystem.admin` | List all named kits, their item counts, and whether each is the default kit. |
| `/kitresetall [confirm]` | `mysticcraftkitsystem.admin` | Reset **all** personal player kits, online and offline. |

## Permissions

- `mysticcraftkitsystem.kit` (default: `true`) — `/kit`, `/kitedit`
- `mysticcraftkitsystem.admin` (default: `op`) — all administrative commands

## How the kit system works

1. An admin builds an inventory loadout in survival/creative and runs
   `/kitcreate starter` to save it as a named kit template, or `/kitsetmein`
   to save it directly as the ad-hoc personal template.
2. An admin optionally runs `/kitsetpromischen starter` to make a named kit
   the active default/promotion kit given to new players.
3. A player runs `/kit`. If they don't have a personal kit yet, one is
   created from the active default/promotion kit and given to them
   (overwriting their current main inventory, hotbar, armor and offhand,
   similar to typical kit-pvp style plugins). A configurable cooldown
   applies between uses.
4. A player runs `/kitedit` to open the **Kit Editor** GUI, which shows
   their personal kit's normal items in a sortable grid plus a locked
   armor row and a locked offhand slot. They may freely rearrange the
   normal items with plain clicks; every other interaction (shift-click,
   number keys, double-click, dragging, dropping, offhand-swap, and any
   click into their real inventory) is blocked. Clicking **Save** persists
   the new order (used the next time `/kit` is run); clicking **Cancel** —
   or simply closing the GUI — discards the changes.

## Installation

1. Build the plugin (see below) or download the compiled jar.
2. Drop `MysticCraftkitsystem.jar` into your server's `plugins/` folder.
3. Start (or restart) your Paper 1.21.11 server.
4. Edit `plugins/MysticCraftkitsystem/config.yml` to taste, then
   `/reload confirm` or restart to apply changes.

## Configuration

See `config.yml` for the full list of options:

- `kit.cooldown-seconds` — seconds between uses of `/kit` (`0` disables it).
- `kit.require-confirmation-for-reset-all` — require `/kitresetall confirm`.
- `kit.require-confirmation-for-delete` — require `/kitdelete <name> confirm`.
- `kit.default-kit` — internal storage of the active promotion/default kit
  name; managed automatically by `/kitsetpromischen`, no need to edit by hand.
- `storage.file` — SQLite database file name.
- `messages.*` — every player-facing message, in MiniMessage format.

## Database

The plugin uses **SQLite**, stored at:

```
plugins/MysticCraftkitsystem/data.db
```

Tables:

- `kits` — named kit templates (items, armor, offhand, created timestamp).
- `settings` — plugin-wide settings, including the active default kit name.
- `player_kits` — each player's personal kit, keyed by UUID, so offline
  players are always included.
- `cooldowns` — last-used timestamp per player UUID.

The database and all tables are created automatically on first startup.
Item data is serialized with Bukkit's native `ItemStack` serialization,
which preserves all item data (enchantments, lore, custom names, attribute
modifiers, potion data, custom model data, etc.).

## Build instructions

Requires JDK 21 and Gradle (a wrapper is not included; use a local Gradle
installation of version 8.x or newer).

```bash
gradle shadowJar
```

The compiled jar will be at `build/libs/MysticCraftkitsystem.jar`.

## Paper 1.21.11 installation

This plugin targets the Paper 1.21.11 API (`api-version: '1.21'`). It has
no dependency on any other plugin. Simply place the built jar into your
Paper server's `plugins/` folder as described above.

## Troubleshooting

- **The plugin fails to enable / logs a database error**: ensure the
  server process has write permission to the `plugins/MysticCraftkitsystem/`
  folder.
- **`/kit` says "You do not have a personal kit yet."**: no default/promotion
  kit has been configured yet. An admin must run `/kitcreate <name>` followed
  by `/kitsetpromischen <name>`, or `/kitsetmein`, before players can receive
  a kit.
- **A named kit can't be deleted while it's the default kit**: this is
  allowed — deleting the current default kit automatically clears the
  default kit setting so no dangling reference remains.
- **Messages render with literal tags instead of colors**: verify your
  `config.yml` messages use valid MiniMessage syntax (e.g. `<red>...</red>`,
  `<gradient:#RRGGBB:#RRGGBB>...</gradient>`).
