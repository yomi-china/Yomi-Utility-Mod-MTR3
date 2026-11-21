package dev.yomi.mtryum.block;

import dev.yomi.mtryum.registry.MtryumBlockEntities;
import mtr.block.IBlock;
import mtr.mappings.BlockEntityMapper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

public class KoneMonospaceLiftButtonsBlock extends AbstractLiftButtonsBlock {

    private static final VoxelShape SHAPE_SINGLE = Block.box(6.5, 3, 0, 9.5, 12, 0.1);
    private static final VoxelShape SHAPE_DUAL = Block.box(5.5, 3, 0, 10.5, 12, 0.1);

    @Override
    public BlockEntityType<? extends BlockEntityMapper> getBlockEntityType() {
        return MtryumBlockEntities.KONE_MONOSPACE_LIFT_BUTTONS_ENTITY.get();
    }

    @Override
    public BlockEntityMapper createBlockEntity(BlockPos pos, BlockState state) {
        return new KoneMonospaceLiftButtonsBlockEntity(pos, state);
    }

    @Override
    protected VoxelShape getSingleBaseShape() {
        return SHAPE_SINGLE;
    }

    @Override
    protected double getUpButtonThresholdY() {
        // 与渲染保持一致：上按钮中心 world y = buttonUpY(0.79) + baseYOffset(-0.135) = 0.655，
        // 下按钮中心 = buttonDownY(0.41) - 0.135 = 0.275，取两者中点作为上/下召分界。
        return 0.465;
    }

    @Override
    protected VoxelShape getDualBaseShape() {
        return SHAPE_DUAL;
    }

    @Override
    protected void handleSpecialLogic(BlockState state, Level world, BlockPos pos, BlockEntity blockEntity) {
        if (blockEntity instanceof AbstractLiftButtonsBlockEntity liftEntity) {
            if (liftEntity.isLegacy() && !liftEntity.isAutoUnlocked()) {
                if (!IBlock.getStatePropertySafe(state, UNLOCKED)) {
                    world.setBlockAndUpdate(pos, state.setValue(UNLOCKED, true));
                    liftEntity.markAsAutoUnlocked();
                }
            }
        }
    }
}