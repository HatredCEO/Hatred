package evil.hatred.client.modules.impl.render;

import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.render.ScreenRenderEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.module.setting.SliderSetting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.GameOptionsScreen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;

import java.util.concurrent.ThreadLocalRandom;

@ModuleRegister(name = "Snow Flakes", category = Category.RENDER)
public final class SnowFlakes extends Module {
    private static final SnowFlakes INSTANCE = new SnowFlakes();
    private static final Identifier TEXTURE = Identifier.of("hatred", "textures/snowflake.png");

    private final SliderSetting menuCount = new SliderSetting("Menu Amount")
            .value(500.0f).range(0.0f, 2000.0f).step(10.0f);
    private final SliderSetting menuSpeed = new SliderSetting("Menu Speed")
            .value(1.0f).range(0.0f, 10.0f).step(0.1f);
    private final BooleanSetting inventory = new BooleanSetting("Inventory").value(true);
    private final SliderSetting inventoryCount = new SliderSetting("Inventory Amount")
            .value(180.0f).range(0.0f, 2000.0f).step(10.0f)
            .setVisible(inventory::getValue);
    private final SliderSetting inventorySpeed = new SliderSetting("Inventory Speed")
            .value(0.5f).range(0.0f, 10.0f).step(0.1f)
            .setVisible(inventory::getValue);

    private SnowDrop[] snowDrops = new SnowDrop[0];
    private ScreenType activeType;
    private double activeSpeed = Double.NaN;
    private long previousFrameTime;

    private SnowFlakes() {
        this.addSettings(menuCount, menuSpeed, inventory, inventoryCount, inventorySpeed);
    }

    @Override
    public void onEvent() {
        this.addEvents(ScreenRenderEvent.INSTANCE.subscribe(new Listener<>(this::onScreenRender)));
    }

    @Override
    public void onEnable() {
        this.previousFrameTime = Util.getMeasuringTimeMs();
    }

    @Override
    public void onDisable() {
        this.clear();
    }

    private void onScreenRender(ScreenRenderEvent.Data event) {
        ScreenType type = getScreenType(event.screen());
        if (type == null || type == ScreenType.INVENTORY && !inventory.getValue()) {
            clear();
            return;
        }

        int width = event.screen().width;
        int height = event.screen().height;
        if (width <= 0 || height <= 0) {
            return;
        }

        int count = Math.round(type == ScreenType.MENU ? menuCount.getValue() : inventoryCount.getValue());
        double speed = type == ScreenType.MENU ? menuSpeed.getValue() : inventorySpeed.getValue();
        ensureSnowDrops(type, count, width, height, speed);

        long now = Util.getMeasuringTimeMs();
        double frameScale = Math.min(3.0, Math.max(0.0, (now - previousFrameTime) / (1000.0 / 60.0)));
        previousFrameTime = now;

        for (int i = 0; i < snowDrops.length; i++) {
            SnowDrop snowDrop = snowDrops[i];
            snowDrop.update(width, height, event.mouseX(), event.mouseY(), frameScale);
            snowDrop.draw(event.graphics());
            if (snowDrop.dead) {
                snowDrops[i] = new SnowDrop(width, height, speed);
            }
        }
    }

    private void ensureSnowDrops(ScreenType type, int count, int width, int height, double speed) {
        if (activeType == type && snowDrops.length == count && Double.compare(activeSpeed, speed) == 0) {
            return;
        }

        snowDrops = new SnowDrop[count];
        for (int i = 0; i < count; i++) {
            snowDrops[i] = new SnowDrop(width, height, speed);
        }
        activeType = type;
        activeSpeed = speed;
        previousFrameTime = Util.getMeasuringTimeMs();
    }

    private ScreenType getScreenType(Screen screen) {
        if (screen instanceof InventoryScreen || screen instanceof CreativeInventoryScreen) {
            return ScreenType.INVENTORY;
        }
        if (mc.world == null
                || mc.player == null
                || screen instanceof TitleScreen
                || screen instanceof GameOptionsScreen
                || screen instanceof MultiplayerScreen) {
            return ScreenType.MENU;
        }
        return null;
    }

    private void clear() {
        snowDrops = new SnowDrop[0];
        activeType = null;
        activeSpeed = Double.NaN;
    }

    public static SnowFlakes getInstance() {
        return INSTANCE;
    }

    private enum ScreenType {
        MENU,
        INVENTORY
    }

    private static final class SnowDrop {
        private static final int SIZE = 16;
        private static final double CURSOR_COLLISION_RADIUS = 9.0;

        private final double speed;
        private final double swayAmplitude;
        private final double swayOffset;
        private final int textureX;
        private final int textureY;
        private double x;
        private double y;
        private double velocityX;
        private double velocityY;
        private boolean touchingCursor;
        private boolean dead;

        private SnowDrop(int width, int height, double speedMultiplier) {
            ThreadLocalRandom random = ThreadLocalRandom.current();
            this.x = random.nextDouble(Math.max(1, width - SIZE));
            this.y = -random.nextInt(Math.max(1, height / 2)) - SIZE;
            int snowflakeIndex = random.nextInt(12);
            this.textureX = snowflakeIndex * SIZE;
            this.textureY = 0;
            this.speed = (0.5 + random.nextDouble() * 0.8) * speedMultiplier;
            this.swayAmplitude = random.nextDouble() + 0.3;
            this.swayOffset = random.nextDouble() * Math.PI * 2.0;
            this.velocityY = speed;
        }

        private void update(int width, int height, double mouseX, double mouseY, double frameScale) {
            y += velocityY * frameScale;
            x += (Math.sin(y / 80.0 + swayOffset) * swayAmplitude + velocityX) * frameScale;

            velocityX *= Math.pow(0.88, frameScale);
            velocityY += (speed - velocityY) * (1.0 - Math.pow(0.92, frameScale));
            wrap(width);

            double deltaX = x + SIZE / 2.0 - mouseX;
            double deltaY = y + SIZE / 2.0 - mouseY;
            double distanceSquared = deltaX * deltaX + deltaY * deltaY;
            double radiusSquared = CURSOR_COLLISION_RADIUS * CURSOR_COLLISION_RADIUS;
            if (!touchingCursor && distanceSquared < radiusSquared) {
                double distance = Math.sqrt(distanceSquared);
                double normalX = distance > 0.001 ? deltaX / distance : ThreadLocalRandom.current().nextDouble(-1.0, 1.0);
                double normalY = distance > 0.001 ? deltaY / distance : -1.0;

                x = mouseX + normalX * CURSOR_COLLISION_RADIUS - SIZE / 2.0;
                y = mouseY + normalY * CURSOR_COLLISION_RADIUS - SIZE / 2.0;
                ThreadLocalRandom random = ThreadLocalRandom.current();
                velocityX += normalX * (0.8 + speed * 0.5) + random.nextDouble(-0.15, 0.15);
                velocityY = -(Math.max(1.25, speed * 1.5) + random.nextDouble(0.1, 0.4));
                touchingCursor = true;
                wrap(width);
            } else if (touchingCursor && distanceSquared > (CURSOR_COLLISION_RADIUS + 3.0)
                    * (CURSOR_COLLISION_RADIUS + 3.0)) {
                touchingCursor = false;
            }

            dead = y > height + SIZE;
        }

        private void wrap(int width) {
            if (x < -SIZE) {
                x = width;
            } else if (x > width) {
                x = -SIZE;
            }
        }

        private void draw(DrawContext context) {
            context.getMatrices().push();
            context.getMatrices().translate((float) x, (float) y, 0.0f);
            context.drawTexture(
                    RenderLayer::getGuiTextured,
                    TEXTURE,
                    0,
                    0,
                    textureX,
                    textureY,
                    SIZE,
                    SIZE,
                    256,
                    256
            );
            context.getMatrices().pop();
        }
    }
}
