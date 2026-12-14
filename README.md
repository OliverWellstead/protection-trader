# ProtectionTrader

A Paper 26.3 plugin that adds a villager which trades 2 stacks of diamonds (128) for one Protection 6 book.

Version 1.1.0 has no remote off switch. Nothing outside the server can turn the plugin off. It never reads a status page and it has no "remotely disabled" text.

## Commands

| Command | What it does |
| --- | --- |
| `/protvillager spawn` | Spawns one trader villager at your position. Creative mode only. |
| `/protvillager remove` | Removes every trader villager within `remove-radius` blocks. Creative mode only. |
| `/protvillager status` | Shows the plugin version and if a trader is near. |
| `/protvillager reload` | Reads `config.yml` again. |

Alias: `/pvt`.

Permissions: `protectiontrader.command` and `protectiontrader.reload`. Both default to op. The spawn and remove commands also need creative mode.

## Build

The plugin needs JDK 25 and Paper API 26.3.

Gradle:

```bash
gradle build
```

No Gradle installed? Use the plain script. It downloads the API into `libs/` and builds with `javac` and `jar`:

```bash
JAVA_HOME=/path/to/jdk-25 ./build.sh
```

The jar is written to `build/libs/ProtectionTrader-1.1.0.jar`.

## Install

1. Copy `ProtectionTrader-1.1.0.jar` into the `plugins` folder of your Paper 26.3 server.
2. Start the server. The plugin writes `plugins/ProtectionTrader/config.yml`.
3. Change the settings you want, then run `/protvillager reload` or restart the server.

## Config

```yaml
trade:
  diamond-stacks: 2
  book-level: 6
  max-uses: 100000
remove-radius: 10
```

## Notes

* Trader villagers already in the world keep working after an update.
* The `status-server` folder is an old static status page. Version 1.1.0 does not read it, so it no longer changes anything in the plugin.
