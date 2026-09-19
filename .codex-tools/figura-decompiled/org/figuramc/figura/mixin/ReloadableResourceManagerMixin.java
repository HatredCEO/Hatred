package org.figuramc.figura.mixin;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_3262;
import net.minecraft.class_3304;
import org.figuramc.figura.resources.FiguraRuntimeResources;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin({class_3304.class})
public class ReloadableResourceManagerMixin {
   @ModifyVariable(
      at = @At("HEAD"),
      method = {"createReload"},
      argsOnly = true
   )
   private List<class_3262> createReload(List<class_3262> packs) {
      List<class_3262> list = new ArrayList<>(packs);
      int index = 0;

      for (int i = 0; i < list.size(); i++) {
         String id = list.get(i).method_14409();
         if ("Fabric Mods".equals(id) || "vanilla".equals(id)) {
            index = i + 1;
         }
      }

      FiguraRuntimeResources.joinFuture();
      list.add(index, FiguraRuntimeResources.PACK);
      return list;
   }
}
