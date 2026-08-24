# What The Hell: Consume

A **Fabric 1.21.1** server-authoritative consumption mod. Press **G** while looking at a block, dropped stack, or nearby entity. The client only sends an intent packet: range, target selection, cooldown, hardness, protection, permissions, damage, drops, and removal are checked by the server.

## Build and run

Requires JDK 21 and Gradle 8.10.2. This repository deliberately contains no binary files; the text-only `./gradlew` launcher delegates to the installed Gradle 8.10.2. Run `./gradlew build` to build a jar in `build/libs`, or `./gradlew runClient` / `./gradlew runServer` for development. Install Fabric Loader 0.16.10+ and Fabric API 0.116.0+1.21.1 on both client and server; the server remains authoritative and clients need the mod for the keybind.

## Configuration and datapacks

Rules are JSON files in `data/whatthehell/consume_rules/{blocks,entities,items}`. Each has an `id`, `nutrition`, `saturation`, `cooldown_ticks`, optional status `effect`, `effect_ticks`, `effect_amplifier`, and `dangerous`; `rarity` is retained for UI/datapack tooling. Add datapack files in the same directories to override IDs. `data/whatthehell/tags/entity_types/consume_protected.json` is the protected blacklist tag. Operators bypass build permissions; survival players need normal world-modification permission. Large living targets (over 30 health) require sneaking to confirm.

Lava grants temporary fire resistance but is dangerous, End Stone grants night vision, and passive mobs grant regeneration. Block breaking uses standard loot/drop logic. This project pins Minecraft 1.21.1 because Minecraft/Fabric APIs are not generally cross-version binary compatible.
