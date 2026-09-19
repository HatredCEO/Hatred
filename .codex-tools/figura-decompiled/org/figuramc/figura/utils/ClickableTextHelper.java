package org.figuramc.figura.utils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import net.minecraft.class_2558;
import net.minecraft.class_2561;
import net.minecraft.class_2568;
import net.minecraft.class_2583;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_5348;
import net.minecraft.class_2558.class_2559;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector4i;

public class ClickableTextHelper {
   protected ClickableTextHelper.TextLine[] lines;
   protected HashMap<Vector4i, String> clickUrls = new HashMap<>();
   protected HashMap<Vector4i, class_2561> hoverText = new HashMap<>();
   protected boolean dirty = true;
   protected class_2561 message;

   public void setMessage(@Nullable class_2561 message) {
      if (this.message != message) {
         this.message = message;
         if (message == null) {
            this.clear();
         } else {
            this.dirty = true;
         }
      }
   }

   public void renderDebug(class_332 graphics, int x, int y, int mouseX, int mouseY) {
      for (Vector4i area : this.hoverText.keySet()) {
         graphics.method_49601(x + area.x, y + area.y, area.z - area.x, area.w - area.y, isPointWithinBounds(area, x, y, mouseX, mouseY) ? -16711936 : -65281);
      }

      for (Vector4i area : this.clickUrls.keySet()) {
         graphics.method_49601(x + area.x, y + area.y, area.z - area.x, area.w - area.y, isPointWithinBounds(area, x, y, mouseX, mouseY) ? -16711936 : -65281);
      }

      graphics.method_49601(mouseX - 1, mouseY - 1, 3, 3, -16711681);
   }

   public void update(class_327 font, int lineWidth) {
      if (this.dirty && this.message != null) {
         this.dirty = false;
         this.clear();
         List<ClickableTextHelper.TextLine> lines = new ArrayList<>();

         for (class_5348 curLine : font.method_27527().method_27495(this.message, lineWidth, class_2583.field_24360)) {
            List<ClickableTextHelper.TextNode> nodes = new ArrayList<>();
            TextUtils.formattedTextToText(curLine).method_27658((style, string) -> {
               nodes.add(new ClickableTextHelper.TextNode(string, style));
               return Optional.empty();
            }, class_2583.field_24360);
            lines.add(new ClickableTextHelper.TextLine(nodes.toArray(new ClickableTextHelper.TextNode[0])));
         }

         this.lines = lines.toArray(new ClickableTextHelper.TextLine[0]);
         this.visit((a, style, x, y, w, h) -> {
            class_2558 clickEvent = style.method_10970();
            class_2568 hoverEvent = style.method_10969();
            if (clickEvent != null || hoverEvent != null) {
               Vector4i rect = new Vector4i(x, y, x + w, y + h);
               if (clickEvent != null && clickEvent.method_10845() == class_2559.field_11749) {
                  this.clickUrls.put(rect, clickEvent.method_10844());
               }

               if (hoverEvent != null && hoverEvent.method_10891(hoverEvent.method_10892()) instanceof class_2561 component) {
                  this.hoverText.put(rect, component);
               }
            }
         });
      }
   }

   @Nullable
   public class_2561 getHoverTooltip(int cx, int cy, int mouseX, int mouseY) {
      for (Vector4i area : this.hoverText.keySet()) {
         if (isPointWithinBounds(area, cx, cy, mouseX, mouseY)) {
            return this.hoverText.get(area);
         }
      }

      return null;
   }

   @Nullable
   public String getClickLink(int cx, int cy, int mouseX, int mouseY) {
      for (Vector4i area : this.clickUrls.keySet()) {
         if (isPointWithinBounds(area, cx, cy, mouseX, mouseY)) {
            return this.clickUrls.get(area);
         }
      }

      return null;
   }

   public int lineCount() {
      return this.lines == null ? 1 : this.lines.length;
   }

   private static boolean isPointWithinBounds(Vector4i area, int xOffset, int yOffset, int x, int y) {
      int x1 = area.x + xOffset;
      int y1 = area.y + yOffset;
      int x2 = area.z + xOffset;
      int y2 = area.w + yOffset;
      return x > x1 && x < x2 && y > y1 && y < y2;
   }

   public void visit(ClickableTextHelper.MultilineTextVisitor visitor) {
      if (this.lines != null) {
         class_327 font = class_310.method_1551().field_1772;
         int y = 0;

         for (ClickableTextHelper.TextLine line : this.lines) {
            int x = 0;

            for (ClickableTextHelper.TextNode node : line.nodes) {
               int width = node.getWidth(font);
               visitor.visit(node.text, node.style, x, y, width, 9);
               x += width;
            }

            y += 9;
         }
      }
   }

   public void clear() {
      this.lines = new ClickableTextHelper.TextLine[0];
      this.clickUrls.clear();
      this.hoverText.clear();
   }

   public void markDirty() {
      this.dirty = true;
   }

   @FunctionalInterface
   public interface MultilineTextVisitor {
      void visit(String var1, class_2583 var2, int var3, int var4, int var5, int var6);
   }

   protected record TextLine(ClickableTextHelper.TextNode[] nodes) {
   }

   protected record TextNode(String text, class_2583 style) {
      public int getWidth(class_327 font) {
         return font.method_27525(this.asText());
      }

      public class_2561 asText() {
         return class_2561.method_43470(this.text).method_27696(this.style);
      }
   }
}
