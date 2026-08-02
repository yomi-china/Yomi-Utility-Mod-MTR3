package dev.yomi.mtryum;

import dev.yomi.mtryum.network.LiftFloorMonitorPacket;
import dev.yomi.mtryum.network.SetSoundIndexPacket;
import dev.yomi.mtryum.registry.MtryumBlockEntities;
import dev.yomi.mtryum.registry.MtryumBlocks;
import dev.yomi.mtryum.registry.MtryumCustomFontManager;
import dev.yomi.mtryum.registry.MtryumItemGroups;
import dev.yomi.mtryum.registry.MtryumItems;
import dev.yomi.mtryum.registry.MtryumSounds;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Mtryum {
    public static final String MOD_ID = "mtryum";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static void init() {
        initRegistries();
        initCommon();
    }

    public static void initRegistries() {
        MtryumBlocks.register();
        MtryumBlockEntities.register();
        MtryumItems.register();
        MtryumItemGroups.register();
        MtryumSounds.register();
    }

    public static void initCommon() {
        SetSoundIndexPacket.register();
        LiftFloorMonitorPacket.register();
        LOGGER.info("MTR Yomi Utility Mod Initialized!");
    }

    public static void initClient() {
        MtryumCustomFontManager.getInstance().initialize();
    }
}
