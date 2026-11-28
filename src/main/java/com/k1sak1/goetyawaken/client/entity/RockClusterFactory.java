package com.k1sak1.goetyawaken.client.entity;

import com.k1sak1.goetyawaken.common.entities.ModEntityType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.PlayMessages;

public class RockClusterFactory {

    @SuppressWarnings("unchecked")
    public static ClientRockClusterEntity make(PlayMessages.SpawnEntity packet, Level level) {
        EntityType<ClientRockClusterEntity> type = (EntityType<ClientRockClusterEntity>) (EntityType<?>) ModEntityType.ROCK_CLUSTER
                .get();
        return new ClientRockClusterEntity(type, level);
    }
}
