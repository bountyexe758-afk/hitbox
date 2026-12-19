package com.example.hitbox;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.Locale;

public class HitboxScreen extends Screen {
    private static final double SLIDER_MAX = 5.0; // slider range; the text box goes up to MAX_SIZE

    private final Screen parent;
    private EditBox sizeBox;
    private SizeSlider slider;
    private boolean syncing;

    public HitboxScreen(Screen parent) {
        super(Component.literal("Hitbox Expander"));
        this.parent = parent;
    }

    private static String fmt(float v) {
        return String.format(Locale.ROOT, "%.2f", v);
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int y = this.height / 4;

        addRenderableWidget(new StringWidget(cx - 100, y - 20, 200, 9, this.title, this.font).alignCenter());

        addRenderableWidget(Button.builder(toggleText(), b -> {
            HitboxConfig.enabled = !HitboxConfig.enabled;
            b.setMessage(toggleText());
        }).bounds(cx - 100, y, 200, 20).build());

        addRenderableWidget(Button.builder(targetText(), b -> {
            HitboxConfig.target = HitboxConfig.target.next();
            b.setMessage(targetText());
        }).bounds(cx - 100, y + 24, 200, 20).build());

        slider = addRenderableWidget(new SizeSlider(cx - 100, y + 48, 200, 20));

        sizeBox = addRenderableWidget(new EditBox(this.font, cx - 100, y + 72, 130, 20, Component.literal("Size")));
        sizeBox.setFilter(s -> s.matches("\\d{0,4}(\\.\\d{0,3})?"));
        sizeBox.setValue(fmt(HitboxConfig.size));
        sizeBox.setResponder(s -> {
            if (syncing || s.isEmpty() || s.equals(".")) return;
            try {
                applySize(Float.parseFloat(s), true);
            } catch (NumberFormatException ignored) {
            }
        });

        addRenderableWidget(Button.builder(Component.literal("Reset (vanilla)"), b -> applySize(0f, false))
            .bounds(cx + 34, y + 72, 66, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
            .bounds(cx - 100, y + 104, 200, 20).build());
    }

    private Component toggleText() {
        return Component.literal("Expander: " + (HitboxConfig.enabled ? "ON" : "OFF"));
    }

    private Component targetText() {
        return Component.literal("Affects: " + HitboxConfig.target.label);
    }

    private void applySize(float v, boolean fromBox) {
        HitboxConfig.size = Mth.clamp(v, 0f, HitboxConfig.MAX_SIZE);
        if (!fromBox) {
            syncing = true;
            sizeBox.setValue(fmt(HitboxConfig.size));
            syncing = false;
        }
        slider.refresh();
    }

    @Override
    public void onClose() {
        HitboxConfig.save();
        this.minecraft.setScreen(this.parent);
    }

    private class SizeSlider extends AbstractSliderButton {
        SizeSlider(int x, int y, int w, int h) {
            super(x, y, w, h, Component.empty(), Mth.clamp(HitboxConfig.size / SLIDER_MAX, 0.0, 1.0));
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.literal("Size: +" + fmt(HitboxConfig.size) + " blocks"));
        }

        @Override
        protected void applyValue() {
            float v = Math.round(this.value * SLIDER_MAX * 20) / 20f; // 0.05 steps
            HitboxConfig.size = v;
            syncing = true;
            sizeBox.setValue(fmt(v));
            syncing = false;
        }

        void refresh() {
            this.value = Mth.clamp(HitboxConfig.size / SLIDER_MAX, 0.0, 1.0);
            updateMessage();
        }
    }
}
