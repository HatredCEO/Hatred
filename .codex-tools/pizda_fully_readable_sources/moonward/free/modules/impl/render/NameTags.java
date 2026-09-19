package moonward.free.modules.impl.render;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import meteordevelopment.orbit.EventHandler;
import moonward.free.Moonward;
import moonward.free.api.events.impl.HudRenderPreEvent;
import moonward.free.managers.FriendManager;
import moonward.free.managers.WaypointManager;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.modules.impl.misc.NameProtect;
import moonward.free.modules.settings.api.SettingVisibility;
import moonward.free.modules.settings.impl.BooleanSetting;
import moonward.free.modules.settings.impl.MultiBooleanSetting;
import moonward.free.modules.settings.impl.SettingGroup;
import moonward.free.utils.network.ChatUtil;
import moonward.free.utils.network.EntityNetworkUtil;
import moonward.free.utils.other.ClientUtil04;
import moonward.free.utils.render.RenderUtil01;
import moonward.free.utils.render.RenderUtil02;
import moonward.free.utils.render.fonts.Font01;
import moonward.free.utils.world.WorldUtil04;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class NameTags extends Module {
   public final MultiBooleanSetting multiBooleanSetting = new MultiBooleanSetting("Отображать", new BooleanSetting[]{new BooleanSetting("Игроки", true), new BooleanSetting("Предметы", true)});
   public final BooleanSetting booleanSetting = new BooleanSetting("Зачарования", true);
   public final SettingGroup<Inner01> settingGroup;
   public final BooleanSetting booleanSetting2;
   public final List<ItemStack> list;
   public final List<String> list2;
   public final Map<String, double[]> map;
   public final Set<String> set;
   public final Map<UUID, Boolean> map2;
   public final Map<ItemEntity, Inner02> map3;
   public static final String text = "ꔗꔥꔡꔀꔉ◆┃ꔳꔅꔂꕠꕄꔖꕈꔨꔤꔠꔄꔒꕒꔈꕀꔶꔲꕖꕗꕘᴀʙᴄᴅᴇғɢʜɪᴊᴋʟᴍɴꜱᴏᴘǫʀᴛᴜᴠᴡꜰʏᴢ";

   public NameTags() {
      super("NameTags", ModuleCategory.RENDER);
      this.settingGroup = new SettingGroup<Inner01>("Шрифт", NameTags.Inner01.VALUE_1);
      this.booleanSetting2 = new BooleanSetting("Очистить элитры", false);
      this.list = new ArrayList(6);
      this.list2 = new ArrayList(3);
      this.map = new HashMap();
      this.set = new HashSet();
      this.map2 = new HashMap();
      this.map3 = new WeakHashMap();
   }

   public static String createString01(String s) {
      return s == null ? "" : s.replaceAll("(?i)§[0-9A-FK-OR]", "").trim().toLowerCase(Locale.ROOT);
   }

   public static String createString02(Map<String, double[]> raw, String normalized) {
      for(String var3 : raw.keySet()) {
         if (createString01(var3).equals(normalized)) {
            return var3;
         }
      }

      return normalized;
   }

   @EventHandler(
      priority = -200
   )
   public void getBooleanSetting2(HudRenderPreEvent e) {
      if (client.world != null && client.player != null) {
         if ((Boolean)this.booleanSetting2.getObject()) {
            this.map2.clear();
            this.booleanSetting2.setObject(false);
            ChatUtil.sendClientMessage("§aСписок игроков с элитрами очищен.");
         }

         float var2 = e.getRenderTickCounter().getTickDelta(true);
         if ((Boolean)this.multiBooleanSetting.createBooleanSetting01("Предметы").getObject()) {
            this.getMap3(var2, e);
         }

         if ((Boolean)this.multiBooleanSetting.createBooleanSetting01("Игроки").getObject()) {
            this.getMap(var2, e);
         }

      }
   }

   public void getMap(float tickDelta, HudRenderPreEvent e) {
      this.map.clear();
      this.set.clear();
      Map var3 = Collections.emptyMap();
      boolean var4 = Moonward.instance.partyManager != null && Moonward.instance.partyManager.isText2();
      if (var4) {
         var3 = Moonward.instance.partyManager.getMap();

         for(Map.Entry var6 : var3.entrySet()) {
            this.map.put(createString01((String)var6.getKey()), (double[])var6.getValue());
         }
      }

      for(Entity var23 : client.world.getEntities()) {
         if (var23 instanceof PlayerEntity var7) {
            if (var23 != client.player || client.getEntityRenderDispatcher().camera.isThirdPerson()) {
               double var8 = MathHelper.lerp((double)tickDelta, var7.lastRenderX, var7.getX());
               double var10 = MathHelper.lerp((double)tickDelta, var7.lastRenderY, var7.getY()) + (double)var7.getHeight() + 0.5;
               double var12 = MathHelper.lerp((double)tickDelta, var7.lastRenderZ, var7.getZ());
               Vec3d var14 = WorldUtil04.getMatrix4f(new Vec3d(var8, var10, var12));
               if (!(var14.z <= 0.0) && !(var14.z >= 1.0)) {
                  float var15 = (float)(var14.getY() - 5.699999809265137);
                  String var16 = var7.getNameForScoreboard();
                  String var17 = createString01(var16);
                  boolean var18 = var4 && this.map.containsKey(var17);
                  double var19 = 0.0;
                  if (var18) {
                     this.set.add(var17);
                     var19 = client.player.getPos().distanceTo(new Vec3d(var8, var10, var12));
                  }

                  ItemStack var21 = var7.getEquippedStack(EquipmentSlot.CHEST);
                  if (var21.getItem() == Items.ELYTRA) {
                     this.map2.put(var7.getUuid(), true);
                  }

                  this.render02(var7, var14, var15, e, var18, var19);
               }
            }
         }
      }

      if (var4) {
         this.getList2(this.set, var3, e);
      }

   }

   public void getList2(Set<String> alreadyVisibleNorm, Map<String, double[]> partyRaw, HudRenderPreEvent e) {
      if (client.player != null) {
         double var4 = client.player.getX();
         double var6 = client.player.getY();
         double var8 = client.player.getZ();
         int var10 = client.getWindow().getScaledWidth();
         int var11 = client.getWindow().getScaledHeight();
         Iterator var12 = partyRaw.entrySet().iterator();

         while(true) {
            Map.Entry var13;
            double[] var15;
            Vec3d var16;
            while(true) {
               if (!var12.hasNext()) {
                  List var23 = Moonward.instance.partyManager.getList();
                  if (var23 != null) {
                     Iterator var24 = var23.iterator();

                     while(true) {
                        WaypointManager.Inner01 var25;
                        while(true) {
                           if (!var24.hasNext()) {
                              return;
                           }

                           var25 = (WaypointManager.Inner01)var24.next();
                           if (var25 != null && !alreadyVisibleNorm.contains(createString01(var25.text))) {
                              try {
                                 var26 = WorldUtil04.getMatrix4f(new Vec3d(var25.doubleValue, var25.doubleValue2 + 1.8, var25.doubleValue3));
                                 break;
                              } catch (Exception var21) {
                              }
                           }
                        }

                        float var27 = (float)var26.x;
                        float var28 = (float)var26.y - 10.0F;
                        if (var26.z <= 0.0 || var26.z >= 1.0 || var27 < -50.0F || var27 > (float)(var10 + 50) || var28 < -50.0F || var28 > (float)(var11 + 50)) {
                           var27 = MathHelper.clamp(var27, 12.0F, (float)var10 - 12.0F);
                           var28 = MathHelper.clamp(var28, 12.0F, (float)var11 - 12.0F);
                        }

                        double var29 = Math.sqrt((var25.doubleValue - var4) * (var25.doubleValue - var4) + (var25.doubleValue2 - var6) * (var25.doubleValue2 - var6) + (var25.doubleValue3 - var8) * (var25.doubleValue3 - var8));
                        this.list2.clear();
                        this.list2.add(var25.text);
                        this.list2.add(String.format(Locale.ROOT, "%.1f м", var29));
                        if (var25.text2 != null && !var25.text2.isEmpty()) {
                           this.list2.add("Сообщил: " + var25.text2);
                        }

                        this.render01(this.list2, var27, var28, true, e);
                     }
                  }

                  return;
               }

               var13 = (Map.Entry)var12.next();
               String var14 = createString01((String)var13.getKey());
               if (!alreadyVisibleNorm.contains(var14)) {
                  var15 = (double[])var13.getValue();

                  try {
                     var16 = WorldUtil04.getMatrix4f(new Vec3d(var15[0], var15[1] + 1.8, var15[2]));
                     break;
                  } catch (Exception var22) {
                  }
               }
            }

            float var17 = (float)var16.x;
            float var18 = (float)var16.y - 10.0F;
            if (var16.z <= 0.0 || var16.z >= 1.0 || var17 < -50.0F || var17 > (float)(var10 + 50) || var18 < -50.0F || var18 > (float)(var11 + 50)) {
               var17 = MathHelper.clamp(var17, 12.0F, (float)var10 - 12.0F);
               var18 = MathHelper.clamp(var18, 12.0F, (float)var11 - 12.0F);
            }

            double var19 = Math.sqrt((var15[0] - var4) * (var15[0] - var4) + (var15[1] - var6) * (var15[1] - var6) + (var15[2] - var8) * (var15[2] - var8));
            this.list2.clear();
            this.list2.add((String)var13.getKey());
            this.list2.add(String.format(Locale.ROOT, "%.1f м", var19));
            this.render01(this.list2, var17, var18, false, e);
         }
      }
   }

   public void render01(List<String> lines, float centerX, float anchorY, boolean enemy, HudRenderPreEvent e) {
      if (lines != null && !lines.isEmpty()) {
         float var6 = 6.5F;
         float var7 = 1.5F;
         float var8 = 4.0F;
         float var9 = 2.2F;
         float var10 = 0.0F;

         for(int var11 = 0; var11 < lines.size(); ++var11) {
            float var12 = this.getSettingGroup((String)lines.get(var11), var6, false);
            if (var12 > var10) {
               var10 = var12;
            }
         }

         float var22 = (float)lines.size() * (var6 + 1.0F) + (float)(lines.size() - 1) * var7;
         float var23 = var10 + var8 * 2.0F;
         float var13 = var22 + var9 * 2.0F;
         float var14 = centerX - var23 / 2.0F;
         float var15 = anchorY - var13 - 4.0F;
         int var16 = enemy ? RenderUtil01.calculateValue06(60, 10, 10, 170.0) : RenderUtil01.calculateValue06(50, 10, 40, 170.0);
         RenderUtil02.render01(var14, var15, var23, var13, 2.3F, var16);
         float var17 = var15 + var9;
         int var18 = RenderUtil01.calculateValue06(255, 255, 255, 235.0);

         for(int var19 = 0; var19 < lines.size(); ++var19) {
            String var20 = (String)lines.get(var19);
            float var21 = this.getSettingGroup(var20, var6, false);
            this.getSettingGroup(e, var20, centerX - var21 / 2.0F, var17, var18, var6, false);
            var17 += var6 + 1.0F + var7;
         }

      }
   }

   public void render02(PlayerEntity entity, Vec3d position, float posY, HudRenderPreEvent e, boolean isPartyMember, double distance) {
      this.getMap2(entity, position, posY, e, isPartyMember, distance);
   }

   public void getMap2(PlayerEntity entity, Vec3d position, float posY, HudRenderPreEvent e, boolean isPartyMember, double distance) {
      Text var8 = ClientUtil04.createText03(entity.getDisplayName());
      String var9 = entity.getNameForScoreboard();
      String var10 = entity.getDisplayName().getString();
      NameProtect var11 = (NameProtect)Moonward.instance.moduleManager.getList(NameProtect.class);
      Object var12 = var8;
      if (var11 != null && var11.isEnabled()) {
         String var13 = var11.getBooleanSetting(var10);
         if (!var13.equals(var10)) {
            var12 = Text.literal(var13).setStyle(var8.getStyle());
         }
      }

      float var29 = EntityNetworkUtil.getEffectiveHealth(entity, false);
      String var14 = String.format(Locale.ROOT, "%.1fHP", var29);
      int var15;
      if (var29 > 15.0F) {
         var15 = RenderUtil01.calculateValue06(85, 255, 85, 255.0);
      } else if (var29 >= 10.0F) {
         var15 = RenderUtil01.calculateValue06(255, 255, 85, 255.0);
      } else {
         var15 = RenderUtil01.calculateValue06(255, 85, 85, 255.0);
      }

      MutableText var16 = ((Text)var12).copy().append(Text.literal(" [").setStyle(Style.EMPTY.withColor(Formatting.GRAY))).append(Text.literal(var14).setStyle(Style.EMPTY.withColor(var15))).append(Text.literal("]").setStyle(Style.EMPTY.withColor(Formatting.GRAY)));
      float var17 = this.getSettingGroup((Text)var16, 7.5F, true);
      float var18 = 0.0F;
      String var19 = null;
      float var20 = 0.0F;
      if (isPartyMember && distance > 0.0) {
         var19 = String.format(Locale.ROOT, "%.1fM", distance);
         var20 = this.getSettingGroup(var19, 6.0F, false);
         var18 = 12.0F;
      }

      boolean var33;
      label49: {
         FriendManager var10000 = Moonward.instance.friendManager;
         if (!FriendManager.isList(var9)) {
            var10000 = Moonward.instance.friendManager;
            if (!FriendManager.isList(var10)) {
               var33 = false;
               break label49;
            }
         }

         var33 = true;
      }

      boolean var21 = var33;
      if (var19 != null) {
         float var22 = var20 + 6.0F;
         float var23 = (float)(position.getX() - (double)var22 / 2.0);
         RenderUtil02.render01(var23, posY - var18 - 2.0F, var22, 10.0F, 2.0F, RenderUtil01.calculateValue06(0, 100, 0, 150.0));
         this.getSettingGroup(e, var19, (float)(position.getX() - (double)var20 / 2.0), posY - var18, RenderUtil01.calculateValue06(85, 255, 85, 255.0), 6.0F, false);
      }

      int var30 = var21 ? RenderUtil01.calculateValue06(35, 111, 35, 200.0) : RenderUtil01.calculateValue06(25, 25, 25, 155.0);
      RenderUtil02.render02((float)(position.getX() - (double)var17 / 2.0 - 3.0), posY - 3.0F, var17 + 6.0F, 14.0F, var30);
      this.getSettingGroup(e, (Text)var16, (float)(position.getX() - (double)var17 / 2.0), posY, 255, 7.5F, true);
      if ((Boolean)this.map2.getOrDefault(entity.getUuid(), false)) {
         float var31 = 12.0F;
         float var24 = (float)(position.getX() + (double)var17 / 2.0 + 5.0);
         float var25 = posY - 1.0F;
         MatrixStack var26 = e.getDrawContext().getMatrices();
         var26.push();
         float var27 = 0.75F;
         var26.translate(var24, var25, 0.0F);
         var26.scale(var27, var27, 1.0F);
         ItemStack var28 = new ItemStack(Items.ELYTRA);
         e.getDrawContext().drawItem(var28, 0, 0);
         var26.pop();
      }

      this.getList(entity, position, posY, e, var18 > 0.0F);
   }

   public void getList(PlayerEntity entity, Vec3d position, float posY, HudRenderPreEvent e, boolean hasDistanceOffset) {
      this.list.clear();
      ItemStack var6 = entity.getMainHandStack();
      ItemStack var7 = entity.getOffHandStack();
      if (!var6.isEmpty()) {
         this.list.add(var6);
      }

      if (!var7.isEmpty()) {
         this.list.add(var7);
      }

      ItemStack var8 = entity.getEquippedStack(EquipmentSlot.HEAD);
      ItemStack var9 = entity.getEquippedStack(EquipmentSlot.CHEST);
      ItemStack var10 = entity.getEquippedStack(EquipmentSlot.LEGS);
      ItemStack var11 = entity.getEquippedStack(EquipmentSlot.FEET);
      if (!var8.isEmpty()) {
         this.list.add(var8);
      }

      if (!var9.isEmpty()) {
         this.list.add(var9);
      }

      if (!var10.isEmpty()) {
         this.list.add(var10);
      }

      if (!var11.isEmpty()) {
         this.list.add(var11);
      }

      if (!this.list.isEmpty()) {
         int var12 = this.list.size();
         float var13 = 16.0F;
         float var14 = 2.0F;
         float var15 = (float)var12 * var13 + (float)(var12 - 1) * var14;
         float var16 = (float)(position.getX() - (double)var15 / 2.0);
         float var17 = posY + (float)(hasDistanceOffset ? -24 : -12);
         MatrixStack var18 = e.getDrawContext().getMatrices();

         for(int var19 = 0; var19 < var12; ++var19) {
            ItemStack var20 = (ItemStack)this.list.get(var19);
            float var21 = var16 + (float)var19 * (var13 + var14);
            Set var22 = EnchantmentHelper.getEnchantments(var20).getEnchantmentEntries();
            if ((Boolean)this.booleanSetting.getObject() && !var22.isEmpty()) {
               float var23 = var17 - 16.0F;

               for(Object2IntMap.Entry var25 : var22) {
                  String var26 = Enchantment.getName((RegistryEntry)var25.getKey(), var25.getIntValue()).getString();
                  String var27 = var26.substring(0, Math.min(var26.length(), 2));
                  String var28 = var27 + var25.getIntValue();
                  float var29 = this.getSettingGroup(var28, 6.0F, false);
                  int var30 = -1;
                  if (var27.equalsIgnoreCase("Sh") && var25.getIntValue() > 5 || var27.equalsIgnoreCase("Pr") && var25.getIntValue() > 4) {
                     var30 = RenderUtil01.calculateValue06(212, 45, 43, 255.0);
                  }

                  this.getSettingGroup(e, var28, var21 - var29 / 2.0F, var23, var30, 6.0F, false);
                  var23 -= 8.0F;
               }
            }

            float var31 = 0.7F;
            float var32 = -18.0F;
            var18.push();
            var18.translate(var21 + var32, var17 + var32, 0.0F);
            var18.scale(var31, var31, 1.0F);
            e.getDrawContext().drawItem(var20, (int)(-var32), (int)(-var32));
            e.getDrawContext().drawStackOverlay(client.textRenderer, var20, (int)(-var32), (int)(-var32));
            var18.pop();
         }

      }
   }

   public void getMap3(float tickDelta, HudRenderPreEvent e) {
      if (client.player != null) {
         MatrixStack var3 = e.getDrawContext().getMatrices();
         int var4 = RenderUtil01.calculateValue06(25, 25, 25, 155.0);
         float var5 = 0.85F;
         float var6 = 16.0F * var5;
         float var7 = 4.0F;
         float var8 = 2.5F;

         for(Entity var10 : client.world.getEntities()) {
            if (var10 instanceof ItemEntity) {
               ItemEntity var11 = (ItemEntity)var10;
               double var12 = MathHelper.lerp((double)tickDelta, var10.lastRenderX, var10.getX());
               double var14 = MathHelper.lerp((double)tickDelta, var10.lastRenderY, var10.getY()) + (double)var10.getHeight() + 0.5;
               double var16 = MathHelper.lerp((double)tickDelta, var10.lastRenderZ, var10.getZ());
               Vec3d var18 = WorldUtil04.getMatrix4f(new Vec3d(var12, var14, var16));
               if (!(var18.z <= 0.0) && !(var18.z >= 1.0)) {
                  ItemStack var19 = var11.getStack();
                  if (!var19.isEmpty()) {
                     Inner02 var20 = (Inner02)this.map3.computeIfAbsent(var11, (k) -> new Inner02());
                     int var21 = var19.getCount();
                     String var22 = var19.getName().getString();
                     if (var20.text == null || var20.index != var21 || !var22.equals(var20.text2)) {
                        Text var23 = var19.getName();
                        Object var24;
                        if (!this.checkCondition01(var22) && var23.getSiblings().isEmpty()) {
                           int var25 = var19.getRarity().ordinal();
                           Formatting var10000;
                           switch (var25) {
                              case 1 -> var10000 = Formatting.YELLOW;
                              case 2 -> var10000 = Formatting.AQUA;
                              case 3 -> var10000 = Formatting.LIGHT_PURPLE;
                              default -> var10000 = Formatting.WHITE;
                           }

                           Formatting var26 = var10000;
                           var24 = Text.literal(var22).setStyle(Style.EMPTY.withColor(var26));
                        } else {
                           var24 = ClientUtil04.createText03(var23);
                        }

                        MutableText var29 = var21 > 1 ? Text.literal(" х" + var21).setStyle(Style.EMPTY.withColor(Formatting.GRAY)) : Text.empty();
                        var20.text = ((Text)var24).copy().append(var29);
                        var20.index = var21;
                        var20.text2 = var22;
                     }

                     var20.floatValue = this.getSettingGroup(var20.text, 7.5F, true);
                     float var27 = (float)var18.getX();
                     float var28 = (float)var18.getY();
                     RenderUtil02.render02(var27 - var20.floatValue / 2.0F - 3.0F, var28 - 3.0F, var20.floatValue + 6.0F, 14.0F, var4);
                     this.getSettingGroup(e, (Text)var20.text, var27 - var20.floatValue / 2.0F, var28, 255, 7.5F, true);
                     float var30 = var27 - var6 / 2.0F;
                     float var31 = var28 - 3.0F - var6 - var7;
                     RenderUtil02.render01(var30 - var8, var31 - var8, var6 + var8 * 2.0F, var6 + var8 * 2.0F, 3.0F, var4);
                     var3.push();
                     var3.translate(var30, var31, 0.0F);
                     var3.scale(var5, var5, 1.0F);
                     e.getDrawContext().drawItem(var19, 0, 0);
                     var3.pop();
                  }
               }
            }
         }

      }
   }

   public float getSettingGroup(Text text, float font, boolean medium) {
      if (this.settingGroup.getObject() == NameTags.Inner01.VALUE_2) {
         return (float)client.textRenderer.getWidth(text);
      } else {
         return medium ? Font01.fontRenderer2.getWidth(text.getString(), font) : Font01.fontRenderer3.getWidth(text.getString(), font);
      }
   }

   public float getSettingGroup(String text, float font, boolean medium) {
      if (this.settingGroup.getObject() == NameTags.Inner01.VALUE_2) {
         return (float)client.textRenderer.getWidth(text);
      } else {
         return medium ? Font01.fontRenderer2.getWidth(text, font) : Font01.fontRenderer3.getWidth(text, font);
      }
   }

   public void getSettingGroup(HudRenderPreEvent e, Text text, float x, float y, int color, float font, boolean medium) {
      if (this.settingGroup.getObject() == NameTags.Inner01.VALUE_2) {
         e.getDrawContext().drawTextWithShadow(client.textRenderer, text, Math.round(x), Math.round(y), color == 255 ? -1 : color);
      } else {
         RenderUtil02.render32(medium ? Font01.fontRenderer2.getFont(font) : Font01.fontRenderer3.getFont(font), text, x, y, color);
      }
   }

   public void getSettingGroup(HudRenderPreEvent e, String text, float x, float y, int color, float font, boolean medium) {
      if (this.settingGroup.getObject() == NameTags.Inner01.VALUE_2) {
         e.getDrawContext().drawTextWithShadow(client.textRenderer, text, Math.round(x), Math.round(y), color == 255 ? -1 : color);
      } else {
         RenderUtil02.render33(medium ? Font01.fontRenderer2.getFont(font) : Font01.fontRenderer3.getFont(font), text, x, y, color);
      }
   }

   public boolean checkCondition01(String text) {
      if (text != null && !text.isEmpty()) {
         if (text.contains("\ud83d\udd25")) {
            return true;
         } else {
            for(int var2 = 0; var2 < text.length(); ++var2) {
               if ("ꔗꔥꔡꔀꔉ◆┃ꔳꔅꔂꕠꕄꔖꕈꔨꔤꔠꔄꔒꕒꔈꕀꔶꔲꕖꕗꕘᴀʙᴄᴅᴇғɢʜɪᴊᴋʟᴍɴꜱᴏᴘǫʀᴛᴜᴠᴡꜰʏᴢ".indexOf(text.charAt(var2)) >= 0) {
                  return true;
               }
            }

            return false;
         }
      } else {
         return false;
      }
   }

   public static enum Inner01 implements SettingVisibility {
      VALUE_1("Custom"),
      VALUE_2("Minecraft");

      public final String text;

      public Inner01(String name) {
         this.text = name;
      }

      public String getName() {
         return this.text;
      }
   }

   public static class Inner02 {
      public Text text;
      public float floatValue;
      public int index;
      public String text2;
   }
}
