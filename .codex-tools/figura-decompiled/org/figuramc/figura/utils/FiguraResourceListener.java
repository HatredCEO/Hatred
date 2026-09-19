package org.figuramc.figura.utils;

import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;
import java.util.Objects;
import java.util.function.Consumer;
import net.minecraft.class_3300;
import org.figuramc.figura.utils.fabric.FiguraResourceListenerImpl;

public class FiguraResourceListener {
   private final String id;
   private final Consumer<class_3300> reloadConsumer;

   protected FiguraResourceListener(String id, Consumer<class_3300> reloadConsumer) {
      this.id = id;
      this.reloadConsumer = reloadConsumer;
   }

   @ExpectPlatform
   @Transformed
   public static FiguraResourceListener createResourceListener(String id, Consumer<class_3300> reloadConsumer) {
      return FiguraResourceListenerImpl.createResourceListener(id, reloadConsumer);
   }

   public String id() {
      return this.id;
   }

   public Consumer<class_3300> reloadConsumer() {
      return this.reloadConsumer;
   }

   @Override
   public boolean equals(Object obj) {
      if (obj == this) {
         return true;
      } else if (obj != null && obj.getClass() == this.getClass()) {
         FiguraResourceListener that = (FiguraResourceListener)obj;
         return Objects.equals(this.id, that.id) && Objects.equals(this.reloadConsumer, that.reloadConsumer);
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.id, this.reloadConsumer);
   }

   @Override
   public String toString() {
      return "FiguraResourceListener[id=" + this.id + ", reloadConsumer=" + this.reloadConsumer + "]";
   }
}
