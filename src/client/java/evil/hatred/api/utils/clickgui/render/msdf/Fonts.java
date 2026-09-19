package evil.hatred.api.utils.clickgui.render.msdf;

import com.google.common.base.Suppliers;

import java.util.function.Supplier;

public class Fonts {
    public static final Supplier<MsdfFont> BIKO = font("biko", "regular");
    public static final Supplier<MsdfFont> SFBOLD = font("bold", "regular");
    public static final Supplier<MsdfFont> SFSEMIBOLD = font("semibold", "regular");
    public static final Supplier<MsdfFont> SFMEDIUM = font("medium", "regular");
    public static final Supplier<MsdfFont> SFREGULAR = font("regular", null);
    public static final Supplier<MsdfFont> ICONS = font("icons", "regular");
    public static final Supplier<MsdfFont> ICONS_NURIK = font("icons_nurik", "regular");
    public static final Supplier<MsdfFont> MOONWARD = font("moonward", "regular");
    public static final Supplier<MsdfFont> ICONS2 = font("icons2", "regular");
    public static final Supplier<MsdfFont> HUD_ICONS = font("hud_icons", "regular");
    public static final Supplier<MsdfFont> LUPA = font("lupa", "regular");
    public static final Supplier<MsdfFont> RUBIK = font("rubik", "regular");
    public static final Supplier<MsdfFont> DIVINE = font("divine", "regular");
    public static final Supplier<MsdfFont> ICONS_MINCED = font("iconsminced", "regular");
    public static final Supplier<MsdfFont> CATEGORY_ICONS = font("category_icons", "regular");
    public static final Supplier<MsdfFont> HATRED_LOGO = font("hatred_logo", "regular");
    public static final Supplier<MsdfFont> CELESTIAL_CHEVRON = font("double_chevron", "regular");
    public static final Supplier<MsdfFont> AKR_ICONS = font("akr_icons", "regular");
    public static final Supplier<MsdfFont> MAIN_MENU_ICONS = font("main_menu_icons", "regular");
    public static final Supplier<MsdfFont> ACCOUNT_ICONS = font("account_icons", "regular");
    public static final Supplier<MsdfFont> DELTA_ICONS = font("delta_icons", "regular");
    public static final Supplier<MsdfFont> DELTA_ONEST = font("delta_onest_regular", "regular");
    public static final Supplier<MsdfFont> DELTA_SF_REGULAR = font("delta_sf_regular", "regular");
    public static final Supplier<MsdfFont> DELTA_SF_MEDIUM = font("delta_sf_medium", "regular");
    public static final Supplier<MsdfFont> DELTA_GT = font("delta_gt_regular", "regular");
    public static final Supplier<MsdfFont> PERSON_ICON = font("person_icon", "regular");
    public static final Supplier<MsdfFont> CROSS_ICON = font("cross_icon", "regular");
    public static final Supplier<MsdfFont> WAVE_REGULAR = font("wave_sfpro_regular", "regular");
    public static final Supplier<MsdfFont> WAVE_MEDIUM = font("wave_sf_medium", "regular");
    public static final Supplier<MsdfFont> WAVE_TENACITY = font("wave_tenacity", "regular");
    public static final Supplier<MsdfFont> SIRIUS_NUNITO_BOLD = font("sirius_nunito_bold", "bold");
    public static final Supplier<MsdfFont> SIRIUS_MONTSERRAT_BOLD = font("sirius_mntsb", "bold");
    public static final Supplier<MsdfFont> SIRIUS_TENACITY_BOLD = font("sirius_tenacity_bold", "bold");

    private static Supplier<MsdfFont> font(String name, String fallbackName) {
        return Suppliers.memoize(() -> {
            try {
                return MsdfFont.builder().atlas(name).data(name).build();
            } catch (Throwable throwable) {
                if (fallbackName != null) {
                    return MsdfFont.builder().atlas(fallbackName).data(fallbackName).build();
                }

                throw throwable;
            }
        });
    }
}
