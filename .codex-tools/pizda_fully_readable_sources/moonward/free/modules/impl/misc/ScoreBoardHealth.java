package moonward.free.modules.impl.misc;

import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.scoreboard.ReadableScoreboardScore;
import net.minecraft.scoreboard.ScoreboardDisplaySlot;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.number.StyledNumberFormat;

public class ScoreBoardHealth extends Module {
   public ScoreBoardHealth() {
      super("ScoreBoardHealth", ModuleCategory.MISC);
      this.setEnabled(true);
   }

   public float calculateValue01(LivingEntity entity) {
      return this.calculateValue02(entity, false);
   }

   public float calculateValue02(LivingEntity entity, boolean includeAbsorption) {
      float var3 = this.calculateValue03(entity);
      if (includeAbsorption) {
         var3 += Math.max(0.0F, entity.getAbsorptionAmount());
      }

      return Math.max(0.0F, var3);
   }

   public float calculateValue03(LivingEntity entity) {
      if (!this.isEnabled()) {
         return entity.getHealth();
      } else if (entity instanceof PlayerEntity) {
         PlayerEntity var2 = (PlayerEntity)entity;
         ScoreboardObjective var3 = var2.getScoreboard().getObjectiveForSlot(ScoreboardDisplaySlot.BELOW_NAME);
         if (var3 == null) {
            return entity.getHealth();
         } else {
            ReadableScoreboardScore var4 = var2.getScoreboard().getScore(var2, var3);
            if (var4 == null) {
               return entity.getHealth();
            } else {
               String var5 = ReadableScoreboardScore.getFormattedScore(var4, var3.getNumberFormatOr(StyledNumberFormat.EMPTY)).getString().replaceAll("[^0-9.,-]", "").replace(',', '.');
               if (var5.isEmpty()) {
                  return entity.getHealth();
               } else {
                  try {
                     return Float.parseFloat(var5);
                  } catch (NumberFormatException var7) {
                     return entity.getHealth();
                  }
               }
            }
         }
      } else {
         return entity.getHealth();
      }
   }
}
