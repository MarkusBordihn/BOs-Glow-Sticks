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

import java.io.IOException;
import java.net.Socket;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;

public class GuestClientTest extends ClientTest {

  private static final String HOST_ADDRESS = "127.0.0.1:" + PORT;

  public GuestClientTest() {
    this.waitForMenu();
    this.waitFor("Host is ready", GuestClientTest::isHostReady);
    this.run("Join host", this::joinHost);
    this.waitForWorld();
    this.waitFor("Armor stands are visible", () -> this.getArmorStand(TWO_STICKS_POS) != null);
    this.check("One glow stick dances", () -> this.isDancing(ONE_STICK_POS));
    this.check("Two glow sticks dance", () -> this.isDancing(TWO_STICKS_POS));
    this.check("No glow stick does not dance", () -> !this.isDancing(NO_STICK_POS));
    this.waitTicks(60);
    this.screenshotAtSwingTick("guest_01_dance_a", 6);
    this.screenshotAtSwingTick("guest_02_dance_b", 16);
    this.run("Signal the host", () -> this.minecraft.options.keyShift.setDown(true));
    this.waitFor("The music stops", () -> !this.isDancing(TWO_STICKS_POS));
    this.screenshot("guest_03_music_stopped");
    this.finish();
  }

  private static boolean isHostReady() {
    try (Socket socket = new Socket("127.0.0.1", PORT)) {
      return socket.isConnected();
    } catch (IOException exception) {
      return false;
    }
  }

  private void joinHost() {
    ConnectScreen.startConnecting(
        new TitleScreen(),
        this.minecraft,
        ServerAddress.parseString(HOST_ADDRESS),
        new ServerData("Client Test", HOST_ADDRESS, ServerData.Type.OTHER),
        false,
        null);
  }
}
