package org.figuramc.figura.mixin.particle;

import net.minecraft.class_703;
import org.spongepowered.asm.mixin.Intrinsic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({class_703.class})
public interface ParticleAccessor {
   @Accessor
   @Intrinsic
   void setGravity(float var1);

   @Accessor
   @Intrinsic
   float getGravity();

   @Accessor
   @Intrinsic
   void setHasPhysics(boolean var1);

   @Accessor
   @Intrinsic
   boolean getHasPhysics();

   @Accessor
   @Intrinsic
   void setXo(double var1);

   @Accessor
   @Intrinsic
   void setYo(double var1);

   @Accessor
   @Intrinsic
   void setZo(double var1);

   @Invoker("setAlpha")
   @Intrinsic
   void setParticleAlpha(float var1);

   @Accessor("x")
   @Intrinsic
   double getX();

   @Accessor("y")
   @Intrinsic
   double getY();

   @Accessor("z")
   @Intrinsic
   double getZ();

   @Accessor
   @Intrinsic
   float getBbWidth();

   @Accessor
   @Intrinsic
   float getRCol();

   @Accessor
   @Intrinsic
   float getGCol();

   @Accessor
   @Intrinsic
   float getBCol();

   @Accessor
   @Intrinsic
   float getAlpha();

   @Accessor
   @Intrinsic
   double getXd();

   @Accessor
   @Intrinsic
   double getYd();

   @Accessor
   @Intrinsic
   double getZd();
}
