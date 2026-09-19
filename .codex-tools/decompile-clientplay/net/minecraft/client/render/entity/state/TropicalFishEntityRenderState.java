package net.minecraft.client.render.entity.state;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.passive.TropicalFishEntity.Variety;

@Environment(EnvType.CLIENT)
public class TropicalFishEntityRenderState extends LivingEntityRenderState {
   public Variety variety = Variety.FLOPPER;
   public int baseColor = -1;
   public int patternColor = -1;
}
