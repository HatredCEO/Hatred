package moonward.free.modules.impl.render;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import meteordevelopment.orbit.EventHandler;
import moonward.free.api.events.impl.FireworkVelocityEvent;
import moonward.free.api.events.impl.HudRenderEvent;
import moonward.free.api.events.impl.PacketSendEvent;
import moonward.free.api.events.impl.PlayerMotionEvent;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.utils.animations.Easing;
import moonward.free.utils.animations.infinity.InfinityAnimation;
import moonward.free.utils.render.RenderUtil01;
import moonward.free.utils.render.RenderUtil02;
import moonward.free.utils.world.WorldUtil04;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

public class FireworkESP extends Module {
   public final Queue<Inner01> queue = new ConcurrentLinkedQueue();

   public FireworkESP() {
      super("FireworkESP", ModuleCategory.RENDER);
   }

   @EventHandler
   public void getQueue(PacketSendEvent e) {
      Packet var3 = e.getPacket();
      if (var3 instanceof PlaySoundS2CPacket var2) {
         if (var2.getSound().getKey().isEmpty()) {
            return;
         }

         if (((RegistryKey)var2.getSound().getKey().get()).getValue().equals(Identifier.of("minecraft", "entity.firework_rocket.launch"))) {
            double var9 = Math.abs(var2.getX() - client.player.getX());
            double var5 = Math.abs(var2.getY() - client.player.getY());
            double var7 = Math.abs(var2.getZ() - client.player.getZ());
            if (var9 <= 5.0 && var5 <= 5.0 && var7 <= 5.0) {
               return;
            }

            this.queue.add(new Inner01(new Vec3d(var2.getX(), var2.getY(), var2.getZ())));
         }
      }

   }

   @EventHandler
   public void getQueue(FireworkVelocityEvent e) {
      if (!isInputBlocked() && e.getLivingEntity() != client.player) {
         boolean var2 = false;

         for(Inner01 var4 : this.queue) {
            if (var4.vec3d == e.getLivingEntity().getPos()) {
               var2 = true;
            }
         }

         if (!var2) {
            this.queue.add(new Inner01(e.getLivingEntity().getPos()));
         }

      }
   }

   @EventHandler
   public void getQueue(PlayerMotionEvent e) {
      if (!this.queue.isEmpty()) {
         if (!isInputBlocked()) {
            for(Inner01 var3 : this.queue) {
               ++var3.floatValue;
            }

         }
      }
   }

   @EventHandler
   public void getQueue(HudRenderEvent e) {
      if (!this.queue.isEmpty()) {
         if (!isInputBlocked()) {
            for(Inner01 var3 : this.queue) {
               if (var3.floatValue > 85.0F) {
                  var3.infinityAnimation.setTimestamp2(0.0);
               } else {
                  var3.infinityAnimation.setTimestamp2(1.0);
               }

               var3.getVec3d(e.getDrawContext());
            }

            this.queue.removeIf((fireworkMark) -> fireworkMark.floatValue > 100.0F);
         }
      }
   }

   public static class Inner01 {
      public final Vec3d vec3d;
      public final InfinityAnimation infinityAnimation;
      public float floatValue;

      public Inner01(Vec3d pos) {
         this.infinityAnimation = new InfinityAnimation(Easing.VALUE_16, 150L);
         this.vec3d = pos;
      }

      public void getVec3d(DrawContext drawContext) {
         if (this.vec3d != null) {
            Vec3d var2 = WorldUtil04.getMatrix4f(this.vec3d);
            if (var2.z > 0.0 && var2.z < 1.0) {
               float var3 = this.infinityAnimation.getDoubleValue3();
               if (!(var3 <= 0.0F)) {
                  float var4 = (float)var2.x;
                  float var5 = (float)var2.y;
                  short var6 = 155;
                  int var7 = (int)((float)var6 * var3);
                  RenderUtil02.render01(var4 - 2.0F, var5 - 2.0F, 16.0F, 16.0F, 4.0F, RenderUtil01.calculateValue06(0, 0, 0, (double)var7));
                  RenderSystem.enableBlend();
                  RenderSystem.defaultBlendFunc();
                  RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, var3);
                  drawContext.getMatrices().push();
                  float var8 = 0.7F;
                  drawContext.getMatrices().translate(var4, var5, 300.0F);
                  drawContext.getMatrices().scale(var8, var8, 1.0F);
                  drawContext.drawItem(new ItemStack(Items.FIREWORK_ROCKET), (int)(-var4 / var8 + var4 / var8), (int)(-var5 / var8 + var5 / var8));
                  drawContext.getMatrices().pop();
                  RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                  RenderSystem.disableBlend();
               }
            }
         }
      }
   }
}
