# Changelog for Glow Sticks

All notable changes to this project will be documented in this file.

## Note

This change log includes the summarized changes.
For the full changelog, please go to the [GitHub History][history] instead.

### 7.8.0

- Fixed NeoForge showing `0.0NONE` instead of the version number of the mod.
- Fixed thrown and broken glow sticks returning with a full lifetime instead of the remaining one.
  Glow sticks with a different remaining lifetime do not stack.
- Added light to glow sticks held by armor stands, they now shine like placed ones.

### 7.7.0

- Fixed the game crashing on start.
- Fixed water disappearing when glow sticks under water are replaced or recolored.
- Changed the minimum Forge version to 67.0.8.
- Changed armor stands to take glow sticks one at a time.
- Added an armor stand easter egg: give it glow sticks and play a jukebox nearby.

### 7.6.0

- Fixed thrown and falling glow sticks turning flowing water into water source blocks.
- Fixed glow sticks staying redstone controlled after falling away from the redstone.
- Fixed used glow sticks no longer stacking with unused ones.
- Fixed the hand bobbing repeatedly while cracking a glow stick on Fabric.
- Fixed glow sticks thrown at mobs dropping one block off at negative coordinates.
- Fixed thrown glow sticks losing their facing when the world was reloaded mid-flight.
- Fixed permanent glow sticks not replacing grass and similar plants when placed on them.
- Fixed the config file claiming that `/reload` applies changes, a game restart is required.
- Changed thrown glow sticks to drop as an item instead of replacing torches, redstone or plants.
- Changed thrown glow sticks to respect adventure mode and spawn protection.
- Changed switching the variant of a placed permanent glow stick to no longer use up an item.
- Changed the short light behind thrown and falling glow sticks to no longer block building.
- Changed the version number to match the releases for the other Minecraft versions.
- Changed the mod to Minecraft 26.4.
- Improved the performance of redstone controlled glow stick chains.

### 7.5.1

- Fixed #10 by preventing a crash when the creative search indexes glow stick tooltips.

### 7.5.0

- Fixed #9 by using the stained glass from dye mods like Dye Depot for the new glow stick colors.
- Fixed the crafting advancements not triggering for the 16 new glow stick colors.
- Fixed falling glow sticks staying dark until they landed on the ground.
- Fixed throwing a glow stick doing nothing instead of spawning the thrown glow stick.
- Fixed broken glow sticks still dropping when destroyed by an explosion.
- Changed the mod to Minecraft 26.3.
- Changed "Get all glow sticks" to require all 32 colors instead of the first 16.
- Changed all glow stick recipes to accept glass, glass panes and glowstone dust from other mods.
  Modded stained glass is only accepted from mods that are listed by name, like Dye Depot.
- Changed already placed glow sticks to restart with a full lifetime after the update.
- Changed redstone control to always recharge glow sticks and freeze their lifetime.
- Removed `glowStickRedstoneFreezesLifetime` and `glowStickRedstoneRecharges`.
- Removed the Forge build until a Forge release for Minecraft 26.3 is available.
- Added 16 new glow stick colors, craftable from two different vanilla stained glass colors.
- Added a short fading light trail behind falling and thrown glow sticks.
- Improved the waypoint search performance while sneaking with a glow stick in hand.
- Improved the memory usage and loading times for worlds with many placed glow sticks.

### 7.4.0

- Fixed #7 by granting the crafting advancements only for actually crafted glow sticks.
- Fixed #8 by replacing the random despawn chance with an exact lifetime in seconds.
- Fixed glow sticks next to redstone components staying lit and immortal forever.
- Fixed placed glow sticks dropping nothing, floating in the air or being destroyed by throws.
- Fixed advancements and recipe book hints not unlocking for several glow stick actions.
- Changed `despawnTicks` to `glowStickLifetimeSeconds`, migrated on first start, default 36 minutes.
- Changed "Sharing is caring." from a challenge to a goal, so it no longer plays the challenge tune.
- Changed glow stick colors to runtime tinting of one shared texture set.
  Resource packs replacing single colored glow stick textures need to be updated.
- Added placing and picking up of normal glow sticks, both toggleable in the config.
- Added redstone recharging and evenly lit glow stick chains with a configurable size limit.
- Added the "Follow the light" advancement and an optional survival recipe for creative sticks.
- Added self-lit rendering, a flight animation and a particle trail for thrown glow sticks.

### 7.3.0

- Fixed #5 by adding vertical placeable creative glow sticks.
- Fixed #6 by adjusting the Japanese Name for "Glow Stick". Thanks a lot to `@looksky495`
  for the detailed explanation.
- Fixed temporary underwater light blocks to restore water correctly after expiring.
- Fixed waypoint particles for white glow sticks when no glow stick was held.
- Added config value validation for particle spawn rate and other glow stick settings.
- Improved tooltip texts and configuration handling for glow sticks.

### 7.2.0

- Refactored code for better readability and maintenance.
- Fixed #2 by adding distance requirement.
- Fixed onUseTick method to prevent crashes.
- Added japanese translation, thanks to `@PExPE3`.
- Added creative versions of the Glow Sticks which do not despawn.
- Added powered versions of the Glow Sticks which reactivate when powered by Redstone.
- Added additional 3 variants for normal and creative Glow Sticks.
- Removed `despawnEnabled` config entry and replaced it with `despawnTicks=0` configuration option.

### 7.1.0

- Added basic particle effects for the Glow Sticks.
- Added waypoint feature which shows a waypoint to the player when holding a Glow Stick and
  sneaking.
- Added a new configuration option.

### 7.0.0

- First release of reworked Glow Sticks mods for Fabric, Forge and NeoForge.
- General Code optimizations and improvements.

[history]: https://github.com/MarkusBordihn/BOs-Glow-Sticks/commits/26.4
