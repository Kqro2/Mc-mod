package com.example.quickhud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.Locale;

public class HudScreen extends Screen {
    private static final String[] LABELS = {
            "Show coordinates", "Show facing direction", "Show FPS", "Show world time"};
    private static final String[] TIPS = {
            "Shows your block position", "Shows the direction you are facing",
            "Shows frames per second", "Shows the in-game time of day"};
    private static final boolean[] DEFAULTS = {true, true, true, false};

    private final ButtonWidget[] toggles = new ButtonWidget[LABELS.length];
    private final ButtonWidget[] resets = new ButtonWidget[LABELS.length];
    private TextFieldWidget search;

    public HudScreen() {
        super(Text.literal("Quick HUD"));
    }

    @Override
    protected void init() {
        String oldQuery = search == null ? "" : search.getText();
        int searchWidth = Math.min(300, width - 40);
        search = new TextFieldWidget(textRenderer, (width - searchWidth) / 2, 36, searchWidth, 18, Text.literal("Search"));
        search.setPlaceholder(Text.literal("Search...").formatted(Formatting.GRAY));
        search.setText(oldQuery);
        search.setChangedListener(query -> layoutRows());
        addDrawableChild(search);

        for (int i = 0; i < LABELS.length; i++) {
            final int index = i;
            toggles[i] = addDrawableChild(ButtonWidget.builder(Text.empty(), button -> set(index, !QuickHud.ENABLED[index]))
                    .dimensions(width - 154, 0, 90, 20).build());
            resets[i] = addDrawableChild(ButtonWidget.builder(Text.literal("Reset"), button -> set(index, DEFAULTS[index]))
                    .dimensions(width - 60, 0, 40, 20).build());
            refresh(i);
        }
        layoutRows();
    }

    private void set(int i, boolean value) {
        QuickHud.ENABLED[i] = value;
        QuickHud.save();
        refresh(i);
    }

    private void refresh(int i) {
        boolean on = QuickHud.ENABLED[i];
        toggles[i].setMessage(Text.literal(on ? "Yes" : "No").formatted(on ? Formatting.GREEN : Formatting.RED));
        resets[i].active = on != DEFAULTS[i];
    }

    private void layoutRows() {
        String query = search.getText().toLowerCase(Locale.ROOT);
        int y = 64;
        for (int i = 0; i < LABELS.length; i++) {
            boolean match = LABELS[i].toLowerCase(Locale.ROOT).contains(query);
            toggles[i].visible = match;
            resets[i].visible = match;
            if (match) {
                toggles[i].setY(y);
                resets[i].setY(y);
                y += 24;
            }
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 11, 0xFFFFFFFF);
        context.fill(0, 28, width, 29, 0xAA000000);

        for (int i = 0; i < LABELS.length; i++) {
            if (!toggles[i].visible) continue;
            int y = toggles[i].getY() + 6;
            context.drawTextWithShadow(textRenderer, LABELS[i], 40, y, 0xFFCCCCCC);
            if (mouseX >= 40 && mouseX < 40 + textRenderer.getWidth(LABELS[i]) && mouseY >= y - 2 && mouseY < y + 11) {
                context.drawTooltip(textRenderer, Text.literal(TIPS[i]), mouseX, mouseY);
            }
        }
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (QuickHud.openKey.matchesKey(input)) {
            close();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
