package com.k1sak1.goetyawaken.client.audio;

import com.k1sak1.goetyawaken.common.entities.projectiles.TyphoonEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

public class TyphoonAmbientSound extends AbstractTickableSoundInstance {
    private static final float INITIAL_VOLUME = 10.0F;
    private static final double HEARING_RANGE = 129.0D;
    private final TyphoonEntity typhoon;
    private final float layerScale;
    private final float pitchScale;
    private float targetVolume = 1.0F;
    private float targetPitch = 0.9F;
    private boolean started;

    public TyphoonAmbientSound(TyphoonEntity typhoon, SoundEvent soundEvent, float layerScale, float pitchScale) {
        super(soundEvent, SoundSource.PLAYERS, SoundInstance.createUnseededRandom());
        this.typhoon = typhoon;
        this.layerScale = layerScale;
        this.pitchScale = pitchScale;
        this.x = typhoon.getX();
        this.y = typhoon.getY();
        this.z = typhoon.getZ();
        this.looping = true;
        this.delay = 0;
        this.volume = INITIAL_VOLUME;
        this.pitch = 0.9F;
    }

    @Override
    public boolean canPlaySound() {
        return !this.typhoon.isRemoved() && this.typhoon.isAlive() && !this.typhoon.isSilent();
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    @Override
    public void tick() {
        if (this.typhoon.isRemoved() || !this.typhoon.isAlive()) {
            this.stop();
            return;
        }
        this.x = this.typhoon.getX();
        this.y = this.typhoon.getY();
        this.z = this.typhoon.getZ();
        int life = this.typhoon.getLifeTicks();
        int age = this.typhoon.tickCount;
        if (age > life + 40) {
            this.stop();
            return;
        }
        float ramp = Mth.clamp(age / (float) TyphoonEntity.FORM_TICKS, 0.0F, 1.0F);
        float fade = age >= life
                ? 0.0F
                : (age >= life - TyphoonEntity.BURST_LEAD
                        ? Mth.clamp((life - age) / (float) TyphoonEntity.BURST_LEAD, 0.0F, 1.0F)
                        : 1.0F);
        float stage = (0.30F + 0.70F * ramp) * fade;
        double distance = this.listenerDistance();
        float loud = Mth.clamp(this.baseLoudness(distance) * stage * this.layerScale, 0.0F, 1.0F);
        float attenuation = (float) Mth.clamp(1.0D - (distance - 1.0D) / HEARING_RANGE, 0.0D, 1.0D);
        this.targetVolume = Mth.clamp(loud / Math.max(attenuation, 0.06F), 0.0F, 1.0F);
        this.targetPitch = Mth.clamp(this.computePitch(ramp, age, life) * this.pitchScale, 0.5F, 2.0F);
        if (!this.started) {
            this.volume = this.targetVolume;
            this.pitch = this.targetPitch;
            this.started = true;
        } else {
            this.volume += (this.targetVolume - this.volume) * 0.2F;
            this.pitch += (this.targetPitch - this.pitch) * 0.1F;
        }
    }

    private float computePitch(float ramp, int age, int life) {
        float element = switch (this.typhoon.getElement()) {
            case WIND -> 1.06F;
            case STORM -> 1.02F;
            case ABYSS -> 0.88F;
            case NETHER -> 0.94F;
            default -> 1.0F;
        };
        if (this.typhoon.isWaterForm()) {
            element *= 0.90F;
        }
        float stress = (age >= life - 40 && age < life - TyphoonEntity.BURST_LEAD) ? 1.06F : 1.0F;
        return (0.86F + 0.14F * ramp) * element * stress;
    }

    private float baseLoudness(double distance) {
        double calm = this.typhoon.effectiveCalmRadius();
        double radius = this.typhoon.getStormRadius();
        if (distance <= calm) {
            return 0.35F;
        }
        if (distance <= calm + 4.0D) {
            return Mth.lerp((float) ((distance - calm) / 4.0D), 0.35F, 0.95F);
        }
        if (distance <= radius) {
            return 0.95F;
        }
        if (distance <= radius * 4.0D) {
            return Mth.lerp((float) ((distance - radius) / (radius * 3.0D)), 0.95F, 0.40F);
        }
        double far = Mth.clamp((distance - radius * 4.0D) / (radius * 4.0D), 0.0D, 1.0D);
        return Mth.lerp((float) far, 0.40F, 0.10F);
    }

    private double listenerDistance() {
        Player player = Minecraft.getInstance().player;
        if (player == null) {
            return HEARING_RANGE * 2.0D;
        }
        double dx = player.getX() - this.typhoon.getX();
        double dy = player.getY() - this.typhoon.getY();
        double dz = player.getZ() - this.typhoon.getZ();
        return Math.sqrt(dx * dx + dy * dy * 0.5D + dz * dz);
    }
}
