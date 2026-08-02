package dev.yomi.mtryum;

import net.minecraft.core.BlockPos;

public final class MtryumClient {
    private static BlockPos pendingFMScreenPos;
    private static BlockPos pendingASPScreenPos;

    public static void scheduleFMScreenOpen(BlockPos pos) {
        pendingFMScreenPos = pos;
    }

    public static void scheduleASPScreenOpen(BlockPos pos) {
        pendingASPScreenPos = pos;
    }

    public static BlockPos getAndClearPendingFMScreenPos() {
        BlockPos p = pendingFMScreenPos;
        pendingFMScreenPos = null;
        return p;
    }

    public static BlockPos getAndClearPendingASPScreenPos() {
        BlockPos p = pendingASPScreenPos;
        pendingASPScreenPos = null;
        return p;
    }

    private MtryumClient() {}
}
