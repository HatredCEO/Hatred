package moonward.free.api.render.msdf;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import moonward.free.Moonward;
import moonward.free.api.render.providers.RenderProvider02;
import moonward.free.utils.other.ClientUtil03;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;

public final class Msdf02 {
   public final String text;
   public final AbstractTexture abstractTexture;
   public final Msdf01.Inner01 inner01;
   public final Msdf01.Inner02 inner02;
   public final Map<Integer, Msdf03> map;
   public final Map<Integer, Map<Integer, Float>> map2;

   public Msdf02(String name, AbstractTexture texture, Msdf01.Inner01 atlas, Msdf01.Inner02 metrics, Map<Integer, Msdf03> glyphs, Map<Integer, Map<Integer, Float>> kernings) {
      this.text = name;
      this.abstractTexture = texture;
      this.inner01 = atlas;
      this.inner02 = metrics;
      this.map = glyphs;
      this.map2 = kernings;
   }

   public int getAbstractTexture() {
      return this.abstractTexture.getGlId();
   }

   public void getMap(Matrix4f matrix, VertexConsumer consumer, String text, float size, float thickness, float spacing, float x, float y, float z, int color) {
      int var11 = -1;

      for(int var12 = 0; var12 < text.length(); ++var12) {
         char var13 = text.charAt(var12);
         Msdf03 var14 = (Msdf03)this.map.get(Integer.valueOf(var13));
         if (var14 != null) {
            Map var15 = (Map)this.map2.get(var11);
            if (var15 != null) {
               x += (Float)var15.getOrDefault(Integer.valueOf(var13), 0.0F) * size;
            }

            x += var14.getFloatValue6(matrix, consumer, size, x, y, z, color) + thickness + spacing;
            var11 = var13;
         }
      }

   }

   public void getMap(Matrix4f matrix, VertexConsumer consumer, List<Inner02> glyphs, float size, float thickness, float spacing, float x, float y, float z) {
      int var10 = -1;

      for(int var11 = 0; var11 < glyphs.size(); ++var11) {
         Inner02 var12 = (Inner02)glyphs.get(var11);
         char var13 = var12.c();
         int var14 = var12.color();
         Msdf03 var15 = (Msdf03)this.map.get(Integer.valueOf(var13));
         if (var15 != null) {
            Map var16 = (Map)this.map2.get(var10);
            if (var16 != null) {
               x += (Float)var16.getOrDefault(Integer.valueOf(var13), 0.0F) * size;
            }

            x += var15.getFloatValue6(matrix, consumer, size, x, y, z, var14) + thickness + spacing;
            var10 = var13;
         }
      }

   }

   public float getMap(Text text, float size) {
      List var3 = ClientUtil03.createList01(text);
      int var4 = -1;
      float var5 = 0.0F;

      for(int var6 = 0; var6 < var3.size(); ++var6) {
         char var7 = ((Inner02)var3.get(var6)).c();
         Msdf03 var8 = (Msdf03)this.map.get(Integer.valueOf(var7));
         if (var8 != null) {
            Map var9 = (Map)this.map2.get(var4);
            if (var9 != null) {
               var5 += (Float)var9.getOrDefault(Integer.valueOf(var7), 0.0F) * size;
            }

            var5 += var8.getFloatValue5(size);
            var4 = var7;
         }
      }

      return var5;
   }

   public float getMap(String text, float size) {
      int var3 = -1;
      float var4 = 0.0F;

      for(int var5 = 0; var5 < text.length(); ++var5) {
         char var6 = text.charAt(var5);
         if (var6 == 167 && var5 + 1 < text.length()) {
            ++var5;
         } else {
            Msdf03 var7 = (Msdf03)this.map.get(Integer.valueOf(var6));
            if (var7 != null) {
               Map var8 = (Map)this.map2.get(var3);
               if (var8 != null) {
                  var4 += (Float)var8.getOrDefault(Integer.valueOf(var6), 0.0F) * size;
               }

               var4 += var7.getFloatValue5(size) * 1.05F;
               var3 = var6;
            }
         }
      }

      return var4;
   }

   public float getInner02(float size) {
      return (this.inner02.getFloatValue2() * size + Math.abs(this.inner02.getFloatValue3() * size)) * 1.05F;
   }

   public String getText() {
      return this.text;
   }

   public Msdf01.Inner01 getInner01() {
      return this.inner01;
   }

   public Msdf01.Inner02 getInner02() {
      return this.inner02;
   }

   public static Inner01 createInner0101() {
      return new Inner01();
   }

   public static class Inner01 {
      public String text = "?";
      public Identifier identifier;
      public Identifier identifier2;

      public Inner01 setText(String name) {
         this.text = name;
         return this;
      }

      public Inner01 setIdentifier(String dataFileName) {
         this.identifier = Moonward.id("fonts/" + dataFileName + ".json");
         return this;
      }

      public Inner01 setIdentifier2(String atlasFileName) {
         this.identifier2 = Moonward.id("fonts/" + atlasFileName + ".png");
         return this;
      }

      public Msdf02 getIdentifier() {
         Msdf01 var1 = (Msdf01)RenderProvider02.getGson(this.identifier, Msdf01.class);
         AbstractTexture var2 = MinecraftClient.getInstance().getTextureManager().getTexture(this.identifier2);
         if (var1 == null) {
            throw new RuntimeException("Failed to read font data file: " + this.identifier.toString() + "; Are you sure this is json file? Try to check the correctness of its syntax.");
         } else {
            RenderSystem.recordRenderCall(() -> var2.setFilter(true, false));
            float var3 = var1.getInner01().getFloatValue2();
            float var4 = var1.getInner01().getFloatValue3();
            Map var5 = (Map)var1.getList().stream().collect(Collectors.toMap((glyphData) -> glyphData.getIndex(), (glyphData) -> new Msdf03(glyphData, var3, var4)));
            HashMap var6 = new HashMap();
            var1.getList2().forEach((kerning) -> {
               Object var2 = (Map)var6.get(kerning.getIndex());
               if (var2 == null) {
                  var2 = new HashMap();
                  var6.put(kerning.getIndex(), var2);
               }

               ((Map)var2).put(kerning.getIndex2(), kerning.getFloatValue());
            });
            return new Msdf02(this.text, var2, var1.getInner01(), var1.getInner02(), var5, var6);
         }
      }
   }

   public static record Inner02(char c, int color) {
      public final char character;
      public final int index;

      public Inner02(char c, int color) {
         this.character = c;
         this.index = color;
      }

      public char c() {
         return this.character;
      }

      public int color() {
         return this.index;
      }
   }
}
