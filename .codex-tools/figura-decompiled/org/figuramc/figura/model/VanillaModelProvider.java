package org.figuramc.figura.model;

import java.util.function.Function;
import net.minecraft.class_572;
import net.minecraft.class_583;
import net.minecraft.class_591;
import net.minecraft.class_630;
import org.figuramc.figura.ducks.PlayerModelCapeAccessor;
import org.figuramc.figura.mixin.render.layers.elytra.ElytraModelAccessor;

public enum VanillaModelProvider {
   HEAD(model -> model instanceof class_572<?> m ? m.field_3398 : null),
   BODY(model -> model instanceof class_572<?> m ? m.field_3391 : null),
   LEFT_ARM(model -> model instanceof class_572<?> m ? m.field_27433 : null),
   RIGHT_ARM(model -> model instanceof class_572<?> m ? m.field_3401 : null),
   LEFT_LEG(model -> model instanceof class_572<?> m ? m.field_3397 : null),
   RIGHT_LEG(model -> model instanceof class_572<?> m ? m.field_3392 : null),
   HAT(model -> model instanceof class_572<?> m ? m.field_3394 : null),
   JACKET(model -> model instanceof class_591 m ? m.field_3483 : null),
   LEFT_SLEEVE(model -> model instanceof class_591 m ? m.field_3484 : null),
   RIGHT_SLEEVE(model -> model instanceof class_591 m ? m.field_3486 : null),
   LEFT_PANTS(model -> model instanceof class_591 m ? m.field_3482 : null),
   RIGHT_PANTS(model -> model instanceof class_591 m ? m.field_3479 : null),
   CAPE(model -> model instanceof PlayerModelCapeAccessor m ? m.figura$getCloak() : null),
   FAKE_CAPE(model -> model instanceof PlayerModelCapeAccessor m ? m.figura$getFakeCloak() : null),
   LEFT_ELYTRON(model -> model instanceof ElytraModelAccessor m ? m.getLeftWing() : null),
   RIGHT_ELYTRON(model -> model instanceof ElytraModelAccessor m ? m.getRightWing() : null);

   public final Function<class_583<?>, class_630> func;

   private VanillaModelProvider(Function<class_583<?>, class_630> func) {
      this.func = func;
   }
}
