package com.k1sak1.goetyawaken.common.network.server;

import com.k1sak1.goetyawaken.common.mobenchant.MobEnchantCapability;
import com.k1sak1.goetyawaken.common.mobenchant.MobEnchantEventHandler;
import com.k1sak1.goetyawaken.common.mobenchant.MobEnchantType;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SEnchantLinkPacket {

    private final int targetId;
    private final String typeName;
    private final int enchanterId;
    private final long startTick;

    public SEnchantLinkPacket(int targetId, String typeName, int enchanterId, long startTick) {
        this.targetId = targetId;
        this.typeName = typeName;
        this.enchanterId = enchanterId;
        this.startTick = startTick;
    }

    public static void encode(SEnchantLinkPacket packet, FriendlyByteBuf buffer) {
        buffer.writeInt(packet.targetId);
        buffer.writeUtf(packet.typeName);
        buffer.writeInt(packet.enchanterId);
        buffer.writeLong(packet.startTick);
    }

    public static SEnchantLinkPacket decode(FriendlyByteBuf buffer) {
        return new SEnchantLinkPacket(buffer.readInt(), buffer.readUtf(), buffer.readInt(), buffer.readLong());
    }

    public static void handle(SEnchantLinkPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        if (context.getDirection().getReceptionSide() == LogicalSide.CLIENT) {
            context.enqueueWork(() -> {
                Minecraft minecraft = Minecraft.getInstance();
                if (minecraft.level != null) {
                    Entity entity = minecraft.level.getEntity(packet.targetId);
                    if (entity instanceof LivingEntity living) {
                        MobEnchantType type = MobEnchantType.byName(packet.typeName);
                        if (packet.enchanterId == -1) {
                            MobEnchantCapability cap = MobEnchantEventHandler.getCapability(living);
                            if (cap != null) {
                                if (type == null) {
                                    cap.clearAllEnchantLinks();
                                } else {
                                    cap.clearEnchantLink(type);
                                }
                            }
                        } else if (type != null) {
                            MobEnchantCapability cap = MobEnchantEventHandler.getOrCreateCapability(living);
                            if (cap != null) {
                                cap.setEnchantLink(type, packet.enchanterId, packet.startTick);
                            }
                        }
                    }
                }
            });
        }
        context.setPacketHandled(true);
    }
}
