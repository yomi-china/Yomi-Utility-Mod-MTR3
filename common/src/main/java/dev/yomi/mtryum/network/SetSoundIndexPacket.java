package dev.yomi.mtryum.network;

import dev.architectury.networking.NetworkManager;
import dev.yomi.mtryum.block.LiftArrivalSoundPlayerEntity;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;

public class SetSoundIndexPacket {
    public static final ResourceLocation ID = new ResourceLocation("mtryum", "set_sound_index");

    public static void register() {
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, ID, (buf, context) -> {
            BlockPos pos = buf.readBlockPos();
            int soundIndex = buf.readInt();

            context.queue(() -> {
                if (context.getPlayer().level() instanceof ServerLevel world) {
                    if (world.hasChunkAt(pos)) {
                        BlockEntity entity = world.getBlockEntity(pos);
                        if (entity instanceof LiftArrivalSoundPlayerEntity soundPlayer) {
                            soundPlayer.setSoundIndexViaCommand(soundIndex);
                        }
                    }
                }
            });
        });
    }

    public static void registerClient() {
    }

    public static void send(BlockPos pos, int soundIndex) {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        buf.writeBlockPos(pos);
        buf.writeInt(soundIndex);
        NetworkManager.sendToServer(ID, buf);
    }
}
