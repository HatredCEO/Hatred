package moonward.free.hud.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;
import moonward.free.Moonward;
import moonward.free.api.events.impl.HudRenderPostEvent;
import moonward.free.api.events.impl.PlayerMotionEvent;
import moonward.free.hud.HudAnchor;
import moonward.free.hud.HudElement;
import moonward.free.modules.impl.render.HUD;
import moonward.free.modules.settings.api.FloatRange;
import moonward.free.utils.animations.Easing;
import moonward.free.utils.animations.infinity.InfinityAnimation;
import moonward.free.utils.other.ClientUtil04;
import moonward.free.utils.render.RenderUtil01;
import moonward.free.utils.render.RenderUtil02;
import moonward.free.utils.render.fonts.Font01;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.world.GameMode;

public class StaffList extends HudElement {
   public final List<Inner02> list = new ArrayList();
   public final Pattern pattern = Pattern.compile("^\\w{3,16}$");
   public final List<String> list2 = Arrays.asList("mod", "moder", "moderator", "admin", "adm", "helper", "help", "curat", "curator", "dev", "support", "supp", "staff", "yt", "мод", "модер", "адм", "админ", "хелп", "помо", "владе", "отри", "таф", "курато", "разраб", "сапп", "ютуб", "стажер", "сотрудник");
   public final InfinityAnimation infinityAnimation;
   public final InfinityAnimation infinityAnimation2;

   public StaffList() {
      super("StaffList");
      this.infinityAnimation = new InfinityAnimation(Easing.VALUE_30);
      this.infinityAnimation2 = new InfinityAnimation(Easing.VALUE_30);
      ((FloatRange)this.getRangeSetting().getObject()).setFloatValue(0.75F);
      ((FloatRange)this.getRangeSetting().getObject()).setFloatValue2(0.05F);
   }

   public void setFlag2(PlayerMotionEvent e) {
      if (!isInputBlocked() && !this.isAnimation2()) {
         this.getList();
      }
   }

   public void getAnimation(HudRenderPostEvent e) {
      if (!isInputBlocked() && !this.isAnimation2()) {
         HUD var2 = (HUD)Moonward.instance.moduleManager.getList(HUD.class);
         if (var2 != null && var2.settingGroup.getObject() == HudAnchor.VALUE_2) {
            this.setFloatValue3(this.getRangeSetting(), this.getRangeSetting2(), 0.0F, 0.0F);
         } else {
            this.getList(e);
            super.getAnimation(e);
         }
      }
   }

   public void perform02() {
   }

   public void getList(HudRenderPostEvent e) {
      float var2 = this.getRangeSetting();
      float var3 = this.getRangeSetting2();
      float var4 = 70.0F;
      float var5 = 17.0F;
      boolean var6 = !this.list.isEmpty();
      boolean var7 = client.currentScreen instanceof ChatScreen;
      if (!var6 && !var7) {
         this.infinityAnimation2.setTimestamp(0.0, 200L);
      } else {
         this.infinityAnimation2.setTimestamp(1.0, 200L);
      }

      float var8 = this.infinityAnimation2.getDoubleValue3();
      if (var8 <= 0.05F) {
         this.setFloatValue3(var2, var3, 0.0F, 0.0F);
      } else {
         float var9 = 4.0F;
         float var10 = 5.5F;
         float var11 = 12.5F;
         float var12 = 10.25F;
         float var13 = 12.0F;
         float var14 = 5.0F;
         float var15 = 0.0F;

         for(Inner02 var17 : this.list) {
            var17.infinityAnimation.setTimestamp(var17.flag ? 1.0 : 0.0, 233L);
            float var18 = var17.infinityAnimation.getDoubleValue3();
            if (!(var18 <= 0.001F)) {
               var15 = Math.max(var15, Font01.fontRenderer4.getWidth(var17.inner01.text, 7.25F));
            }
         }

         for(Inner02 var37 : this.list) {
            float var39 = var37.infinityAnimation.getDoubleValue3();
            if (!(var39 <= 0.001F)) {
               float var19 = 10.25F * Math.min(1.0F, var39);
               var5 += var19;
               float var20 = Font01.fontRenderer2.getWidth(var37.text.getString(), 6.75F);
               float var21 = 8.5F + var15;
               float var22 = 16.0F + var20 + 10.0F + var21 + 5.5F;
               var4 = Math.max(var4, var22 - 3.0F);
            }
         }

         this.infinityAnimation.setTimestamp((double)var4, 200L);
         float var36 = this.infinityAnimation.getDoubleValue3();
         this.perform01(var2, var3, var36, var5, 4.0F, var8);
         int var38 = (int)Math.min(255.0F, Math.max(0.0F, 255.0F * var8));
         RenderUtil02.render33(Font01.fontRenderer9.getFont(10.0F), "\ue220", var2 + 4.0F, var3 + 4.0F, RenderUtil01.calculateValue36(RenderUtil01.calculateValue31(), var38));
         RenderUtil02.render33(Font01.fontRenderer2.getFont(7.85F), " Staff Online", var2 + 14.0F, var3 + 4.0F, RenderUtil01.calculateValue06(222, 222, 222, (double)var38));
         float var40 = var3 + 12.5F;

         for(Inner02 var42 : this.list) {
            float var43 = var42.infinityAnimation.getDoubleValue3();
            if (!(var43 <= 0.001F)) {
               float var44 = 10.25F * Math.min(1.0F, var43);
               int var23 = (int)(255.0F * var43 * var8);
               if (var23 < 5) {
                  var40 += var44;
               } else {
                  float var24 = var44 / 2.0F - 2.0F;
                  float var25 = 8.0F;
                  float var26 = var2 + 4.0F;
                  float var27 = var40 + var24 - 1.0F;
                  PlayerListEntry var29 = client.getNetworkHandler().getPlayerListEntry(var42.text2);
                  Identifier var28;
                  if (var29 != null) {
                     var28 = var29.getSkinTextures().texture();
                  } else {
                     var28 = DefaultSkinHelper.getTexture();
                  }

                  RenderUtil02.render48(var26, var27, var25, var25, 2.0F, 0.125F, 0.125F, 0.125F, 0.125F, var28, RenderUtil01.calculateValue36(-1, var23));
                  RenderUtil02.render32(Font01.fontRenderer2.getFont(6.75F), var42.text, var2 + 4.0F + 12.0F, var40 + var24 - 0.5F, var23);
                  float var30 = var2 + var36 - 5.5F - 5.0F;
                  float var31 = var40 + var24 + 1.0F;
                  int var10000;
                  switch (var42.inner01.ordinal()) {
                     case 0 -> var10000 = RenderUtil01.calculateValue06(32, 255, 32, (double)var23);
                     case 1 -> var10000 = RenderUtil01.calculateValue06(255, 214, 64, (double)var23);
                     case 2 -> var10000 = RenderUtil01.calculateValue06(255, 32, 32, (double)var23);
                     default -> throw new MatchException((String)null, (Throwable)null);
                  }

                  int var32 = var10000;
                  RenderUtil02.render01(var30, var31, 5.0F, 5.0F, 2.0F, var32);
                  if (!var42.inner01.text.isEmpty()) {
                     float var33 = Font01.fontRenderer4.getWidth(var42.inner01.text, 7.25F);
                     float var34 = var30 - 3.5F - var33;
                     RenderUtil02.render33(Font01.fontRenderer4.getFont(7.0F), var42.inner01.text, var34, var40 + 2.0F, RenderUtil01.calculateValue06(222, 222, 222, (double)var23));
                  }

                  var40 += var44;
               }
            }
         }

         this.setFloatValue3(var2, var3, var36, var5);
      }
   }

   public void getList() {
      if (client.getNetworkHandler() != null) {
         for(Inner02 var2 : this.list) {
            var2.flag = false;
         }

         for(PlayerListEntry var20 : client.getNetworkHandler().getPlayerList()) {
            String var3 = var20.getProfile().getName().replaceAll("[\\[\\]]", "");
            PlayerListEntry var4 = client.getNetworkHandler().getPlayerListEntry(var3);
            boolean var5 = var4 == null;
            boolean var6 = var20.getGameMode() == GameMode.SPECTATOR || var4 != null && var4.getGameMode() == GameMode.SPECTATOR;
            String var7 = var20.getDisplayName() != null ? var20.getDisplayName().getString().toLowerCase(Locale.ROOT) : "";
            String var8 = var3.toLowerCase(Locale.ROOT);
            String var9 = var7.contains(var8) ? var7.replace(var8, "") : var7;
            var9 = ClientUtil04.createString01(var9).replaceAll("§[0-9a-fk-or]", "").replaceAll("\\s+", " ").trim();
            boolean var10 = this.isList2(var9);
            boolean var11 = Moonward.instance.staffManager.isList(var3);
            boolean var12 = this.pattern.matcher(var3).matches();
            boolean var13 = client.player != null && !var3.equals(client.player.getName().getString());
            if (var12 && var13 && (var10 || var11)) {
               Optional var14 = this.list.stream().filter((s) -> s.text2.equals(var3)).findFirst();
               boolean var15 = client.world != null && client.world.getPlayers().stream().anyMatch((player) -> player.getGameProfile().getName().equalsIgnoreCase(var3));
               Inner01 var16;
               if (!var5 && !var6) {
                  if (var15) {
                     var16 = StaffList.Inner01.VALUE_2;
                  } else {
                     var16 = StaffList.Inner01.VALUE_1;
                  }
               } else {
                  var16 = StaffList.Inner01.VALUE_3;
               }

               if (var14.isPresent()) {
                  Inner02 var17 = (Inner02)var14.get();
                  var17.flag = true;
                  var17.inner01 = var16;
               } else {
                  Text var22 = var20.getDisplayName();
                  if (var22 != null) {
                     var22 = ClientUtil04.createText03(var22);
                  }

                  Inner02 var18 = new Inner02(var22 == null ? Text.of(var20.getProfile().getName()) : var22, var3, var16);
                  var18.flag = true;
                  this.list.add(var18);
               }
            }
         }

         this.list.removeIf((staff) -> !staff.flag && staff.infinityAnimation.getDoubleValue3() == 0.0F);
      }
   }

   public boolean isList2(String prefix) {
      if (prefix.isEmpty()) {
         return false;
      } else {
         String[] var2 = prefix.split("[^\\p{L}\\p{N}]+");

         for(String var6 : var2) {
            if (!var6.isEmpty()) {
               String var7 = var6.toLowerCase(Locale.ROOT);

               for(String var9 : this.list2) {
                  if (var9.length() <= 3) {
                     if (var7.equals(var9)) {
                        return true;
                     }
                  } else if (var7.startsWith(var9)) {
                     return true;
                  }
               }
            }
         }

         return false;
      }
   }

   public static enum Inner01 {
      VALUE_1(""),
      VALUE_2(""),
      VALUE_3("SPEC");

      public final String text;

      public Inner01(String text) {
         this.text = text;
      }
   }

   public static class Inner02 {
      public Text text;
      public String text2;
      public Inner01 inner01;
      public boolean flag;
      public InfinityAnimation infinityAnimation;

      public Inner02(Text prefix, String name, Inner01 status) {
         this.infinityAnimation = new InfinityAnimation(Easing.VALUE_30, 233L);
         this.text = prefix;
         this.text2 = name;
         this.inner01 = status;
      }
   }
}
