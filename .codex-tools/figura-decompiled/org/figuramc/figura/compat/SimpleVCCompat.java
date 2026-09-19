package org.figuramc.figura.compat;

import net.minecraft.class_10017;
import net.minecraft.class_2561;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import org.figuramc.figura.compat.wrappers.ClassWrapper;
import org.figuramc.figura.compat.wrappers.FieldWrapper;
import org.figuramc.figura.compat.wrappers.MethodWrapper;

public class SimpleVCCompat {
   private static ClassWrapper ClientManager;
   private static FieldWrapper renderEventsField;
   private static ClassWrapper RenderEvents;
   private static MethodWrapper onRenderName;

   public static void init() {
      ClientManager = new ClassWrapper("de.maxhenkel.voicechat.voice.client.ClientManager");
      renderEventsField = ClientManager.getField("renderEvents");
      RenderEvents = new ClassWrapper("de.maxhenkel.voicechat.voice.client.RenderEvents");
      onRenderName = RenderEvents.getMethod("onRenderName", class_10017.class, class_2561.class, class_4587.class, class_4597.class, int.class);
   }

   public static void renderSimpleVCIcon(class_10017 state, class_2561 text, class_4587 stack, class_4597 multiBufferSource, int light) {
      if (ClientManager.isLoaded && renderEventsField.exists() && onRenderName.exists()) {
         onRenderName.invoke(renderEventsField.getValue(ClientManager.getMethod("instance").invoke(null)), state, text, stack, multiBufferSource, light);
      }
   }
}
