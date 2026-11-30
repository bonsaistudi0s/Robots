package dev.xylonity.bonsai.robots.network;

import dev.xylonity.bonsai.robots.Robots;
import dev.xylonity.bonsai.robots.network.packets.AbilityCooldownS2CPacket;
import dev.xylonity.bonsai.robots.network.packets.GroundSlamS2CPacket;
import dev.xylonity.bonsai.robots.network.packets.HoldAbilityC2SPacket;
import dev.xylonity.bonsai.robots.network.packets.LaserImpactS2CPacket;
import dev.xylonity.bonsai.robots.network.packets.MechAimOffsetC2SPacket;
import dev.xylonity.bonsai.robots.network.packets.MechCameraKickS2CPacket;
import dev.xylonity.bonsai.robots.network.packets.MechSprintC2SPacket;
import dev.xylonity.bonsai.robots.network.packets.MechTorsoYawC2SPacket;
import dev.xylonity.bonsai.robots.network.packets.SelectAbilityC2SPacket;
import dev.xylonity.bonsai.robots.network.packets.StartAimingC2SPacket;
import dev.xylonity.bonsai.robots.network.packets.UseAbilityC2SPacket;

public final class RobotsNetwork {

    public static void register() {
        Robots.NETWORK.register(UseAbilityC2SPacket.TYPE);
        Robots.NETWORK.register(HoldAbilityC2SPacket.TYPE);
        Robots.NETWORK.register(SelectAbilityC2SPacket.TYPE);
        Robots.NETWORK.register(StartAimingC2SPacket.TYPE);
        Robots.NETWORK.register(MechSprintC2SPacket.TYPE);
        Robots.NETWORK.register(MechAimOffsetC2SPacket.TYPE);
        Robots.NETWORK.register(MechTorsoYawC2SPacket.TYPE);
        Robots.NETWORK.register(AbilityCooldownS2CPacket.TYPE);
        Robots.NETWORK.register(LaserImpactS2CPacket.TYPE);
        Robots.NETWORK.register(MechCameraKickS2CPacket.TYPE);
        Robots.NETWORK.register(GroundSlamS2CPacket.TYPE);
    }

}
