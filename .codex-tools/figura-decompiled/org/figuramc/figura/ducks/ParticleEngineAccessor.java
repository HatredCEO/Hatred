package org.figuramc.figura.ducks;

import java.util.UUID;
import net.minecraft.class_2394;
import net.minecraft.class_2960;
import net.minecraft.class_4002;
import net.minecraft.class_703;

public interface ParticleEngineAccessor {
   <T extends class_2394> class_703 figura$makeParticle(T var1, double var2, double var4, double var6, double var8, double var10, double var12);

   void figura$spawnParticle(class_703 var1, UUID var2);

   void figura$clearParticles(UUID var1);

   class_4002 figura$getParticleSprite(class_2960 var1);
}
