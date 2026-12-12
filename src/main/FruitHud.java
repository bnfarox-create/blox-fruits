package com.nexusai.blox_fruits.client;

import com.nexusai.blox_fruits.Fruit;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.math.MatrixStack;

/** Sag alttaki Blox Fruits ustalik paneli. */
public final class FruitHud {
    private FruitHud() {}

    public static void render(DrawContext ctx, RenderTickCounter tick) {
        if (ClientState.fruitId.isEmpty()) return;
        Fruit f = Fruit.byId(ClientState.fruitId);
        if (f == null) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        TextRenderer tr = mc.textRenderer;

        int pw = 170;
        int ph = 206;
        int x = ctx.getScaledWindowWidth() - pw - 6;
        int y = ctx.getScaledWindowHeight() - ph - 6;

        ctx.fill(x, y, x + pw, y + ph, 0xB0101010);
        ctx.fill(x, y, x + pw, y + 1, 0xFF888888);
        ctx.fill(x, y + ph - 1, x + pw, y + ph, 0xFF888888);
        ctx.fill(x, y, x + 1, y + ph, 0xFF888888);
        ctx.fill(x + pw - 1, y, x + pw, y + ph, 0xFF888888);

        int cx = x + pw / 2;

        // Ustalik N
        centered(ctx, tr, "Ustal\u0131k " + ClientState.level, cx, y + 6, 1.6F, 0xFFFFFFFF);

        // XP cubugu
        int bx = x + 8;
        int bw = pw - 16;
        int by = y + 30;
        ctx.fill(bx, by, bx + bw, by + 10, 0xFF1E1E1E);
        float ratio = ClientState.need <= 0 ? 0F : Math.min(1F, (float) ClientState.xp / (float) ClientState.need);
        ctx.fill(bx, by, bx + (int) (bw * ratio), by + 10, 0xFF2ECC40);
        centered(ctx, tr, ClientState.xp + "/" + ClientState.need, cx, by + 1, 1.0F, 0xFFFFFFFF);

        // Meyve adi
        Integer rgb = f.rarity.color.getColorValue();
        int nameColor = 0xFF000000 | (rgb == null ? 0xFFFFFF : rgb);
        centered(ctx, tr, f.display.toUpperCase(), cx, y + 46, 1.8F, nameColor);

        // Skiller Z X C V
        int top = y + 70;
        for (int i = 0; i < 4; i++) {
            int ry = top + i * 30;
            boolean unlocked = ClientState.level >= Fruit.UNLOCK[i];
            int col = unlocked ? 0xFFFFFFFF : 0xFF777777;
            ctx.fill(x + 6, ry - 3, x + pw - 6, ry - 2, 0x40FFFFFF);
            left(ctx, tr, f.abilities[i].display, x + 8, ry + 4, 1.2F, col);
            right(ctx, tr, "Mas. " + Math.max(1, Fruit.UNLOCK[i]), x + pw - 8, ry, 1.0F, col);
            right(ctx, tr, "[" + Fruit.KEYS[i] + "]", x + pw - 8, ry + 11, 1.0F, col);
        }

        // Kilic icin XP cuzdani
        centered(ctx, tr, "XP: " + ClientState.wallet, cx, y + ph - 14, 1.0F, 0xFFFFD700);
    }

    private static void centered(DrawContext ctx, TextRenderer tr, String text, float cx, float y, float scale, int color) {
        draw(ctx, tr, text, cx - tr.getWidth(text) * scale / 2F, y, scale, color);
    }

    private static void left(DrawContext ctx, TextRenderer tr, String text, float x, float y, float scale, int color) {
        draw(ctx, tr, text, x, y, scale, color);
    }

    private static void right(DrawContext ctx, TextRenderer tr, String text, float rx, float y, float scale, int color) {
        draw(ctx, tr, text, rx - tr.getWidth(text) * scale, y, scale, color);
    }

    private static void draw(DrawContext ctx, TextRenderer tr, String text, float x, float y, float scale, int color) {
        MatrixStack m = ctx.getMatrices();
        m.push();
        m.translate(x, y, 0F);
        m.scale(scale, scale, 1F);
        ctx.drawTextWithShadow(tr, text, 0, 0, color);
        m.pop();
    }
}
