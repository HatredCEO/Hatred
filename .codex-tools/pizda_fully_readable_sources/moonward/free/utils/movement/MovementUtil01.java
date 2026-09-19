package moonward.free.utils.movement;

import lombok.Generated;
import moonward.free.utils.MinecraftAccess;
import net.minecraft.util.PlayerInput;

public final class MovementUtil01 implements MinecraftAccess {
   public static void perform01(boolean forward) {
      PlayerInput var1 = client.player.input.playerInput;
      client.player.input.playerInput = new PlayerInput(forward, var1.backward(), var1.left(), var1.right(), var1.jump(), var1.sneak(), var1.sprint());
   }

   public static void perform02(boolean backward) {
      PlayerInput var1 = client.player.input.playerInput;
      client.player.input.playerInput = new PlayerInput(var1.forward(), backward, var1.left(), var1.right(), var1.jump(), var1.sneak(), var1.sprint());
   }

   public static void perform03(boolean left) {
      PlayerInput var1 = client.player.input.playerInput;
      client.player.input.playerInput = new PlayerInput(var1.forward(), var1.backward(), left, var1.right(), var1.jump(), var1.sneak(), var1.sprint());
   }

   public static void perform04(boolean right) {
      PlayerInput var1 = client.player.input.playerInput;
      client.player.input.playerInput = new PlayerInput(var1.forward(), var1.backward(), var1.left(), right, var1.jump(), var1.sneak(), var1.sprint());
   }

   public static void perform05(boolean jumping) {
      PlayerInput var1 = client.player.input.playerInput;
      client.player.input.playerInput = new PlayerInput(var1.forward(), var1.backward(), var1.left(), var1.right(), jumping, var1.sneak(), var1.sprint());
   }

   public static void perform06(boolean sneaking) {
      PlayerInput var1 = client.player.input.playerInput;
      client.player.input.playerInput = new PlayerInput(var1.forward(), var1.backward(), var1.left(), var1.right(), var1.jump(), sneaking, var1.sprint());
   }

   public static void perform07(boolean sprinting) {
      PlayerInput var1 = client.player.input.playerInput;
      client.player.input.playerInput = new PlayerInput(var1.forward(), var1.backward(), var1.left(), var1.right(), var1.jump(), var1.sneak(), sprinting);
   }

   @Generated
   public MovementUtil01() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
