/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.network.ClientPlayerEntity
 *  net.minecraft.client.network.ClientPlayerInteractionManager
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.screen.slot.SlotActionType
 *  net.minecraft.util.ActionResult
 *  net.minecraft.util.Hand
 *  net.minecraft.util.hit.BlockHitResult
 *  net.minecraft.util.hit.EntityHitResult
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Direction
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package evil.hatred.mixins.client;

import evil.hatred.api.event.events.player.world.ClickSlotEvent;
import evil.hatred.client.modules.impl.combat.Hitbox;
import evil.hatred.client.modules.impl.combat.KBDisplacement;
import evil.hatred.client.modules.impl.combat.NoFriendHurt;
import evil.hatred.client.modules.impl.other.AntiTrap;
import evil.hatred.client.modules.impl.other.AutoDripstone;
import evil.hatred.client.modules.impl.other.FakePlayer;
import evil.hatred.client.modules.impl.other.NoInteract;
import evil.hatred.client.modules.impl.player.BetterPainting;
import evil.hatred.client.modules.impl.player.NemosHelper;
import evil.hatred.client.modules.impl.render.SwingAnimations;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={ClientPlayerInteractionManager.class})
public class MixinClientPlayerInteractionManager {
    @Inject(method={"clickSlot"}, at={@At(value="HEAD")}, cancellable=true)
    public void onClickSlot(int syncId, int slotId, int button, SlotActionType actionType, PlayerEntity player, CallbackInfo ci) {
        if (MinecraftClient.getInstance().player == null || MinecraftClient.getInstance().world == null) {
            return;
        }
        ClickSlotEvent.ClickSlotEventData event = new ClickSlotEvent.ClickSlotEventData(actionType, slotId, button, syncId);
        if (ClickSlotEvent.getInstance().call(event)) {
            ci.cancel();
        }
    }

    @Inject(method={"interactBlock"}, at={@At(value="HEAD")}, cancellable=true)
    private void onInteractBlockNemosHelper(ClientPlayerEntity player, Hand hand, BlockHitResult hit, CallbackInfoReturnable<ActionResult> cir) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world != null && hit != null && NoInteract.getInstance().shouldCancelBlockInteraction(client.world.getBlockState(hit.getBlockPos()).getBlock())) {
            cir.setReturnValue(ActionResult.PASS);
            return;
        }

        ActionResult autoDripstoneResult = AutoDripstone.getInstance().onUseBlock(player, hand, hit);
        if (autoDripstoneResult != ActionResult.PASS) {
            cir.setReturnValue(autoDripstoneResult);
            return;
        }

        ActionResult result = NemosHelper.getInstance().onUseBlock(player, hand, hit);
        if (result != ActionResult.PASS) {
            cir.setReturnValue(result);
        }
    }

    @Inject(method={"interactEntity"}, at={@At(value="HEAD")}, cancellable=true)
    private void antiTrapInteractEntityHook(PlayerEntity player, Entity entity, Hand hand, CallbackInfoReturnable<ActionResult> cir) {
        if (NoInteract.getInstance().shouldCancelEntityInteraction(entity)) {
            cir.setReturnValue(ActionResult.PASS);
            return;
        }

        if (AntiTrap.getInstance().shouldIgnore(entity)) {
            cir.setReturnValue(ActionResult.PASS);
        }
    }

    @Inject(method={"interactEntityAtLocation"}, at={@At(value="HEAD")}, cancellable=true)
    private void antiTrapInteractEntityAtHook(PlayerEntity player, Entity entity, EntityHitResult hit, Hand hand, CallbackInfoReturnable<ActionResult> cir) {
        if (AntiTrap.getInstance().shouldIgnore(entity)) {
            cir.setReturnValue(ActionResult.PASS);
        }
    }

    @Inject(method={"interactBlock"}, at={@At(value="HEAD")}, cancellable=true)
    private void onInteractBlockBetterPainting(ClientPlayerEntity player, Hand hand, BlockHitResult hit, CallbackInfoReturnable<ActionResult> cir) {
        BlockHitResult replaced;
        BetterPainting betterPainting = BetterPainting.getInstance();
        MinecraftClient client = MinecraftClient.getInstance();
        if (hand != Hand.MAIN_HAND || client.world == null || hit == null || !betterPainting.shouldHandlePainting()) {
            return;
        }
        if (betterPainting.isCobweb(client.world.getBlockState(hit.getBlockPos())) && ((replaced = betterPainting.skipPassThrough(1.0f, hit)) == null || replaced.getBlockPos().equals((Object)hit.getBlockPos()))) {
            cir.setReturnValue(ActionResult.FAIL);
        }
    }

    @Inject(method={"attackBlock"}, at={@At(value="HEAD")}, cancellable=true)
    private void onAttackBlockBetterPainting(BlockPos pos, Direction direction, CallbackInfoReturnable<Boolean> cir) {
        if (BetterPainting.getInstance().shouldHandlePainting()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method={"updateBlockBreakingProgress"}, at={@At(value="HEAD")}, cancellable=true)
    private void onBreakProgressBetterPainting(BlockPos pos, Direction direction, CallbackInfoReturnable<Boolean> cir) {
        if (BetterPainting.getInstance().shouldHandlePainting()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method={"attackEntity"}, at={@At(value="HEAD")}, cancellable=true)
    private void onAttackEntity(PlayerEntity player, Entity entity, CallbackInfo ci) {
        AntiTrap antiTrap = AntiTrap.getInstance();
        if (antiTrap.shouldIgnore(entity) && !antiTrap.allowAttack()) {
            ci.cancel();
            return;
        }

        if (FakePlayer.getInstance().handleAttack(entity, this.calculateFakePlayerDamage(player), this.isCriticalAttack(player))) {
            ci.cancel();
            return;
        }
        if (NoFriendHurt.getInstance().shouldCancelAttack(entity)) {
            ci.cancel();
            return;
        }
        Hitbox hitbox = Hitbox.getInstance();
        if (hitbox.shouldCancelAttack(entity)) {
            ci.cancel();
            hitbox.performFakeSwing();
            return;
        }

        if (KBDisplacement.getInstance().onAttack(entity)) {
            ci.cancel();
            return;
        }
    }

    @Inject(method = {"attackEntity"}, at = {@At(value = "TAIL")})
    private void onAttackEntityTail(PlayerEntity player, Entity entity, CallbackInfo ci) {
        SwingAnimations.getInstance().markHit();
    }

    private float calculateFakePlayerDamage(PlayerEntity player) {
        float cooldown = player.getAttackCooldownProgress(0.5f);
        float damage = (float) player.getAttributeValue(EntityAttributes.ATTACK_DAMAGE);
        damage *= 0.2f + cooldown * cooldown * 0.8f;
        if (this.isCriticalAttack(player)) {
            damage *= 1.5f;
        }
        return damage;
    }

    private boolean isCriticalAttack(PlayerEntity player) {
        return player.fallDistance > 0.0f
                && !player.isOnGround()
                && !player.isTouchingWater()
                && !player.isInLava()
                && !player.hasVehicle()
                && !player.isClimbing();
    }
}

