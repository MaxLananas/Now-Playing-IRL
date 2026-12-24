package com.nowplayingirl.gametest;

import com.nowplayingirl.client.config.ConfigScreen;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Drives a real client in CI to capture README screenshots:
 * playing widget -> paused widget (via the fake MPRIS player flag file) -> config screen.
 * Run with: ./gradlew runClientGameTest -Pshots
 */
@SuppressWarnings("UnstableApiUsage")
public class ShotsTest implements FabricClientGameTest {

    @Override
    public void runTest(ClientGameTestContext context) {
        try {
            try (var singleplayer = context.worldBuilder().create()) {
                singleplayer.getConnection().waitForChunksRender();
                // Let the mod's polling (1s) pick up the fake MPRIS player + fade the widget in.
                context.waitTicks(160);
                context.takeScreenshot("01-playing");

                // Ask the fake player to pause (it watches this flag file), then wait for the poll.
                Files.createDirectories(Path.of("/tmp"));
                Files.writeString(Path.of("/tmp/ppm_pause"), "1");
                context.waitTicks(180);
                context.takeScreenshot("02-paused");

                context.<Void>computeOnClient(client -> {
                    client.setScreen(new ConfigScreen(client.currentScreen));
                    return null;
                });
                context.waitTicks(80);
                context.takeScreenshot("03-config");
            }
        } catch (Exception e) {
            throw new RuntimeException("Screenshot gametest failed", e);
        }
    }
}
