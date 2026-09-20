package evil.hatred.api.module;

import ru.metaculture.sdk.Compile;
import evil.hatred.client.modules.impl.render.Ambience;
import evil.hatred.client.modules.impl.render.AspectRatio;
import evil.hatred.client.modules.impl.render.Companion;
import evil.hatred.client.modules.impl.render.Chams;
import evil.hatred.client.modules.impl.render.ClickGUI;
import evil.hatred.client.modules.impl.render.ESP;
import evil.hatred.client.modules.impl.render.FullBright;
import evil.hatred.client.modules.impl.render.FiguraModels;
import evil.hatred.client.modules.impl.render.HandsShader;
import evil.hatred.client.modules.impl.render.Interface;
import evil.hatred.client.modules.impl.render.ItemReplacer;
import evil.hatred.client.modules.impl.render.ItemPhysic;
import evil.hatred.client.modules.impl.render.Particles;
import evil.hatred.client.modules.impl.render.Pointers;
import evil.hatred.client.modules.impl.render.Predictions;
import evil.hatred.client.modules.impl.render.Removals;
import evil.hatred.client.modules.impl.render.Hats;
import evil.hatred.client.modules.impl.render.SeeInvisibles;
import evil.hatred.client.modules.impl.render.ShulkerPreview;
import evil.hatred.client.modules.impl.render.ShaderSky;
import evil.hatred.client.modules.impl.render.SnowFlakes;
import evil.hatred.client.modules.impl.render.SoundESP;
import evil.hatred.client.modules.impl.render.SwingAnimations;
import evil.hatred.client.modules.impl.render.Tags;
import evil.hatred.client.modules.impl.render.TargetESP;
import evil.hatred.client.modules.impl.render.ViewModel;
import evil.hatred.client.modules.impl.combat.AimAssist;
import evil.hatred.client.modules.impl.combat.AimAssist2;
import evil.hatred.client.modules.impl.combat.AutoAnchor;
import evil.hatred.client.modules.impl.combat.AutoTrap;
import evil.hatred.client.modules.impl.combat.AutoTotem;
import evil.hatred.client.modules.impl.combat.Hitbox;
import evil.hatred.client.modules.impl.combat.KillAura;
import evil.hatred.client.modules.impl.combat.NoEntityTrace;
import evil.hatred.client.modules.impl.combat.NoFriendHurt;
import evil.hatred.client.modules.impl.combat.TargetPearl;
import evil.hatred.client.modules.impl.combat.TriggerBot;
import evil.hatred.client.modules.impl.combat.Velocity;
import evil.hatred.client.modules.impl.combat.CritUtils;
import evil.hatred.client.modules.impl.combat.BoatCrits;
import evil.hatred.client.modules.impl.movement.BoatFly;
import evil.hatred.client.modules.impl.movement.AirStuck;
import evil.hatred.client.modules.impl.movement.ClickTP;
import evil.hatred.client.modules.impl.movement.DogFly;
import evil.hatred.client.modules.impl.movement.ElytraMotion;
import evil.hatred.client.modules.impl.movement.ElytraBooster;
import evil.hatred.client.modules.impl.movement.ElytraRecast;
import evil.hatred.client.modules.impl.movement.ElytraTarget;
import evil.hatred.client.modules.impl.movement.ElytraFly;
import evil.hatred.client.modules.impl.movement.FastStairs;
import evil.hatred.client.modules.impl.movement.InventoryMove;
import evil.hatred.client.modules.impl.movement.MoveFix;
import evil.hatred.client.modules.impl.movement.NoJumpDelay;
import evil.hatred.client.modules.impl.movement.NoPush;
import evil.hatred.client.modules.impl.movement.NoWeb;
import evil.hatred.client.modules.impl.movement.Strafe;
import evil.hatred.client.modules.impl.movement.Sprint;
import evil.hatred.client.modules.impl.movement.noslow.NoSlow;
import evil.hatred.client.modules.impl.other.AntiTrap;
import evil.hatred.client.modules.impl.other.AutoArmadillo;
import evil.hatred.client.modules.impl.other.AutoDripstone;
import evil.hatred.client.modules.impl.other.ChatHelper;
import evil.hatred.client.modules.impl.other.DiscordRPC;
import evil.hatred.client.modules.impl.other.FakePlayer;
import evil.hatred.client.modules.impl.other.HPFixer;
import evil.hatred.client.modules.impl.other.NameProtect;
import evil.hatred.client.modules.impl.other.NoInteract;
import evil.hatred.client.modules.impl.other.NoServerDesync;
import evil.hatred.client.modules.impl.other.NoServerPack;
import evil.hatred.client.modules.impl.other.NoSlotChange;
import evil.hatred.client.modules.impl.other.NoSignGUI;
import evil.hatred.client.modules.impl.other.PacketMine;
import evil.hatred.client.modules.impl.other.Cleaner;
import evil.hatred.client.modules.impl.other.Sounds;
import evil.hatred.client.modules.impl.player.ClickPearl;
import evil.hatred.client.modules.impl.player.ElytraHelper;
import evil.hatred.client.modules.impl.player.AutoTool;
import evil.hatred.client.modules.impl.player.AutoFarm;
import evil.hatred.client.modules.impl.player.FakeLag;
import evil.hatred.client.modules.impl.player.FastUse;
import evil.hatred.client.modules.impl.player.FastPlace;
import evil.hatred.client.modules.impl.player.FreeCamera;
import evil.hatred.client.modules.impl.player.ItemScroller;
import evil.hatred.client.modules.impl.player.LockSlot;
import evil.hatred.client.modules.impl.player.NemosHelper;
import evil.hatred.client.modules.impl.player.ThirdPerson;

import java.util.ArrayList;
import java.util.List;

public class ModuleManager {
    private static final ModuleManager INSTANCE = new ModuleManager();
    private final List<Module> modules = new ArrayList<>();

    @Compile
    public void load() {
        this.modules.clear();
<<<<<<< HEAD
        this.register(Ambience.getInstance(), AspectRatio.getInstance(), Companion.getInstance(), Chams.getInstance(), ClickGUI.getInstance(), ESP.getInstance(), FullBright.getInstance(), FiguraModels.getInstance(), HandsShader.getInstance(), Interface.getInstance(), ItemPhysic.getInstance(), Particles.getInstance(), Pointers.getInstance(), Predictions.getInstance(), Removals.getInstance(), SantaHat.getInstance(), SeeInvisibles.getInstance(), ShaderSky.getInstance(), ShulkerPreview.getInstance(), SnowFlakes.getInstance(), SoundESP.getInstance(), SwingAnimations.getInstance(), Tags.getInstance(), TargetESP.getInstance(), ViewModel.getInstance(), AimAssist.getInstance(), AimAssist2.getInstance(), AutoAnchor.getInstance(), AutoTrap.getInstance(), TriggerBot.getInstance(), TargetPearl.getInstance(), Hitbox.getInstance(), KillAura.getInstance(), AutoTotem.getInstance(), NoEntityTrace.getInstance(), NoFriendHurt.getInstance(), Velocity.getInstance(), CritUtils.getInstance(), BoatCrits.getInstance(), BoatFly.getInstance(), Sprint.getInstance(), Strafe.getInstance(), MoveFix.getInstance(), FastStairs.getInstance(), NoJumpDelay.getInstance(), NoPush.getInstance(), NoWeb.getInstance(), DogFly.getInstance(), ElytraFly.getInstance(), ElytraBooster.getInstance(), ElytraRecast.getInstance(), ElytraMotion.getInstance(), ElytraTarget.getInstance(), AirStuck.getInstance(), ClickTP.getInstance(), NoSlow.getInstance(), InventoryMove.getInstance(), AntiTrap.getInstance(), AutoArmadillo.getInstance(), AutoDripstone.getInstance(), PacketMine.getInstance(), AutoFarm.getInstance(), ChatHelper.getInstance(), DiscordRPC.getInstance(), HPFixer.getInstance(), NameProtect.getInstance(), NoInteract.getInstance(), NoServerDesync.getInstance(), NoServerPack.getInstance(), NoSlotChange.getInstance(), NoSignGUI.getInstance(), FakePlayer.getInstance(), Cleaner.getInstance(), Sounds.getInstance(), AutoTool.getInstance(), FakeLag.getInstance(), FastUse.getInstance(), FastPlace.getInstance(), FreeCamera.getInstance(), ThirdPerson.getInstance(), NemosHelper.getInstance(), ClickPearl.getInstance(), ElytraHelper.getInstance(), ItemScroller.getInstance(), LockSlot.getInstance(), evil.hatred.client.modules.impl.other.ServerHelper.getInstance());
=======
        this.register(Ambience.getInstance(), AspectRatio.getInstance(), ClickGUI.getInstance(), ESP.getInstance(), FullBright.getInstance(), FiguraModels.getInstance(), HandsShader.getInstance(), Interface.getInstance(), ItemPhysic.getInstance(), Pointers.getInstance(), Predictions.getInstance(), Removals.getInstance(), Hats.getInstance(), SeeInvisibles.getInstance(), ShulkerPreview.getInstance(), SnowFlakes.getInstance(), SoundESP.getInstance(), SwingAnimations.getInstance(), Tags.getInstance(), TargetESP.getInstance(), ViewModel.getInstance(), AimAssist.getInstance(), AimAssist2.getInstance(), AutoAnchor.getInstance(), AutoTrap.getInstance(), TriggerBot.getInstance(), TargetPearl.getInstance(), Hitbox.getInstance(), KillAura.getInstance(), AutoTotem.getInstance(), NoEntityTrace.getInstance(), NoFriendHurt.getInstance(), Velocity.getInstance(), CritUtils.getInstance(), BoatCrits.getInstance(), BoatFly.getInstance(), Sprint.getInstance(), Strafe.getInstance(), MoveFix.getInstance(), FastStairs.getInstance(), NoJumpDelay.getInstance(), NoPush.getInstance(), NoWeb.getInstance(), DogFly.getInstance(), ElytraFly.getInstance(), ElytraBooster.getInstance(), ElytraRecast.getInstance(), ElytraMotion.getInstance(), ElytraTarget.getInstance(), AirStuck.getInstance(), ClickTP.getInstance(), NoSlow.getInstance(), InventoryMove.getInstance(), AntiTrap.getInstance(), AutoArmadillo.getInstance(), AutoDripstone.getInstance(), PacketMine.getInstance(), AutoFarm.getInstance(), ChatHelper.getInstance(), DiscordRPC.getInstance(), HPFixer.getInstance(), NameProtect.getInstance(), NoInteract.getInstance(), NoServerDesync.getInstance(), NoServerPack.getInstance(), NoSlotChange.getInstance(), NoSignGUI.getInstance(), FakePlayer.getInstance(), Cleaner.getInstance(), Sounds.getInstance(), AutoTool.getInstance(), FakeLag.getInstance(), FastUse.getInstance(), FastPlace.getInstance(), FreeCamera.getInstance(), ThirdPerson.getInstance(), NemosHelper.getInstance(), ClickPearl.getInstance(), ElytraHelper.getInstance(), ItemScroller.getInstance(), LockSlot.getInstance());
>>>>>>> 7f3cdf780f279600e2c2deb24473ab1de9e1e8cc
        this.register(ItemReplacer.getInstance());
        this.modules.sort((a, b) -> a.getName().compareToIgnoreCase(b.getName()));
    }

    @Compile
    public void register(Module... modules) {
        for (Module module : modules) {
            if (!this.modules.contains(module)) {
                this.modules.add(module);
            }
        }
    }

    public List<Module> getModules() {
        return this.modules;
    }

    @Compile
    public static ModuleManager getInstance() {
        return INSTANCE;
    }
}
