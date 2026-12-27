# GOD MENU 1.21.1 (Fabric)

A client-side Fabric mod project for **Minecraft Java 1.21.1**. It is gated to integrated singleplayer and opens with **Right Shift**.

## Build
1. Install Java 21.
2. Install the Fabric Loom-compatible Gradle environment (or open this folder in IntelliJ IDEA).
3. Run `gradle build`.
4. Put `build/libs/god-menu-1.0.0.jar` in your `.minecraft/mods` folder alongside Fabric API for 1.21.1.

## Notes
- This is source code, not a prebuilt/tested JAR.
- Commands are issued to the integrated singleplayer command handler. Enable cheats / allow commands in the world for command-backed powers.
- Some powers are approximations or starter implementations: Tree Miner gives a diamond axe; Evil Veinminer grants Haste; Super Arrow supplies arrows; Knockback 1000 is represented by a high Jump Boost effect. They are not custom block-breaking/projectile physics implementations yet.
- Chunk Nuke clears the current chunk only from Y=-64 through Y=0 to keep the operation bounded.
- Item Menu browses registered items, supports text search, and splits large requested quantities into legal stack sizes. The UI caps requests at 100,000.
- The OP kit is delivered through separate give commands. Minecraft inventory capacity means excess kit items may drop if the inventory is full.
- “Player Selector” cycles players present in the local world. In ordinary singleplayer this is normally just you; it does not target remote multiplayer users.
- GOD MODE is implemented as high Resistance, not true invulnerability.
- The menu has five powers per page and five pages.

## Key
Right Shift = open / close menu.
