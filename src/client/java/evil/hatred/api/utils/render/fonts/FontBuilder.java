/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.RenderSystem
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.texture.AbstractTexture
 *  net.minecraft.resources.ResourceLocation
 */
package evil.hatred.api.utils.render.fonts;

import com.mojang.blaze3d.systems.RenderSystem;
import evil.hatred.api.system.files.FileUtil;
import evil.hatred.api.utils.render.fonts.Font;
import evil.hatred.api.utils.render.fonts.FontData;
import evil.hatred.api.utils.render.fonts.MsdfGlyph;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.texture.ResourceTexture;
import net.minecraft.util.Identifier;

public class FontBuilder {
    private String name;
    private Identifier dataIdentifier;
    private Identifier atlasIdentifier;

    public FontBuilder find(String fontName) {
        this.name = fontName;
        this.dataIdentifier = Identifier.of((String)"Hatred".toLowerCase(), (String)("fonts/" + fontName + ".json"));
        this.atlasIdentifier = Identifier.of((String)"Hatred".toLowerCase(), (String)("fonts/" + fontName + ".png"));
        return this;
    }

    public Font load() {
        FontData data = FileUtil.fromJsonToInstance(this.dataIdentifier, FontData.class);
        MinecraftClient minecraft = MinecraftClient.getInstance();
        ResourceTexture simpleTexture = new ResourceTexture(this.atlasIdentifier);
        minecraft.getTextureManager().registerTexture(this.atlasIdentifier, simpleTexture);
        AbstractTexture texture = minecraft.getTextureManager().getTexture(this.atlasIdentifier);
        if (data == null) {
            throw new RuntimeException("Failed to read font data file: " + this.dataIdentifier.toString() + "; Are you sure this is json file? Try to check the correctness of its syntax.");
        }
        RenderSystem.recordRenderCall(() -> texture.setFilter(true, false));
        float aWidth = data.atlas().width();
        float aHeight = data.atlas().height();
        Map<Integer, MsdfGlyph> glyphs = data.glyphs().stream().collect(Collectors.toMap(FontData.GlyphData::unicode, glyphData -> new MsdfGlyph((FontData.GlyphData)glyphData, aWidth, aHeight)));
        HashMap<Integer, Map<Integer, Float>> kernings = new HashMap<Integer, Map<Integer, Float>>();
        data.kernings().forEach(kerning -> {
            HashMap<Integer, Float> map = (HashMap<Integer, Float>)kernings.get(kerning.leftChar());
            if (map == null) {
                map = new HashMap<Integer, Float>();
                kernings.put(kerning.leftChar(), map);
            }
            map.put(kerning.rightChar(), Float.valueOf(kerning.advance()));
        });
        return new Font(this.name, texture, data.atlas(), data.metrics(), glyphs, kernings);
    }
}

