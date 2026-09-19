package org.figuramc.figura.mixin.particle;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.class_2394;
import net.minecraft.class_2960;
import net.minecraft.class_4002;
import net.minecraft.class_702;
import net.minecraft.class_703;
import org.figuramc.figura.ducks.ParticleEngineAccessor;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Intrinsic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin({class_702.class})
public abstract class ParticleEngineMixin implements ParticleEngineAccessor {
   @Final
   @Shadow
   private Map<class_2960, class_4002> field_18300;
   @Unique
   private final HashMap<class_703, UUID> particleMap = new HashMap<>();

   @Shadow
   @Nullable
   protected abstract <T extends class_2394> class_703 method_3055(T var1, double var2, double var4, double var6, double var8, double var10, double var12);

   @Shadow
   public abstract void method_3058(class_703 var1);

   @ModifyVariable(
      method = {"tickParticleList"},
      at = @At(
         value = "INVOKE",
         target = "Ljava/util/Iterator;remove()V",
         ordinal = 0
      )
   )
   private class_703 tickParticleList(class_703 particle) {
      this.particleMap.remove(particle);
      return particle;
   }

   @Intrinsic
   @Override
   public <T extends class_2394> class_703 figura$makeParticle(T parameters, double x, double y, double z, double velocityX, double velocityY, double velocityZ) {
      return this.method_3055(parameters, x, y, z, velocityX, velocityY, velocityZ);
   }

   @Intrinsic
   @Override
   public void figura$spawnParticle(class_703 particle, UUID owner) {
      this.particleMap.put(particle, owner);
      this.method_3058(particle);
   }

   @Intrinsic
   @Override
   public void figura$clearParticles(UUID owner) {
      Iterator<Entry<class_703, UUID>> iterator = this.particleMap.entrySet().iterator();

      while (iterator.hasNext()) {
         Entry<class_703, UUID> entry = iterator.next();
         if (owner == null || entry.getValue().equals(owner)) {
            if (entry.getKey() != null) {
               entry.getKey().method_3085();
            }

            iterator.remove();
         }
      }
   }

   @Intrinsic
   @Override
   public class_4002 figura$getParticleSprite(class_2960 particleID) {
      return this.field_18300.get(particleID);
   }
}
