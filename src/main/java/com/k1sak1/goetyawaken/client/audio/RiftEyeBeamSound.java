package com.k1sak1.goetyawaken.client.audio;

import com.k1sak1.goetyawaken.common.entities.hostile.illager.prophet.RiftEye;
import com.k1sak1.goetyawaken.init.ModSounds;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

public class RiftEyeBeamSound extends AbstractTickableSoundInstance {

    private final RiftEye eye;

    public RiftEyeBeamSound(RiftEye eye) {
        super(ModSounds.RIFT_EYE_BEAM.get(), SoundSource.PLAYERS, RandomSource.create());
        this.eye = eye;
        this.looping = true;
        this.delay = 0;
        this.volume = 1.4F;
        this.pitch = 1.0F;
        this.applyPosition();
    }

    @Override
    public void tick() {
        if (this.eye.isRemoved() || !this.eye.isFocusMode() || this.eye.getStage() != 1) {
            this.stop();
            return;
        }
        this.applyPosition();
    }

    private void applyPosition() {
        this.x = this.eye.getX();
        this.y = this.eye.getY();
        this.z = this.eye.getZ();
    }
}
