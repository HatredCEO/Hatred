package org.figuramc.figura.mixin.render;

import java.util.Deque;
import net.minecraft.class_4587;
import net.minecraft.class_4587.class_4665;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({class_4587.class})
public interface PoseStackAccessor {
   @Accessor("poseStack")
   @Final
   Deque<class_4665> getPoseStack();
}
