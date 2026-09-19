package evil.hatred.client.modules.impl.other;

import com.mojang.authlib.GameProfile;
import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.player.other.UpdateEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BooleanSetting;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityStatuses;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;

import java.util.UUID;

@ModuleRegister(name = "FakePlayer", category = Category.OTHER)
public class FakePlayer extends Module {
    private static final FakePlayer INSTANCE = new FakePlayer();

    private final BooleanSetting copyInventory = new BooleanSetting("Copy inventory").value(false);
    private final BooleanSetting autoTotem = new BooleanSetting("Auto totem").value(true);
    private final BooleanSetting withArmor = new BooleanSetting("With armor").value(true);

    private String fakePlayerName = "FakePlayer";
    private OtherClientPlayerEntity fakePlayer;

    public FakePlayer() {
        this.addSettings(this.copyInventory, this.autoTotem, this.withArmor);
    }

    @Override
    public void onEnable() {
        if (mc.world != null && mc.player != null) {
            this.fakePlayer = new OtherClientPlayerEntity(mc.world, new GameProfile(UUID.randomUUID(), this.fakePlayerName));
            this.fakePlayer.copyPositionAndRotation(mc.player);

            if (this.copyInventory.getValue()) {
                this.fakePlayer.setStackInHand(Hand.MAIN_HAND, mc.player.getMainHandStack().copy());
                this.fakePlayer.setStackInHand(Hand.OFF_HAND, mc.player.getOffHandStack().copy());

                for (int i = 0; i < 4; i++) {
                    this.fakePlayer.getInventory().armor.set(i, mc.player.getInventory().armor.get(i).copy());
                }
            } else if (this.withArmor.getValue()) {
                this.fakePlayer.equipStack(EquipmentSlot.HEAD, new ItemStack(Items.NETHERITE_HELMET));
                this.fakePlayer.equipStack(EquipmentSlot.CHEST, new ItemStack(Items.NETHERITE_CHESTPLATE));
                this.fakePlayer.equipStack(EquipmentSlot.LEGS, new ItemStack(Items.NETHERITE_LEGGINGS));
                this.fakePlayer.equipStack(EquipmentSlot.FEET, new ItemStack(Items.NETHERITE_BOOTS));
            }

            this.fakePlayer.setHealth(20.0f);
            this.fakePlayer.setAbsorptionAmount(0.0f);
            this.fakePlayer.setStackInHand(Hand.OFF_HAND, new ItemStack(Items.TOTEM_OF_UNDYING));
            this.fakePlayer.noClip = true;
            mc.world.addEntity(this.fakePlayer);
        } else {
            this.setEnabled(false);
        }
    }

    @Override
    public void onDisable() {
        if (this.fakePlayer != null) {
            this.fakePlayer.setRemoved(Entity.RemovalReason.KILLED);
            this.fakePlayer = null;
        }
    }

    @Override
    public void onEvent() {
        EventListener update = UpdateEvent.getInstance().subscribe(
                new Listener<UpdateEvent>(event -> this.onUpdate())
        );
        this.addEvents(update);
    }

    private void onUpdate() {
        if (this.fakePlayer != null && mc.world != null) {
            this.fakePlayer.noClip = true;

            if (this.autoTotem.getValue() && this.fakePlayer.getOffHandStack().getItem() != Items.TOTEM_OF_UNDYING) {
                this.fakePlayer.setStackInHand(Hand.OFF_HAND, new ItemStack(Items.TOTEM_OF_UNDYING));
            }

            if (this.fakePlayer.isDead()) {
                this.setEnabled(false);
            }
        }
    }

    public boolean handleAttack(Entity entity, float damage, boolean critical) {
        if (this.fakePlayer == null || entity != this.fakePlayer || mc.world == null || mc.player == null) {
            return false;
        }

        mc.world.playSound(mc.player, this.fakePlayer.getX(), this.fakePlayer.getY(), this.fakePlayer.getZ(),
                SoundEvents.ENTITY_PLAYER_HURT, SoundCategory.PLAYERS, 1.0f, 1.0f);
        if (critical) {
            mc.world.playSound(mc.player, this.fakePlayer.getX(), this.fakePlayer.getY(), this.fakePlayer.getZ(),
                    SoundEvents.ENTITY_PLAYER_ATTACK_CRIT, SoundCategory.PLAYERS, 1.0f, 1.0f);
        }

        this.fakePlayer.hurtTime = 10;
        this.fakePlayer.maxHurtTime = 10;

        float remainingDamage = Math.max(0.0f, damage);
        float absorption = this.fakePlayer.getAbsorptionAmount();
        if (absorption > 0.0f) {
            float absorbed = Math.min(absorption, remainingDamage);
            this.fakePlayer.setAbsorptionAmount(absorption - absorbed);
            remainingDamage -= absorbed;
        }

        if (remainingDamage <= 0.0f) {
            return true;
        }

        float newHealth = this.fakePlayer.getHealth() - remainingDamage;
        if (newHealth <= 0.0f) {
            if (this.fakePlayer.getOffHandStack().getItem() == Items.TOTEM_OF_UNDYING) {
                new EntityStatusS2CPacket(this.fakePlayer, EntityStatuses.USE_TOTEM_OF_UNDYING).apply(mc.player.networkHandler);
                this.fakePlayer.setHealth(10.0f);
                this.fakePlayer.setAbsorptionAmount(0.0f);
                if (this.autoTotem.getValue()) {
                    this.fakePlayer.setStackInHand(Hand.OFF_HAND, new ItemStack(Items.TOTEM_OF_UNDYING));
                } else {
                    this.fakePlayer.setStackInHand(Hand.OFF_HAND, ItemStack.EMPTY);
                }
            } else {
                this.fakePlayer.setHealth(1.0f);
            }
        } else {
            this.fakePlayer.setHealth(Math.max(1.0f, newHealth));
        }

        return true;
    }

    public OtherClientPlayerEntity getFakePlayer() {
        return this.fakePlayer;
    }

    public boolean isFakePlayer(Entity entity) {
        return this.fakePlayer != null && entity == this.fakePlayer;
    }

    public static FakePlayer getInstance() {
        return INSTANCE;
    }
}
