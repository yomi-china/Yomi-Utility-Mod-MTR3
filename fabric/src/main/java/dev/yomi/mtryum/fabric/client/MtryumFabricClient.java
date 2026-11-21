package dev.yomi.mtryum.fabric.client;

import dev.yomi.mtryum.Mtryum;
import dev.yomi.mtryum.MtryumClient;
import dev.yomi.mtryum.block.LiftArrivalSoundPlayerEntity;
import dev.yomi.mtryum.block.TKClassicFloorMonitorEntity;
import dev.yomi.mtryum.network.SetSoundIndexPacket;
import dev.yomi.mtryum.registry.MtryumBlockEntities;
import dev.yomi.mtryum.registry.MtryumBlocks;
import dev.yomi.mtryum.registry.MtryumCustomFontManager;
import dev.yomi.mtryum.registry.MtryumItemProperties;
import dev.yomi.mtryum.render.RenderGlassLiftDoor;
import dev.yomi.mtryum.render.RenderMLFM;
import dev.yomi.mtryum.render.RenderOpaqueLiftDoor;
import dev.yomi.mtryum.render.RendererCustomFont;
import dev.yomi.mtryum.render.RendererKoneMonospaceLiftButtons;
import dev.yomi.mtryum.render.RendererLiftArrivalLight;
import dev.yomi.mtryum.render.RendererMitsubishiStyleLiftButtons;
import dev.yomi.mtryum.render.RendererOTIS3StyleLiftButtons;
import dev.yomi.mtryum.render.RendererTKClassicFloorMonitor;
import dev.yomi.mtryum.render.RendererTKClassicLiftButtons;
import dev.yomi.mtryum.screen.LiftArrivalSoundPlayerScreen;
import dev.yomi.mtryum.screen.TKClassicFloorMonitorScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class MtryumFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        Mtryum.initClient();
        MtryumItemProperties.registerAll((item, id, function) ->
                ItemProperties.register(item, id, function::call)
        );

        BlockRenderLayerMap.INSTANCE.putBlock(MtryumBlocks.LIFT_ARRIVAL_LIGHT_BLOCK.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(MtryumBlocks.LIFT_ARRIVAL_SOUND_PLAYER_BLOCK.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(MtryumBlocks.LIFT_FLOOR_MONITOR.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(MtryumBlocks.MLFM.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(MtryumBlocks.MITSUBISHI_STYLE_LIFT_BUTTONS.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(MtryumBlocks.TK_STYLE_LIFT_BUTTONS.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(MtryumBlocks.OTIS3_STYLE_LIFT_BUTTONS.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(MtryumBlocks.KONE_MONOSPACE_LIFT_BUTTONS.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(MtryumBlocks.OPAQUE_LIFT_DOOR_1.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(MtryumBlocks.GLASS_LIFT_DOOR_1.get(), RenderType.cutout());

        BlockEntityRenderers.register(
                MtryumBlockEntities.LIFT_ARRIVAL_LIGHT_BLOCK_ENTITY.get(),
                context -> new RendererLiftArrivalLight()
        );
        BlockEntityRenderers.register(
                MtryumBlockEntities.LIFT_FLOOR_MONITOR.get(),
                ctx -> new RendererTKClassicFloorMonitor()
        );
        BlockEntityRenderers.register(
                MtryumBlockEntities.MLFM_ENTITY.get(),
                ctx -> new RenderMLFM()
        );
        BlockEntityRenderers.register(
                MtryumBlockEntities.MITSUBISHI_STYLE_LIFT_BUTTONS_ENTITY.get(),
                context -> new RendererMitsubishiStyleLiftButtons()
        );
        BlockEntityRenderers.register(
                MtryumBlockEntities.TK_STYLE_LIFT_BUTTONS_ENTITY.get(),
                context1 -> new RendererTKClassicLiftButtons()
        );
        BlockEntityRenderers.register(
                MtryumBlockEntities.OTIS3_STYLE_LIFT_BUTTONS_ENTITY.get(),
                context -> new RendererOTIS3StyleLiftButtons()
        );
        BlockEntityRenderers.register(
                MtryumBlockEntities.KONE_MONOSPACE_LIFT_BUTTONS_ENTITY.get(),
                context -> new RendererKoneMonospaceLiftButtons()
        );
        BlockEntityRenderers.register(
                MtryumBlockEntities.OPAQUE_LIFT_DOOR_TILE_ENTITY.get(),
                RenderOpaqueLiftDoor::new
        );
        BlockEntityRenderers.register(
                MtryumBlockEntities.GLASS_LIFT_DOOR_TILE_ENTITY.get(),
                RenderGlassLiftDoor::new
        );

        ResourceManagerHelper.get(PackType.CLIENT_RESOURCES)
                .registerReloadListener(new SimpleSynchronousResourceReloadListener() {
                    @Override
                    public void onResourceManagerReload(ResourceManager resourceManager) {
                        MtryumCustomFontManager.getInstance().clearCache();
                        RendererCustomFont.cleanupAll();
                    }

                    @Override
                    public ResourceLocation getFabricId() {
                        return new ResourceLocation(Mtryum.MOD_ID, "font_reloader");
                    }
                });

        SetSoundIndexPacket.registerClient();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player != null) {
                if (client.screen == null) {
                    BlockPos pendingFM = MtryumClient.getAndClearPendingFMScreenPos();
                    if (pendingFM != null) {
                        if (client.level != null) {
                            BlockEntity entity = client.level.getBlockEntity(pendingFM);
                            if (entity instanceof TKClassicFloorMonitorEntity) {
                                client.setScreen(new TKClassicFloorMonitorScreen(pendingFM));
                            }
                        }
                    }

                    BlockPos pendingASP = MtryumClient.getAndClearPendingASPScreenPos();
                    if (pendingASP != null) {
                        if (client.level != null) {
                            BlockEntity entity = client.level.getBlockEntity(pendingASP);
                            if (entity instanceof LiftArrivalSoundPlayerEntity) {
                                client.setScreen(new LiftArrivalSoundPlayerScreen(pendingASP));
                            }
                        }
                    }
                }
            }
        });
    }
}
