package org.figuramc.figura.mixin;

import net.minecraft.class_1959;
import net.minecraft.class_2338;
import net.minecraft.class_1959.class_5482;
import org.spongepowered.asm.mixin.Intrinsic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({class_1959.class})
public interface BiomeAccessor {
   @Invoker("getTemperature")
   @Intrinsic
   float getTheTemperature(class_2338 var1, int var2);

   @Accessor("climateSettings")
   @Intrinsic
   class_5482 getClimateSettings();
}
