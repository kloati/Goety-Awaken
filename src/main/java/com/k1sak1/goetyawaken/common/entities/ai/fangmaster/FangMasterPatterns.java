package com.k1sak1.goetyawaken.common.entities.ai.fangmaster;

import java.util.ArrayList;
import java.util.List;

import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.common.entities.ally.illager.raider.AllyVex;
import com.Polarice3.Goety.common.entities.projectiles.SwordProjectile;
import com.Polarice3.Goety.utils.MobUtil;
import com.k1sak1.goetyawaken.common.entities.util.FangSerpent;
import com.k1sak1.goetyawaken.common.entities.util.FangTrap;
import com.k1sak1.goetyawaken.common.entities.util.FangVortex;
import com.k1sak1.goetyawaken.common.entities.util.ShadowFang;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class FangMasterPatterns {

    public record FangSpawn(double x, double z, double refY, float yaw, int warmup, boolean master, int lifeTicks) {
    }

    private FangMasterPatterns() {
    }

    public static void cast(FangMasterCaster caster, FangMasterSpell spell) {
        if (caster.mob().level().isClientSide) {
            return;
        }
        switch (spell) {
            case RING -> ring(caster);
            case LINE -> line(caster);
            case FLOWER -> flower(caster);
            case SOW -> sow(caster);
            case HARVEST -> harvest(caster);
            case SWORD -> sword(caster);
            case VEX -> vex(caster);
            case SERPENT -> serpent(caster);
            case TRIDENT -> trident(caster);
            case SQUARE -> square(caster);
            case TRIANGLE -> triangle(caster);
            case VORTEX -> vortex(caster);
            case CONVERGE -> converge(caster);
            case SPIKES -> spikes(caster);
            case SHADOW_FANG -> {
            }
            default -> {
            }
        }
    }

    private static void ring(FangMasterCaster caster) {
        Mob boss = caster.mob();
        double[] radii = { 1.8D, 4.4D, 7.0D };
        int[] warmups = { 18, 20, 22 };
        double cx = boss.getX();
        double cz = boss.getZ();
        double y = boss.getY();
        List<FangSpawn> spawns = new ArrayList<>(30);
        for (int ring = 0; ring < 3; ring++) {
            for (int i = 0; i < 10; i++) {
                double angle = Math.toRadians(ring * 22.5D + i * 36.0D);
                double x = cx + Math.cos(angle) * radii[ring];
                double z = cz + Math.sin(angle) * radii[ring];
                spawns.add(new FangSpawn(x, z, y, (float) (angle + Math.PI + Math.PI / 2.0D), warmups[ring], false, -1));
            }
        }
        caster.enqueue(spawns);
    }

    private static void line(FangMasterCaster caster) {
        Mob boss = caster.mob();
        LivingEntity target = boss.getTarget();
        if (target == null) {
            return;
        }
        float yaw = (float) Mth.atan2(target.getZ() - boss.getZ(), target.getX() - boss.getX());
        double fx = Mth.cos(yaw);
        double fz = Mth.sin(yaw);
        double rx = -fz;
        double rz = fx;
        double y = boss.getY();
        List<FangSpawn> spawns = new ArrayList<>(32);
        for (int i = 0; i < 32; i++) {
            boolean rightSide = i % 2 == 0;
            double lateral = rightSide ? 0.6D : -0.6D;
            double x = boss.getX() + fx * i + rx * lateral;
            double z = boss.getZ() + fz * i + rz * lateral;
            float fangYaw = (float) (yaw + (rightSide ? -Math.PI / 2.0D : Math.PI / 2.0D));
            spawns.add(new FangSpawn(x, z, y, fangYaw, i, true, -1));
        }
        caster.enqueue(spawns);
    }

    private static void flower(FangMasterCaster caster) {
        Mob boss = caster.mob();
        LivingEntity target = boss.getTarget();
        if (target == null) {
            return;
        }
        double tx = target.getX();
        double tz = target.getZ();
        double y = target.getY();
        float toBoss = (float) Mth.atan2(boss.getZ() - tz, boss.getX() - tx);
        List<FangSpawn> spawns = new ArrayList<>(13);
        spawns.add(new FangSpawn(tx, tz, y, toBoss + (float) (Math.PI / 2.0D), 0, true, -1));
        for (int i = 0; i < 6; i++) {
            double angle = Math.toRadians(i * 60.0D);
            double x = tx + Math.cos(angle) * 2.2D;
            double z = tz + Math.sin(angle) * 2.2D;
            spawns.add(new FangSpawn(x, z, y, (float) (angle + Math.PI / 2.0D), 18, false, -1));
        }
        for (int i = 0; i < 6; i++) {
            double angle = Math.toRadians(30.0D + i * 60.0D);
            double x = tx + Math.cos(angle) * 5.0D;
            double z = tz + Math.sin(angle) * 5.0D;
            spawns.add(new FangSpawn(x, z, y, (float) (angle + Math.PI + Math.PI / 2.0D), 9, true, -1));
        }
        caster.enqueue(spawns);
    }

    private static void trident(FangMasterCaster caster) {
        Mob boss = caster.mob();
        LivingEntity target = boss.getTarget();
        if (target == null) {
            return;
        }
        float base = (float) Mth.atan2(target.getZ() - boss.getZ(), target.getX() - boss.getX());
        double fx = Mth.cos(base);
        double fz = Mth.sin(base);
        double rx = -fz;
        double rz = fx;
        double y = boss.getY();
        double[] prongs = { -2.5D, 0.0D, 2.5D };
        List<FangSpawn> spawns = new ArrayList<>(60);
        for (int k = 0; k < 20; k++) {
            double forward = k;
            double zigzag = (k % 2 == 0) ? 0.0D : -1.0D;
            for (double prong : prongs) {
                double lateral = prong + zigzag;
                double x = boss.getX() + fx * forward + rx * lateral;
                double z = boss.getZ() + fz * forward + rz * lateral;
                spawns.add(new FangSpawn(x, z, y, base, k, true, -1));
            }
        }
        caster.enqueue(spawns);
    }

    private static void square(FangMasterCaster caster) {
        Mob boss = caster.mob();
        LivingEntity target = boss.getTarget();
        if (target == null) {
            return;
        }
        float base = (float) Mth.atan2(target.getZ() - boss.getZ(), target.getX() - boss.getX());
        double fx = Mth.cos(base);
        double fz = Mth.sin(base);
        double rx = -fz;
        double rz = fx;
        double y = boss.getY();
        double amp = 2.4D;
        double half = 2.0D;
        double jump = amp * 2.0D;
        double periodForward = half * 2.0D;
        double periodLength = half * 2.0D + jump * 2.0D;
        int periods = 5;
        double spacing = 1.5D;
        int count = (int) (periodLength * periods / spacing);
        List<double[]> points = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            double s = i * spacing;
            int period = (int) (s / periodLength);
            double local = s - period * periodLength;
            double forward;
            double lateral;
            if (local < half) {
                forward = period * periodForward + local;
                lateral = amp;
            } else if (local < half + jump) {
                forward = period * periodForward + half;
                lateral = amp - (local - half);
            } else if (local < half + jump + half) {
                forward = period * periodForward + half + (local - half - jump);
                lateral = -amp;
            } else {
                forward = (period + 1) * periodForward;
                lateral = -amp + (local - half - jump - half);
            }
            double x = boss.getX() + fx * forward + rx * lateral;
            double z = boss.getZ() + fz * forward + rz * lateral;
            points.add(new double[] { x, z });
        }
        List<FangSpawn> spawns = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            double[] p = points.get(i);
            spawns.add(new FangSpawn(p[0], p[1], y, pathYaw(points, i), i, false, -1));
        }
        caster.enqueue(spawns);
    }

    private static void triangle(FangMasterCaster caster) {
        Mob boss = caster.mob();
        LivingEntity target = boss.getTarget();
        if (target == null) {
            return;
        }
        float base = (float) Mth.atan2(target.getZ() - boss.getZ(), target.getX() - boss.getX());
        double fx = Mth.cos(base);
        double fz = Mth.sin(base);
        double rx = -fz;
        double rz = fx;
        double y = boss.getY();
        List<double[]> points = new ArrayList<>(36);
        for (int i = 0; i < 36; i++) {
            double forward = i * 0.5D;
            double lateral = 2.4D * (2.0D / Math.PI) * Math.asin(Math.sin(2.0D * Math.PI * forward / 4.0D));
            double x = boss.getX() + fx * forward + rx * lateral;
            double z = boss.getZ() + fz * forward + rz * lateral;
            points.add(new double[] { x, z });
        }
        List<FangSpawn> spawns = new ArrayList<>(36);
        for (int i = 0; i < 36; i++) {
            double[] p = points.get(i);
            spawns.add(new FangSpawn(p[0], p[1], y, pathYaw(points, i), 15 + i % 7, false, -1));
        }
        caster.enqueue(spawns);
    }

    private static void converge(FangMasterCaster caster) {
        Mob boss = caster.mob();
        LivingEntity target = boss.getTarget();
        if (target == null) {
            return;
        }
        int level = caster.difficulty();
        int count = 3 + level;
        boolean master = level >= 3;
        float start = (float) Mth.atan2(target.getZ() - boss.getZ(), target.getX() - boss.getX());
        double tx = target.getX();
        double tz = target.getZ();
        double y = target.getY();
        List<FangSpawn> spawns = new ArrayList<>(count * 10);
        for (int i = 0; i < count; i++) {
            double angle = start + i * (Math.PI * 2.0D / count);
            for (int j = 0; j < 10; j++) {
                double radius = 9.0D - j * 0.7D;
                double x = tx + Math.cos(angle) * radius;
                double z = tz + Math.sin(angle) * radius;
                spawns.add(new FangSpawn(x, z, y, (float) (angle + Math.PI + Math.PI / 2.0D), 15 + j, master, -1));
            }
        }
        caster.enqueue(spawns);
    }

    private static float pathYaw(List<double[]> points, int index) {
        int next = Math.min(index + 1, points.size() - 1);
        int prev = Math.max(0, next - 1);
        double[] a = points.get(prev);
        double[] b = points.get(next);
        return (float) Mth.atan2(b[1] - a[1], b[0] - a[0]);
    }

    private static void spikes(FangMasterCaster caster) {
        Mob boss = caster.mob();
        int arms = 3 + (caster.difficulty() + 1) / 2;
        double start = boss.getRandom().nextFloat() * Math.PI * 2.0D;
        for (int arm = 0; arm < arms; arm++) {
            double armAngle = start + arm * (Math.PI * 2.0D / arms);
            for (int j = 0; j < 15; j++) {
                double angle = armAngle + j * 0.22D;
                double radius = 9.0D - j * 0.4D;
                double x = boss.getX() + Math.cos(angle) * radius;
                double z = boss.getZ() + Math.sin(angle) * radius;
                caster.placeSpike(x, z, boss.getY(), (float) (angle + Math.PI / 2.0D), 8 + j);
            }
        }
    }

    private static void sow(FangMasterCaster caster) {
        Mob boss = caster.mob();
        for (int i = 0; i < 8; i++) {
            double angle = Math.toRadians(i * 45.0D);
            double x = boss.getX() + Math.cos(angle) * 3.3D;
            double z = boss.getZ() + Math.sin(angle) * 3.3D;
            float yaw = (float) Math.toDegrees(angle) - 90.0F;
            caster.placeTrap(x, z, boss.getY(), yaw);
        }
    }

    private static void harvest(FangMasterCaster caster) {
        Mob boss = caster.mob();
        for (FangTrap trap : boss.level().getEntitiesOfClass(FangTrap.class, boss.getBoundingBox().inflate(48.0D),
                trap -> trap.getOwner() == boss)) {
            trap.forceClose(0);
        }
    }

    private static void sword(FangMasterCaster caster) {
        Mob boss = caster.mob();
        LivingEntity target = boss.getTarget();
        if (target == null) {
            return;
        }
        ItemStack stack = boss.getMainHandItem();
        if (stack.isEmpty()) {
            stack = new ItemStack(Items.DIAMOND_SWORD);
        }
        float base = (float) Mth.atan2(target.getZ() - boss.getZ(), target.getX() - boss.getX());
        double dx = target.getX() - boss.getX();
        double dz = target.getZ() - boss.getZ();
        double distance = Math.sqrt(dx * dx + dz * dz);
        for (int i = -1; i <= 1; i++) {
            float angle = base + i * (float) Math.toRadians(12.0D);
            SwordProjectile projectile = new SwordProjectile(boss, boss.level(), stack);
            projectile.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
            double dy = target.getY(0.3333333333333333D) - projectile.getY();
            projectile.shoot(Math.cos(angle) * distance, dy + distance * 0.2D, Math.sin(angle) * distance, 1.6F,
                    0.0F);
            if (!boss.getSensing().hasLineOfSight(target)) {
                projectile.setNoPhysics(true);
            }
            boss.level().addFreshEntity(projectile);
        }
        boss.playSound(SoundEvents.DROWNED_SHOOT, 1.0F, 1.0F);
    }

    private static void vex(FangMasterCaster caster) {
        Mob boss = caster.mob();
        if (!(boss.level() instanceof ServerLevel world)) {
            return;
        }
        int difficulty = caster.difficulty();
        boolean tormentor = difficulty >= 5;
        int count = tormentor ? difficulty - 1 : (difficulty <= 0 ? 2 : 3);
        float base = boss.getYRot() * Mth.DEG_TO_RAD;
        for (int i = 0; i < count; i++) {
            double angle = base + i * (Math.PI * 2.0D / count);
            BlockPos pos = boss.blockPosition().offset((int) Math.round(Math.cos(angle) * 2.0D), 0,
                    (int) Math.round(Math.sin(angle) * 2.0D));
            if (tormentor) {
                com.k1sak1.goetyawaken.common.entities.ally.illager.TormentorServant servant = new com.k1sak1.goetyawaken.common.entities.ally.illager.TormentorServant(
                        com.k1sak1.goetyawaken.common.entities.ModEntityType.TORMENTOR_SERVANT.get(), world);
                servant.setTrueOwner(boss);
                servant.moveTo(pos, 0.0F, 0.0F);
                MobUtil.moveDownToGround(servant);
                servant.setLimitedLife(400);
                if (servant.getAttribute(Attributes.ATTACK_DAMAGE) != null) {
                    servant.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(caster.summonDamage());
                }
                servant.finalizeSpawn(world, world.getCurrentDifficultyAt(pos), MobSpawnType.MOB_SUMMONED, null, null);
                if (boss.getTarget() != null) {
                    servant.setTarget(boss.getTarget());
                }
                world.addFreshEntity(servant);
            } else {
                spawnVex(caster, world, pos);
            }
        }
    }

    private static void spawnVex(FangMasterCaster caster, ServerLevel world, BlockPos pos) {
        Mob boss = caster.mob();
        AllyVex vex = new AllyVex(ModEntityType.VEX_SERVANT.get(), world);
        vex.setTrueOwner(boss);
        vex.moveTo(pos, 0.0F, 0.0F);
        vex.setBoundOrigin(pos);
        vex.setLimitedLife(400);
        if (vex.getAttribute(Attributes.ATTACK_DAMAGE) != null) {
            vex.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(caster.summonDamage());
        }
        vex.finalizeSpawn(world, world.getCurrentDifficultyAt(pos), MobSpawnType.MOB_SUMMONED, null, null);
        if (boss.getTarget() != null) {
            vex.setTarget(boss.getTarget());
        }
        world.addFreshEntity(vex);
    }

    private static final int[] SERPENT_VEX_WAVES = { 13, 17, 30, 34 };

    public static void serpentWave(FangMasterCaster caster, int castTicks) {
        Mob boss = caster.mob();
        if (!(boss.level() instanceof ServerLevel world)) {
            return;
        }
        int waves = Math.min(SERPENT_VEX_WAVES.length, 1 + caster.difficulty());
        for (int i = 0; i < waves; i++) {
            if (SERPENT_VEX_WAVES[i] == castTicks) {
                BlockPos pos = boss.blockPosition().offset(boss.getRandom().nextInt(5) - 2, 1,
                        boss.getRandom().nextInt(5) - 2);
                spawnVex(caster, world, pos);
                boss.playSound(SoundEvents.EVOKER_CAST_SPELL, 0.6F, 1.4F);
                return;
            }
        }
    }

    private static void serpent(FangMasterCaster caster) {
        Mob boss = caster.mob();
        if (!(boss.level() instanceof ServerLevel world)) {
            return;
        }
        boolean dungeonFangs = caster.difficulty() >= 3;
        int[] counts = { 2, 3, 3, 4, 4, 4 };
        int count = counts[caster.difficulty()];
        float start = boss.getRandom().nextFloat() * Mth.TWO_PI;
        for (int i = 0; i < count; i++) {
            double angle = start + i * (Math.PI * 2.0D / count);
            FangSerpent serpent = new FangSerpent(world, boss, caster.extraDamage(), caster.trapExtraDamage());
            serpent.setDungeonFangs(dungeonFangs);
            serpent.setPos(boss.getX() + Math.cos(angle) * 1.6D, boss.getY(), boss.getZ() + Math.sin(angle) * 1.6D);
            float yaw = (float) Math.toDegrees(angle);
            serpent.setYRot(yaw);
            serpent.yRotO = yaw;
            serpent.setDelayTicks(i * 8);
            world.addFreshEntity(serpent);
        }
    }

    private static void vortex(FangMasterCaster caster) {
        Mob boss = caster.mob();
        if (!(boss.level() instanceof ServerLevel world)) {
            return;
        }
        for (FangVortex old : world.getEntitiesOfClass(FangVortex.class, boss.getBoundingBox().inflate(48.0D),
                vortex -> vortex.getOwner() == boss)) {
            old.discard();
        }
        FangVortex vortex = new FangVortex(world, boss, caster.extraDamage());
        vortex.setDungeonFangs(caster.difficulty() >= 4);
        vortex.setPos(boss.getX(), boss.getY(), boss.getZ());
        vortex.setBaseAngle(boss.getRandom().nextFloat() * 360.0F);
        world.addFreshEntity(vortex);
    }

    public static void spawnShadowFangs(FangMasterCaster caster) {
        Mob boss = caster.mob();
        if (!(boss.level() instanceof ServerLevel world)) {
            return;
        }
        LivingEntity target = boss.getTarget();
        if (target == null) {
            return;
        }
        int[] counts = { 1, 2, 2, 3, 3, 4 };
        int count = counts[caster.difficulty()];
        double angle = Mth.atan2(target.getZ() - boss.getZ(), target.getX() - boss.getX());
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        for (int i = 0; i < count; i++) {
            double lateral = (i - (count - 1) / 2.0D) * 0.8D;
            double x = boss.getX() + cos * 1.6D - sin * lateral;
            double z = boss.getZ() + sin * 1.6D + cos * lateral;
            double groundY = shadowFangGroundY(world, x, z, boss.getY());
            if (Double.isNaN(groundY)) {
                continue;
            }
            ShadowFang fang = new ShadowFang(world, boss, target, caster.fangDamage(), 20 + 12 * i);
            fang.setAnchor(x, groundY, z);
            float yaw = (float) Math.toDegrees(angle);
            fang.setYRot(yaw);
            fang.yRotO = yaw;
            fang.setXRot(90.0F);
            fang.xRotO = 90.0F;
            world.addFreshEntity(fang);
        }
    }

    private static double shadowFangGroundY(ServerLevel world, double x, double z, double refY) {
        BlockPos pos = BlockPos.containing(x, refY + 1.0D, z);
        for (int i = 0; i < 4; i++) {
            BlockPos below = pos.below();
            if (world.getBlockState(below).isFaceSturdy(world, below, Direction.UP)) {
                return below.getY() + 1.0D;
            }
            pos = below;
        }
        return Double.NaN;
    }
}
