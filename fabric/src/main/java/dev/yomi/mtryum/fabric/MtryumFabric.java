package dev.yomi.mtryum.fabric;

import dev.yomi.mtryum.Mtryum;
import dev.yomi.mtryum.item.ItemLiftFloorSetter;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;

public final class MtryumFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        Mtryum.init();
        UseBlockCallback.EVENT.register(ItemLiftFloorSetter::onBlockUse);
    }
}
