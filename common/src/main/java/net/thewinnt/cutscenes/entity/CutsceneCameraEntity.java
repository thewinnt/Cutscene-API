package net.thewinnt.cutscenes.entity;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.mojang.authlib.GameProfile;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.*;
import net.minecraft.client.multiplayer.chat.ChatAbilities;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.ItemActivation;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.ServerLinks;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.Vec3;
import net.thewinnt.cutscenes.CutsceneInstance;
import net.thewinnt.cutscenes.transition.Transition;

public class CutsceneCameraEntity extends LocalPlayer {
    private static final Minecraft MINECRAFT = Minecraft.getInstance();

    private final CutsceneInstance cutscene;
    private final Vec3 startPos;
    private final Vec3 pathRot;
    private final float pathYaw;
    private final float pathPitch;
    private final float pathRoll;
    private final ClientLevel clientLevel;

    private static ClientPacketListener createListener() {
        return new ClientPacketListener(
            MINECRAFT,
            MINECRAFT.getConnection().getConnection(),
            new CommonListenerCookie(
                new LevelLoadTracker(),
                new GameProfile(UUID.randomUUID(), "CutsceneAPI$Camera"),
                MINECRAFT.getTelemetryManager().createWorldSessionManager(false, Duration.ZERO, "cutscene-api$fakedata", UUID.randomUUID()),
                MINECRAFT.getConnection().registryAccess(),
                FeatureFlagSet.of(),
                "CutsceneAPI",
                new ServerData("CutsceneAPI", "127.0.0.1", ServerData.Type.OTHER),
                null,
                Map.of(),
                null,
                Map.of(),
                new ServerLinks(List.of()),
                Map.of(),
                true
            )
        ) {
            public void send(Packet<?> pPacket) {}
        };
    }

    public CutsceneCameraEntity(int id, CutsceneInstance cutscene, Vec3 startPos, float camStartYaw, float camStartPitch, float pathYaw, float pathPitch, float pathRoll) {
        super(MINECRAFT, MINECRAFT.level, createListener(), MINECRAFT.player.getStats(), MINECRAFT.player.getRecipeBook(), Input.EMPTY, false, ChatAbilities.NO_RESTRICTIONS, new ItemActivation());
        this.setId(id);
        this.clientLevel = MINECRAFT.level;
        super.setPose(Pose.SWIMMING);
        LocalPlayer mcplayer = MINECRAFT.player;
        this.cutscene = cutscene;
        Vec3 startReal = cutscene.cutscene.getPathPoint(0, MINECRAFT.level, startPos);
        if (startReal != null) {
            this.snapTo(startReal.x, startReal.y, startReal.z, mcplayer.getYRot(), mcplayer.getXRot());
        }
        this.xBob = getXRot();
        this.yBob = getYRot();
        this.xBobO = xBob;
        this.yBobO = yBob;
        this.getAbilities().flying = true;
        this.input = new ClientInput();
        this.startPos = startPos;
        this.noPhysics = true;
        this.pathYaw = (float)Math.toRadians(pathYaw);
        this.pathPitch = (float)Math.toRadians(pathPitch);
        this.pathRoll = (float)Math.toRadians(pathRoll);
        this.pathRot = new Vec3(this.pathRoll, this.pathYaw, this.pathPitch);
        
    }

    public void spawn() {
        clientLevel.addEntity(this);
    }

    public void despawn() {
        if (clientLevel.getEntity(getId()) != null) {
            clientLevel.removeEntity(getId(), RemovalReason.DISCARDED);
        }
    }

    @Override
    protected void checkFallDamage(double pY, boolean pOnGround, BlockState pState, BlockPos pPos) {}

    @Override
    public MobEffectInstance getEffect(Holder<MobEffect> pEffect) {
        return MINECRAFT.player.getEffect(pEffect);
    }

    @Override
    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE_ENTITY;
    }

    @Override
    public boolean canCollideWith(Entity pEntity) {
        return false;
    }

    @Override
    public void setPose(Pose pPose) {
        super.setPose(Pose.SWIMMING);
    }

    @Override
    protected boolean updateIsUnderwater() {
        this.wasUnderwater = this.isEyeInFluid(FluidTags.WATER);
        return this.wasUnderwater;
    }

    @Override
    protected void doWaterSplashEffect() {}

    @Override
    public void aiStep() {
        super.aiStep();
        getAbilities().flying = true;
        setOnGround(false);
    }

    public Vec3 getProperPosition(float partialTick) {
        Vec3 output = doGetPosition(partialTick);
        this.setPosRaw(output.x, output.y, output.z);
        BlockPos pos = BlockPos.containing(output.x, output.y, output.z);
        Level level = level();
        minecraft.smartCull = !level.getBlockState(pos).isSolidRender();
        return output;
    }

    private Vec3 doGetPosition(float partialTick) {
        if (cutscene.isTimeForStart()) {
            Transition transition = cutscene.cutscene.startTransition;
            double progress = cutscene.getTime() / transition.getLength();
            return transition.getPos(progress, clientLevel, startPos, pathRot, minecraft.player.getEyePosition(partialTick), cutscene.cutscene);
        } else if (cutscene.isTimeForEnd()) {
            Transition transition = cutscene.cutscene.endTransition;
            double progress = cutscene.getEndProress();
            return transition.getPos(progress, clientLevel, startPos, pathRot, minecraft.player.getEyePosition(partialTick), cutscene.cutscene);
        }
        if (!cutscene.cutscene.blockMovement) return minecraft.player.getPosition(partialTick);
        if (cutscene.cutscene.path == null) return startPos;

        double progress = (cutscene.getTime() - cutscene.cutscene.startTransition.getOffCutsceneTime()) / cutscene.cutscene.length.length();
        Vec3 position = cutscene.cutscene.getPathPoint(progress, clientLevel, startPos);
        return position.yRot(pathYaw).zRot(pathPitch).xRot(pathRoll).add(startPos);
    }

    @Override
    public boolean isSpectator() {
        return true;
    }

    public Vec3 getPlayerCamRot() {
        return new Vec3(minecraft.player.getYRot(), minecraft.player.getXRot(), 0);
    }

    @Override
    public double getEyeY() {
        return getY();
    }

    @Override
    public boolean hasEffect(Holder<MobEffect> pEffect) {
        return minecraft.player.hasEffect(pEffect);
    }

    @Override
    public boolean shouldRender(double x, double y, double z) {
        return false;
    }
}
