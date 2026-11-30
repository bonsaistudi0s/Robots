package dev.xylonity.bonsai.robots.common.entity.ability.tall;

import dev.xylonity.bonsai.robots.common.entity.AbstractMechEntity;
import dev.xylonity.bonsai.robots.common.entity.ability.AbilityAnimationPhase;
import dev.xylonity.bonsai.robots.common.entity.ability.MechAbility;
import dev.xylonity.bonsai.robots.common.entity.camera.MechAim;
import dev.xylonity.bonsai.robots.common.entity.projectile.TallLaserProjectileEntity;
import dev.xylonity.bonsai.robots.network.packets.MechCameraKickS2CPacket;
import dev.xylonity.bonsai.robots.registry.RobotsAbilities;
import dev.xylonity.bonsai.robots.registry.RobotsSounds;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/// TODO: refactor and delete the map
public class TallLaserAbility implements MechAbility {

    // Game time each mech raised its guns at
    private final Map<AbstractMechEntity, Long> raisedAt = new WeakHashMap<>();

    @Override
    public int cooldownTicks() {
        return 0;
    }

    @Override
    public boolean isHeld() {
        return true;
    }

    @Override
    public void onActivate(AbstractMechEntity mech, Player pilot) {
        this.raisedAt.put(mech, mech.level().getGameTime());
    }

    @Override
    public void onTick(AbstractMechEntity mech, @Nullable Player player, int ticksActive) {
        final long now = mech.level().getGameTime();
        final long firingTicks = now - this.raisedAt.computeIfAbsent(mech, ignored -> now - ticksActive) - 5;
        if (firingTicks < 0) {
            return;
        }

        if (firingTicks == 0) {
            mech.playAbilityAnimation(RobotsAbilities.TALL_LASER, AbilityAnimationPhase.FIRE);
        }

        final long loopTick = firingTicks % 5;
        if (player != null && (loopTick == 1 || loopTick == 3)) {
            fire(mech, player);
        }

    }

    @Override
    public void onEnd(AbstractMechEntity mech, @Nullable Player player, boolean interrupted) {
        this.raisedAt.remove(mech);
    }

    private static void fire(AbstractMechEntity mech, Player pilot) {
        final List<Vec3> cannons = mech.getAbilityLaunchPositions(RobotsAbilities.TALL_LASER);
        final Vec3 look = pilot.getLookAngle().normalize();

        final Vec3 origin = MechAim.origin(mech, pilot);
        final Vec3 hit = MechAim.target(mech, pilot, 128d);
        final Vec3 target = hit.distanceToSqr(origin) < (128d - 0.01D) * (128d - 0.01D) ? hit : origin.add(look.scale(32d));
        final double along = Math.max(target.subtract(origin).dot(look), 6.0D);
        for (final Vec3 cannon : cannons) {
            final Vec3 straight = MechAim.shotDirection(cannon, origin, look, pilot.getYRot(), along, AbstractMechEntity.MAX_TORSO_PITCH);
            final Vec3 lofted = MechAim.compensateDrop(straight, cannon.distanceTo(target), 3f, TallLaserProjectileEntity.GRAVITY, TallLaserProjectileEntity.DRAG);
            final Vec3 direction = MechAim.clampPitch(lofted, pilot.getYRot(), AbstractMechEntity.MAX_TORSO_PITCH);
            final TallLaserProjectileEntity laser = new TallLaserProjectileEntity(mech.level(), mech);

            laser.setPos(cannon);
            laser.shoot(direction.x, direction.y, direction.z, 3f, 0.0F);

            mech.level().addFreshEntity(laser);
        }

        mech.playSound(mech.isElectricMode() ? RobotsSounds.ZAP.get() : RobotsSounds.LASER.get(), 0.8F, 1.1F + mech.getRandom().nextFloat() * 0.2F);

        MechCameraKickS2CPacket.send(pilot, 0.08F);
    }

}