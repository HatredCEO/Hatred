package org.figuramc.figura.mixin.gui;

import net.minecraft.class_2561;
import net.minecraft.class_329;
import org.spongepowered.asm.mixin.Intrinsic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({class_329.class})
public interface GuiAccessor {
   @Accessor("title")
   @Intrinsic
   class_2561 getTitle();

   @Accessor("subtitle")
   @Intrinsic
   class_2561 getSubtitle();

   @Accessor("overlayMessageString")
   @Intrinsic
   class_2561 getActionbar();

   @Accessor("titleTime")
   @Intrinsic
   int getTime();

   @Accessor("overlayMessageTime")
   @Intrinsic
   int getActionbarTime();
}
