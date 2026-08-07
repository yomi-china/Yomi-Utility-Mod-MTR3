package dev.yomi.mtryum.block;

import dev.yomi.mtryum.registry.MtryumBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class KoneMonospaceLiftButtonsBlockEntity extends AbstractLiftButtonsBlockEntity {

    public KoneMonospaceLiftButtonsBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    public BlockEntityType<?> getType() {
        return MtryumBlockEntities.KONE_MONOSPACE_LIFT_BUTTONS_ENTITY.get();
    }
}