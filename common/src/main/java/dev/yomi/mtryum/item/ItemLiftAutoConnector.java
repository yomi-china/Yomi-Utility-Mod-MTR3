package dev.yomi.mtryum.item;

import dev.yomi.mtryum.block.LiftArrivalLightBlock;
import dev.yomi.mtryum.block.LiftArrivalSoundPlayerEntity;
import mtr.block.BlockLiftButtons;
import mtr.block.BlockLiftPanelBase;
import mtr.block.BlockLiftTrackFloor;
import mtr.item.ItemLiftButtonsLinkModifier;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;
import java.util.Set;

public class ItemLiftAutoConnector extends ItemLiftButtonsLinkModifier {

    private static final Logger LOGGER = LogManager.getLogger("LiftAutoConnector");

    private static final int MAX_FLOORS = 512;

    private static final Set<ResourceLocation> CONNECTABLE_BLOCKS = Set.of(
            new ResourceLocation("mtr", "lift_buttons_1"),
            new ResourceLocation("mtr", "lift_panel_odd_1"),
            new ResourceLocation("mtr", "lift_panel_odd_2"),
            new ResourceLocation("mtryum", "lift_arrival_sound_player"),
            new ResourceLocation("mtryum", "mitsubishi_style_lift_buttons"),
            new ResourceLocation("mtryum", "lift_arrival_light"),
            new ResourceLocation("mtryum", "otis_3200_style_lift_buttons"),
            new ResourceLocation("mtryum", "lift_floor_monitor"),
            new ResourceLocation("mtryum", "mitsubishi_floor_monitor"),
            new ResourceLocation("mtryum", "tk_style_lift_buttons"),
            new ResourceLocation("mtryum", "kone_monospace_lift_buttons")
    );

    public ItemLiftAutoConnector() {
        super(true);
    }

    @Override
    protected boolean clickCondition(UseOnContext context) {
        BlockState state = context.getLevel().getBlockState(context.getClickedPos());
        return state.getBlock() instanceof BlockLiftTrackFloor || isConnectableBlock(state);
    }

    @Override
    protected void onStartClick(UseOnContext context, CompoundTag compoundTag) {
        if (context.getLevel().isClientSide) return;

        BlockPos pos = context.getClickedPos();
        BlockState state = context.getLevel().getBlockState(pos);

        String msgKey;
        if (state.getBlock() instanceof BlockLiftTrackFloor) {
            msgKey = "msg.mtryum.clicked_track";
        } else if (isConnectableBlock(state)) {
            msgKey = "msg.mtryum.clicked_device";
        } else {
            msgKey = "msg.mtryum.clicked_invalid";
        }

        sendMessage(context, Component.translatable(msgKey, pos.getX(), pos.getY(), pos.getZ()));
    }

    @Override
    protected void onEndClick(UseOnContext context, BlockPos posEnd, CompoundTag compoundTag) {
        final Level world = context.getLevel();
        if (world.isClientSide) return;

        final BlockPos posCurrent = context.getClickedPos();
        final BlockState stateEnd = world.getBlockState(posEnd);
        final BlockState stateCurrent = world.getBlockState(posCurrent);

        BlockPos trackPos;
        BlockPos devicePos;
        if (stateEnd.getBlock() instanceof BlockLiftTrackFloor && isConnectableBlock(stateCurrent)) {
            trackPos = posEnd;
            devicePos = posCurrent;
        } else if (stateCurrent.getBlock() instanceof BlockLiftTrackFloor && isConnectableBlock(stateEnd)) {
            trackPos = posCurrent;
            devicePos = posEnd;
        } else {
            sendMessage(context, Component.translatable("msg.mtryum.invalid_pair",
                    posEnd.getX(), posEnd.getY(), posEnd.getZ(),
                    posCurrent.getX(), posCurrent.getY(), posCurrent.getZ()));
            return;
        }

        sendMessage(context, Component.translatable("msg.mtryum.connecting_start",
                trackPos.getX(), trackPos.getY(), trackPos.getZ(),
                devicePos.getX(), devicePos.getY(), devicePos.getZ()));

        final BlockPos offset = devicePos.subtract(trackPos);

        int connected = connectVerticalChain(world, trackPos, offset);

        sendMessage(context, Component.translatable("msg.mtryum.connection_complete", connected));
    }

    private int connectVerticalChain(Level world, BlockPos startTrack, BlockPos offset) {
        int connected = 0;
        BlockPos currentTrack = startTrack;

        for (int floor = 0; floor < MAX_FLOORS; floor++) {
            if (connectDevice(world, currentTrack, currentTrack.offset(offset))) {
                connected++;
            }
            BlockPos nextTrack = findNextTrack(world, currentTrack);
            if (nextTrack == null) break;
            currentTrack = nextTrack;
        }

        return connected;
    }

    private BlockPos findNextTrack(Level world, BlockPos current) {
        for (int y = 1; y <= MAX_FLOORS; y++) {
            BlockPos checkPos = current.above(y);
            if (world.getBlockState(checkPos).getBlock() instanceof BlockLiftTrackFloor) {
                return checkPos;
            }
        }
        return null;
    }

    private boolean connectDevice(Level world, BlockPos trackPos, BlockPos devicePos) {
        try {
            BlockEntity be = world.getBlockEntity(devicePos);
            if (be == null) return false;

            if (be instanceof BlockLiftButtons.TileEntityLiftButtons buttons) {
                buttons.registerFloor(trackPos, true);
                return true;
            }
            if (be instanceof LiftArrivalLightBlock.Entity light) {
                light.registerFloor(trackPos, true);
                return true;
            }
            if (be instanceof LiftArrivalSoundPlayerEntity sound) {
                sound.registerFloor(trackPos, true);
                return true;
            }
            if (be instanceof BlockLiftPanelBase.TileEntityLiftPanel1Base panel) {
                panel.registerFloor(trackPos, true);
                return true;
            }
            return false;
        } catch (Exception e) {
            LOGGER.error("Connection failed: {} → {}", trackPos, devicePos, e);
            return false;
        }
    }

    private boolean isConnectableBlock(BlockState state) {
        return CONNECTABLE_BLOCKS.contains(BuiltInRegistries.BLOCK.getKey(state.getBlock()));
    }

    private void sendMessage(UseOnContext context, Component message) {
        if (context.getPlayer() != null) {
            context.getPlayer().displayClientMessage(message, false);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, Level world, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.mtryum.auto_connector.line1")
                .setStyle(Style.EMPTY.withColor(ChatFormatting.GRAY)));
        tooltip.add(Component.translatable("tooltip.mtryum.auto_connector.line2")
                .setStyle(Style.EMPTY.withColor(ChatFormatting.GRAY)));
        tooltip.add(Component.translatable("tooltip.mtryum.auto_connector.shift_hint")
                .setStyle(Style.EMPTY.withColor(ChatFormatting.RED)));
    }
}
