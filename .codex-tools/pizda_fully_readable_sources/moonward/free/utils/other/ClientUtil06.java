package moonward.free.utils.other;

import com.google.common.eventbus.Subscribe;
import java.util.LinkedList;
import java.util.Queue;
import lombok.Generated;
import moonward.free.Moonward;
import moonward.free.api.events.impl.PacketSendEvent;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;
import net.minecraft.util.math.MathHelper;

public class ClientUtil06 {
   public final Queue<Float> queue = new LinkedList();
   public float floatValue = 20.0F;
   public float floatValue2 = 20.0F;
   public float floatValue3 = 0.0F;
   public long timestamp;

   public ClientUtil06() {
      Moonward.instance.eventHandler.subscribe(this);
   }

   @Subscribe
   public void perform01(PacketSendEvent e) {
      if (e.getPacket() != null && e.getPacket() instanceof WorldTimeUpdateS2CPacket) {
         this.getTimestamp();
      }

   }

   public void getTimestamp() {
      long var1 = System.nanoTime() - this.timestamp;
      float var3 = 20.0F;
      float var4 = var3 * (1.0E9F / (float)var1);
      float var5 = MathHelper.clamp(var4, 0.0F, var3);
      this.floatValue = (float)this.calculateValue01((double)var5);
      this.floatValue3 = var5 - var3;
      this.timestamp = System.nanoTime();
      this.getQueue();
   }

   public void getQueue() {
      if (this.queue.size() >= 10) {
         this.queue.poll();
      }

      this.queue.add(this.floatValue);
      float var1 = 0.0F;

      for(float var3 : this.queue) {
         var1 += var3;
      }

      this.floatValue2 = (float)this.calculateValue01((double)(var1 / (float)this.queue.size()));
   }

   public double calculateValue01(double input) {
      return (double)Math.round(input * 100.0) / 100.0;
   }

   @Generated
   public Queue<Float> getQueue() {
      return this.queue;
   }

   @Generated
   public float getFloatValue() {
      return this.floatValue;
   }

   @Generated
   public float getFloatValue2() {
      return this.floatValue2;
   }

   @Generated
   public float getFloatValue3() {
      return this.floatValue3;
   }

   @Generated
   public long getTimestamp() {
      return this.timestamp;
   }
}
