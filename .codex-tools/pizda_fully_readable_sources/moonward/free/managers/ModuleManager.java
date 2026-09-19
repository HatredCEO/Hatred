package moonward.free.managers;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.Generated;
import meteordevelopment.orbit.EventHandler;
import moonward.free.Moonward;
import moonward.free.api.events.impl.ClientTickEvent;
import moonward.free.api.events.impl.HudRenderEvent;
import moonward.free.api.events.impl.KeyboardEvent;
import moonward.free.api.events.impl.MouseButtonEvent;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.modules.impl.client.AuraTargets;
import moonward.free.modules.impl.client.ClientSounds;
import moonward.free.modules.impl.client.Panic;
import moonward.free.modules.impl.client.UI;
import moonward.free.modules.impl.combat.AntiBot;
import moonward.free.modules.impl.combat.Aura;
import moonward.free.modules.impl.combat.AutoExplosion;
import moonward.free.modules.impl.combat.AutoSwap;
import moonward.free.modules.impl.combat.AutoTotem;
import moonward.free.modules.impl.combat.ClickPearl;
import moonward.free.modules.impl.combat.CrystalSpammer;
import moonward.free.modules.impl.combat.Hitboxes;
import moonward.free.modules.impl.combat.NoFriendDamage;
import moonward.free.modules.impl.combat.ProjectileHelper;
import moonward.free.modules.impl.combat.kilka.gcd.RotationGcd;
import moonward.free.modules.impl.misc.AutoAccept;
import moonward.free.modules.impl.misc.AutoTool;
import moonward.free.modules.impl.misc.BowSpam;
import moonward.free.modules.impl.misc.CrystalOptimizer;
import moonward.free.modules.impl.misc.ElytraSwap;
import moonward.free.modules.impl.misc.FakePlayer;
import moonward.free.modules.impl.misc.FastUse;
import moonward.free.modules.impl.misc.FreeCamera;
import moonward.free.modules.impl.misc.LonyHelper;
import moonward.free.modules.impl.misc.MiddleClickFriend;
import moonward.free.modules.impl.misc.NameProtect;
import moonward.free.modules.impl.misc.NoJumpDelay;
import moonward.free.modules.impl.misc.NoPush;
import moonward.free.modules.impl.misc.ScoreBoardHealth;
import moonward.free.modules.impl.misc.WellHelper;
import moonward.free.modules.impl.movement.AirStuck;
import moonward.free.modules.impl.movement.Blink;
import moonward.free.modules.impl.movement.ElytraAutopilot;
import moonward.free.modules.impl.movement.ElytraBooster;
import moonward.free.modules.impl.movement.ElytraFly;
import moonward.free.modules.impl.movement.ElytraForward;
import moonward.free.modules.impl.movement.ElytraMotion;
import moonward.free.modules.impl.movement.Fly;
import moonward.free.modules.impl.movement.GuiMove;
import moonward.free.modules.impl.movement.NoSlow;
import moonward.free.modules.impl.movement.NoWeb;
import moonward.free.modules.impl.movement.Speed;
import moonward.free.modules.impl.movement.Sprint;
import moonward.free.modules.impl.render.Ambience;
import moonward.free.modules.impl.render.Arrows;
import moonward.free.modules.impl.render.BlockOverlay;
import moonward.free.modules.impl.render.Crosshair;
import moonward.free.modules.impl.render.FireworkESP;
import moonward.free.modules.impl.render.Fullbright;
import moonward.free.modules.impl.render.HUD;
import moonward.free.modules.impl.render.KillEffect;
import moonward.free.modules.impl.render.NameTags;
import moonward.free.modules.impl.render.NoRender;
import moonward.free.modules.impl.render.Particles;
import moonward.free.modules.impl.render.Predictions;
import moonward.free.modules.impl.render.SoulESP;
import moonward.free.modules.impl.render.SwingAnimations;
import moonward.free.modules.impl.render.TargetEsp;
import moonward.free.modules.impl.render.Tracers;
import moonward.free.modules.settings.Setting;
import moonward.free.modules.settings.impl.BooleanSetting;
import moonward.free.modules.settings.impl.ModeSetting;
import moonward.free.utils.MinecraftAccess;
import moonward.free.utils.rotations.Rotation;
import moonward.free.utils.rotations.RotationController;
import moonward.free.utils.world.WorldUtil02;
import net.minecraft.client.option.Perspective;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;

public class ModuleManager implements MinecraftAccess {
   public final List<Module> list = new ArrayList();
   public float floatValue;
   public final Map<String, Long> map = new HashMap();

   public ModuleManager() {
      Moonward.instance.eventHandler.subscribe(this);
      this.getList(new Sprint(), new Speed(), new UI(), new ClientSounds(), new NameTags(), new GuiMove(), new Aura(), new NoPush(), new NoRender(), new FastUse(), new NoSlow(), new TargetEsp(), new NoFriendDamage(), new Panic(), new NoJumpDelay(), new AutoTotem(), new AntiBot(), new Hitboxes(), new Fullbright(), new ElytraSwap(), new MiddleClickFriend(), new ClickPearl(), new ElytraForward(), new ElytraBooster(), new Ambience(), new AuraTargets(), new Tracers(), new AutoAccept(), new HUD(), new Predictions(), new SwingAnimations(), new ElytraMotion(), new Crosshair(), new AutoTool(), new FakePlayer(), new Fly(), new Arrows(), new CrystalOptimizer(), new AutoExplosion(), new BowSpam(), new NameProtect(), new ScoreBoardHealth(), new WellHelper(), new NoWeb(), new FreeCamera(), new LonyHelper(), new CrystalSpammer(), new AirStuck(), new FireworkESP(), new BlockOverlay(), new ProjectileHelper(), new ElytraFly(), new Particles(), new Blink(), new KillEffect(), new SoulESP(), new AutoSwap(), new ElytraAutopilot());

      for(Module var2 : this.list) {
         try {
            for(Field var6 : var2.getClass().getDeclaredFields()) {
               if (Setting.class.isAssignableFrom(var6.getType())) {
                  var6.setAccessible(true);
                  Setting var7 = (Setting)var6.get(var2);
                  if (var7 != null && !var2.getSettings().contains(var7)) {
                     var2.getSettings().add(var7);
                  }
               }
            }
         } catch (Exception var8) {
         }
      }

   }

   public void getList(Module... module) {
      this.list.addAll(List.of(module));
   }

   @EventHandler
   public void setFloatValue(ClientTickEvent e) {
      if (!Module.isInputBlocked()) {
         client.player.setPitch(MathHelper.clamp(client.player.getPitch(), -90.0F, 90.0F));
         Aura var2 = (Aura)this.getList(Aura.class);
         if (var2 != null) {
            if (var2.isEnabled() && var2.getTarget() != null) {
               this.floatValue = 0.0F;
            } else {
               var2.resetRotationModes();
               this.floatValue += 0.002F;
               this.floatValue = MathHelper.clamp(this.floatValue, 0.0F, 1.0F);
               float var3 = client.player.getYaw();
               float var4 = client.player.getPitch();
               float var5 = client.gameRenderer.getCamera().getYaw();
               float var6 = client.gameRenderer.getCamera().getPitch();
               if (client.options.getPerspective() == Perspective.THIRD_PERSON_FRONT) {
                  var5 = MathHelper.wrapDegrees(var5 - 180.0F);
                  var6 = -var6;
               }

               float var7 = MathHelper.wrapDegrees(var5 - var3);
               float var8 = var6 - var4;
               float var9 = Math.max(this.floatValue, 0.0F);
               float var10 = var3 + var7 * var9;
               float var11 = var4 + var8 * (var9 / 2.0F);
               float var12 = RotationGcd.calculateValue02();
               var10 -= (var10 - var3) % var12;
               var11 -= (var11 - var4) % var12;
               var11 = MathHelper.clamp(var11, -90.0F, 90.0F);
               RotationController.getRotationController(new Rotation(var10, var11), 360.0F, 360.0F, 360.0F, 360.0F, 0, 2, false);
            }
         }
      }
   }

   public Vec2f createVec2f01(float desiredYawDelta, float desiredPitchDelta) {
      double var3 = (Double)client.options.getMouseSensitivity().getValue();
      float var5 = (float)(var3 * 0.6 + 0.2);
      float var6 = var5 * var5 * var5 * 8.0F * 0.15F;
      float var7 = -desiredYawDelta / var6;
      float var8 = desiredPitchDelta / var6;
      int var9 = Math.round(var7);
      int var10 = Math.round(var8);
      float var11 = (float)(-var9) * var6;
      float var12 = (float)var10 * var6;
      return new Vec2f(var11, var12);
   }

   @EventHandler
   public void getMap(ClientTickEvent e) {
      if (!WorldUtil02.list.isEmpty()) {
         WorldUtil02.getInner07();
      }

      if (!WorldUtil02.list2.isEmpty()) {
         WorldUtil02.getList2();
      }

      if (Moonward.instance.partyManager != null && client.player != null) {
         long var2 = System.currentTimeMillis();
         if (!this.map.containsKey("lastUpdate") || var2 - (Long)this.map.get("lastUpdate") >= 500L) {
            Moonward.instance.partyManager.perform07();
            Moonward.instance.partyManager.perform08();
            this.map.put("lastUpdate", var2);
         }
      }

   }

   @EventHandler
   public void getList(KeyboardEvent e) {
      if (!Module.isInputBlocked() && client.currentScreen == null && !Moonward.instance.panic) {
         if (e.getIndex2() == 1) {
            for(Module var3 : this.list) {
               for(Setting var5 : var3.getSettings()) {
                  if (var5 instanceof BooleanSetting) {
                     BooleanSetting var6 = (BooleanSetting)var5;
                     if (!var6.bind.isIndex() && e.getIndex() == var6.bind.getIndex()) {
                        var6.setObject(!(Boolean)var6.getObject());
                     }
                  }
               }

               if (var3.getBind().getIndex() == e.getIndex() && !var3.getBind().isIndex() && !var3.getBind().isFlag()) {
                  var3.toggle();
               }
            }
         }

      }
   }

   @EventHandler
   public void getList(MouseButtonEvent e) {
      if (!Module.isInputBlocked() && client.currentScreen == null && !Moonward.instance.panic) {
         if (e.getIndex2() == 1) {
            for(Module var3 : this.list) {
               for(Setting var5 : var3.getSettings()) {
                  if (var5 instanceof BooleanSetting) {
                     BooleanSetting var6 = (BooleanSetting)var5;
                     if (!var6.bind.isIndex() && e.getIndex() == var6.bind.getIndex()) {
                        var6.setObject(!(Boolean)var6.getObject());
                     }
                  }
               }

               if (var3.getBind().getIndex() == e.getIndex() && !var3.getBind().isIndex() && var3.getBind().isFlag()) {
                  var3.toggle();
               }
            }
         }

      }
   }

   @EventHandler
   public void onEvent01(HudRenderEvent e) {
      if (!Module.isInputBlocked()) {
         for(Module var3 : this.getList()) {
            for(Setting var5 : var3.getSettings()) {
               if (var5 instanceof BooleanSetting) {
                  BooleanSetting var6 = (BooleanSetting)var5;
                  var6.infinityAnimation.setTimestamp((Boolean)var6.getObject() ? 1.0 : 0.0, 250L);
               }

               if (var5 instanceof ModeSetting) {
                  ModeSetting var7 = (ModeSetting)var5;
                  var7.getTheme().infinityAnimation.setTimestamp(1.0, 250L);
               }
            }
         }

      }
   }

   public List<Module> getList(ModuleCategory category) {
      return this.list.stream().filter((m) -> m.getCategory() == category).toList();
   }

   public List<ModuleCategory> createList01() {
      return Arrays.asList(ModuleCategory.values());
   }

   public <T extends Module> T getList(Class<T> clazz) {
      for(Module var3 : this.list) {
         if (clazz.isInstance(var3)) {
            return (T)var3;
         }
      }

      return null;
   }

   public Module getList(String name) {
      for(Module var3 : this.list) {
         if (name.equalsIgnoreCase(var3.getName())) {
            return var3;
         }
      }

      return null;
   }

   @Generated
   public List<Module> getList() {
      return this.list;
   }

   @Generated
   public float getFloatValue() {
      return this.floatValue;
   }

   @Generated
   public Map<String, Long> getMap() {
      return this.map;
   }
}
