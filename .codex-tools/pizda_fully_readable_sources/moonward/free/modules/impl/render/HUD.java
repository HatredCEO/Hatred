package moonward.free.modules.impl.render;

import java.awt.Color;
import java.util.HashMap;
import java.util.Map;
import moonward.free.hud.HudAlignment;
import moonward.free.hud.HudAnchor;
import moonward.free.managers.theme.Theme;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.modules.settings.impl.BooleanSetting;
import moonward.free.modules.settings.impl.ModeSetting;
import moonward.free.modules.settings.impl.MultiBooleanSetting;
import moonward.free.modules.settings.impl.SettingGroup;

public class HUD extends Module {
   public final SettingGroup<HudAnchor> settingGroup;
   public final SettingGroup<HudAlignment> settingGroup2;
   public final MultiBooleanSetting multiBooleanSetting;
   public final BooleanSetting booleanSetting;
   public final Theme theme;
   public final Map<String, BooleanSetting> map;
   public ModeSetting modeSetting;

   public HUD() {
      super("HUD", ModuleCategory.RENDER);
      this.settingGroup = new SettingGroup<HudAnchor>("Стиль HUD", HudAnchor.VALUE_1);
      this.settingGroup2 = new SettingGroup<HudAlignment>("Стиль TargetHUD", HudAlignment.VALUE_1);
      this.multiBooleanSetting = new MultiBooleanSetting("Элементы", new BooleanSetting[]{new BooleanSetting("Ватермарка", true), new BooleanSetting("Список модулей", true), new BooleanSetting("Активный таргет", true), new BooleanSetting("Список модераторов", true), new BooleanSetting("Активные эффекты", true), new BooleanSetting("Уведомления", true), new BooleanSetting("Координаты", true), new BooleanSetting("Броня", true), new BooleanSetting("Счетчик тотемов", true)});
      this.booleanSetting = new BooleanSetting("Таргет худ от темы", false);
      this.theme = new Theme("Crimson", (new Color(220, 20, 60, 255)).getRGB(), (new Color(139, 0, 0, 255)).getRGB());
      this.map = new HashMap();
      this.modeSetting = new ModeSetting("Gradient Themes", this.theme, new Theme[]{this.theme, new Theme("Arctic Glow", (new Color(198, 240, 255)).getRGB(), (new Color(108, 182, 255)).getRGB()), new Theme("Peach Mist", (new Color(255, 170, 145)).getRGB(), (new Color(255, 115, 174)).getRGB()), new Theme("Emerald Lake", (new Color(64, 224, 170)).getRGB(), (new Color(32, 160, 196)).getRGB()), new Theme("Lavender Sky", (new Color(182, 143, 255)).getRGB(), (new Color(113, 182, 255)).getRGB()), new Theme("Amber Flame", (new Color(255, 193, 94)).getRGB(), (new Color(255, 102, 73)).getRGB()), new Theme("Ruby Wine", (new Color(255, 96, 122)).getRGB(), (new Color(167, 48, 126)).getRGB()), new Theme("Aqua Pulse", (new Color(83, 255, 226)).getRGB(), (new Color(59, 169, 255)).getRGB()), new Theme("Night Violet", (new Color(137, 113, 255)).getRGB(), (new Color(84, 54, 188)).getRGB()), new Theme("Forest Breeze", (new Color(134, 237, 146)).getRGB(), (new Color(55, 179, 122)).getRGB()), new Theme("Rose Quartz", (new Color(255, 167, 199)).getRGB(), (new Color(230, 120, 190)).getRGB()), new Theme("Steel Ice", (new Color(154, 185, 219)).getRGB(), (new Color(102, 130, 170)).getRGB()), new Theme("Cyber Neon", (new Color(255, 0, 150)).getRGB(), (new Color(0, 255, 255)).getRGB()), new Theme("Royal Aurora", (new Color(167, 95, 255)).getRGB(), (new Color(84, 233, 255)).getRGB())});
      this.setEnabled(true);
      this.getMultiBooleanSetting("watermark", "Ватермарка");
      this.getMultiBooleanSetting("modulelist", "Список модулей");
      this.getMultiBooleanSetting("targethud", "Активный таргет");
      this.getMultiBooleanSetting("stafflist", "Список модераторов");
      this.getMultiBooleanSetting("potions", "Активные эффекты");
      this.getMultiBooleanSetting("notifications", "Уведомления");
      this.getMultiBooleanSetting("coords", "Координаты");
      this.getMultiBooleanSetting("armorhud", "Броня");
      this.getMultiBooleanSetting("bps", "Скорость (BPS)");
      this.getMultiBooleanSetting("keybinds", "Горячие клавиши");
      this.getMultiBooleanSetting("totemcounter", "Счетчик тотемов");
   }

   public void getMultiBooleanSetting(String id, String label) {
      BooleanSetting var3 = this.multiBooleanSetting.createBooleanSetting01(label);
      if (var3 != null) {
         this.map.put(id.toLowerCase(), var3);
      }

   }

   public BooleanSetting getMap(String id) {
      return id == null ? null : (BooleanSetting)this.map.get(id.toLowerCase());
   }
}
