package evil.hatred.client.modules.impl.player;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.client.MouseScrollEvent;
import evil.hatred.api.event.events.client.TickEvent;
import evil.hatred.api.event.events.player.other.MovementInputEvent;
import evil.hatred.api.event.events.render.Render2DEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.module.setting.SliderSetting;
import evil.hatred.api.utils.clickgui.render.msdf.Fonts;
import evil.hatred.api.utils.clickgui.render.renderers.DrawUtil;
import evil.hatred.api.utils.player.DirectionalInput;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@ModuleRegister(name = "FreeCam", category = Category.PLAYER)
public class FreeCamera extends Module {
    private static final FreeCamera INSTANCE = new FreeCamera();

    private final SliderSetting speed = new SliderSetting("HSpeed").value(1.0f).range(0.1f, 3.0f).step(0.05f);
    private final SliderSetting hSpeed = new SliderSetting("VSpeed").value(0.42f).range(0.1f, 3.0f).step(0.05f);
    private final BooleanSetting showX = new BooleanSetting("Show X").value(true);
    private final BooleanSetting showY = new BooleanSetting("Show Y").value(true);
    private final BooleanSetting showZ = new BooleanSetting("Show Z").value(true);

    private float fakeYaw;
    private float fakePitch;
    private float prevFakeYaw;
    private float prevFakePitch;
    private float prevScroll;
    private double fakeX;
    private double fakeY;
    private double fakeZ;
    private double prevFakeX;
    private double prevFakeY;
    private double prevFakeZ;
    private boolean previousChunkCulling;

    private FreeCamera() {
        addSettings(speed, hSpeed, showX, showY, showZ);
    }

    @Override
    public void onEnable() {
        if (mc.player == null || mc.world == null) {
            return;
        }

        this.previousChunkCulling = mc.chunkCullingEnabled;
        mc.chunkCullingEnabled = false;

        this.fakePitch = mc.player.getPitch();
        this.fakeYaw = mc.player.getYaw();
        this.prevFakePitch = this.fakePitch;
        this.prevFakeYaw = this.fakeYaw;

        this.fakeX = mc.player.getX();
        this.fakeY = mc.player.getY() + mc.player.getEyeHeight(mc.player.getPose());
        this.fakeZ = mc.player.getZ();
        this.prevFakeX = this.fakeX;
        this.prevFakeY = this.fakeY;
        this.prevFakeZ = this.fakeZ;
    }

    @Override
    public void onDisable() {
        if (mc.player == null || mc.world == null) {
            return;
        }

        mc.chunkCullingEnabled = this.previousChunkCulling;
    }

    @Override
    public void onEvent() {
        EventListener tickEvent = TickEvent.getInstance().subscribe(new Listener<>(event -> this.onSync()));
        EventListener keyboardInputEvent = MovementInputEvent.getInstance().subscribe(new Listener<>(this::onKeyboardInput));
        EventListener scrollEvent = MouseScrollEvent.getInstance().subscribe(new Listener<>(this::onScroll));
        EventListener renderEvent = Render2DEvent.INSTANCE.subscribe(new Listener<>(this::onRender2D));
        addEvents(tickEvent, keyboardInputEvent, scrollEvent, renderEvent);
    }

    private void onSync() {
        if (mc.player == null) {
            return;
        }

        this.prevFakeYaw = this.fakeYaw;
        this.prevFakePitch = this.fakePitch;
        this.fakeYaw = mc.player.getYaw();
        this.fakePitch = mc.player.getPitch();
    }

    private void onKeyboardInput(MovementInputEvent.MovementInputEventData event) {
        if (mc.player == null) {
            return;
        }

        double[] motion = this.forward(this.speed.getValue());

        this.prevFakeX = this.fakeX;
        this.prevFakeY = this.fakeY;
        this.prevFakeZ = this.fakeZ;

        this.fakeX += motion[0];
        this.fakeZ += motion[1];

        if (mc.options.jumpKey.isPressed()) {
            this.fakeY += this.hSpeed.getValue();
        }

        if (mc.options.sneakKey.isPressed()) {
            this.fakeY -= this.hSpeed.getValue();
        }

        DirectionalInput input = event.getDirectionalInput();
        if (input != null) {
            input.setForwards(false);
            input.setBackwards(false);
            input.setLeft(false);
            input.setRight(false);
        }
        event.setJump(false);
        event.setSneak(false);
    }

    private void onScroll(MouseScrollEvent.Data event) {
        double scroll = event.verticalAmount() != 0.0 ? event.verticalAmount() : event.horizontalAmount();
        if (scroll == 0.0) {
            return;
        }

        float value = this.speed.getValue() + (scroll > 0.0 ? 0.05f : -0.05f);
        this.speed.setValue(MathHelper.clamp(value, this.speed.getMin(), this.speed.getMax()));
        this.prevScroll = (float) scroll;
    }

    private void onRender2D(Render2DEvent.Data event) {
        if (!this.showX.getValue() && !this.showY.getValue() && !this.showZ.getValue()) {
            return;
        }

        Vec3d position = this.getCameraPosition(event.partialTick());
        List<String> parts = new ArrayList<>(3);
        if (this.showX.getValue()) {
            parts.add(String.format(Locale.US, "%.1f", position.x));
        }
        if (this.showY.getValue()) {
            parts.add(String.format(Locale.US, "%.1f", position.y));
        }
        if (this.showZ.getValue()) {
            parts.add(String.format(Locale.US, "%.1f", position.z));
        }

        String text = String.join(" ", parts);
        float size = 7.5f;
        float x = mc.getWindow().getScaledWidth() / 2.0f - DrawUtil.textWidth(Fonts.SFREGULAR.get(), text, size) / 2.0f;
        float y = mc.getWindow().getScaledHeight() / 2.0f + 22.0f;
        DrawUtil.drawText(Fonts.SFREGULAR.get(), text, x, y, 0xFFE6E8EF, size);
    }

    private double[] forward(double speed) {
        float forward = 0.0f;
        float sideways = 0.0f;

        if (mc.options.forwardKey.isPressed()) {
            forward += 1.0f;
        }
        if (mc.options.backKey.isPressed()) {
            forward -= 1.0f;
        }
        if (mc.options.leftKey.isPressed()) {
            sideways += 1.0f;
        }
        if (mc.options.rightKey.isPressed()) {
            sideways -= 1.0f;
        }

        if (forward == 0.0f && sideways == 0.0f) {
            return new double[]{0.0, 0.0};
        }

        float yaw = mc.player.getYaw();
        if (forward < 0.0f) {
            yaw += 180.0f;
        }

        float factor = 1.0f;
        if (forward < 0.0f) {
            factor = -0.5f;
        } else if (forward > 0.0f) {
            factor = 0.5f;
        }

        if (sideways > 0.0f) {
            yaw -= 90.0f * factor;
        }
        if (sideways < 0.0f) {
            yaw += 90.0f * factor;
        }

        double radians = Math.toRadians(yaw);
        return new double[]{
                -Math.sin(radians) * speed,
                Math.cos(radians) * speed
        };
    }

    public Vec3d getCameraPosition(float tickDelta) {
        return new Vec3d(this.getFakeX(tickDelta), this.getFakeY(tickDelta), this.getFakeZ(tickDelta));
    }

    public float getFakeYaw(float tickDelta) {
        return (float) MathHelper.lerp(tickDelta, this.prevFakeYaw, this.fakeYaw);
    }

    public float getFakePitch(float tickDelta) {
        return (float) MathHelper.lerp(tickDelta, this.prevFakePitch, this.fakePitch);
    }

    public double getFakeX(float tickDelta) {
        return MathHelper.lerp(tickDelta, this.prevFakeX, this.fakeX);
    }

    public double getFakeY(float tickDelta) {
        return MathHelper.lerp(tickDelta, this.prevFakeY, this.fakeY);
    }

    public double getFakeZ(float tickDelta) {
        return MathHelper.lerp(tickDelta, this.prevFakeZ, this.fakeZ);
    }

    public float getPrevScroll() {
        return this.prevScroll;
    }

    public static FreeCamera getInstance() {
        return INSTANCE;
    }
}
