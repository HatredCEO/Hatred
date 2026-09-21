package evil.hatred.client.ui.interface2;

import com.mojang.blaze3d.systems.RenderSystem;
import evil.hatred.api.utils.clickgui.render.providers.ColorProvider;
import evil.hatred.client.modules.impl.combat.KillAura;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import evil.hatred.api.utils.clickgui.render.builders.Builder;
import evil.hatred.api.utils.clickgui.render.builders.states.QuadColorState;
import evil.hatred.api.utils.clickgui.render.builders.states.QuadRadiusState;
import evil.hatred.api.utils.clickgui.render.builders.states.SizeState;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class Interface2TargetHud {
    private static final Interface2TargetHud INSTANCE = new Interface2TargetHud();

    private static final float HUD_SCALE = 1.05F;
    private static final float UI_SCALE = 1.43F * HUD_SCALE;
    private static final float MIN_WIDTH = 68.0F * UI_SCALE;
    private static final float HEIGHT = 23.0F * UI_SCALE;
    private static final float PADDING = 3.4F * UI_SCALE;
    private static final int PORTRAIT_SIZE = Math.round(16.5F * UI_SCALE);
    private static final float CONTENT_X = PADDING + PORTRAIT_SIZE + 3.2F * UI_SCALE;
    private static final float NAME_SIZE = 5.67F * UI_SCALE;
    private static final float HEALTH_SIZE = 4.86F * UI_SCALE;
    private static final float BAR_HEIGHT = 2.3F * UI_SCALE;
    private static final float BAR_RADIUS = 0.65F * UI_SCALE;
    private static final float CORNER_RADIUS = 5.5F * UI_SCALE;
    private static final float SHADOW_SPREAD = 6.0F * UI_SCALE;
    private static final long TARGET_HOLD_NANOS = 1_500_000_000L;
    private static final int BACKGROUND_COLOR = 0xE80A0A0D;
    private static final int SHADOW_COLOR = 0x800A0A0D;
    private static final int BAR_BACKGROUND_COLOR = 0xFF25252C;
    private static final int ABSORPTION_COLOR = 0xFFFFC83D;

    private static final Identifier FONT_TEXTURE = Identifier.of("modid", "fonts/msdf/inter/font.png");
    private static final Identifier FONT_DATA = Identifier.of("modid", "fonts/msdf/inter/font.json");

    private Interface2Font font;
    private LivingEntity target;
    private long targetExpiresAt;
    private float animatedHealth = Float.NaN;
    private float animatedAbsorption = Float.NaN;
    private float revealProgress;
    private float panelWidth = MIN_WIDTH;
    private int animatedEntityId = Integer.MIN_VALUE;
    private LivingEntity renderedTarget;
    private List<ItemStack> cachedItems = new ArrayList<>();
    private long lastFrameNanos = System.nanoTime();

    private Interface2TargetHud() {
    }

    public static Interface2TargetHud getInstance() {
        return INSTANCE;
    }

    public float getWidth() {
        return panelWidth;
    }

    public float getHeight() {
        return HEIGHT;
    }

    private Interface2Font font() {
        font = Interface2Fonts.text();
        return font;
    }

    public void setTarget(LivingEntity living) {
        this.target = living;
        this.targetExpiresAt = System.nanoTime() + TARGET_HOLD_NANOS;
    }

    public void clearTarget() {
        this.target = null;
        this.targetExpiresAt = 0L;
    }

    private boolean isValid(LivingEntity living) {
        return living != null && living.isAlive() && !living.isRemoved();
    }

    private void updateTargetState() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null || mc.player == null) {
            clearTarget();
            return;
        }

        KillAura aura = KillAura.getInstance();
        if (aura.isEnabled() && aura.getTarget() != null && isValid(aura.getTarget())) {
            setTarget(aura.getTarget());
            return;
        }

        if (mc.targetedEntity instanceof LivingEntity living && isValid(living) && living != mc.player) {
            setTarget(living);
            return;
        }

        if (!isValid(target) || System.nanoTime() >= targetExpiresAt) {
            clearTarget();
        }
    }

    public void render(DrawContext context, float x, float y) {
        updateTargetState();

        MinecraftClient mc = MinecraftClient.getInstance();
        LivingEntity activeTarget = isValid(target)
                ? target
                : (mc.currentScreen instanceof ChatScreen ? mc.player : null);
        if (activeTarget != null) {
            renderedTarget = activeTarget;
        }

        float delta = frameDelta();
        revealProgress = animate(revealProgress, activeTarget == null ? 0.0F : 1.0F, 14.0F, delta);
        LivingEntity living = activeTarget != null ? activeTarget : renderedTarget;
        Interface2Font renderer = font();
        if (living == null || renderer == null || revealProgress <= 0.001F) {
            if (revealProgress <= 0.001F) {
                renderedTarget = null;
                cachedItems.clear();
                animatedEntityId = Integer.MIN_VALUE;
            }
            return;
        }

        float health = Math.max(0.0F, living.getHealth());
        float maxHealth = Math.max(1.0F, living.getMaxHealth());
        float absorption = Math.max(0.0F, living.getAbsorptionAmount());
        if (animatedEntityId != living.getId() || Float.isNaN(animatedHealth)) {
            animatedEntityId = living.getId();
            animatedHealth = health;
            animatedAbsorption = absorption;
            cachedItems = collectEquipment(living);
        } else {
            animatedHealth = animate(animatedHealth, health, 11.0F, delta);
            animatedAbsorption = animate(animatedAbsorption, absorption, 11.0F, delta);
        }

        String name = living.getName().getString();
        String hpText = String.format(Locale.ROOT, "%.1f HP", health);
        float hpTextWidth = renderer.width(hpText, HEALTH_SIZE);
        float nameTextWidth = renderer.width(name, NAME_SIZE);
        List<ItemStack> items = living.isAlive() ? collectEquipment(living) : cachedItems;
        if (living.isAlive()) {
            cachedItems = items;
        }
        float itemSpacing = 9.5F;
        float equipmentWidth = items.isEmpty() ? 0.0F : items.size() * itemSpacing;
        panelWidth = Math.max(MIN_WIDTH,
                CONTENT_X + Math.max(nameTextWidth + 6.0F + hpTextWidth, equipmentWidth) + PADDING);
        float panelX = x;

        float fadeAlpha = clamp01(revealProgress);
        float popupProgress = easeOutCubic(fadeAlpha);
        float popupScale = 0.85F + 0.15F * popupProgress;
        float centerX = panelX + panelWidth * 0.5F;
        float centerY = y + HEIGHT * 0.5F;

        context.getMatrices().push();
        context.getMatrices().translate(centerX, centerY, 0.0F);
        context.getMatrices().scale(popupScale, popupScale, 1.0F);
        context.getMatrices().translate(-centerX, -centerY, 0.0F);
        float radius = Interface2Render.getRounding(CORNER_RADIUS);
        try {
            Interface2Render.softShadow(context, panelX, y, panelWidth, HEIGHT, radius, SHADOW_SPREAD,
                    withAlpha(SHADOW_COLOR, fadeAlpha));
            Interface2Render.background(context, panelX, y, panelWidth, HEIGHT, radius,
                    withAlpha(BACKGROUND_COLOR, fadeAlpha));
            renderPortrait(context, living, fadeAlpha, panelX, y, radius);

            float contentLeft = panelX + CONTENT_X;
            float contentRight = panelX + panelWidth - PADDING;
            float barWidth = contentRight - contentLeft;
            float itemY = y + 2.4F * UI_SCALE;
            float textCenterY = y + 12.8F * UI_SCALE;
            float barY = y + 17.5F * UI_SCALE;

            float itemStartX = contentRight - equipmentWidth + 1.0F;
            renderEquipment(context, items, itemStartX, itemY, itemSpacing, fadeAlpha);

            draw(renderer, context, name, contentLeft, textCenterY, NAME_SIZE, withAlpha(0xFFF4F4F6, fadeAlpha), 0.04F);
            draw(renderer, context, hpText, contentRight - hpTextWidth, textCenterY, HEALTH_SIZE, withAlpha(0xFFD6D6DC, fadeAlpha), 0.025F);

            Interface2Render.roundedRect(context, contentLeft, barY, barWidth, BAR_HEIGHT, BAR_RADIUS,
                    withAlpha(BAR_BACKGROUND_COLOR, fadeAlpha));
            float absorptionWidth = barWidth * clamp01(animatedAbsorption / maxHealth);
            float healthWidth = barWidth * clamp01(animatedHealth / maxHealth);
            int accent = ColorProvider.getColorClient();
            if (accent == 0) {
                accent = 0xFFE97AF8;
            }
            if (healthWidth > 0.01F) {
                Interface2Render.roundedRect(context, contentLeft, barY, healthWidth, BAR_HEIGHT, BAR_RADIUS,
                        withAlpha(accent, fadeAlpha));
            }

            if (absorptionWidth > 0.01F) {
                float absorptionX = contentRight - absorptionWidth;
                Interface2Render.roundedRect(context, absorptionX, barY, absorptionWidth, BAR_HEIGHT, BAR_RADIUS,
                        withAlpha(ABSORPTION_COLOR, fadeAlpha));
            }
        } finally {
            context.getMatrices().pop();
        }
        Interface2Font.flushPending();
    }

    private void renderEquipment(DrawContext context, List<ItemStack> items, float startX, float itemY, float spacing, float fadeAlpha) {
        if (items.isEmpty() || fadeAlpha <= 0.001F) {
            return;
        }
        float scaleFactor = 0.52F;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, fadeAlpha);
        try {
            for (int index = 0; index < items.size(); index++) {
                ItemStack stack = items.get(index);
                if (stack == null || stack.isEmpty()) {
                    continue;
                }
                float slotX = startX + index * spacing;
                context.getMatrices().push();
                context.getMatrices().translate(slotX, itemY, 0.0F);
                context.getMatrices().scale(scaleFactor, scaleFactor, 1.0F);
                context.drawItem(stack, 0, 0);
                context.getMatrices().pop();
            }
        } finally {
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    private static List<ItemStack> collectEquipment(LivingEntity living) {
        List<ItemStack> items = new ArrayList<>();
        ItemStack main = living.getMainHandStack();
        if (!main.isEmpty()) items.add(main);
        ItemStack head = living.getEquippedStack(EquipmentSlot.HEAD);
        if (!head.isEmpty()) items.add(head);
        ItemStack chest = living.getEquippedStack(EquipmentSlot.CHEST);
        if (!chest.isEmpty()) items.add(chest);
        ItemStack legs = living.getEquippedStack(EquipmentSlot.LEGS);
        if (!legs.isEmpty()) items.add(legs);
        ItemStack feet = living.getEquippedStack(EquipmentSlot.FEET);
        if (!feet.isEmpty()) items.add(feet);
        ItemStack off = living.getOffHandStack();
        if (!off.isEmpty()) items.add(off);
        return items;
    }

    private void renderPortrait(DrawContext context, LivingEntity living, float fadeAlpha, float panelX, float y, float hudRadius) {
        float pad = (HEIGHT - PORTRAIT_SIZE) * 0.5F;
        float portraitX = panelX + pad;
        float portraitY = y + pad;

        float portraitRadius;
        if (hudRadius <= 1.0F) {
            portraitRadius = 0.0F;
        } else {
            float concentricRadius = hudRadius - pad;
            portraitRadius = Math.min(PORTRAIT_SIZE * 0.5F, Math.max(1.5F * UI_SCALE, concentricRadius));
        }

        Interface2Render.roundedRect(context, portraitX, portraitY, PORTRAIT_SIZE, PORTRAIT_SIZE, portraitRadius, withAlpha(0xFF151519, fadeAlpha));

        float hurtPercent = living.hurtTime / 10.0F;
        int headColor = ColorProvider.rgba(
                255,
                (int)(255 * (1.0F - hurtPercent)),
                (int)(255 * (1.0F - hurtPercent)),
                Math.round(255 * fadeAlpha)
        );

        if (living instanceof AbstractClientPlayerEntity player) {
            try {
                Identifier skin = player.getSkinTextures().texture();
                net.minecraft.client.texture.AbstractTexture tex = MinecraftClient.getInstance().getTextureManager().getTexture(skin);
                if (tex != null) {
                    int textureId = tex.getGlId();
                    Matrix4f matrix = context.getMatrices().peek().getPositionMatrix();
                    renderRoundedTexture(matrix, textureId, portraitX, portraitY, PORTRAIT_SIZE,
                            8.0F / 64.0F, 8.0F / 64.0F, 8.0F / 64.0F, 8.0F / 64.0F, portraitRadius, headColor);
                    renderRoundedTexture(matrix, textureId, portraitX, portraitY, PORTRAIT_SIZE,
                            40.0F / 64.0F, 8.0F / 64.0F, 8.0F / 64.0F, 8.0F / 64.0F, portraitRadius, headColor);
                    return;
                }
            } catch (Exception ignored) {
            }
            try {
                PlayerSkinDrawer.draw(context, player.getSkinTextures(), Math.round(portraitX), Math.round(portraitY), PORTRAIT_SIZE, withAlpha(0xFFFFFFFF, fadeAlpha));
            } catch (Exception ignored) {
            }
            return;
        }

        // Render 2D mob head icon for non-player entities
        Identifier texture = getEntityTexture(living);
        if (texture == null) {
            return;
        }

        try {
            net.minecraft.client.texture.AbstractTexture mobTex = MinecraftClient.getInstance().getTextureManager().getTexture(texture);
            if (mobTex != null) {
                int textureId = mobTex.getGlId();
                Matrix4f matrix = context.getMatrices().peek().getPositionMatrix();

                if (living instanceof net.minecraft.entity.mob.SlimeEntity || living instanceof net.minecraft.entity.mob.MagmaCubeEntity) {
                    // Outer slime gelatin face
                    renderRoundedTexture(matrix, textureId, portraitX, portraitY, PORTRAIT_SIZE,
                            8.0F / 64.0F, 8.0F / 32.0F, 8.0F / 64.0F, 8.0F / 32.0F, portraitRadius, headColor);
                    // Inner slime eyes & mouth face
                    renderRoundedTexture(matrix, textureId, portraitX, portraitY, PORTRAIT_SIZE,
                            32.0F / 64.0F, 8.0F / 32.0F, 8.0F / 64.0F, 8.0F / 32.0F, portraitRadius, headColor);
                } else if (living instanceof net.minecraft.entity.mob.SpiderEntity) {
                    // Spider head face
                    renderRoundedTexture(matrix, textureId, portraitX, portraitY, PORTRAIT_SIZE,
                            32.0F / 64.0F, 4.0F / 32.0F, 8.0F / 64.0F, 8.0F / 32.0F, portraitRadius, headColor);
                } else if (living instanceof net.minecraft.entity.mob.CreeperEntity || living instanceof net.minecraft.entity.mob.EndermanEntity) {
                    // Creeper / Enderman head face (64x32)
                    renderRoundedTexture(matrix, textureId, portraitX, portraitY, PORTRAIT_SIZE,
                            8.0F / 64.0F, 8.0F / 32.0F, 8.0F / 64.0F, 8.0F / 32.0F, portraitRadius, headColor);
                } else {
                    // Standard mob head (64x64) with hat layer (Zombie, Skeleton, Piglin, Villager, etc.)
                    renderRoundedTexture(matrix, textureId, portraitX, portraitY, PORTRAIT_SIZE,
                            8.0F / 64.0F, 8.0F / 64.0F, 8.0F / 64.0F, 8.0F / 64.0F, portraitRadius, headColor);
                    renderRoundedTexture(matrix, textureId, portraitX, portraitY, PORTRAIT_SIZE,
                            40.0F / 64.0F, 8.0F / 64.0F, 8.0F / 64.0F, 8.0F / 64.0F, portraitRadius, headColor);
                }
                return;
            }
        } catch (Exception ignored) {
        }
        try {
            PlayerSkinDrawer.draw(context, texture, Math.round(portraitX), Math.round(portraitY), PORTRAIT_SIZE, true, false, headColor);
        } catch (Exception ignored2) {
        }
    }

    private static void renderRoundedTexture(Matrix4f matrix, int textureId, float x, float y, float size,
                                             float u, float v, float texWidth, float texHeight,
                                             float radius, int color) {
        Builder.texture()
                .size(new SizeState(size, size))
                .radius(new QuadRadiusState(radius))
                .color(new QuadColorState(color))
                .texture(u, v, texWidth, texHeight, textureId)
                .nearest(true)
                .smoothness(1.0F)
                .build()
                .render(matrix, x, y);
    }

    private float frameDelta() {
        long now = System.nanoTime();
        float delta = Math.min(0.05F, Math.max(0.0F, (now - lastFrameNanos) / 1_000_000_000.0F));
        lastFrameNanos = now;
        return delta;
    }

    private static void draw(Interface2Font renderer, DrawContext context, String text, float x, float centerY, float size, int color, float letterSpacing) {
        float baseline = renderer.centeredBaseline(text, size, centerY);
        renderer.draw(context, text, x, baseline, size, color, letterSpacing);
    }

    private static float animate(float current, float target, float speed, float delta) {
        float result = current + (target - current) * (1.0F - (float) Math.exp(-speed * delta));
        return Math.abs(result - target) < 0.001F ? target : result;
    }

    private static float easeOutCubic(float value) {
        float inverse = 1.0F - Math.max(0.0F, Math.min(1.0F, value));
        return 1.0F - inverse * inverse * inverse;
    }

    private static float clamp01(float value) {
        return Math.max(0.0F, Math.min(1.0F, value));
    }

    private static int withAlpha(int color, float multiplier) {
        int alpha = Math.round((color >>> 24) * Math.max(0.0F, Math.min(1.0F, multiplier)));
        return alpha << 24 | color & 0x00FFFFFF;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static Identifier getEntityTexture(LivingEntity living) {
        try {
            var renderer = MinecraftClient.getInstance().getEntityRenderDispatcher().getRenderer(living);
            if (renderer instanceof net.minecraft.client.render.entity.LivingEntityRenderer livingRenderer) {
                var state = renderer.getAndUpdateRenderState(living, 0.0F);
                return livingRenderer.getTexture((net.minecraft.client.render.entity.state.LivingEntityRenderState) state);
            }
        } catch (Exception ignored) {
        }
        String path = net.minecraft.registry.Registries.ENTITY_TYPE.getId(living.getType()).getPath();
        return Identifier.of("minecraft", "textures/entity/" + path + "/" + path + ".png");
    }
}
