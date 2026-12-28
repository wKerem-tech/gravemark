package io.github.wkeremtech.gravemark;

import com.google.gson.reflect.TypeToken;
import io.github.wkeremtech.gravemark.mixin.DeathScreenAccessor;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class Gravemark implements ClientModInitializer {
    public static final String ID = "gravemark";
    private static final int KEEP = 20;
    private static final Type TYPE = new TypeToken<Map<String, List<Grave>>>() { }.getType();

    public static KeyMapping open;
    private static Map<String, List<Grave>> all = new HashMap<>();
    private static boolean wasDead;
    private static int itemsBefore;
    private static int aliveTicks;

    @Override
    public void onInitializeClient() {
        all = Store.load(Places.config("deaths.json"), TYPE, HashMap::new);
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(ID, "main"));
        open = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.gravemark.open", GLFW.GLFW_KEY_J, category));
        ClientTickEvents.END_CLIENT_TICK.register(Gravemark::tick);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> save());
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> save());
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(ID, "compass"), Gravemark::draw);
    }

    /** Newest first. */
    public static List<Grave> here() {
        return all.computeIfAbsent(Places.world(), k -> new ArrayList<>());
    }

    /** The death the arrow points at, or null. */
    public static Grave followed() {
        for (Grave grave : here()) if (!grave.closed) return grave;
        return null;
    }

    /** Follows one death, or none for null. */
    public static void follow(Grave chosen) {
        for (Grave grave : here()) grave.closed = grave != chosen;
        save();
    }

    public static void save() {
        all.values().removeIf(List::isEmpty);
        Store.save(Places.config("deaths.json"), all);
    }

    private static void tick(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) {
            wasDead = false;
            aliveTicks = 0;
            return;
        }
        while (open.consumeClick()) mc.setScreen(new DeathList(mc.screen));

        boolean dead = player.isDeadOrDying();
        if (dead && !wasDead) died(mc, player);
        if (dead) {
            aliveTicks = 0;
            readCause(mc);
        }
        wasDead = dead;
        if (mc.isPaused()) return;

        String dimension = Places.dimension();
        for (Grave grave : here()) {
            grave.age(dimension, player.getX(), player.getZ(), mc.level.getServerSimulationDistance());
        }
        if (dead) return;

        Grave grave = followed();
        // The server needs a moment to send the inventory after respawning.
        if (++aliveTicks == 40 && grave != null && itemsBefore > 0 && items(player) == itemsBefore) {
            grave.closed = true;
            save();
            return;
        }
        if (aliveTicks < 40) {
            return;
        }
        itemsBefore = items(player);
        if (grave != null && dimension.equals(grave.dimension)
                && grave.distance(player.getX(), player.getY(), player.getZ()) < 3) {
            grave.closed = true;
            save();
            player.displayClientMessage(Component.translatable("gravemark.reached"), true);
        }
    }

    private static void readCause(Minecraft mc) {
        if (here().isEmpty() || !here().getFirst().cause.isEmpty()) return;
        if (mc.screen instanceof DeathScreenAccessor screen && screen.gravemark$cause() != null) {
            here().getFirst().cause = screen.gravemark$cause().getString();
            save();
        }
    }

    private static void died(Minecraft mc, LocalPlayer player) {
        Grave grave = new Grave();
        grave.dimension = Places.dimension();
        grave.x = player.getBlockX();
        grave.y = player.getBlockY();
        grave.z = player.getBlockZ();
        grave.when = System.currentTimeMillis();
        grave.inVoid = player.getY() < mc.level.getMinY();
        // Right after joining the inventory may not have arrived yet, so it is not known what was lost.
        if (aliveTicks < 40) itemsBefore = -1;
        grave.closed = itemsBefore == 0;
        List<Grave> list = here();
        for (Grave old : list) old.closed = true;
        list.addFirst(grave);
        while (list.size() > KEEP) list.removeLast();
        save();
    }

    private static int items(LocalPlayer player) {
        int count = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) count += player.getInventory().getItem(i).getCount();
        return count;
    }

    /** "The Nether" from "minecraft:the_nether". */
    static String dimensionName(String id) {
        StringBuilder out = new StringBuilder();
        for (String word : id.substring(id.indexOf(':') + 1).split("[_/]")) {
            if (word.isEmpty()) continue;
            if (!out.isEmpty()) out.append(' ');
            out.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return out.toString();
    }

    static Component status(Grave grave) {
        if (grave.inVoid) return Component.translatable("gravemark.void");
        if (grave.ticksLeft <= 0) return Component.translatable("gravemark.gone");
        return Component.translatable("gravemark.left", grave.clock());
    }

    private static void draw(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || mc.player.isDeadOrDying()) return;
        Grave grave = followed();
        if (grave == null) return;

        Component where;
        if (grave.dimension.equals(Places.dimension())) {
            double distance = grave.distance(mc.player.getX(), mc.player.getY(), mc.player.getZ());
            where = Component.literal(grave.arrow(mc.player.getX(), mc.player.getZ(), mc.player.getYRot())
                    + " " + Math.round(distance) + " m");
        } else {
            where = Component.translatable("gravemark.other", dimensionName(grave.dimension));
        }
        Component status = status(grave);
        boolean lost = grave.inVoid || grave.ticksLeft <= 0;
        int color = lost ? 0xFFA0A0A0 : grave.ticksLeft < 1200 ? 0xFFFF6A5A : 0xFFFFE08A;
        int width = Math.max(mc.font.width(where), mc.font.width(status)) + 12;
        int x = (g.guiWidth() - width) / 2;
        int y = mc.gui.getBossOverlay().shouldPlayMusic() ? 40 : 6;
        g.fill(x, y, x + width, y + 26, 0x90101418);
        if (!lost) g.fill(x, y + 25, x + width * grave.ticksLeft / Grave.ITEM_LIFE, y + 26, color);
        g.drawCenteredString(mc.font, where, g.guiWidth() / 2, y + 4, 0xFFFFFFFF);
        g.drawCenteredString(mc.font, status, g.guiWidth() / 2, y + 14, color);
    }
}
