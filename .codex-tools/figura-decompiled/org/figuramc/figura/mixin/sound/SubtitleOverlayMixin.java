package org.figuramc.figura.mixin.sound;

import java.util.List;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_359;
import net.minecraft.class_359.class_360;
import org.figuramc.figura.ducks.SubtitleOverlayAccessor;
import org.figuramc.figura.lua.api.sound.LuaSound;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin({class_359.class})
public class SubtitleOverlayMixin implements SubtitleOverlayAccessor {
   @Shadow
   @Final
   private List<class_360> field_2183;

   @Override
   public void figura$PlaySound(LuaSound sound, float volume) {
      class_2561 text = sound.getSubtitleText();
      if (text != null) {
         class_243 pos = sound.getPos().asVec3();

         for (class_360 subtitle : this.field_2183) {
            if (subtitle.method_1960().getString().equals(text.getString())) {
               subtitle.method_1958(pos);
               return;
            }
         }

         this.field_2183.add(new class_360(text, volume, pos));
      }
   }
}
