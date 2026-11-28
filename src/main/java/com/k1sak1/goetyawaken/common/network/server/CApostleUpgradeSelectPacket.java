package com.k1sak1.goetyawaken.common.network.server;

import com.k1sak1.goetyawaken.common.events.ApostleUpgradeEvents;
import com.k1sak1.goetyawaken.common.upgrades.ApostleServantConverter;
import com.k1sak1.goetyawaken.common.upgrades.ApostleUpgradeData;
import com.k1sak1.goetyawaken.common.upgrades.ApostleUpgradeManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class CApostleUpgradeSelectPacket {
    private static final int MAX_TITLE_NUMBER = 11;

    private final int entityId;
    private final int titleNumber;

    public CApostleUpgradeSelectPacket(int entityId, int titleNumber) {
        this.entityId = entityId;
        this.titleNumber = titleNumber;
    }

    public static void encode(CApostleUpgradeSelectPacket message, FriendlyByteBuf buffer) {
        buffer.writeInt(message.entityId);
        buffer.writeInt(message.titleNumber);
    }

    public static CApostleUpgradeSelectPacket decode(FriendlyByteBuf buffer) {
        return new CApostleUpgradeSelectPacket(buffer.readInt(), buffer.readInt());
    }

    public static void handle(CApostleUpgradeSelectPacket message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) {
                return;
            }
            Entity entity = player.level().getEntity(message.entityId);
            if (!(entity instanceof LivingEntity livingEntity)) {
                return;
            }
            if (livingEntity.distanceToSqr(player) > 4096.0) {
                return;
            }
            if (!ApostleUpgradeManager.isMarkedForUpgrade(livingEntity)) {
                return;
            }
            ApostleUpgradeData data = ApostleUpgradeManager.getUpgradeData(livingEntity);
            if (data.getMarkedBy() == null || !data.getMarkedBy().equals(player.getUUID())) {
                return;
            }
            if (message.titleNumber < 0 || message.titleNumber > MAX_TITLE_NUMBER) {
                return;
            }
            if (!ApostleUpgradeEvents.isTitleConditionMet(livingEntity, message.titleNumber)) {
                player.displayClientMessage(
                        Component.translatable("message.goetyawaken.apostle.promotion_failed"), true);
                return;
            }
            ApostleServantConverter.convertToApostle(livingEntity, message.titleNumber);
            ApostleUpgradeManager.clearUpgradeData(livingEntity);
        });
        context.setPacketHandled(true);
    }
}
