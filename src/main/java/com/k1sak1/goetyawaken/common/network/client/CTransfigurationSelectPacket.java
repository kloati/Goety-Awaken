package com.k1sak1.goetyawaken.common.network.client;

import com.k1sak1.goetyawaken.common.items.magic.TransfigurationFocus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class CTransfigurationSelectPacket {

    private final int entityId;

    public CTransfigurationSelectPacket(int entityId) {
        this.entityId = entityId;
    }

    public static void encode(CTransfigurationSelectPacket packet, FriendlyByteBuf buffer) {
        buffer.writeInt(packet.entityId);
    }

    public static CTransfigurationSelectPacket decode(FriendlyByteBuf buffer) {
        return new CTransfigurationSelectPacket(buffer.readInt());
    }

    public static void handle(CTransfigurationSelectPacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player == null) {
                return;
            }
            Entity entity = player.level().getEntity(packet.entityId);
            if (!(entity instanceof LivingEntity target)) {
                return;
            }
            ItemStack focus = TransfigurationFocus.getSelectionStack(player);
            if (!(focus.getItem() instanceof TransfigurationFocus)) {
                return;
            }
            if (!TransfigurationFocus.canSelect(player, target)) {
                return;
            }
            int range = TransfigurationFocus.getSelectionRange(player);
            double limit = (double) range + 2.0D;
            if (target.getBoundingBox().distanceToSqr(player.getEyePosition(1.0F)) > limit * limit) {
                return;
            }
            if (!player.hasLineOfSight(target)) {
                return;
            }
            TransfigurationFocus.toggleTarget(focus, player, target);
        });
        ctx.get().setPacketHandled(true);
    }
}
