package org.figuramc.figura.utils.fabric;

import java.util.function.Consumer;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.class_2960;
import net.minecraft.class_3300;
import org.figuramc.figura.utils.FiguraIdentifier;
import org.figuramc.figura.utils.FiguraResourceListener;

public class FiguraResourceListenerImpl extends FiguraResourceListener implements SimpleSynchronousResourceReloadListener {
   public FiguraResourceListenerImpl(String id, Consumer<class_3300> reloadConsumer) {
      super(id, reloadConsumer);
   }

   public static FiguraResourceListener createResourceListener(String id, Consumer<class_3300> reloadConsumer) {
      return new FiguraResourceListenerImpl(id, reloadConsumer);
   }

   public class_2960 getFabricId() {
      return new FiguraIdentifier(this.id());
   }

   public void method_14491(class_3300 manager) {
      this.reloadConsumer().accept(manager);
   }
}
