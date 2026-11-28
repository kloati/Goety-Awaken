package com.k1sak1.goetyawaken.common.mobenchant;

import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.api.IAncientGlint;
import com.k1sak1.goetyawaken.common.network.server.SEnchantLinkPacket;
import com.k1sak1.goetyawaken.common.network.server.SMobEnchantSyncPacket;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraftforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class MobEnchantCapability implements IMobEnchantable {

    private static final int TYPE_COUNT = MobEnchantType.values().length;

    private final LivingEntity entity;
    private final int[] levels = new int[TYPE_COUNT];
    private Auxiliary auxiliary;
    private UUID enchanterUUID;
    private float fastAttackAccumulator;
    private int regenerationTickAccumulator;

    public MobEnchantCapability(LivingEntity entity) {
        this.entity = entity;
    }

    private static final class Auxiliary {
        final Map<MobEnchantType, Integer> temporaryTicks = new EnumMap<>(MobEnchantType.class);
        final Map<MobEnchantType, Integer> temporaryLevels = new EnumMap<>(MobEnchantType.class);
        final Map<MobEnchantType, UUID> temporaryEnchanters = new EnumMap<>(MobEnchantType.class);
        final Map<MobEnchantType, Integer> temporaryRefreshTicks = new EnumMap<>(MobEnchantType.class);
        final Map<MobEnchantType, Integer> enchantOwnerEntityIds = new EnumMap<>(MobEnchantType.class);
        final Map<MobEnchantType, Long> enchantLinkStartTicks = new EnumMap<>(MobEnchantType.class);
    }

    private Auxiliary auxiliary() {
        if (auxiliary == null) {
            auxiliary = new Auxiliary();
        }
        return auxiliary;
    }

    @Override
    public MobEnchantCapability getMobEnchantCapabilityInstance() {
        return this;
    }

    @Override
    public MobEnchantCapability getOrCreateMobEnchantCapability() {
        return this;
    }

    @Override
    public int getMobEnchantLevel(MobEnchantType enchantType) {
        return levels[enchantType.ordinal()];
    }

    @Override
    public void setMobEnchantLevel(MobEnchantType enchantType, int level) {
        int clampedLevel = Math.max(0, Math.min(level, enchantType.getMaxLevel()));
        int index = enchantType.ordinal();
        if (levels[index] == clampedLevel) {
            return;
        }
        levels[index] = clampedLevel;

        if (enchantType == MobEnchantType.RESURRECTION_AURA) {
            MobEnchantResurrectionManager.onAuraLevelChanged(entity, clampedLevel > 0);
        }

        if (clampedLevel == 0 && auxiliary != null) {
            auxiliary.temporaryTicks.remove(enchantType);
            auxiliary.temporaryLevels.remove(enchantType);
            auxiliary.temporaryEnchanters.remove(enchantType);
            auxiliary.temporaryRefreshTicks.remove(enchantType);
            this.clearEnchanterLinkIfEmpty();
        }

        if (enchantType == MobEnchantType.FAST_ATTACK && clampedLevel == 0) {
            fastAttackAccumulator = 0.0F;
        }

        if (enchantType == MobEnchantType.REGENERATION && clampedLevel == 0) {
            regenerationTickAccumulator = 0;
        }

        if (clampedLevel > 0) {
            applyEnchantmentEffect(enchantType, clampedLevel);
        } else {
            removeEnchantmentEffect(enchantType);
        }

        updateGlint();

        if (!entity.level().isClientSide) {
            SMobEnchantSyncPacket packet = new SMobEnchantSyncPacket(entity.getId(), enchantType, clampedLevel);
            GoetyAwaken.network.channel.send(
                    PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> entity), packet);
        }
        if (enchantType == MobEnchantType.HUGE) {
            entity.refreshDimensions();
        }
    }

    @Override
    public Map<MobEnchantType, Integer> getMobEnchants() {
        Map<MobEnchantType, Integer> result = new EnumMap<>(MobEnchantType.class);
        for (MobEnchantType type : MobEnchantType.values()) {
            int level = levels[type.ordinal()];
            if (level > 0) {
                result.put(type, level);
            }
        }
        return result;
    }

    @Override
    public void setMobEnchants(Map<MobEnchantType, Integer> enchants) {
        for (MobEnchantType type : MobEnchantType.values()) {
            setMobEnchantLevel(type, 0);
        }
        if (enchants == null) {
            return;
        }
        for (Map.Entry<MobEnchantType, Integer> entry : enchants.entrySet()) {
            setMobEnchantLevel(entry.getKey(), entry.getValue());
        }
    }

    private void applyEnchantmentEffect(MobEnchantType type, int level) {
        if (!type.hasAttributeModifiers()) {
            return;
        }

        MobEnchantType.AttributeModifierInfo[] modifiers = type.getAttributeModifiers();
        for (MobEnchantType.AttributeModifierInfo modifierInfo : modifiers) {
            var attribute = entity.getAttribute(modifierInfo.getAttribute());
            if (attribute != null) {
                attribute.removeModifier(modifierInfo.getUuid());
                attribute.addPermanentModifier(
                        new AttributeModifier(
                                modifierInfo.getUuid(),
                                type.getName(),
                                modifierInfo.getAmountForLevel(level),
                                modifierInfo.getOperation()));
                if (modifierInfo.shouldHealEntity() && modifierInfo
                        .getAttribute() == net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH) {
                    entity.heal((float) entity
                            .getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH));
                }
            }
        }
    }

    private void removeEnchantmentEffect(MobEnchantType type) {
        if (!type.hasAttributeModifiers()) {
            return;
        }

        MobEnchantType.AttributeModifierInfo[] modifiers = type.getAttributeModifiers();
        for (MobEnchantType.AttributeModifierInfo modifierInfo : modifiers) {
            var attribute = entity.getAttribute(modifierInfo.getAttribute());
            if (attribute != null) {
                attribute.removeModifier(modifierInfo.getUuid());
            }
        }
    }

    private void updateGlint() {
        if (entity instanceof IAncientGlint glint) {
            if (hasMobEnchantment()) {
                if (!glint.hasAncientGlint()) {
                    glint.setAncientGlint(true);
                    glint.setGlintTextureType("enchant");
                }
            } else if (glint.hasAncientGlint() && "enchant".equals(glint.getGlintTextureType())) {
                glint.setAncientGlint(false);
            }
        }
    }

    public float getProtectionPercentage() {
        int level = getMobEnchantLevel(MobEnchantType.PROTECTION);
        return Math.min(level * 0.04f, 0.80f);
    }

    public float getThornPercentage() {
        int level = getMobEnchantLevel(MobEnchantType.THORN);
        return level * 0.10f;
    }

    public boolean hasMobEnchantment() {
        for (int level : levels) {
            if (level > 0) {
                return true;
            }
        }
        return false;
    }

    public int getMobEnchantCount() {
        int count = 0;
        for (int level : levels) {
            if (level > 0) {
                count++;
            }
        }
        return count;
    }

    public void setMobEnchantLevelClientOnly(MobEnchantType enchantType, int level) {
        levels[enchantType.ordinal()] = Math.max(0, Math.min(level, enchantType.getMaxLevel()));
    }

    public float getFastAttackAccumulator() {
        return fastAttackAccumulator;
    }

    public void setFastAttackAccumulator(float fastAttackAccumulator) {
        this.fastAttackAccumulator = fastAttackAccumulator;
    }

    public int getRegenerationTickAccumulator() {
        return regenerationTickAccumulator;
    }

    public void setRegenerationTickAccumulator(int regenerationTickAccumulator) {
        this.regenerationTickAccumulator = regenerationTickAccumulator;
    }

    public void setTemporaryTicks(MobEnchantType enchantType, int ticks, UUID enchanter) {
        int level = levels[enchantType.ordinal()];
        if (level > 0 && ticks > 0) {
            Auxiliary aux = auxiliary();
            aux.temporaryTicks.put(enchantType, ticks);
            aux.temporaryLevels.put(enchantType, level);
            if (!aux.temporaryEnchanters.containsKey(enchantType)) {
                aux.temporaryEnchanters.put(enchantType, enchanter);
                aux.enchantLinkStartTicks.put(enchantType, entity.level().getGameTime());
            }
            aux.temporaryRefreshTicks.put(enchantType, ticks);
        }
    }

    public int getTemporaryTicks(MobEnchantType enchantType) {
        return auxiliary == null ? 0 : auxiliary.temporaryTicks.getOrDefault(enchantType, 0);
    }

    public UUID getTemporaryEnchanter(MobEnchantType enchantType) {
        return auxiliary == null ? null : auxiliary.temporaryEnchanters.get(enchantType);
    }

    public void setEnchanterUUID(UUID uuid) {
        this.enchanterUUID = uuid;
    }

    public UUID getEnchanterUUID() {
        return this.enchanterUUID;
    }

    public boolean hasTemporaryEnchants() {
        return auxiliary != null && !auxiliary.temporaryTicks.isEmpty();
    }

    public boolean hasEnchantLinks() {
        return auxiliary != null && !auxiliary.enchantOwnerEntityIds.isEmpty();
    }

    public void setEnchantLink(MobEnchantType type, int ownerEntityId, long startTick) {
        Auxiliary aux = auxiliary();
        aux.enchantOwnerEntityIds.put(type, ownerEntityId);
        aux.enchantLinkStartTicks.put(type, startTick);
    }

    public void clearEnchantLink(MobEnchantType type) {
        if (auxiliary == null) {
            return;
        }
        auxiliary.enchantOwnerEntityIds.remove(type);
        auxiliary.enchantLinkStartTicks.remove(type);
    }

    public void clearAllEnchantLinks() {
        if (auxiliary == null) {
            return;
        }
        auxiliary.enchantOwnerEntityIds.clear();
        auxiliary.enchantLinkStartTicks.clear();
    }

    public int getEnchantOwnerEntityId(MobEnchantType type) {
        return auxiliary == null ? -1 : auxiliary.enchantOwnerEntityIds.getOrDefault(type, -1);
    }

    public long getEnchantLinkStartTick(MobEnchantType type) {
        return auxiliary == null ? 0L : auxiliary.enchantLinkStartTicks.getOrDefault(type, 0L);
    }

    public void tickTemporaryEnchants() {
        if (auxiliary == null || auxiliary.temporaryTicks.isEmpty()) {
            return;
        }
        Auxiliary aux = auxiliary;
        if (!entity.level().isClientSide) {
            this.maintainTemporaryEnchants();
            this.syncEnchantLinks();
        }
        List<MobEnchantType> expired = new ArrayList<>();
        for (Map.Entry<MobEnchantType, Integer> entry : aux.temporaryTicks.entrySet()) {
            int ticks = entry.getValue() - 1;
            if (ticks <= 0) {
                expired.add(entry.getKey());
                MobEnchantType type = entry.getKey();
                int tempLevel = aux.temporaryLevels.getOrDefault(type, -1);
                if (tempLevel == -1 || levels[type.ordinal()] == tempLevel) {
                    this.setMobEnchantLevel(type, 0);
                }
            } else {
                entry.setValue(ticks);
            }
        }
        for (MobEnchantType type : expired) {
            aux.temporaryTicks.remove(type);
            aux.temporaryLevels.remove(type);
            aux.temporaryEnchanters.remove(type);
            aux.temporaryRefreshTicks.remove(type);
            if (!entity.level().isClientSide) {
                GoetyAwaken.network.sentToTrackingEntityAndPlayer(entity,
                        new SEnchantLinkPacket(entity.getId(), type.getName(), -1, 0));
            }
        }
        this.clearEnchanterLinkIfEmpty();
    }

    private void syncEnchantLinks() {
        if (auxiliary == null || !(entity.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        Auxiliary aux = auxiliary;
        for (Map.Entry<MobEnchantType, UUID> entry : aux.temporaryEnchanters.entrySet()) {
            MobEnchantType type = entry.getKey();
            UUID uuid = entry.getValue();
            if (uuid == null || aux.temporaryTicks.getOrDefault(type, 0) <= 0) {
                continue;
            }
            Entity enchanter = serverLevel.getEntity(uuid);
            if (enchanter instanceof LivingEntity enchanterLiving && enchanterLiving.isAlive()
                    && entity.distanceToSqr(enchanterLiving) <= 32.0D * 32.0D) {
                int currentId = enchanter.getId();
                if (aux.enchantOwnerEntityIds.getOrDefault(type, -1) != currentId) {
                    aux.enchantOwnerEntityIds.put(type, currentId);
                    long startTick = aux.enchantLinkStartTicks.getOrDefault(type, entity.level().getGameTime());
                    GoetyAwaken.network.sentToTrackingEntityAndPlayer(entity,
                            new SEnchantLinkPacket(entity.getId(), type.getName(), currentId, startTick));
                }
            }
        }
    }

    private void maintainTemporaryEnchants() {
        if (auxiliary == null || !(entity.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        Auxiliary aux = auxiliary;
        for (Map.Entry<MobEnchantType, UUID> entry : aux.temporaryEnchanters.entrySet()) {
            MobEnchantType type = entry.getKey();
            UUID enchanterId = entry.getValue();
            if (enchanterId == null) {
                continue;
            }
            Entity enchanter = serverLevel.getEntity(enchanterId);
            if (enchanter instanceof LivingEntity enchanterLiving && enchanterLiving.isAlive()
                    && entity.distanceToSqr(enchanterLiving) <= 32.0D * 32.0D) {
                int refresh = aux.temporaryRefreshTicks.getOrDefault(type, 0);
                if (refresh > 0) {
                    aux.temporaryTicks.put(type, refresh);
                }
            }
        }
    }

    private void clearEnchanterLinkIfEmpty() {
        if (auxiliary == null || !auxiliary.temporaryTicks.isEmpty()) {
            return;
        }
        enchanterUUID = null;
        auxiliary.enchantLinkStartTicks.clear();
        auxiliary.enchantOwnerEntityIds.clear();
        if (!entity.level().isClientSide) {
            GoetyAwaken.network.sentToTrackingEntityAndPlayer(entity,
                    new SEnchantLinkPacket(entity.getId(), "", -1, 0));
        }
    }

    public void saveToNBT(CompoundTag compound) {
        IMobEnchantable.super.saveMobEnchantData(compound);
        if (auxiliary == null) {
            if (enchanterUUID != null) {
                compound.putUUID("EnchanterUUID", enchanterUUID);
            }
            return;
        }
        Auxiliary aux = auxiliary;
        CompoundTag tempTag = new CompoundTag();
        for (Map.Entry<MobEnchantType, Integer> entry : aux.temporaryTicks.entrySet()) {
            tempTag.putInt(entry.getKey().getName(), entry.getValue());
        }
        if (!tempTag.isEmpty()) {
            compound.put("EnchanterTempTicks", tempTag);
        }
        CompoundTag levelTag = new CompoundTag();
        for (Map.Entry<MobEnchantType, Integer> entry : aux.temporaryLevels.entrySet()) {
            levelTag.putInt(entry.getKey().getName(), entry.getValue());
        }
        if (!levelTag.isEmpty()) {
            compound.put("EnchanterTempLevels", levelTag);
        }
        CompoundTag ownerTag = new CompoundTag();
        for (Map.Entry<MobEnchantType, UUID> entry : aux.temporaryEnchanters.entrySet()) {
            ownerTag.putString(entry.getKey().getName(), entry.getValue().toString());
        }
        if (!ownerTag.isEmpty()) {
            compound.put("EnchanterTempOwners", ownerTag);
        }
        CompoundTag linkStartTag = new CompoundTag();
        for (Map.Entry<MobEnchantType, Long> entry : aux.enchantLinkStartTicks.entrySet()) {
            linkStartTag.putLong(entry.getKey().getName(), entry.getValue());
        }
        if (!linkStartTag.isEmpty()) {
            compound.put("EnchantLinkStartTicks", linkStartTag);
        }
        CompoundTag refreshTag = new CompoundTag();
        for (Map.Entry<MobEnchantType, Integer> entry : aux.temporaryRefreshTicks.entrySet()) {
            refreshTag.putInt(entry.getKey().getName(), entry.getValue());
        }
        if (!refreshTag.isEmpty()) {
            compound.put("EnchanterTempRefresh", refreshTag);
        }
        if (enchanterUUID != null) {
            compound.putUUID("EnchanterUUID", enchanterUUID);
        }
    }

    public void loadFromNBT(CompoundTag compound) {
        IMobEnchantable.super.loadMobEnchantData(compound);
        boolean hasAuxiliaryData = compound.contains("EnchanterTempTicks")
                || compound.contains("EnchanterTempLevels")
                || compound.contains("EnchanterTempOwners")
                || compound.contains("EnchanterTempRefresh")
                || compound.contains("EnchantLinkStartTicks");
        if (!hasAuxiliaryData) {
            if (compound.hasUUID("EnchanterUUID")) {
                enchanterUUID = compound.getUUID("EnchanterUUID");
            } else {
                enchanterUUID = null;
            }
            return;
        }
        Auxiliary aux = auxiliary();
        if (compound.contains("EnchanterTempTicks")) {
            CompoundTag tempTag = compound.getCompound("EnchanterTempTicks");
            for (MobEnchantType type : MobEnchantType.values()) {
                if (tempTag.contains(type.getName())) {
                    aux.temporaryTicks.put(type, tempTag.getInt(type.getName()));
                }
            }
        }
        if (compound.contains("EnchanterTempLevels")) {
            CompoundTag levelTag = compound.getCompound("EnchanterTempLevels");
            for (MobEnchantType type : MobEnchantType.values()) {
                if (levelTag.contains(type.getName())) {
                    aux.temporaryLevels.put(type, levelTag.getInt(type.getName()));
                }
            }
        }
        if (compound.contains("EnchanterTempOwners")) {
            CompoundTag ownerTag = compound.getCompound("EnchanterTempOwners");
            for (MobEnchantType type : MobEnchantType.values()) {
                if (ownerTag.contains(type.getName())) {
                    aux.temporaryEnchanters.put(type, UUID.fromString(ownerTag.getString(type.getName())));
                }
            }
        }
        if (compound.contains("EnchantLinkStartTicks")) {
            CompoundTag linkStartTag = compound.getCompound("EnchantLinkStartTicks");
            for (MobEnchantType type : MobEnchantType.values()) {
                if (linkStartTag.contains(type.getName())) {
                    aux.enchantLinkStartTicks.put(type, linkStartTag.getLong(type.getName()));
                }
            }
        }
        if (compound.contains("EnchanterTempRefresh")) {
            CompoundTag refreshTag = compound.getCompound("EnchanterTempRefresh");
            for (MobEnchantType type : MobEnchantType.values()) {
                if (refreshTag.contains(type.getName())) {
                    aux.temporaryRefreshTicks.put(type, refreshTag.getInt(type.getName()));
                }
            }
        }
        for (MobEnchantType type : aux.temporaryTicks.keySet()) {
            int refresh = aux.temporaryRefreshTicks.getOrDefault(type, 0);
            if (refresh > 0 && aux.temporaryTicks.get(type) < refresh) {
                aux.temporaryTicks.put(type, refresh);
            }
        }
        if (compound.hasUUID("EnchanterUUID")) {
            enchanterUUID = compound.getUUID("EnchanterUUID");
        } else {
            enchanterUUID = null;
        }
    }
}