package evil.hatred.client.modules.impl.render;

import com.mojang.blaze3d.systems.RenderSystem;
import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.render.Render2DEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.module.setting.ModeSetting;
import evil.hatred.api.module.setting.MultiBooleanSetting;
import evil.hatred.api.module.setting.SliderSetting;
import evil.hatred.api.system.configs.FriendManager;
import evil.hatred.api.utils.clickgui.render.math.ProjectionUtil;
import evil.hatred.api.utils.clickgui.render.msdf.Fonts;
import evil.hatred.api.utils.clickgui.render.msdf.MsdfFont;
import evil.hatred.api.utils.clickgui.render.providers.ColorProvider;
import evil.hatred.api.utils.clickgui.render.renderers.DrawUtil;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.Vector2f;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.MathHelper;
import org.joml.Vector4f;

@ModuleRegister(name = "Tags", category = Category.RENDER)
public class Tags extends Module {
    private static final Tags INSTANCE = new Tags();

    private static final int FRIEND_TEXT = 0xFFB9FFD0;
    private static final Vector4f TAG_RADII = new Vector4f(0.5f, 0.5f, 0.5f, 0.5f);
    private static final int NORMAL_BLUR_COLOR = ColorProvider.rgba(200, 200, 200, 255);
    private static final int FRIEND_BLUR_COLOR = ColorProvider.rgba(86, 180, 112, 180);
    private static final int NORMAL_BLUR_BASE = ColorProvider.rgba(25, 25, 25, 25);
    private static final int FRIEND_BLUR_BASE = ColorProvider.rgba(18, 58, 35, 46);
    private static final int NORMAL_SOLID_BASE = ColorProvider.rgba(0, 0, 0, 125);
    private static final int FRIEND_SOLID_BASE = ColorProvider.rgba(12, 42, 25, 135);

    private final MultiBooleanSetting entityTypes = new MultiBooleanSetting("Types").value(
            new BooleanSetting("Players").value(true),
            new BooleanSetting("Items").value(true)
    );
    private final ModeSetting style = new ModeSetting("Style").value("Default").values("Default", "New");
    private final BooleanSetting blur = new BooleanSetting("Blur").value(true);
    private final BooleanSetting showEquipment = new BooleanSetting("Show Equipment").value(true);
    private final SliderSetting newHeight = new SliderSetting("Height").value(20.0f).range(5.0f, 40.0f).step(1.0f)
            .setVisible(() -> style.is("New"));
    private final SliderSetting newScale = new SliderSetting("Scale").value(10.0f).range(4.0f, 30.0f).step(1.0f)
            .setVisible(() -> style.is("New"));
    private final SliderSetting newItemScale = new SliderSetting("Item Scale").value(7.0f).range(5.0f, 15.0f).step(1.0f)
            .setVisible(() -> style.is("New") && showEquipment.getValue());
    private final BooleanSetting newDistanceScale = new BooleanSetting("Distance Scale").value(true)
            .setVisible(() -> style.is("New"));

    private final List<ItemStack> equipmentCache = new ArrayList<>();
    private final Set<UUID> visibleItemTags = new HashSet<>();
    private final Map<UUID, Float> itemTagWidths = new ConcurrentHashMap<>();

    private Tags() {
        this.addSettings(this.entityTypes, this.style, this.blur, this.showEquipment,
                this.newHeight, this.newScale, this.newItemScale, this.newDistanceScale);
    }

    @Override
    public void onEvent() {
        EventListener renderEvent = Render2DEvent.INSTANCE.subscribe(new Listener<Render2DEvent.Data>(this::onRender2D));
        this.addEvents(renderEvent);
    }

    private void onRender2D(Render2DEvent.Data event) {
        if (mc.world == null || mc.player == null) {
            return;
        }

        MsdfFont font = Fonts.SFMEDIUM.get();
        float tickDelta = event.partialTick();
        boolean newStyle = this.style.is("New");

        try {
            if (this.entityTypes.isEnabled("Players")) {
                this.renderPlayerTags(font, tickDelta, event.graphics(), newStyle);
            }

            if (this.entityTypes.isEnabled("Items")) {
                this.renderItemTags(font, tickDelta, event.graphics(), newStyle);
            } else {
                this.itemTagWidths.clear();
            }
        } finally {
            this.restoreRenderState();
        }
    }

    private void renderPlayerTags(MsdfFont font, float tickDelta, DrawContext context, boolean newStyle) {
        for (PlayerEntity entity : mc.world.getPlayers()) {
            if (entity == mc.player && !mc.getEntityRenderDispatcher().camera.isThirdPerson()) {
                continue;
            }

            double x = MathHelper.lerp(tickDelta, entity.lastRenderX, entity.getX());
            double y = MathHelper.lerp(tickDelta, entity.lastRenderY, entity.getY())
                    + (newStyle ? this.newHeight.getValue() / 10.0f : entity.getHeight() + 0.5f);
            double z = MathHelper.lerp(tickDelta, entity.lastRenderZ, entity.getZ());

            Vector2f pos = ProjectionUtil.project(x, y, z);
            if (pos.getX() == Float.MAX_VALUE || pos.getY() == Float.MAX_VALUE) {
                continue;
            }

            float posY = pos.getY() - 5.7f;
            boolean friend = FriendManager.getInstance().contains(entity.getName().getString());
            MutableText name = this.createPlayerName(entity, friend);

            float distance = mc.player.distanceTo(entity);
            float distanceFactor = newStyle && this.newDistanceScale.getValue()
                    ? MathHelper.clamp(1.0f - (distance - 8.0f) * 0.005f, 0.70f, 1.15f)
                    : 1.0f;
            float visualScale = newStyle
                    ? MathHelper.clamp(this.newScale.getValue() / 10.0f, 0.4f, 3.0f) * distanceFactor
                    : 1.0f;
            float newFontSize = 6.0f * visualScale;
            float textWidth = newStyle ? font.getWidth(name, newFontSize) : mc.textRenderer.getWidth(name);
            float paddingX = newStyle ? 3.0f * visualScale : 4.0f;
            float headIconSize = newStyle ? 8.0f * visualScale : 0.0f;
            float headIconPadding = newStyle ? 2.0f * visualScale : 0.0f;
            float totalWidth = newStyle
                    ? textWidth + paddingX * 2.0f + headIconSize + headIconPadding
                    : textWidth + paddingX * 2.0f - 3.0f;
            float tagHeight = newStyle ? 10.5f * visualScale : 11.5f;
            // pos is the projected point above the entity. Anchor the complete
            // tag by its bottom edge to that point, so neither manual scale nor
            // perspective/distance scaling can make it grow over the player.
            float distanceGapProgress = MathHelper.clamp((distance - 8.0f) / 38.0f, 0.0f, 1.0f);
            float headGap = MathHelper.lerp(distanceGapProgress, 2.5f, 1.0f) * visualScale;
            float tagY = newStyle
                    ? pos.getY() - tagHeight - headGap
                    : posY - 1.5f;
            float defaultTextWidth = mc.textRenderer.getWidth(name);
            float centerX = pos.getX();
            float bgX = newStyle ? centerX - totalWidth / 2.0f : centerX - defaultTextWidth / 2.0f - paddingX;
            float bgY = tagY;

            if (newStyle) {
                this.drawNewTagBackground(bgX, bgY, totalWidth, tagHeight, friend);
                float headX = bgX + 1.5f * visualScale;
                float headY = bgY + (tagHeight - headIconSize) * 0.5f;
                if (entity instanceof AbstractClientPlayerEntity clientPlayer) {
                    this.drawPlayerHead(context, clientPlayer, headX, headY, headIconSize);
                }
                DrawUtil.drawText(font, name,
                        bgX + paddingX + 0.5f * visualScale + headIconSize + headIconPadding,
                        bgY + 1.5f * visualScale, newFontSize, 220);

                if (this.showEquipment.getValue()) {
                    this.renderEquipmentNew(context, entity, centerX, bgY);
                }
            } else {
                this.drawTagBackground(bgX, bgY, totalWidth, tagHeight, friend);
                MatrixStack matrices = context.getMatrices();
                matrices.push();
                matrices.translate(centerX - defaultTextWidth / 2.0f, posY + 0.5f, 0.0f);
                context.drawText(mc.textRenderer, name, 0, 0, -1, false);
                matrices.pop();
            }

            if (!newStyle && this.showEquipment.getValue()) {
                this.renderEquipment(context, entity, pos.getX(), posY);
            }
        }
    }

    private void drawPlayerHead(DrawContext context, AbstractClientPlayerEntity player, float x, float y, float size) {
        MatrixStack matrices = context.getMatrices();
        matrices.push();
        matrices.translate(x, y, 0.0f);
        matrices.scale(size / 8.0f, size / 8.0f, 1.0f);
        context.drawTexture(RenderLayer::getGuiTextured, player.getSkinTextures().texture(), 0, 0, 8.0f, 8.0f, 8, 8, 8, 8, 64, 64);
        context.drawTexture(RenderLayer::getGuiTextured, player.getSkinTextures().texture(), 0, 0, 40.0f, 8.0f, 8, 8, 8, 8, 64, 64);
        matrices.pop();
    }

    private MutableText createPlayerName(PlayerEntity entity, boolean friend) {
        MutableText name = entity.getDisplayName() == null
                ? Text.literal(entity.getName().getString())
                : entity.getDisplayName().copy();

        if (friend) {
            name.setStyle(name.getStyle().withColor(FRIEND_TEXT & 0xFFFFFF));
        }

        ItemStack offHandStack = entity.getOffHandStack();
        if (offHandStack.isOf(net.minecraft.item.Items.PLAYER_HEAD)) {
            name.append(Text.literal(" [").setStyle(Style.EMPTY.withColor(Formatting.GRAY)))
                    .append(offHandStack.getName())
                    .append(Text.literal("]").setStyle(Style.EMPTY.withColor(Formatting.GRAY)));
        }

        int currentHp = MathHelper.ceil(entity.getHealth() + entity.getAbsorptionAmount());
        name.append(Text.literal(" [").setStyle(Style.EMPTY.withColor(Formatting.GRAY)))
                .append(Text.literal(String.valueOf(currentHp)).setStyle(Style.EMPTY.withColor(0xFF5555)))
                .append(Text.literal("]").setStyle(Style.EMPTY.withColor(Formatting.GRAY)));

        return name;
    }

    private void drawTagBackground(float x, float y, float width, float height, boolean friend) {
        int base = friend ? FRIEND_BLUR_BASE : NORMAL_BLUR_BASE;
        int blurColor = friend ? FRIEND_BLUR_COLOR : NORMAL_BLUR_COLOR;

        if (this.blur.getValue()) {
            DrawUtil.drawRoundBlur(x, y, width, height, TAG_RADII, blurColor, 12.0f);
            DrawUtil.drawRound(x, y, width, height, TAG_RADII, base);
        } else {
            DrawUtil.drawRound(x, y, width, height, TAG_RADII, friend ? FRIEND_SOLID_BASE : NORMAL_SOLID_BASE);
        }
    }

    private void drawNewTagBackground(float x, float y, float width, float height, boolean friend) {
        int color = friend ? ColorProvider.rgba(12, 42, 25, 180) : ColorProvider.rgba(0, 0, 0, 180);
        if (this.blur.getValue()) {
            DrawUtil.drawRoundBlur(x, y, width, height, TAG_RADII, color, 12.0f);
        }
        DrawUtil.drawRound(x, y, width, height, TAG_RADII, color);
    }

    private void renderEquipmentNew(DrawContext context, PlayerEntity entity, float centerX, float tagY) {
        this.equipmentCache.clear();
        this.addEquipment(entity.getMainHandStack());
        this.addEquipment(entity.getEquippedStack(EquipmentSlot.HEAD));
        this.addEquipment(entity.getEquippedStack(EquipmentSlot.CHEST));
        this.addEquipment(entity.getEquippedStack(EquipmentSlot.LEGS));
        this.addEquipment(entity.getEquippedStack(EquipmentSlot.FEET));
        this.addEquipment(entity.getOffHandStack());
        if (this.equipmentCache.isEmpty()) return;

        float scaleFactor = 1.2f * (this.newItemScale.getValue() / 10.0f) * 0.8f;
        float iconSpacing = 20.0f * scaleFactor * 0.7f;
        float renderedSize = 16.0f * scaleFactor;
        float startX = centerX - iconSpacing * (this.equipmentCache.size() - 1) * 0.5f;
        float itemY = tagY - renderedSize * 0.5f - 0.7f;
        MatrixStack matrices = context.getMatrices();

        for (int i = 0; i < this.equipmentCache.size(); i++) {
            ItemStack stack = this.equipmentCache.get(i);
            float slotX = startX + i * iconSpacing;
            matrices.push();
            matrices.translate(slotX - 8.0f * scaleFactor, itemY - 8.0f * scaleFactor, 0.0f);
            matrices.scale(scaleFactor, scaleFactor, 1.0f);
            context.drawItem(stack, 0, 0);
            context.drawStackOverlay(mc.textRenderer, stack, 0, 0);
            matrices.pop();
        }
    }

    private void renderEquipment(DrawContext context, PlayerEntity entity, float centerX, float posY) {
        this.equipmentCache.clear();
        this.addEquipment(entity.getEquippedStack(EquipmentSlot.HEAD));
        this.addEquipment(entity.getEquippedStack(EquipmentSlot.CHEST));
        this.addEquipment(entity.getEquippedStack(EquipmentSlot.LEGS));
        this.addEquipment(entity.getEquippedStack(EquipmentSlot.FEET));
        this.addEquipment(entity.getMainHandStack());
        this.addEquipment(entity.getOffHandStack());

        if (this.equipmentCache.isEmpty()) {
            return;
        }

        float iconSize = 16.0f;
        float spacing = 0.0f;
        float itemsTotalWidth = this.equipmentCache.size() * iconSize + (this.equipmentCache.size() - 1) * spacing;
        float startX = centerX - itemsTotalWidth / 2.0f + 13.5f;
        float iconY = posY - 2.0f;
        MatrixStack matrices = context.getMatrices();

        for (int i = 0; i < this.equipmentCache.size(); i++) {
            ItemStack stack = this.equipmentCache.get(i);
            float x = startX + i * (iconSize + spacing - 2.0f);
            float scale = 0.7f;
            float half = -18.0f;

            matrices.push();
            matrices.translate(x + half, iconY + half, 0.0f);
            matrices.scale(scale, scale, 1.0f);
            context.drawItem(stack, (int) -half, (int) -half);
            context.drawStackOverlay(mc.textRenderer, stack, (int) -half, (int) -half);
            matrices.pop();
        }
    }

    private void addEquipment(ItemStack stack) {
        if (!stack.isEmpty()) {
            this.equipmentCache.add(stack);
        }
    }

    private void renderItemTags(MsdfFont font, float tickDelta, DrawContext context, boolean newStyle) {
        this.visibleItemTags.clear();

        for (Entity entity : mc.world.getEntities()) {
            if (!(entity instanceof ItemEntity itemEntity)) {
                continue;
            }

            double x = MathHelper.lerp(tickDelta, entity.lastRenderX, entity.getX());
            double y = MathHelper.lerp(tickDelta, entity.lastRenderY, entity.getY()) + entity.getHeight() + 0.5;
            double z = MathHelper.lerp(tickDelta, entity.lastRenderZ, entity.getZ());

            Vector2f pos = ProjectionUtil.project(x, y, z);
            if (pos.getX() == Float.MAX_VALUE || pos.getY() == Float.MAX_VALUE) {
                continue;
            }

            ItemStack stack = itemEntity.getStack();
            if (stack.isEmpty()) {
                continue;
            }

            Text text = this.createItemName(stack);
            float paddingX = newStyle ? 3.0f : 4.0f;
            float textWidth = newStyle ? font.getWidth(text, 6.0f) : mc.textRenderer.getWidth(text);
            float targetWidth = textWidth + paddingX * 2.0f;
            UUID itemUuid = itemEntity.getUuid();
            this.visibleItemTags.add(itemUuid);
            float animatedWidth = this.itemTagWidths.compute(itemEntity.getUuid(), (uuid, prev) -> prev == null ? targetWidth : prev + (targetWidth - prev) * 0.15f);
            float bgX = pos.getX() - animatedWidth / 2.0f;
            float bgY = pos.getY() - 2.0f;

            if (this.blur.getValue()) {
                DrawUtil.drawRoundBlur(bgX, bgY, animatedWidth - 1.0f, 11.0f, TAG_RADII, NORMAL_BLUR_COLOR, 12.0f);
                DrawUtil.drawRound(bgX, bgY, animatedWidth - 1.0f, 11.0f, TAG_RADII, NORMAL_BLUR_BASE);
            } else {
                DrawUtil.drawRound(bgX, bgY, animatedWidth - 1.0f, 11.0f, TAG_RADII, NORMAL_SOLID_BASE);
            }

            if (newStyle) {
                DrawUtil.drawText(font, text, bgX + paddingX + 1.0f, pos.getY() - 0.5f, 6.0f, 220);
            } else {
                MatrixStack matrices = context.getMatrices();
                matrices.push();
                matrices.translate(bgX + paddingX + 1.0f, pos.getY() - 0.5f, 0.0f);
                context.drawText(mc.textRenderer, text, 0, 0, -1, false);
                matrices.pop();
            }
        }

        this.itemTagWidths.keySet().removeIf(uuid -> !this.visibleItemTags.contains(uuid));
    }

    private Text createItemName(ItemStack stack) {
        Formatting rarityColor = switch (stack.getRarity().ordinal()) {
            case 1 -> Formatting.YELLOW;
            case 2 -> Formatting.AQUA;
            case 3 -> Formatting.LIGHT_PURPLE;
            default -> Formatting.WHITE;
        };

        Text nameText = stack.getName().getSiblings().isEmpty()
                ? Text.literal(stack.getName().getString()).setStyle(Style.EMPTY.withColor(rarityColor))
                : stack.getName();

        MutableText text = nameText.copy();
        if (stack.getCount() > 1) {
            text.append(Text.literal(" [").setStyle(Style.EMPTY.withColor(Formatting.GRAY)))
                    .append(Text.literal(String.valueOf(stack.getCount())).setStyle(Style.EMPTY.withColor(Formatting.RED)))
                    .append(Text.literal("]").setStyle(Style.EMPTY.withColor(Formatting.GRAY)));
        }
        return text;
    }

    private void restoreRenderState() {
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
        RenderSystem.setShaderTexture(0, 0);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);
        RenderSystem.lineWidth(1.0f);
    }

    public static Tags getInstance() {
        return INSTANCE;
    }
}
