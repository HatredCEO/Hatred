package org.figuramc.figura.mixin.gui;

import java.util.List;
import net.minecraft.class_303;
import net.minecraft.class_338;
import org.spongepowered.asm.mixin.Intrinsic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({class_338.class})
public interface ChatComponentAccessor {
   @Accessor("allMessages")
   @Intrinsic
   List<class_303> getAllMessages();
}
