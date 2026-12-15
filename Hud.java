package dev.phsma;

import java.util.ArrayDeque;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

final class Hud {
    private static final int ACCENT = 0xFFB57BFF, WHITE = 0xFFFFFFFF, BG = 0x90000000;
    private static final Clicks left = new Clicks(), right = new Clicks();

    static void draw(GuiGraphicsExtractor g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        g.text(mc.font, "Phsma Client", 4, 4, ACCENT, true);
        g.text(mc.font, "FPS: " + mc.getFps(), 4, 16, WHITE, true);
        g.text(mc.font, String.format("XYZ: %.0f %.0f %.0f",
                mc.player.getX(), mc.player.getY(), mc.player.getZ()), 4, 28, WHITE, true);
        g.text(mc.font, "CPS: " + left.count(mc.options.keyAttack.isDown())
                + " | " + right.count(mc.options.keyUse.isDown()), 4, 40, WHITE, true);
        if (PhsmaClient.sprint) g.text(mc.font, "[Sprint Toggled]", 4, 52, ACCENT, true);

        box(g, mc, "W", mc.options.keyUp, 26, 66, 20);
        box(g, mc, "A", mc.options.keyLeft, 4, 88, 20);
        box(g, mc, "S", mc.options.keyDown, 26, 88, 20);
        box(g, mc, "D", mc.options.keyRight, 48, 88, 20);
        box(g, mc, "SPACE", mc.options.keyJump, 4, 110, 64);
    }

    private static void box(GuiGraphicsExtractor g, Minecraft mc, String label,
                            KeyMapping key, int x, int y, int w) {
        boolean down = key.isDown();
        g.fill(x, y, x + w, y + 20, down ? ACCENT : BG);
        g.text(mc.font, label, x + (w - mc.font.width(label)) / 2, y + 6, WHITE, !down);
    }

    // Counts presses seen in the last second, sampled every frame.
    private static final class Clicks {
        private final ArrayDeque<Long> times = new ArrayDeque<>();
        private boolean wasDown;

        int count(boolean down) {
            long now = System.currentTimeMillis();
            if (down && !wasDown) times.add(now);
            wasDown = down;
            while (!times.isEmpty() && now - times.peek() > 1000) times.poll();
            return times.size();
        }
    }
}
