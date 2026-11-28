package com.k1sak1.goetyawaken.common.network.server;

import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SProjectileMotionSyncPacket {

    private final int entityId;
    private final double motionX;
    private final double motionY;
    private final double motionZ;

    public SProjectileMotionSyncPacket(int entityId, Vec3 motion) {
        this.entityId = entityId;
        this.motionX = motion.x;
        this.motionY = motion.y;
        this.motionZ = motion.z;
    }

    public static void encode(SProjectileMotionSyncPacket packet, FriendlyByteBuf buffer) {
        buffer.writeInt(packet.entityId);
        buffer.writeDouble(packet.motionX);
        buffer.writeDouble(packet.motionY);
        buffer.writeDouble(packet.motionZ);
    }

    public static SProjectileMotionSyncPacket decode(FriendlyByteBuf buffer) {
        int entityId = buffer.readInt();
        double x = buffer.readDouble();
        double y = buffer.readDouble();
        double z = buffer.readDouble();
        return new SProjectileMotionSyncPacket(entityId, new Vec3(x, y, z));
    }

    public static void handle(SProjectileMotionSyncPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        if (context.getDirection().getReceptionSide() == LogicalSide.CLIENT) {
            context.enqueueWork(() -> {
                Minecraft minecraft = Minecraft.getInstance();
                if (minecraft.level != null) {
                    Entity entity = minecraft.level.getEntity(packet.entityId);
                    if (entity != null) {
                        entity.setDeltaMovement(packet.motionX, packet.motionY, packet.motionZ);
                    }
                }
            });
        }
        context.setPacketHandled(true);
    }
}
