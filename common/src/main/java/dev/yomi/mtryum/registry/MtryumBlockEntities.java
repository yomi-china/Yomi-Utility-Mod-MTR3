package dev.yomi.mtryum.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import dev.yomi.mtryum.Mtryum;
import dev.yomi.mtryum.block.GlassLiftDoorBlock;
import dev.yomi.mtryum.block.KoneMonospaceLiftButtonsBlockEntity;
import dev.yomi.mtryum.block.LiftArrivalLightBlock;
import dev.yomi.mtryum.block.LiftArrivalSoundPlayerEntity;
import dev.yomi.mtryum.block.MLFMEntity;
import dev.yomi.mtryum.block.MitsubishiStyleLiftButtonsBlockEntity;
import dev.yomi.mtryum.block.OTIS3StyleLiftButtonsBlockEntity;
import dev.yomi.mtryum.block.OpaqueLiftDoorBlock;
import dev.yomi.mtryum.block.TKClassicFloorMonitorEntity;
import dev.yomi.mtryum.block.TKClassicLiftButtonsBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.Set;

public class MtryumBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Mtryum.MOD_ID, Registries.BLOCK_ENTITY_TYPE);

    public static final RegistrySupplier<BlockEntityType<LiftArrivalLightBlock.Entity>>
            LIFT_ARRIVAL_LIGHT_BLOCK_ENTITY = BLOCK_ENTITIES.register(
            "lift_arrival_light_block_entity",
            () -> new BlockEntityType<>(
                    LiftArrivalLightBlock.Entity::new,
                    Set.of(MtryumBlocks.LIFT_ARRIVAL_LIGHT_BLOCK.get()),
                    null
            )
    );

    public static final RegistrySupplier<BlockEntityType<LiftArrivalSoundPlayerEntity>>
            LIFT_ARRIVAL_SOUND_PLAYER_ENTITY = BLOCK_ENTITIES.register(
            "lift_arrival_sound_player_entity",
            () -> new BlockEntityType<>(
                    LiftArrivalSoundPlayerEntity::new,
                    Set.of(MtryumBlocks.LIFT_ARRIVAL_SOUND_PLAYER_BLOCK.get()),
                    null
            )
    );

    public static final RegistrySupplier<BlockEntityType<TKClassicFloorMonitorEntity>>
            LIFT_FLOOR_MONITOR = BLOCK_ENTITIES.register(
            "lift_floor_monitor",
            () -> new BlockEntityType<>(
                    (pos, state) -> new TKClassicFloorMonitorEntity(
                            MtryumBlockEntities.LIFT_FLOOR_MONITOR.get(), pos, state),
                    Set.of(MtryumBlocks.LIFT_FLOOR_MONITOR.get()),
                    null
            )
    );

    public static final RegistrySupplier<BlockEntityType<MLFMEntity>>
            MLFM_ENTITY = BLOCK_ENTITIES.register(
            "mitsubishi_floor_monitor",
            () -> new BlockEntityType<>(
                    (pos, state) -> new MLFMEntity(
                            MtryumBlockEntities.MLFM_ENTITY.get(), pos, state),
                    Set.of(MtryumBlocks.MLFM.get()),
                    null
            )
    );

    public static final RegistrySupplier<BlockEntityType<MitsubishiStyleLiftButtonsBlockEntity>>
            MITSUBISHI_STYLE_LIFT_BUTTONS_ENTITY = BLOCK_ENTITIES.register(
            "mitsubishi_style_lift_buttons",
            () -> new BlockEntityType<>(
                    MitsubishiStyleLiftButtonsBlockEntity::new,
                    Set.of(MtryumBlocks.MITSUBISHI_STYLE_LIFT_BUTTONS.get()),
                    null
            )
    );

    public static final RegistrySupplier<BlockEntityType<TKClassicLiftButtonsBlockEntity>>
            TK_STYLE_LIFT_BUTTONS_ENTITY = BLOCK_ENTITIES.register(
            "tk_style_lift_buttons",
            () -> new BlockEntityType<>(
                    TKClassicLiftButtonsBlockEntity::new,
                    Set.of(MtryumBlocks.TK_STYLE_LIFT_BUTTONS.get()),
                    null
            )
    );

    public static final RegistrySupplier<BlockEntityType<OTIS3StyleLiftButtonsBlockEntity>>
            OTIS3_STYLE_LIFT_BUTTONS_ENTITY = BLOCK_ENTITIES.register(
            "otis_3200_style_lift_buttons",
            () -> new BlockEntityType<>(
                    OTIS3StyleLiftButtonsBlockEntity::new,
                    Set.of(MtryumBlocks.OTIS3_STYLE_LIFT_BUTTONS.get()),
                    null
            )
    );

    public static final RegistrySupplier<BlockEntityType<KoneMonospaceLiftButtonsBlockEntity>>
            KONE_MONOSPACE_LIFT_BUTTONS_ENTITY = BLOCK_ENTITIES.register(
            "kone_monospace_lift_buttons",
            () -> new BlockEntityType<>(
                    KoneMonospaceLiftButtonsBlockEntity::new,
                    Set.of(MtryumBlocks.KONE_MONOSPACE_LIFT_BUTTONS.get()),
                    null
            )
    );

    public static final RegistrySupplier<BlockEntityType<OpaqueLiftDoorBlock.OpaqueLiftDoorTileEntity>>
            OPAQUE_LIFT_DOOR_TILE_ENTITY = BLOCK_ENTITIES.register(
            "opaque_lift_door_tile_entity",
            () -> new BlockEntityType<>(
                    OpaqueLiftDoorBlock.OpaqueLiftDoorTileEntity::new,
                    Set.of(MtryumBlocks.OPAQUE_LIFT_DOOR_1.get()),
                    null
            )
    );

    public static final RegistrySupplier<BlockEntityType<GlassLiftDoorBlock.GlassLiftDoorTileEntity>>
            GLASS_LIFT_DOOR_TILE_ENTITY = BLOCK_ENTITIES.register(
            "glass_lift_door_tile_entity",
            () -> new BlockEntityType<>(
                    GlassLiftDoorBlock.GlassLiftDoorTileEntity::new,
                    Set.of(MtryumBlocks.GLASS_LIFT_DOOR_1.get()),
                    null
            )
    );

    public static void register() {
        BLOCK_ENTITIES.register();
    }
}
