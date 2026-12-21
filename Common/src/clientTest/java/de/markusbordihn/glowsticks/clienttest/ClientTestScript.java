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

import de.markusbordihn.glowsticks.entity.decoration.ArmorStandDance;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.BooleanSupplier;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class ClientTestScript {

  protected static final Logger log = LogManager.getLogger("Glow Sticks Client Test");

  private static final int STEP_TIMEOUT_TICKS = 2400;
  private static final int CHECK_TIMEOUT_TICKS = 100;

  protected final Minecraft minecraft = Minecraft.getInstance();

  private final Deque<Step> steps = new ArrayDeque<>();
  private int ticksInStep;

  protected void waitFor(String name, BooleanSupplier condition) {
    this.steps.add(new Step(name, condition, () -> {}, STEP_TIMEOUT_TICKS));
  }

  protected void check(String name, BooleanSupplier condition) {
    this.steps.add(new Step(name, condition, () -> log.info("OK: {}", name), CHECK_TIMEOUT_TICKS));
  }

  protected void run(String name, Runnable action) {
    this.steps.add(new Step(name, () -> true, action, STEP_TIMEOUT_TICKS));
  }

  protected void waitTicks(int ticks) {
    this.waitFor("Wait " + ticks + " ticks", () -> this.ticksInStep >= ticks);
  }

  protected void screenshot(String name) {
    this.run("Screenshot " + name, () -> this.takeScreenshot(name));
  }

  protected void screenshotAtSwingTick(String name, int swingTick) {
    this.waitFor(
        "Swing tick " + swingTick,
        () -> this.minecraft.level.getGameTime() % ArmorStandDance.SWING_TICKS == swingTick);
    this.screenshot(name);
  }

  protected void click(String name, KeyMapping keyMapping) {
    this.run(name, () -> KeyMapping.click(keyMapping.getDefaultKey()));
    this.waitTicks(10);
  }

  protected void finish() {
    this.waitTicks(20);
    this.run(
        "Finish",
        () -> {
          log.info("CLIENT TEST PASSED");
          this.minecraft.stop();
        });
  }

  public void tick() {
    Step step = this.steps.peek();
    if (step == null) {
      return;
    }

    this.ticksInStep++;
    if (step.condition().getAsBoolean()) {
      // Loading a world ticks the client again from within the action.
      this.steps.remove();
      this.ticksInStep = 0;
      step.action().run();
    } else if (this.ticksInStep > step.timeoutTicks()) {
      log.error("CLIENT TEST FAILED: {}", step.name());
      this.takeScreenshot("failed");
      this.steps.clear();
      this.waitTicks(20);
      this.run("Abort", () -> Runtime.getRuntime().halt(1));
    }
  }

  private void takeScreenshot(String name) {
    Screenshot.grab(
        this.minecraft.gameDirectory,
        name + ".png",
        this.minecraft.gameRenderer.mainRenderTarget(),
        1,
        message -> log.info("{}", message.getString()));
  }

  private record Step(
      String name, BooleanSupplier condition, Runnable action, int timeoutTicks) {}
}
