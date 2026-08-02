package dev.yomi.mtryum.network;

import dev.architectury.networking.NetworkManager;
import dev.yomi.mtryum.Mtryum;
import dev.yomi.mtryum.block.TKClassicFloorMonitorEntity;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;

public class LiftFloorMonitorPacket {
    public static final ResourceLocation SET_COLOR = new ResourceLocation(Mtryum.MOD_ID, "set_color");
    public static final ResourceLocation SET_ARROW_STYLE = new ResourceLocation(Mtryum.MOD_ID, "set_arrow_style");
    public static final ResourceLocation TOGGLE_LOCK = new ResourceLocation(Mtryum.MOD_ID, "toggle_lock");

    public static void register() {
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, SET_COLOR,
                (buf, context) -> handleColor(buf, context));
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, SET_ARROW_STYLE,
                (buf, context) -> handleArrowStyle(buf, context));
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, TOGGLE_LOCK,
                (buf, context) -> handleToggleLock(buf, context));
    }

    private static void handleColor(FriendlyByteBuf buf, NetworkManager.PacketContext context) {
        BlockPos pos = buf.readBlockPos();
        int color = buf.readInt();
        context.queue(() -> {
            if (context.getPlayer().level() instanceof ServerLevel level) {
                if (level.getBlockEntity(pos) instanceof TKClassicFloorMonitorEntity tile) {
                    tile.setTextColor(color);
                    level.sendBlockUpdated(pos, level.getBlockState(pos), level.getBlockState(pos), 3);
                }
            }
        });
    }

    private static void handleArrowStyle(FriendlyByteBuf buf, NetworkManager.PacketContext context) {
        BlockPos pos = buf.readBlockPos();
        int style = buf.readInt();
        context.queue(() -> {
            if (context.getPlayer().level() instanceof ServerLevel level) {
                if (level.getBlockEntity(pos) instanceof TKClassicFloorMonitorEntity tile) {
                    tile.setArrowStyle(style);
                    level.sendBlockUpdated(pos, level.getBlockState(pos), level.getBlockState(pos), 3);
                }
            }
        });
    }

    private static void handleToggleLock(FriendlyByteBuf buf, NetworkManager.PacketContext context) {
        BlockPos pos = buf.readBlockPos();
        context.queue(() -> {
            if (context.getPlayer().level() instanceof ServerLevel level) {
                if (level.getBlockEntity(pos) instanceof TKClassicFloorMonitorEntity tile) {
                    tile.toggleLock();
                    level.sendBlockUpdated(pos, level.getBlockState(pos), level.getBlockState(pos), 3);
                }
            }
        });
    }

    public static void sendSetColor(BlockPos pos, int color) {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        buf.writeBlockPos(pos);
        buf.writeInt(color);
        NetworkManager.sendToServer(SET_COLOR, buf);
    }

    public static void sendSetArrowStyle(BlockPos pos, int style) {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        buf.writeBlockPos(pos);
        buf.writeInt(style);
        NetworkManager.sendToServer(SET_ARROW_STYLE, buf);
    }

    public static void sendToggleLock(BlockPos pos) {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        buf.writeBlockPos(pos);
        NetworkManager.sendToServer(TOGGLE_LOCK, buf);
    }
}
