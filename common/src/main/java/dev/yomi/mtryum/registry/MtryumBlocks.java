package dev.yomi.mtryum.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import dev.yomi.mtryum.Mtryum;
import dev.yomi.mtryum.block.GlassLiftDoorBlock;
import dev.yomi.mtryum.block.KoneMonospaceLiftButtonsBlock;
import dev.yomi.mtryum.block.LiftArrivalLightBlock;
import dev.yomi.mtryum.block.LiftArrivalSoundPlayerBlock;
import dev.yomi.mtryum.block.MLFMBlock;
import dev.yomi.mtryum.block.MitsubishiStyleLiftButtonsBlock;
import dev.yomi.mtryum.block.OTIS3StyleLiftButtonsBlock;
import dev.yomi.mtryum.block.OpaqueLiftDoorBlock;
import dev.yomi.mtryum.block.TKClassicFloorMonitorBlock;
import dev.yomi.mtryum.block.TKClassicLiftButtonsBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;

public class MtryumBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Mtryum.MOD_ID, Registries.BLOCK);

    public static final RegistrySupplier<Block> LIFT_ARRIVAL_LIGHT_BLOCK = BLOCKS.register(
            "lift_arrival_light", LiftArrivalLightBlock::new);
    public static final RegistrySupplier<Block> LIFT_ARRIVAL_SOUND_PLAYER_BLOCK = BLOCKS.register(
            "lift_arrival_sound_player", LiftArrivalSoundPlayerBlock::new);
    public static final RegistrySupplier<Block> LIFT_FLOOR_MONITOR = BLOCKS.register(
            "lift_floor_monitor", TKClassicFloorMonitorBlock::new);
    public static final RegistrySupplier<Block> MLFM = BLOCKS.register(
            "mitsubishi_floor_monitor", MLFMBlock::new);
    public static final RegistrySupplier<Block> MITSUBISHI_STYLE_LIFT_BUTTONS = BLOCKS.register(
            "mitsubishi_style_lift_buttons", MitsubishiStyleLiftButtonsBlock::new);
    public static final RegistrySupplier<Block> TK_STYLE_LIFT_BUTTONS = BLOCKS.register(
            "tk_style_lift_buttons", TKClassicLiftButtonsBlock::new);
    public static final RegistrySupplier<Block> OTIS3_STYLE_LIFT_BUTTONS = BLOCKS.register(
            "otis_3200_style_lift_buttons", OTIS3StyleLiftButtonsBlock::new);
    public static final RegistrySupplier<Block> KONE_MONOSPACE_LIFT_BUTTONS = BLOCKS.register(
            "kone_monospace_lift_buttons", KoneMonospaceLiftButtonsBlock::new);
    public static final RegistrySupplier<Block> OPAQUE_LIFT_DOOR_1 = BLOCKS.register(
            "opaque_lift_door_1", OpaqueLiftDoorBlock::new);
    public static final RegistrySupplier<Block> GLASS_LIFT_DOOR_1 = BLOCKS.register(
            "glass_lift_door_1", GlassLiftDoorBlock::new);

    public static void register() {
        BLOCKS.register();
    }
}
