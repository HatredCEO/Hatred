package evil.hatred.client.modules.impl.render;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.player.render.SoundEvent;
import evil.hatred.api.event.events.render.Render2DEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.module.setting.MultiBooleanSetting;
import evil.hatred.api.utils.clickgui.render.math.ProjectionUtil;
import evil.hatred.api.utils.clickgui.render.msdf.Fonts;
import evil.hatred.api.utils.clickgui.render.renderers.DrawUtil;
import evil.hatred.api.utils.color.ColorUtil;
import evil.hatred.api.utils.color.UIColors;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.util.math.Vector2f;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

@ModuleRegister(name = "Sound ESP", category = Category.RENDER, description = "Отображает место, где был воспроизведён выбранный звук")
public final class SoundESP extends Module {
    private static final SoundESP INSTANCE = new SoundESP();
    private static final long MARKER_LIFETIME_MS = 5500L;
    private static final double DUPLICATE_RADIUS = 0.75;

    private final MultiBooleanSetting sounds = new MultiBooleanSetting("Sounds").value(
            new BooleanSetting("Trident").value(true),
            new BooleanSetting("Firework").value(true),
            new BooleanSetting("Explosions").value(true)
    );
    private final List<SoundMarker> markers = new ArrayList<>();

    private SoundESP() {
        addSettings(sounds);
    }

    @Override
    public void onEvent() {
        EventListener soundEvent = SoundEvent.getInstance().subscribe(new Listener<>(this::onSound));
        EventListener render2D = Render2DEvent.INSTANCE.subscribe(new Listener<>(this::onRender2D));
        addEvents(soundEvent, render2D);
    }

    @Override
    public void onDisable() {
        markers.clear();
    }

    private void onSound(SoundEvent.SoundEventData event) {
        if (mc.player == null || event.sound() == null) {
            return;
        }

        SoundKind kind = SoundKind.from(event.sound().getId());
        if (kind == null || !isEnabled(kind)) {
            return;
        }

        Vec3d pos = new Vec3d(event.sound().getX(), event.sound().getY(), event.sound().getZ());
        if (hasDuplicate(kind, pos)) {
            return;
        }

        markers.add(new SoundMarker(kind, pos, System.currentTimeMillis()));
    }

    private void onRender2D(Render2DEvent.Data event) {
        if (mc.player == null || mc.world == null) {
            markers.clear();
            return;
        }

        long now = System.currentTimeMillis();
        Iterator<SoundMarker> iterator = markers.iterator();
        while (iterator.hasNext()) {
            SoundMarker marker = iterator.next();
            long age = now - marker.createdAt();
            if (age > MARKER_LIFETIME_MS) {
                iterator.remove();
                continue;
            }

            drawMarker(event.graphics(), marker, age);
        }
    }

    private void drawMarker(DrawContext context, SoundMarker marker, long ageMs) {
        Vector2f screen = ProjectionUtil.project(marker.pos());
        if (screen.getX() == Float.MAX_VALUE || screen.getY() == Float.MAX_VALUE) {
            return;
        }

        int distance = (int) mc.player.getPos().distanceTo(marker.pos());
        int seconds = (int) (ageMs / 1000L);
        String info = String.format(Locale.US, "%dm/%ds", distance, seconds);

        float iconScale = 0.62f;
        float iconSize = 16.0f * iconScale;
        float textSize = 7.0f;
        float textWidth = Fonts.SFREGULAR.get().getWidth(info, textSize);
        float width = iconSize + textWidth + 17.0f;
        float height = 16.0f;
        float x = screen.getX() - width / 2.0f;
        float y = screen.getY() - height / 2.0f;
        float iconX = x + 4.0f;
        float iconY = y + (height - iconSize) / 2.0f;
        float textX = iconX + iconSize + 4.5f;

        Color accent = marker.kind().accent();
        int glow = ColorUtil.setAlpha(accent, 70).getRGB();
        int left = ColorUtil.setAlpha(accent, 46).getRGB();
        int right = 0xB016171C;
        DrawUtil.drawRoundBlur(x - 1.5f, y - 1.5f, width + 3.0f, height + 3.0f, 4.5f, glow, 14.0f);
        DrawUtil.drawRound(x, y, width, height, 4.0f, left, right);

        context.getMatrices().push();
        context.getMatrices().translate(iconX, iconY, 0.0f);
        context.getMatrices().scale(iconScale, iconScale, 1.0f);
        context.drawItem(marker.kind().stack(), 0, 0);
        context.getMatrices().pop();

        DrawUtil.drawText(Fonts.SFREGULAR.get(), info, textX, y + 3.5f, 0xFFFFFFFF, textSize);
    }

    private boolean isEnabled(SoundKind kind) {
        return switch (kind) {
            case TRIDENT -> sounds.isEnabled("Trident");
            case FIREWORK -> sounds.isEnabled("Firework");
            case EXPLOSION -> sounds.isEnabled("Explosions");
        };
    }

    private boolean hasDuplicate(SoundKind kind, Vec3d pos) {
        for (SoundMarker marker : markers) {
            if (marker.kind() == kind && marker.pos().distanceTo(pos) <= DUPLICATE_RADIUS) {
                return true;
            }
        }
        return false;
    }

    public static SoundESP getInstance() {
        return INSTANCE;
    }

    private record SoundMarker(SoundKind kind, Vec3d pos, long createdAt) {
    }

    private enum SoundKind {
        TRIDENT(new ItemStack(Items.TRIDENT), new Color(92, 194, 210)),
        FIREWORK(new ItemStack(Items.FIREWORK_ROCKET), UIColors.primary()),
        EXPLOSION(new ItemStack(Items.TNT), new Color(255, 90, 64));

        private final ItemStack stack;
        private final Color accent;

        SoundKind(ItemStack stack, Color accent) {
            this.stack = stack;
            this.accent = accent;
        }

        private ItemStack stack() {
            return stack;
        }

        private Color accent() {
            return accent;
        }

        private static SoundKind from(Identifier id) {
            if (id == null) {
                return null;
            }

            String path = id.getPath();
            if (path.contains("entity.firework_rocket.launch")) {
                return FIREWORK;
            }
            if (path.contains("entity.generic.explode")) {
                return EXPLOSION;
            }
            if (path.contains("item.trident.return")) {
                return TRIDENT;
            }
            return null;
        }
    }
}
