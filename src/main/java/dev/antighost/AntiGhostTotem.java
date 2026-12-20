package dev.antighost;

import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;

/**
 * Anti Ghost Totem.
 *
 * A "ghost totem" is when YOUR client shows a totem in the offhand but the
 * SERVER no longer has one there (client-side prediction after an inventory
 * click, or a lost/late slot update after a pop).
 *
 * This mod only (1) tracks what the server last confirmed for the offhand,
 * (2) warns you when the client disagrees, and (3) asks the server to resend
 * your inventory so the client snaps back to the truth.
 * It never equips, swaps, clicks or uses a totem for you.
 */
public class AntiGhostTotem implements ClientModInitializer {
    /** Offhand slot index in the player screen handler (syncId 0). */
    public static final int OFFHAND_SLOT = 45;

    /** Last offhand totem state confirmed by the server. */
    public static volatile boolean serverOffhandTotem = false;
    public static volatile boolean serverStateKnown = false;

    private static int mismatchTicks = 0;
    private static int cooldown = 0;
    private static int warnTicks = 0;

    /** Ticks the client may disagree before we call it a ghost (1 tick = 50ms). */
    private static final int MISMATCH_THRESHOLD = 2;
    private static final int RESYNC_COOLDOWN = 10;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(AntiGhostTotem::tick);
        HudRenderCallback.EVENT.register((ctx, tc) -> {
            if (warnTicks > 0) {
                MinecraftClient mc = MinecraftClient.getInstance();
                String s = "GHOST TOTEM - resyncing";
                int w = mc.textRenderer.getWidth(s);
                ctx.drawTextWithShadow(mc.textRenderer, s,
                        (ctx.getScaledWindowWidth() - w) / 2,
                        ctx.getScaledWindowHeight() / 2 + 20, 0xFFFF5555);
            }
        });
    }

    /** Called when the server tells us our totem popped. */
    public static void onSelfPop() {
        // The server just consumed the totem; the next slot update tells the truth.
        serverOffhandTotem = false;
        serverStateKnown = true;
    }

    private static void tick(MinecraftClient mc) {
        if (warnTicks > 0) warnTicks--;
        if (cooldown > 0) cooldown--;

        ClientPlayerEntity p = mc.player;
        if (p == null || mc.getNetworkHandler() == null || !serverStateKnown) {
            mismatchTicks = 0;
            return;
        }
        // Skip while a container is open (cursor/prediction is legitimately in flux).
        if (mc.currentScreen != null) {
            mismatchTicks = 0;
            return;
        }

        boolean clientHas = p.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING);
        if (clientHas && !serverOffhandTotem) {
            mismatchTicks++;
        } else {
            mismatchTicks = 0;
        }

        if (mismatchTicks >= MISMATCH_THRESHOLD && cooldown == 0) {
            resync(mc, p);
            cooldown = RESYNC_COOLDOWN;
            warnTicks = 30;
            mismatchTicks = 0;
        }
    }

    /**
     * Ask the server to resend the full inventory. A click packet with a stale
     * revision, aimed outside the window with no changes, performs no action
     * server-side; the server just answers with a full state sync.
     */
    private static void resync(MinecraftClient mc, ClientPlayerEntity p) {
        ScreenHandler h = p.playerScreenHandler;
        mc.getNetworkHandler().sendPacket(new ClickSlotC2SPacket(
                h.syncId,
                h.getRevision() - 1,        // stale on purpose -> server resyncs
                (short) -999,               // outside the window: no slot action
                (byte) 0,
                SlotActionType.PICKUP,
                Int2ObjectMaps.emptyMap(),
                net.minecraft.screen.sync.ItemStackHash.EMPTY));
    }
}
