package dev.yomi.mtryum.render;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.yomi.mtryum.Mtryum;
import dev.yomi.mtryum.registry.MtryumCustomFontManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

import java.awt.Font;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RendererCustomFont {
    private static final Map<String, RendererCustomFont> INSTANCES = new HashMap<>();

    private static final int ATLAS_WIDTH = 1024;
    private static final int ATLAS_PADDING = 1;

    private static final String DEFAULT_CHAR_SET =
            "0123456789" +
                    "ABCDEFGHIJKLMNOPQRSTUVWXYZ" +
                    "abcdefghijklmnopqrstuvwxyz" +
                    " .:-+*/|<>()[]{}";

    private static ShaderInstance sdfShader;
    private static boolean sdfShaderLoadAttempted;

    private final String fontName;
    private ResourceLocation fontAtlas;
    private RenderType fontRenderType;
    private boolean useSignedDistanceField = false;
    private final Map<Character, CharInfo> charMap = new HashMap<>();
    private boolean initialized = false;

    public RendererCustomFont(String fontName) {
        this.fontName = fontName;
    }

    public static RendererCustomFont getInstance(String fontName) {
        return INSTANCES.computeIfAbsent(fontName, RendererCustomFont::new);
    }

    public void initialize() {
        if (initialized) return;

        try {
            if (generateSdfFontAtlas()) {
                Mtryum.LOGGER.debug("Signed-distance-field font atlas for '{}' initialized with {} characters",
                        fontName, charMap.size());
                initialized = true;
                return;
            }

            Mtryum.LOGGER.warn("SDF font atlas unavailable for '{}', using the bitmap atlas fallback", fontName);
            generateFontAtlas();
            Mtryum.LOGGER.debug("Bitmap font atlas for '{}' initialized with {} characters", fontName, charMap.size());
            initialized = true;
        } catch (Exception e) {
            Mtryum.LOGGER.error("Failed to initialize font atlas for '{}': {}", fontName, e.getMessage());
        }
    }

    private static ShaderInstance getSdfShader() {
        if (!sdfShaderLoadAttempted) {
            sdfShaderLoadAttempted = true;
            try {
                sdfShader = new ShaderInstance(Minecraft.getInstance().getResourceManager(),
                        "mtryum_sdf_font", DefaultVertexFormat.POSITION_COLOR_TEX);
                Mtryum.LOGGER.info("Loaded signed-distance-field font shader");
            } catch (Exception e) {
                Mtryum.LOGGER.error("Failed to load signed-distance-field font shader: {}", e.getMessage());
                sdfShader = null;
            }
        }
        return sdfShader;
    }

    private static RenderType createSdfRenderType(ResourceLocation atlas) {
        RenderType.CompositeState state = RenderType.CompositeState.builder()
                .setShaderState(FontRenderShards.SDF_SHADER)
                .setTextureState(new RenderStateShard.TextureStateShard(atlas, true, false))
                .setTransparencyState(FontRenderShards.TRANSLUCENCY)
                .setDepthTestState(FontRenderShards.DEPTH_TEST)
                .setCullState(FontRenderShards.NO_CULLING)
                .setWriteMaskState(FontRenderShards.COLOR_MASK)
                .setLayeringState(FontRenderShards.LAYERING)
                .setOutputState(FontRenderShards.OUTPUT)
                .createCompositeState(false);

        return RenderType.create("mtryum_sdf_font", DefaultVertexFormat.POSITION_COLOR_TEX,
                VertexFormat.Mode.QUADS, 1024, false, false, state);
    }

    private boolean generateSdfFontAtlas() {
        MtryumCustomFontManager fontManager = MtryumCustomFontManager.getInstance();
        fontManager.initialize();

        Font font = fontManager.getFont(fontName);
        if (font == null || getSdfShader() == null) {
            return false;
        }

        boolean extraLineHeight = fontName.contains("old-thyssenkrupp");
        List<Character> glyphChars = new ArrayList<>();
        List<SdfGlyphRasterizer.Glyph> glyphs = new ArrayList<>();
        for (char c : DEFAULT_CHAR_SET.toCharArray()) {
            glyphChars.add(c);
            glyphs.add(SdfGlyphRasterizer.rasterize(font, String.valueOf(c), extraLineHeight));
        }

        int[] positionsX = new int[glyphs.size()];
        int[] positionsY = new int[glyphs.size()];
        int currentX = 0;
        int currentY = 0;
        int rowHeight = 0;
        for (int i = 0; i < glyphs.size(); i++) {
            SdfGlyphRasterizer.Glyph glyph = glyphs.get(i);
            if (currentX + glyph.width + ATLAS_PADDING > ATLAS_WIDTH && currentX > 0) {
                currentX = 0;
                currentY += rowHeight + ATLAS_PADDING;
                rowHeight = 0;
            }
            positionsX[i] = currentX;
            positionsY[i] = currentY;
            currentX += glyph.width + ATLAS_PADDING;
            rowHeight = Math.max(rowHeight, glyph.height);
        }

        int usedHeight = currentY + rowHeight + ATLAS_PADDING;
        int atlasHeight = 256;
        while (atlasHeight < usedHeight) {
            atlasHeight <<= 1;
        }

        NativeImage atlasImage = null;
        try {
            atlasImage = new NativeImage(NativeImage.Format.RGBA, ATLAS_WIDTH, atlasHeight, false);
            for (int y = 0; y < atlasHeight; y++) {
                for (int x = 0; x < ATLAS_WIDTH; x++) {
                    atlasImage.setPixelRGBA(x, y, 0);
                }
            }

            Map<Character, CharInfo> newCharMap = new HashMap<>();
            for (int i = 0; i < glyphs.size(); i++) {
                SdfGlyphRasterizer.Glyph glyph = glyphs.get(i);
                int atlasX = positionsX[i];
                int atlasY = positionsY[i];
                int charW = glyph.width;
                int charH = glyph.height;

                for (int y = 0; y < charH; y++) {
                    for (int x = 0; x < charW; x++) {
                        int value = glyph.distance[y * charW + x] & 0xFF;
                        int argb = 0xFF000000 | (value << 16) | (value << 8) | value;
                        atlasImage.setPixelRGBA(atlasX + x, atlasY + y, argb);
                    }
                }

                float u1 = (float) atlasX / ATLAS_WIDTH;
                float v1 = (float) atlasY / atlasHeight;
                float u2 = (float) (atlasX + charW) / ATLAS_WIDTH;
                float v2 = (float) (atlasY + charH) / atlasHeight;

                newCharMap.put(glyphChars.get(i), new CharInfo(u1, v1, u2, v2,
                        glyph.logicalWidth, charW, charH, glyph.leftPad, glyph.topPad));
            }

            DynamicTexture texture = new DynamicTexture(atlasImage);
            ResourceLocation atlas = Minecraft.getInstance()
                    .getTextureManager()
                    .register("mtryum_sdf_font_" + fontName + "_" + System.currentTimeMillis(), texture);
            RenderType renderType;
            try {
                renderType = createSdfRenderType(atlas);
            } catch (Exception e) {
                Minecraft.getInstance().getTextureManager().release(atlas);
                throw e;
            }

            fontAtlas = atlas;
            fontRenderType = renderType;
            useSignedDistanceField = true;
            charMap.clear();
            charMap.putAll(newCharMap);
            return true;
        } catch (Exception e) {
            Mtryum.LOGGER.error("Failed to generate SDF font atlas for '{}': {}", fontName, e.getMessage());
            return false;
        } finally {
            if (atlasImage != null) {
                atlasImage.close();
            }
        }
    }

    private void generateFontAtlas() {
        MtryumCustomFontManager fontManager = MtryumCustomFontManager.getInstance();
        fontManager.initialize();

        useSignedDistanceField = false;
        fontRenderType = null;
        charMap.clear();

        int atlasWidth = 1024;
        int atlasHeight = 1024;
        NativeImage atlasImage = new NativeImage(
                NativeImage.Format.RGBA,
                atlasWidth,
                atlasHeight,
                false
        );

        // 清空图集
        for (int y = 0; y < atlasHeight; y++) {
            for (int x = 0; x < atlasWidth; x++) {
                atlasImage.setPixelRGBA(x, y, 0);
            }
        }

        int currentX = 0;
        int currentY = 0;
        int maxRowHeight = 0;
        int padding = 1;

        for (char c : DEFAULT_CHAR_SET.toCharArray()) {
            MtryumCustomFontManager.FontTexture charTexture =
                    fontManager.getStringTexture(String.valueOf(c), 0xFFFFFFFF, fontName);

            if (charTexture != null && charTexture.getImage() != null) {
                NativeImage charImage = charTexture.getImage();
                int charW = charTexture.getWidth();
                int charH = charTexture.getHeight();

                // 检查是否需要换行
                if (currentX + charW + padding > atlasWidth) {
                    currentX = 0;
                    currentY += maxRowHeight + padding;
                    maxRowHeight = 0;
                }

                // 确保不会超出图集边界
                if (currentY + charH + padding > atlasHeight) {
                    Mtryum.LOGGER.warn("Font atlas too small for font '{}', some characters may be missing", fontName);
                    break;
                }

                // 复制字符图像到图集
                for (int y = 0; y < charH; y++) {
                    for (int x = 0; x < charW; x++) {
                        int pixel = charImage.getPixelRGBA(x, y);
                        atlasImage.setPixelRGBA(currentX + x, currentY + y, pixel);
                    }
                }

                float u1 = (float) currentX / atlasWidth;
                float v1 = (float) currentY / atlasHeight;
                float u2 = (float) (currentX + charW) / atlasWidth;
                float v2 = (float) (currentY + charH) / atlasHeight;

                charMap.put(c, new CharInfo(u1, v1, u2, v2, charW, charW, charH, 0, 0));

                currentX += charW + padding;
                maxRowHeight = Math.max(maxRowHeight, charH);

                charTexture.close();
            }
        }

        // 创建动态纹理
        DynamicTexture texture = new DynamicTexture(atlasImage);
        fontAtlas = Minecraft.getInstance()
                .getTextureManager()
                .register("font_atlas_" + fontName + "_" + System.currentTimeMillis(), texture);

        atlasImage.close();
    }

    public static void renderText(
            PoseStack poseStack,
            MultiBufferSource buffer,
            String text,
            int color,
            float x, float y, float z,
            float scale,
            int light,
            boolean centered,
            String fontName
    ) {
        renderText(poseStack, buffer, text, color, x, y, z, scale, light, centered, fontName, 0.0f, 1.0f);
    }

    public static void renderText(
            PoseStack poseStack,
            MultiBufferSource buffer,
            String text,
            int color,
            float x, float y, float z,
            float scale,
            int light,
            boolean centered,
            String fontName,
            float characterSpacing,
            float letterSpacingFactor
    ) {
        if (text == null || text.isEmpty()) return;

        RendererCustomFont renderer = getInstance(fontName);
        if (!renderer.initialized) {
            renderer.initialize();
        }

        if (renderer.fontAtlas == null) {
            Mtryum.LOGGER.error("Font atlas not initialized for '{}'", fontName);
            return;
        }

        int alpha = (color >>> 24) & 0xFF;
        int red = (color >> 16) & 0xFF;
        int green = (color >> 8) & 0xFF;
        int blue = color & 0xFF;
        if (alpha == 0) alpha = 255;

        float totalWidth = measureText(text, scale, fontName, characterSpacing, letterSpacingFactor);
        float spacingFactor = 0.8f;

        if (letterSpacingFactor != 1.0f) {
            spacingFactor *= letterSpacingFactor;
        }

        float currentX = centered ? x - totalWidth / 2 : x;

        if (!renderer.useSignedDistanceField) {
            RenderSystem.setShader(GameRenderer::getPositionTexShader);
            RenderSystem.setShaderTexture(0, renderer.fontAtlas);
        }
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableDepthTest();

        Matrix4f matrix = poseStack.last().pose();
        VertexConsumer vertexConsumer = buffer.getBuffer(renderer.useSignedDistanceField
                ? renderer.fontRenderType
                : RenderType.text(renderer.fontAtlas));

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            CharInfo info = renderer.charMap.get(c);
            if (info == null) {
                currentX += 5 * scale * spacingFactor;
                if (i < text.length() - 1) {
                    currentX += characterSpacing * scale;
                }
                continue;
            }

            float quadWidth = info.quadWidth * scale;
            float quadHeight = info.quadHeight * scale;
            float drawX = currentX - info.leftPad * scale;
            float drawY = y - info.topPad * scale;

            if (renderer.useSignedDistanceField) {
                vertexConsumer.vertex(matrix, drawX, drawY + quadHeight, z)
                        .color(red, green, blue, alpha)
                        .uv(info.u1, info.v2)
                        .endVertex();

                vertexConsumer.vertex(matrix, drawX + quadWidth, drawY + quadHeight, z)
                        .color(red, green, blue, alpha)
                        .uv(info.u2, info.v2)
                        .endVertex();

                vertexConsumer.vertex(matrix, drawX + quadWidth, drawY, z)
                        .color(red, green, blue, alpha)
                        .uv(info.u2, info.v1)
                        .endVertex();

                vertexConsumer.vertex(matrix, drawX, drawY, z)
                        .color(red, green, blue, alpha)
                        .uv(info.u1, info.v1)
                        .endVertex();
            } else {
                vertexConsumer.vertex(matrix, drawX, drawY + quadHeight, z)
                        .color(red, green, blue, alpha)
                        .uv(info.u1, info.v2)
                        .overlayCoords(OverlayTexture.NO_OVERLAY)
                        .uv2(LightTexture.FULL_BRIGHT)
                        .endVertex();

                vertexConsumer.vertex(matrix, drawX + quadWidth, drawY + quadHeight, z)
                        .color(red, green, blue, alpha)
                        .uv(info.u2, info.v2)
                        .overlayCoords(OverlayTexture.NO_OVERLAY)
                        .uv2(LightTexture.FULL_BRIGHT)
                        .endVertex();

                vertexConsumer.vertex(matrix, drawX + quadWidth, drawY, z)
                        .color(red, green, blue, alpha)
                        .uv(info.u2, info.v1)
                        .overlayCoords(OverlayTexture.NO_OVERLAY)
                        .uv2(LightTexture.FULL_BRIGHT)
                        .endVertex();

                vertexConsumer.vertex(matrix, drawX, drawY, z)
                        .color(red, green, blue, alpha)
                        .uv(info.u1, info.v1)
                        .overlayCoords(OverlayTexture.NO_OVERLAY)
                        .uv2(LightTexture.FULL_BRIGHT)
                        .endVertex();
            }

            currentX += info.width * scale * spacingFactor;

            if (i < text.length() - 1) {
                currentX += characterSpacing * scale;
            }
        }
    }

    public static float measureText(String text, float scale, String fontName,
                                    float characterSpacing, float letterSpacingFactor) {
        if (text == null || text.isEmpty()) return 0f;

        RendererCustomFont renderer = getInstance(fontName);
        if (!renderer.initialized) {
            renderer.initialize();
        }

        float spacingFactor = 0.8f;
        if (letterSpacingFactor != 1.0f) {
            spacingFactor *= letterSpacingFactor;
        }

        float totalWidth = 0f;
        for (int i = 0; i < text.length(); i++) {
            CharInfo info = renderer.charMap.get(text.charAt(i));
            if (info == null) continue;
            totalWidth += info.width * scale * spacingFactor;
            if (i < text.length() - 1) {
                totalWidth += characterSpacing * scale;
            }
        }
        return totalWidth;
    }

    private static class CharInfo {
        final float u1, v1, u2, v2;
        final int width;
        final int quadWidth, quadHeight;
        final int leftPad, topPad;

        CharInfo(float u1, float v1, float u2, float v2, int width,
                 int quadWidth, int quadHeight, int leftPad, int topPad) {
            this.u1 = u1;
            this.v1 = v1;
            this.u2 = u2;
            this.v2 = v2;
            this.width = width;
            this.quadWidth = quadWidth;
            this.quadHeight = quadHeight;
            this.leftPad = leftPad;
            this.topPad = topPad;
        }
    }

    public void cleanup() {
        if (fontAtlas != null) {
            Minecraft.getInstance().getTextureManager().release(fontAtlas);
            fontAtlas = null;
        }
        fontRenderType = null;
        useSignedDistanceField = false;
        charMap.clear();
        initialized = false;
    }

    public static void cleanupAll() {
        for (RendererCustomFont renderer : INSTANCES.values()) {
            renderer.cleanup();
        }
        INSTANCES.clear();
    }

    private static final class FontRenderShards extends RenderStateShard {
        private FontRenderShards() {
            super("mtryum_sdf_font_shards", () -> {
            }, () -> {
            });
        }

        private static final ShaderStateShard SDF_SHADER =
                new ShaderStateShard(RendererCustomFont::getSdfShader);
        private static final TransparencyStateShard TRANSLUCENCY = TRANSLUCENT_TRANSPARENCY;
        private static final DepthTestStateShard DEPTH_TEST = LEQUAL_DEPTH_TEST;
        private static final CullStateShard NO_CULLING = NO_CULL;
        private static final WriteMaskStateShard COLOR_MASK = COLOR_WRITE;
        private static final LayeringStateShard LAYERING = NO_LAYERING;
        private static final OutputStateShard OUTPUT = MAIN_TARGET;
    }
}
