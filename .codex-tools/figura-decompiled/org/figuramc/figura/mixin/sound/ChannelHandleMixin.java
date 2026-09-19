package org.figuramc.figura.mixin.sound;

import java.util.UUID;
import net.minecraft.class_4235.class_4236;
import org.figuramc.figura.ducks.ChannelHandleAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin({class_4236.class})
public class ChannelHandleMixin implements ChannelHandleAccessor {
   @Unique
   private UUID owner;
   @Unique
   private String name;

   @Override
   public UUID getOwner() {
      return this.owner;
   }

   @Override
   public void setOwner(UUID uuid) {
      this.owner = uuid;
   }

   @Override
   public String getName() {
      return this.name;
   }

   @Override
   public void setName(String name) {
      this.name = name;
   }
}
