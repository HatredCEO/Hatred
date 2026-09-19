package org.figuramc.figura.mixin.gui;

import java.util.List;
import net.minecraft.class_2561;
import net.minecraft.class_355;
import net.minecraft.class_640;
import org.spongepowered.asm.mixin.Intrinsic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({class_355.class})
public interface PlayerTabOverlayAccessor {
   @Accessor("header")
   @Intrinsic
   class_2561 getHeader();

   @Accessor("footer")
   @Intrinsic
   class_2561 getFooter();

   @Invoker("getPlayerInfos")
   @Intrinsic
   List<class_640> getThePlayerInfos();
}
