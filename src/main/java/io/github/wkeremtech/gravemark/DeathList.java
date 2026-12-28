package io.github.wkeremtech.gravemark;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class DeathList extends ListScreen {
    public DeathList(Screen parent) {
        super(Component.translatable("gravemark.title"), parent, false);
    }

    @Override
    protected Component emptyText() {
        return Component.translatable("gravemark.empty");
    }

    @Override
    protected List<Row> rows(String query) {
        List<Row> rows = new ArrayList<>();
        DateFormat date = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT);
        Grave followed = Gravemark.followed();
        for (Grave grave : Gravemark.here()) {
            boolean on = grave == followed;
            Component title = Component.literal(grave.cause.isBlank() ? grave.coordinates() : grave.cause);
            Component detail = Component.literal(grave.coordinates() + "  ·  " + Gravemark.dimensionName(grave.dimension)
                    + "  ·  " + date.format(new Date(grave.when)) + "  ·  ").append(Gravemark.status(grave));
            rows.add(new Row(new ItemStack(on ? Items.RECOVERY_COMPASS : Items.BONE), title, detail,
                    () -> Gravemark.follow(on ? null : grave),
                    () -> {
                        Gravemark.here().remove(grave);
                        Gravemark.save();
                    }));
        }
        return rows;
    }

    @Override
    protected List<Button> footer() {
        return List.of(Button.builder(Component.translatable("gravemark.stop"), b -> {
            Gravemark.follow(null);
            refresh();
        }).build(), Button.builder(Component.translatable("gravemark.copy"), b -> {
            if (Gravemark.here().isEmpty()) return;
            minecraft.keyboardHandler.setClipboard(Gravemark.here().getFirst().coordinates());
            b.setMessage(Component.translatable("gravemark.copied"));
        }).build());
    }
}
