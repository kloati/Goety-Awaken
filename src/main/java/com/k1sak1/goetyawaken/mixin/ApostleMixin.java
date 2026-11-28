package com.k1sak1.goetyawaken.mixin;

import com.Polarice3.Goety.common.entities.boss.Apostle;
import com.Polarice3.Goety.common.entities.hostile.cultists.SpellCastingCultist;
import com.Polarice3.Goety.common.entities.util.FireBlastTrap;
import com.Polarice3.Goety.common.entities.util.LightningTrap;
import com.k1sak1.goetyawaken.Config;
import com.k1sak1.goetyawaken.common.compat.RevelationCompat;
import com.k1sak1.goetyawaken.common.entities.ai.apostle.ApostleExtraSpellGoal;
import com.k1sak1.goetyawaken.common.entities.ai.apostle.ApostleFocusCastGoal;
import com.k1sak1.goetyawaken.common.entities.ai.apostle.ApostleHostileFocusHelper;
import com.k1sak1.goetyawaken.common.entities.ai.apostle.ApostleLightningTrapHelper;
import com.k1sak1.goetyawaken.common.entities.ai.apostle.ApostleThreadContext;
import com.k1sak1.goetyawaken.common.entities.ai.apostle.IApostle;
import com.k1sak1.goetyawaken.common.magic.focus.ApostleFocusCaster;
import com.k1sak1.goetyawaken.common.magic.focus.FocusBagHandler;
import com.k1sak1.goetyawaken.common.magic.focus.FocusBagHolder;
import com.k1sak1.goetyawaken.common.magic.focus.FocusCastState;
import com.k1sak1.goetyawaken.common.magic.sorcerer.SorcererSpellData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Apostle.class)
public abstract class ApostleMixin implements IApostle, ApostleFocusCaster, FocusBagHolder {

    @Unique
    private FocusBagHandler goetyawaken$focusBag;
    @Unique
    private FocusCastState goetyawaken$focusCastState;
    @Unique
    private SorcererSpellData goetyawaken$spellData;

    @Unique
    private Apostle goetyawaken$apostle() {
        return (Apostle) (Object) this;
    }

    @Inject(method = "registerGoals", at = @At("HEAD"))
    private void goetyawaken$addApostleExtraSpellGoal(CallbackInfo ci) {
        this.goetyawaken$apostle().goalSelector.addGoal(1, new ApostleExtraSpellGoal(this));
        this.goetyawaken$apostle().goalSelector.addGoal(2, new ApostleFocusCastGoal(this));
    }

    @Inject(method = "finalizeSpawn", at = @At("TAIL"))
    private void goetyawaken$initializeFocusBag(ServerLevelAccessor level, DifficultyInstance difficulty,
            MobSpawnType reason, SpawnGroupData spawnData, CompoundTag dataTag,
            CallbackInfoReturnable<SpawnGroupData> cir) {
        ApostleHostileFocusHelper.initialize(this.goetyawaken$apostle());
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void goetyawaken$saveFocusBag(CompoundTag tag, CallbackInfo ci) {
        ApostleHostileFocusHelper.save(this.goetyawaken$apostle(), tag);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void goetyawaken$loadFocusBag(CompoundTag tag, CallbackInfo ci) {
        ApostleHostileFocusHelper.load(this.goetyawaken$apostle(), tag);
    }

    @Inject(method = "aiStep", at = @At("HEAD"))
    private void goetyawaken$tickFocusState(CallbackInfo ci) {
        ApostleThreadContext.set(this.goetyawaken$apostle());
        if (!this.goetyawaken$apostle().level().isClientSide) {
            this.getFocusCastState().tick();
        }
    }

    @Inject(method = "aiStep", at = @At("TAIL"))
    private void goetyawaken$tickPeriodicFireBlast(CallbackInfo ci) {
        this.goetyawaken$spawnPeriodicFireBlast();
        ApostleThreadContext.clear();
    }

    @Redirect(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean goetyawaken$replaceLightningTrap(Level level, Entity entity) {
        if (Config.apostleAdvancedLightningTrap && entity instanceof LightningTrap
                && level instanceof ServerLevel serverLevel) {
            boolean spawned = ApostleLightningTrapHelper.spawn(serverLevel, this.goetyawaken$apostle(), this,
                    entity.getX(), entity.getY(), entity.getZ());
            if (spawned) {
                return true;
            }
        }
        return level.addFreshEntity(entity);
    }

    @Redirect(method = "teleportHits", at = @At(value = "INVOKE", target = "Lcom/Polarice3/Goety/common/entities/util/FireBlastTrap;setAreaOfEffect(F)V", remap = false), remap = false)
    private void goetyawaken$scaleTeleportFireBlast(FireBlastTrap trap, float radius) {
        if (!Config.apostleTeleportFireBlastScaling) {
            trap.setAreaOfEffect(radius);
            return;
        }
        int difficulty = this.difficultyLevel();
        trap.setAreaOfEffect(1.5F + 0.3F * difficulty);
        trap.setExtraDamage(0.75F * difficulty);
    }

    @Redirect(method = "teleportHits", at = @At(value = "INVOKE", target = "Lcom/Polarice3/Goety/common/entities/boss/Apostle;stopUsingItem()V"))
    private void goetyawaken$keepBowDrawOnTeleport(Apostle apostle) {
        if (!Config.apostleCastKeepsBowDraw || !apostle.isCasting()) {
            apostle.stopUsingItem();
        }
    }

    @Inject(method = "aboutToShoot", at = @At("HEAD"), cancellable = true, remap = false)
    private void goetyawaken$ignoreBowDrawDuringCast(CallbackInfoReturnable<Boolean> cir) {
        if (Config.apostleCastKeepsBowDraw && this.goetyawaken$apostle().isCasting()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "aiStep", at = @At("HEAD"))
    private void goetyawaken$trackTeleportDeparture(CallbackInfo ci) {
        Apostle apostle = this.goetyawaken$apostle();
        if (!apostle.level().isClientSide && apostle.toTeleportPos != null) {
            apostle.prevX = apostle.getX();
            apostle.prevY = apostle.getY();
            apostle.prevZ = apostle.getZ();
        }
    }

    @Inject(method = "escapeTeleport", at = @At("RETURN"), remap = false)
    private void goetyawaken$leaveTrapOnEscape(CallbackInfo ci) {
        Apostle apostle = this.goetyawaken$apostle();
        if (!(apostle.level() instanceof ServerLevel serverLevel) || !apostle.isSecondPhase()
                || apostle.getTarget() == null || apostle.isCasting() || apostle.isSettingUpSecond()) {
            return;
        }
        double dx = apostle.getX() - apostle.prevX;
        double dy = apostle.getY() - apostle.prevY;
        double dz = apostle.getZ() - apostle.prevZ;
        if (dx * dx + dy * dy + dz * dz < 1.0D) {
            return;
        }
        goetyawaken$spawnTeleportTrap(serverLevel, apostle, apostle.prevX, apostle.prevY + 0.25D, apostle.prevZ);
    }

    @Unique
    private void goetyawaken$spawnTeleportTrap(ServerLevel level, Apostle apostle, double x, double y, double z) {
        FireBlastTrap trap = new FireBlastTrap(level, x, y, z);
        trap.setOwner(apostle);
        if (Config.apostleTeleportFireBlastScaling) {
            int difficulty = this.difficultyLevel();
            trap.setAreaOfEffect(1.5F + 0.3F * difficulty);
            trap.setExtraDamage(0.75F * difficulty);
        } else {
            trap.setAreaOfEffect(level.getDifficulty() == net.minecraft.world.Difficulty.HARD || apostle.isInNether()
                    ? 3.0F : 1.5F);
        }
        level.addFreshEntity(trap);
    }

    @Inject(method = "populateDefaultEquipmentSlots", at = @At("TAIL"))
    private void goetyawaken$replaceDefaultBow(RandomSource random, DifficultyInstance difficulty, CallbackInfo ci) {
        Apostle apostle = this.goetyawaken$apostle();
        if (Config.apostleDefaultDarkNetheriteBow && apostle.getMainHandItem().is(Items.BOW)) {
            apostle.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND,
                    new ItemStack(com.k1sak1.goetyawaken.common.items.ModItems.DARK_NETHERITE_BOW.get()));
        }
    }

    @Inject(method = "die", at = @At("HEAD"))
    private void goetyawaken$clearFocusOnDeath(DamageSource cause, CallbackInfo ci) {
        if (!this.goetyawaken$apostle().level().isClientSide) {
            this.goetyawaken$apostle().setCasting(false);
            if (this.goetyawaken$spellData != null) {
                this.goetyawaken$spellData.virtualWand = ItemStack.EMPTY;
                this.goetyawaken$spellData.castingTime = 0;
                this.goetyawaken$spellData.spellUseTimeRemaining = 0;
            }
            if (this.goetyawaken$focusCastState != null) {
                this.goetyawaken$focusCastState.clear();
            }
            this.goetyawaken$apostle().setSpellType(SpellCastingCultist.SpellType.NONE);
        }
    }

    @Unique
    private void goetyawaken$spawnPeriodicFireBlast() {
        Apostle apostle = this.goetyawaken$apostle();
        if (!Config.apostleNetherPeriodicFireBlast || !(apostle.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (!apostle.isInNether() || !apostle.isSecondPhase() || apostle.isSettingUpSecond()) {
            return;
        }
        int difficulty = this.difficultyLevel();
        if (difficulty < 3 || RevelationCompat.isApollyon(apostle)) {
            return;
        }
        if (apostle.tickCount % 20 != 0 || apostle.getRandom().nextFloat() >= 0.5F) {
            return;
        }
        int cap = 12;
        int count = serverLevel.getEntitiesOfClass(FireBlastTrap.class, apostle.getBoundingBox().inflate(64.0D),
                trap -> trap.getOwner() == apostle).size();
        if (count >= cap) {
            return;
        }
        int spawns = 1 + difficulty / 3;
        LivingEntity target = apostle.getTarget();
        double baseX = target != null ? target.getX() : apostle.getX();
        double baseY = target != null ? target.getY() + 1.0D : apostle.getY() + 1.0D;
        double baseZ = target != null ? target.getZ() : apostle.getZ();
        for (int i = 0; i < spawns && count + i < cap; i++) {
            double angle = apostle.getRandom().nextDouble() * Math.PI * 2.0D;
            double distance = 6.0D + apostle.getRandom().nextDouble() * 10.0D;
            BlockPos ground = goetyawaken$findGround(serverLevel, baseX + Math.cos(angle) * distance, baseY,
                    baseZ + Math.sin(angle) * distance);
            if (ground == null) {
                continue;
            }
            FireBlastTrap trap = new FireBlastTrap(serverLevel, ground.getX() + 0.5D, ground.getY(),
                    ground.getZ() + 0.5D);
            trap.setOwner(apostle);
            trap.setAreaOfEffect(Config.apostleTeleportFireBlastScaling ? 1.5F + 0.3F * difficulty : 3.0F);
            trap.setExtraDamage(Config.apostleTeleportFireBlastScaling ? 0.75F * difficulty : 0.0F);
            serverLevel.addFreshEntity(trap);
        }
    }

    @Unique
    private static BlockPos goetyawaken$findGround(ServerLevel level, double x, double y, double z) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(Mth.floor(x), Mth.floor(y), Mth.floor(z));
        int minBuildHeight = level.getMinBuildHeight();
        while (pos.getY() > minBuildHeight && !level.getBlockState(pos).blocksMotion()
                && level.getFluidState(pos).isEmpty()) {
            pos.move(Direction.DOWN);
        }
        if (pos.getY() <= minBuildHeight) {
            return null;
        }
        return pos.immutable().above();
    }

    @Override
    public Mob apostleMob() {
        return this.goetyawaken$apostle();
    }

    @Override
    public Mob self() {
        return this.goetyawaken$apostle();
    }

    @Override
    public boolean apostleSecondPhase() {
        return this.goetyawaken$apostle().isSecondPhase();
    }

    @Override
    public boolean apostleInNether() {
        return this.goetyawaken$apostle().isInNether();
    }

    @Override
    public boolean apostleCasting() {
        return this.goetyawaken$apostle().isCasting();
    }

    @Override
    public void apostleSetCasting(boolean casting) {
        this.goetyawaken$apostle().setCasting(casting);
    }

    @Override
    public boolean apostleSettingUpSecond() {
        return this.goetyawaken$apostle().isSettingUpSecond();
    }

    @Override
    public boolean apostleAboutToShoot() {
        return this.goetyawaken$apostle().aboutToShoot();
    }

    @Override
    public int apostleTeleportTime() {
        return this.goetyawaken$apostle().toTeleportTime;
    }

    @Override
    public LivingEntity apostleTarget() {
        return this.goetyawaken$apostle().getTarget();
    }

    @Override
    public boolean apostleIsSpellcasting() {
        return this.goetyawaken$apostle().isSpellcasting();
    }

    @Override
    public void apostleSetSpellType(SpellCastingCultist.SpellType spellType) {
        this.goetyawaken$apostle().setSpellType(spellType);
    }

    @Override
    public boolean isFocusCastingEnabled() {
        return Config.apostleHostileFocusCasting;
    }

    @Override
    public void setFocusCastVisual(int spellTypeId) {
        this.goetyawaken$apostle().setSpellType(SpellCastingCultist.SpellType.getFromId(spellTypeId));
    }

    @Override
    public FocusBagHandler getFocusBag() {
        if (this.goetyawaken$focusBag == null) {
            this.goetyawaken$focusBag = new FocusBagHandler(10, this::isFocusAllowed);
        }
        return this.goetyawaken$focusBag;
    }

    @Override
    public FocusCastState getFocusCastState() {
        if (this.goetyawaken$focusCastState == null) {
            this.goetyawaken$focusCastState = new FocusCastState();
        }
        return this.goetyawaken$focusCastState;
    }

    @Override
    public SorcererSpellData getSpellData() {
        if (this.goetyawaken$spellData == null) {
            this.goetyawaken$spellData = new SorcererSpellData();
        }
        return this.goetyawaken$spellData;
    }

    @Override
    public Component getFocusBagTitle() {
        return Component.translatable("container.goetyawaken.entity_focus_bag",
                this.goetyawaken$apostle().getDisplayName());
    }

    @Shadow(remap = false)
    public abstract int getTitleNumber();

    @Shadow(remap = false)
    public abstract boolean isSecondPhase();

    @Shadow(remap = false)
    public abstract boolean isSettingUpSecond();

    @Shadow(remap = false)
    public abstract boolean isCasting();

    @Shadow(remap = false)
    public abstract void setCasting(boolean casting);
}
