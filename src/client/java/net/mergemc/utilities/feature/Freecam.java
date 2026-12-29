package net.mergemc.utilities.feature;

import net.mergemc.utilities.config.ConfigManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class Freecam {
    private static final int CAMERA_ENTITY_ID = Integer.MAX_VALUE - 17;
    private static ArmorStand camera;
    private static Vec3 playerAnchor;
    private static Vec3 cameraVelocity = Vec3.ZERO;
    private static float playerYawAnchor;
    private static float playerPitchAnchor;
    private static boolean active;

    private Freecam() {
    }

    public static boolean isActive() {
        return active;
    }

    public static void toggle(Minecraft client) {
        if (!ConfigManager.config().enabled || !ConfigManager.config().freecamEnabled) {
            return;
        }
        if (active) {
            disable(client);
        } else {
            enable(client);
        }
    }

    public static void enable(Minecraft client) {
        LocalPlayer player = client.player;
        ClientLevel level = client.level;
        if (active || player == null || level == null || !ConfigManager.config().freecamEnabled) {
            return;
        }
        playerAnchor = player.position();
        camera = new ArmorStand(EntityType.ARMOR_STAND, level);
        camera.setPos(player.getX(), player.getY(), player.getZ());
        camera.setYRot(player.getYRot());
        camera.setXRot(player.getXRot());
        camera.setNoGravity(true);
        camera.setInvisible(true);
        playerYawAnchor = player.getYRot();
        playerPitchAnchor = player.getXRot();
        camera.setId(CAMERA_ENTITY_ID);
        level.addEntity(camera);
        client.setCameraEntity(camera);
        cameraVelocity = Vec3.ZERO;
        active = true;
    }

    public static void disable(Minecraft client) {
        if (!active) {
            return;
        }
        active = false;
        if (client.player != null && playerAnchor != null) {
            client.player.setPos(playerAnchor);
            client.player.setYRot(playerYawAnchor);
            client.player.setXRot(playerPitchAnchor);
            client.player.setDeltaMovement(Vec3.ZERO);
        }
        if (client.level != null && camera != null) {
            client.level.removeEntity(CAMERA_ENTITY_ID, Entity.RemovalReason.DISCARDED);
        }
        if (client.player != null) {
            client.setCameraEntity(client.player);
        }
        camera = null;
        playerAnchor = null;
        cameraVelocity = Vec3.ZERO;
        playerYawAnchor = 0.0F;
        playerPitchAnchor = 0.0F;
    }

    public static void tick(Minecraft client) {
        if (!active) {
            return;
        }
        LocalPlayer player = client.player;
        if (player == null || client.level == null || camera == null || client.getCameraEntity() != camera) {
            disable(client);
            return;
        }

        player.setPos(playerAnchor);
        player.setDeltaMovement(Vec3.ZERO);
        float yawDelta = Mth.wrapDegrees(player.getYRot() - playerYawAnchor);
        float pitchDelta = player.getXRot() - playerPitchAnchor;
        if (yawDelta != 0.0F || pitchDelta != 0.0F) {
            camera.setYRot(camera.getYRot() + yawDelta);
            camera.setXRot(Mth.clamp(camera.getXRot() + pitchDelta, -90.0F, 90.0F));
        }
        player.setYRot(playerYawAnchor);
        player.setXRot(playerPitchAnchor);

        float forward = (client.options.keyUp.isDown() ? 1.0F : 0.0F)
                - (client.options.keyDown.isDown() ? 1.0F : 0.0F);
        float strafe = (client.options.keyRight.isDown() ? 1.0F : 0.0F)
                - (client.options.keyLeft.isDown() ? 1.0F : 0.0F);
        float vertical = (client.options.keyJump.isDown() ? 1.0F : 0.0F)
                - (client.options.keyShift.isDown() ? 1.0F : 0.0F);

        double yaw = Math.toRadians(camera.getYRot());
        double forwardX = -Math.sin(yaw);
        double forwardZ = Math.cos(yaw);
        double rightX = Math.cos(yaw);
        double rightZ = Math.sin(yaw);
        Vec3 input = new Vec3(forwardX * forward + rightX * strafe, vertical,
                forwardZ * forward + rightZ * strafe);
        if (input.lengthSqr() > 1.0D) {
            input = input.normalize();
        }

        double speed = ConfigManager.config().freecamSpeed;
        Vec3 targetVelocity = input.scale(speed);
        if (ConfigManager.config().smoothFreecam) {
            cameraVelocity = cameraVelocity.scale(0.65D).add(targetVelocity.scale(0.35D));
        } else {
            cameraVelocity = targetVelocity;
        }
        camera.setPos(camera.position().add(cameraVelocity));
        camera.setDeltaMovement(Vec3.ZERO);
    }
}
