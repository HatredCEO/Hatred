package evil.hatred.api.utils.other;

import evil.hatred.api.system.backend.ClientInfo;
import evil.hatred.api.system.interfaces.QuickImports;
import evil.hatred.api.utils.color.ColorUtil;
import evil.hatred.api.utils.color.UIColors;
import evil.hatred.api.utils.render.fonts.MsdfGlyph;
import java.awt.Color;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;

public final class TextUtil implements QuickImports {
    private TextUtil() {
    }

    public static List<MsdfGlyph.ColoredGlyph> parseTextToColoredGlyphs(Text text) {
        List<MsdfGlyph.ColoredGlyph> result = new ArrayList<>();
        if (text == null) {
            return result;
        }
        String raw = ReplaceUtil.replaceSymbols(text.getString());
        for (int i = 0; i < raw.length(); i++) {
            result.add(new MsdfGlyph.ColoredGlyph(raw.charAt(i), 0xFFFFFFFF));
        }
        return result;
    }

    public static void sendMessage(String message) {
        if (mc.player == null) {
            return;
        }
        mc.player.sendMessage(
            Text.empty()
                .append(gradient(ClientInfo.NAME, true))
                .append(Text.literal(Formatting.GRAY + " >> " + Formatting.RESET + message)),
            false
        );
    }

    public static String getDurationText(int ticks) {
        if (ticks == -1) {
            return "**:**";
        }

        int seconds = ticks / 20;
        int minutes = seconds / 60;
        int hours = minutes / 60;
        minutes %= 60;
        int remainingSeconds = seconds % 60;

        if (hours > 0) {
            return String.format("%d:%02d:%02d", hours, minutes, remainingSeconds);
        }
        if (minutes > 0) {
            return String.format("%d:%02d", minutes, remainingSeconds);
        }
        return String.format("%ds", seconds);
    }

    public static MutableText gradient(String message, boolean bold) {
        MutableText text = Text.empty();
        int length = message.length();
        for (int i = 0; i < length; i++) {
            float progress = length > 1 ? (float) i / (float) (length - 1) : 0.0f;
            Color color = ColorUtil.gradient(progress, UIColors.primary(), UIColors.secondary());
            text.append(
                Text.literal(String.valueOf(message.charAt(i)))
                    .setStyle(Style.EMPTY.withColor(TextColor.fromRgb(color.getRGB())).withBold(bold))
            );
        }
        return text;
    }
}
