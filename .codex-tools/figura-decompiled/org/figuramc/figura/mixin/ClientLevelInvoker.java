package org.figuramc.figura.mixin;

import net.minecraft.class_1297;
import net.minecraft.class_5577;
import net.minecraft.class_638;
import org.spongepowered.asm.mixin.Intrinsic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({class_638.class})
public interface ClientLevelInvoker {
   @Invoker("getEntities")
   @Intrinsic
   class_5577<class_1297> getEntityGetter();
}
