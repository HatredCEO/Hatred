package net.minecraft.client.render.entity.state;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.passive.MooshroomEntity.Type;

@Environment(EnvType.CLIENT)
public class MooshroomEntityRenderState extends LivingEntityRenderState {
   public Type type = Type.RED;
}
