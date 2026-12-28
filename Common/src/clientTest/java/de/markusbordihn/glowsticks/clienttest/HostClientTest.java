/*
 * Copyright 2021 Markus Bordihn
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy of this software and
 * associated documentation files (the "Software"), to deal in the Software without restriction,
 * including without limitation the rights to use, copy, modify, merge, publish, distribute,
 * sublicense, and/or sell copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all copies or
 * substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT
 * NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
 * NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM,
 * DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */

package de.markusbordihn.glowsticks.clienttest;

import de.markusbordihn.glowsticks.entity.decoration.ArmorStandGlowSticks;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.lighting.LightEngine;

public class HostClientTest extends ClientTest {

  private static final String WORLD_NAME = "client_test";
  private static final String JUKEBOX_POS = "2 -60 -3";
  private static final BlockPos WATER_STICK_POS = new BlockPos(15, -62, 0);
  private static final String WHITE_GLOW_STICK = "glow_sticks:glow_stick_white";
  private static final String RED_GLOW_STICK = "glow_sticks:glow_stick_red";
  private static final String PERMANENT_LIME_GLOW_STICK = "glow_sticks:creative_glow_stick_lime";
  private static final String PERMANENT_BLUE_GLOW_STICK = "glow_sticks:creative_glow_stick_blue";

  public HostClientTest() {
    this.waitForMenu();
    this.run("Create world", this::createWorld);
    this.waitForWorld();
    this.buildScene();
    this.giveGlowSticks();
    this.lightUpDarkRoom();
    this.dance();
    if (Boolean.getBoolean("glowSticks.clientTest.waitForGuest")) {
      this.danceForGuest();
    }
    this.stopMusic();
    this.returnAndDropGlowSticks();
    this.replaceGlowStickUnderWater();
    this.finish();
  }

  private void buildScene() {
    this.command("gamerule advance_time false");
    this.command("gamerule advance_weather false");
    this.command("time set noon");
    this.command("setblock " + JUKEBOX_POS + " minecraft:jukebox");
    this.command("summon minecraft:armor_stand 0.5 -60 0.5");
    this.command("summon minecraft:armor_stand 2.5 -60 0.5");
    this.command("summon minecraft:armor_stand 4.5 -60 0.5");
    this.command("fill 13 -63 -2 17 -61 2 minecraft:smooth_stone");
    this.command("fill 14 -62 -1 16 -61 1 minecraft:water");
    this.command(
        "setblock "
            + toCommandPosition(WATER_STICK_POS)
            + " "
            + WHITE_GLOW_STICK
            + "[waterlogged=true]");
    this.teleport(FRONT_VIEW);
    this.waitTicks(60);
    this.check("Armor stands are visible", () -> this.getArmorStand(TWO_STICKS_POS) != null);
    this.screenshot("01_armor_stands_without_glow_sticks");
  }

  private void giveGlowSticks() {
    this.teleport("2.5 -60 2.8 180 20");
    this.holdItem(WHITE_GLOW_STICK, 2);
    this.click("Give a glow stick", this.minecraft.options.keyUse);
    this.check("One glow stick is held", () -> this.holds(ONE_STICK_POS, WHITE_GLOW_STICK, ""));
    this.check("One glow stick is used up", () -> this.isPlayerHolding(WHITE_GLOW_STICK, 1));

    this.teleport("4.5 -60 3.5 180 0");
    this.click("Give the first glow stick", this.minecraft.options.keyUse);
    this.holdItem(RED_GLOW_STICK, 1);
    this.run(
        "Show the HUD",
        () -> {
          this.minecraft.gui.hud.getChat().clearMessages(false);
          this.setHudHidden(false);
        });
    this.run(
        "Give the second glow stick",
        () -> KeyMapping.click(this.minecraft.options.keyUse.getDefaultKey()));
    this.waitTicks(2);
    this.check(
        "The music hint is shown",
        () ->
            Component.translatable(ArmorStandGlowSticks.NEEDS_MUSIC_MESSAGE)
                .equals(this.getOverlayMessage()));
    this.screenshot("02_note_and_music_hint");
    this.run("Hide the HUD", () -> this.setHudHidden(true));
    this.check(
        "Two glow sticks are held",
        () -> this.holds(TWO_STICKS_POS, WHITE_GLOW_STICK, RED_GLOW_STICK));
    this.check("All glow sticks are used up", () -> this.isPlayerHolding("", 0));

    this.teleport(FRONT_VIEW);
    this.screenshot("03_armor_stands_with_glow_sticks");
    this.teleport(SIDE_VIEW);
    this.screenshot("04_armor_stands_with_glow_sticks_side");
  }

  private void lightUpDarkRoom() {
    this.command("fill -3 -61 -5 10 -55 7 minecraft:smooth_stone outline");
    this.waitTicks(40);
    this.check(
        "Glow sticks light up the armor stand",
        () ->
            this.minecraft.level.getBrightness(LightLayer.BLOCK, TWO_STICKS_POS.above())
                == LightEngine.MAX_LEVEL);
    this.teleport(FRONT_VIEW);
    this.screenshot("04_dark_room_front");
    this.teleport(SIDE_VIEW);
    this.screenshot("04_dark_room_side");
    this.command("fill -3 -60 -5 10 -55 7 minecraft:air replace minecraft:smooth_stone");
    this.command("fill -3 -61 -5 10 -61 7 minecraft:grass_block");
  }

  private void dance() {
    this.playMusic();
    this.check("One glow stick dances", () -> this.isDancing(ONE_STICK_POS));
    this.check("Two glow sticks dance", () -> this.isDancing(TWO_STICKS_POS));
    this.check("No glow stick does not dance", () -> !this.isDancing(NO_STICK_POS));
    this.teleport(FRONT_VIEW);
    this.screenshotAtSwingTick("05_dance_front_a", 6);
    this.screenshotAtSwingTick("06_dance_front_b", 16);
    this.teleport(SIDE_VIEW);
    this.screenshotAtSwingTick("07_dance_side_a", 6);
    this.screenshotAtSwingTick("08_dance_side_b", 16);
  }

  private void danceForGuest() {
    this.run(
        "Open to network",
        () -> {
          IntegratedServer server = this.minecraft.getSingleplayerServer();
          server.setUsesAuthentication(false);
          server.publishServer(MinecraftServer.MultiplayerScope.LAN, null, false, PORT);
        });
    this.waitFor("Guest joins", () -> this.minecraft.level.players().size() == 2);
    this.command("tp guest_player " + FRONT_VIEW);
    this.waitFor("Guest has seen the dance", this::isGuestSneaking);
  }

  private boolean isGuestSneaking() {
    return this.minecraft.level.players().stream()
        .anyMatch(player -> player != this.minecraft.player && player.isShiftKeyDown());
  }

  private void stopMusic() {
    this.teleport("2.5 -60 -5.2 0 30");
    this.holdItem("minecraft:air", 1);
    this.click("Eject the music disc", this.minecraft.options.keyUse);
    this.check("Ejecting the disc stops the dance", () -> !this.isDancing(TWO_STICKS_POS));
    this.check("All armor stands stopped", () -> !this.isDancing(ONE_STICK_POS));
    this.teleport(SIDE_VIEW);
    this.screenshot("09_music_stopped_side");
    this.teleport(FRONT_VIEW);
    this.screenshot("10_music_stopped_front");

    this.playMusic();
    this.check("The dance starts again", () -> this.isDancing(TWO_STICKS_POS));
    this.command("setblock " + JUKEBOX_POS + " minecraft:air destroy");
    this.check("Breaking the jukebox stops the dance", () -> !this.isDancing(TWO_STICKS_POS));
  }

  private void returnAndDropGlowSticks() {
    this.holdItem("minecraft:air", 1);
    this.teleport("2.5 -60 2.8 180 20");
    this.run("Sneak", () -> this.minecraft.options.keyShift.setDown(true));
    this.waitTicks(5);
    this.click("Take the glow stick back", this.minecraft.options.keyUse);
    this.run("Stand up", () -> this.minecraft.options.keyShift.setDown(false));
    this.check("The glow stick is returned", () -> this.isPlayerHolding(WHITE_GLOW_STICK, 1));
    this.check("The armor stand is empty", () -> this.holds(ONE_STICK_POS, "", ""));
    this.check("The added arms are gone", () -> !this.getArmorStand(ONE_STICK_POS).showArms());

    this.holdItem("minecraft:air", 1);
    this.command("kill @e[type=minecraft:item]");
    this.teleport("4.5 -60 3.2 180 15");
    this.breakArmorStand();
    this.check("One white glow stick drops", () -> this.countDroppedItems(WHITE_GLOW_STICK) == 1);
    this.check("One red glow stick drops", () -> this.countDroppedItems(RED_GLOW_STICK) == 1);
    this.teleport(FRONT_VIEW);
    this.screenshot("11_armor_stand_broken");
  }

  private void breakArmorStand() {
    for (int hit = 0; hit < 2; hit++) {
      this.run(
          "Break the armor stand",
          () ->
              KeyMapping.click(this.minecraft.options.keyAttack.getDefaultKey()));
      this.waitTicks(2);
    }
    this.check("The armor stand is broken", () -> this.getArmorStand(TWO_STICKS_POS) == null);
  }

  private void replaceGlowStickUnderWater() {
    this.teleport("15.5 -60 2.2 180 60");
    this.waitTicks(40);
    this.screenshot("12_glow_stick_under_water");
    this.holdItem(PERMANENT_LIME_GLOW_STICK, 1);
    this.click("Replace the glow stick", this.minecraft.options.keyUse);
    this.check(
        "The replaced glow stick keeps the water",
        () -> this.isWaterloggedBlock(WATER_STICK_POS, PERMANENT_LIME_GLOW_STICK));
    this.screenshot("13_glow_stick_replaced_under_water");
    this.holdItem(PERMANENT_BLUE_GLOW_STICK, 1);
    this.click("Recolor the glow stick", this.minecraft.options.keyUse);
    this.check(
        "The recolored glow stick keeps the water",
        () -> this.isWaterloggedBlock(WATER_STICK_POS, PERMANENT_BLUE_GLOW_STICK));
    this.screenshot("14_glow_stick_recolored_under_water");
  }

  private void playMusic() {
    this.command(
        "item replace block " + JUKEBOX_POS + " container.0 with minecraft:music_disc_cat");
  }

  private void holdItem(String item, int count) {
    this.run(
        "Hold " + item,
        () ->
            this.executeCommand(
                "item replace entity "
                    + this.minecraft.player.getScoreboardName()
                    + " weapon.mainhand with "
                    + item
                    + " "
                    + count));
    this.waitTicks(5);
  }

  private void teleport(String position) {
    this.run(
        "Teleport to " + position,
        () ->
            this.executeCommand(
                "tp " + this.minecraft.player.getScoreboardName() + " " + position));
    this.waitTicks(10);
  }

  private void command(String command) {
    this.run(command, () -> this.executeCommand(command));
    this.waitTicks(2);
  }

  private void executeCommand(String command) {
    IntegratedServer server = this.minecraft.getSingleplayerServer();
    server.execute(
        () ->
            server
                .getCommands()
                .performPrefixedCommand(server.createCommandSourceStack(), command));
  }

  private static String toCommandPosition(BlockPos blockPos) {
    return blockPos.getX() + " " + blockPos.getY() + " " + blockPos.getZ();
  }

  private void createWorld() {
    this.deleteWorld();
    this.minecraft
        .createWorldOpenFlows()
        .createFreshLevel(
            WORLD_NAME,
            new LevelSettings(
                WORLD_NAME,
                GameType.SURVIVAL,
                new LevelSettings.DifficultySettings(Difficulty.PEACEFUL, false, false),
                true,
                WorldDataConfiguration.DEFAULT),
            new WorldOptions(0L, false, false),
            registries ->
                registries
                    .lookupOrThrow(Registries.WORLD_PRESET)
                    .getOrThrow(WorldPresets.FLAT)
                    .value()
                    .createWorldDimensions(),
            this.minecraft.gui.screen());
  }

  private void deleteWorld() {
    Path worldPath = this.getWorldPath(WORLD_NAME);
    if (!Files.exists(worldPath)) {
      return;
    }

    try (Stream<Path> paths = Files.walk(worldPath)) {
      for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
        Files.delete(path);
      }
    } catch (IOException exception) {
      throw new UncheckedIOException(exception);
    }
  }
}
