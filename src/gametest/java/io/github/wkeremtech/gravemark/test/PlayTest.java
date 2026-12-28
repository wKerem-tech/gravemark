package io.github.wkeremtech.gravemark.test;

import io.github.wkeremtech.gravemark.Grave;
import io.github.wkeremtech.gravemark.Gravemark;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screens.DeathScreen;

public final class PlayTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        // The test machine has no graphics card: draw little until the world is there, or nothing is left to make it.
        context.runOnClient(mc -> {
            mc.options.menuBackgroundBlurriness().set(0);
            mc.options.framerateLimit().set(10);
            mc.options.renderDistance().set(5);
            mc.options.simulationDistance().set(5);
        });
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            context.runOnClient(mc -> {
                mc.options.menuBackgroundBlurriness().set(5);
                mc.options.framerateLimit().set(60);
            });
            world.getClientWorld().waitForChunksRender();
            world.getServer().runCommand("give @p diamond 5");
            world.getServer().runCommand("tp @p 40 ~ 40");
            context.waitTicks(60);
            die(context, world);
            context.waitTicks(60);
            check(context.computeOnClient(mc -> Gravemark.here().size()) == 1, "the death is remembered");
            check(context.computeOnClient(mc -> Gravemark.followed() != null), "the arrow is on");
            check(context.computeOnClient(mc -> Gravemark.followed().ticksLeft) < Grave.ITEM_LIFE, "the clock runs");
            context.takeScreenshot("hud");
            context.getInput().pressKey(Gravemark.open);
            context.waitTicks(5);
            context.takeScreenshot("list");
            context.setScreen(() -> null);

            Grave grave = context.computeOnClient(mc -> Gravemark.followed());
            world.getServer().runCommand("tp @p " + grave.coordinates());
            context.waitTicks(20);
            check(context.computeOnClient(mc -> Gravemark.followed() == null), "arriving switches the arrow off");
            context.takeScreenshot("reached");

            world.getServer().runCommand("gamerule keep_inventory true");
            world.getServer().runCommand("give @p emerald 3");
            context.waitTicks(50);
            die(context, world);
            context.waitTicks(60);
            check(context.computeOnClient(mc -> Gravemark.here().size()) == 2, "the second death is remembered");
            check(context.computeOnClient(mc -> Gravemark.followed() == null), "nothing to fetch after keeping the inventory");
        }
    }

    private static void die(ClientGameTestContext context, TestSingleplayerContext world) {
        world.getServer().runCommand("kill @p");
        context.waitForScreen(DeathScreen.class);
        context.waitTicks(30);
        context.runOnClient(mc -> mc.player.respawn());
        context.waitFor(mc -> mc.player != null && !mc.player.isDeadOrDying());
        context.setScreen(() -> null);
    }

    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError("Failed: " + what);
        System.out.println("PLAYTEST ok: " + what);
    }
}
