package com.k1sak1.goetyawaken.common.mobenchant;

import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.common.network.server.SProjectileMotionSyncPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "goetyawaken")
public class DeflectMobEnchant {

    @SubscribeEvent
    public static void onProjectileImpact(ProjectileImpactEvent event) {
        if (event.getProjectile().level().isClientSide) {
            return;
        }
        if (!(event.getRayTraceResult() instanceof EntityHitResult entityHitResult)) {
            return;
        }
        if (!(entityHitResult.getEntity() instanceof LivingEntity livingEntity)) {
            return;
        }
        Projectile projectile = event.getProjectile();
        if (projectile.getOwner() == livingEntity) {
            return;
        }
        MobEnchantCapability capability = MobEnchantEventHandler.getCapability(livingEntity);
        if (capability != null) {
            int level = capability.getMobEnchantLevel(MobEnchantType.DEFLECT);
            if (level > 0) {
                event.setCanceled(true);
                deflectProjectile(projectile, 0.5F + 0.1F * (float) level, livingEntity);
            }
        }
    }

    public static void deflectProjectile(Projectile projectile, float factor, Entity newOwner) {
        Vec3 motion = projectile.getDeltaMovement();
        Vec3 newMotion = motion.scale(-factor);
        projectile.setDeltaMovement(newMotion);
        if (projectile instanceof AbstractHurtingProjectile hurting) {
            double speed = motion.length();
            double powerLen = new Vec3(hurting.xPower, hurting.yPower, hurting.zPower).length();
            if (speed > 0.0D && powerLen > 0.0D) {
                double f = powerLen / speed;
                hurting.xPower = newMotion.x * f;
                hurting.yPower = newMotion.y * f;
                hurting.zPower = newMotion.z * f;
            }
        }
        if (projectile instanceof AbstractArrow arrow) {
            arrow.setPierceLevel((byte) 0);
        }
        if (newOwner != null) {
            projectile.setOwner(newOwner);
        }
        if (!projectile.level().isClientSide) {
            GoetyAwaken.network.sentToTrackingEntity(projectile, new SProjectileMotionSyncPacket(projectile.getId(), newMotion));
        }
    }
}