package org.figuramc.figura.gui.widgets;

import net.minecraft.class_2396;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import net.minecraft.class_4002;
import net.minecraft.class_7923;
import org.figuramc.figura.ducks.ParticleEngineAccessor;
import org.figuramc.figura.utils.ui.UIHelper;

public class ParticleWidget implements FiguraWidget, FiguraTickable, FiguraRemovable {
   private final class_4002 sprite;
   private final int x;
   private float lastY;
   private float y;
   private float lastSize;
   private float size;
   private final float initialSize;
   private boolean visible = true;
   private boolean removed;

   public ParticleWidget(int x, int y, class_2396<?> particle) {
      this.x = x;
      this.lastY = this.y = y;
      this.sprite = getParticle(particle);
      this.initialSize = this.lastSize = this.size = (int)(8.0 * (Math.random() + 1.0));
      this.removed = this.sprite == null;
   }

   @Override
   public void tick() {
      if (this.visible && !this.removed) {
         this.lastY = this.y;
         this.lastSize = this.size;
         this.y--;
         this.size--;
         this.removed = this.size <= 0.0F;
      }
   }

   public void method_25394(class_332 gui, int mouseX, int mouseY, float delta) {
      if (this.visible && !this.removed) {
         float size = class_3532.method_16439(delta, this.lastSize, this.size);
         float y = class_3532.method_16439(delta, this.lastY, this.y);
         UIHelper.renderSprite(
            gui,
            (int)(this.x - size / 2.0F),
            (int)(y - size / 2.0F),
            0,
            (int)size,
            (int)size,
            this.sprite.method_18138((int)(this.initialSize - size), (int)this.initialSize)
         );
      }
   }

   private static class_4002 getParticle(class_2396<?> particleType) {
      return ((ParticleEngineAccessor)class_310.method_1551().field_1713).figura$getParticleSprite(class_7923.field_41180.method_10221(particleType));
   }

   @Override
   public boolean isVisible() {
      return this.visible;
   }

   @Override
   public void setVisible(boolean visible) {
      this.visible = visible;
   }

   @Override
   public boolean isRemoved() {
      return this.removed;
   }

   @Override
   public int method_46426() {
      return this.x;
   }

   @Override
   public void method_46421(int x) {
      throw new UnsupportedOperationException();
   }

   @Override
   public int method_46427() {
      return (int)this.y;
   }

   @Override
   public void method_46419(int y) {
      throw new UnsupportedOperationException();
   }

   @Override
   public int method_25368() {
      return (int)this.size;
   }

   @Override
   public void method_25358(int width) {
      throw new UnsupportedOperationException();
   }

   @Override
   public int method_25364() {
      return (int)this.size;
   }

   @Override
   public void method_53533(int height) {
      throw new UnsupportedOperationException();
   }
}
