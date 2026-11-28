package com.k1sak1.goetyawaken.client.audio;

import com.Polarice3.Goety.utils.ControlledAnimation;
import com.Polarice3.Goety.utils.MiscCapHelper;
import com.Polarice3.Goety.init.ModTags;
import com.k1sak1.goetyawaken.client.ClientEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;

public class BossLoopMusic extends AbstractTickableSoundInstance {
    protected final Mob mobEntity;
    private final float trueVolume;
    private int ticksExisted = 0;
    private int timeUntilFade;
    private ControlledAnimation volumeControl;
    protected SoundEvent postBossMusic;
    private boolean finished = false;

    public BossLoopMusic(SoundEvent soundEvent, Mob mobEntity) {
        this(soundEvent, null, mobEntity, 1.0F, 1.0F);
    }

    public BossLoopMusic(SoundEvent soundEvent, SoundEvent postBossMusic, Mob mobEntity, float volume, float pitch) {
        super(soundEvent, SoundSource.RECORDS, SoundInstance.createUnseededRandom());
        this.mobEntity = mobEntity;
        this.postBossMusic = postBossMusic;
        this.x = mobEntity.getX();
        this.y = mobEntity.getY();
        this.z = mobEntity.getZ();
        this.looping = true;
        this.delay = 0;
        this.volumeControl = new ControlledAnimation(40);
        this.volumeControl.setTimer(20);
        this.volume = this.volumeControl.getAnimationFraction();
        this.trueVolume = volume;
        this.pitch = pitch;
        this.timeUntilFade = 80;
    }

    public Mob getMobEntity() {
        return this.mobEntity;
    }

    public boolean canPlaySound() {
        return ClientEvents.BOSS_MUSIC == this;
    }

    @Override
    public void tick() {
        if (this.finished) {
            return;
        }
        if (!com.Polarice3.Goety.config.MainConfig.BossMusic.get() || ClientEvents.BOSS_MUSIC != this) {
            this.finish();
            return;
        }
        boolean target = isBossInCombat();

        if (!target || this.mobEntity.isRemoved() || this.mobEntity.isDeadOrDying() || !this.mobEntity.isAlive()) {
            if (this.mobEntity.isDeadOrDying()) {
                this.timeUntilFade = 0;
            }

            if (this.timeUntilFade > 0) {
                this.timeUntilFade--;
            } else {
                this.volumeControl.decreaseTimer();
            }
        } else {
            this.volumeControl.increaseTimer();
            this.timeUntilFade = 60;
        }

        this.x = this.mobEntity.getX();
        this.y = this.mobEntity.getY();
        this.z = this.mobEntity.getZ();

        this.volume = this.volumeControl.getAnimationFraction() * this.trueVolume;

        if (this.volumeControl.getAnimationFraction() < 0.025) {
            this.finish();
            return;
        }

        if (this.ticksExisted % 100 == 0) {
            Minecraft.getInstance().getMusicManager().stopPlaying();
        }
        this.ticksExisted++;
    }

    private void finish() {
        if (this.finished) {
            return;
        }
        this.finished = true;
        boolean died = this.mobEntity.isDeadOrDying();
        if (ClientEvents.BOSS_MUSIC == this) {
            ClientEvents.BOSS_MUSIC = null;
        }
        this.stop();
        if (died && this.postBossMusic != null && com.Polarice3.Goety.config.MainConfig.BossMusic.get()) {
            com.Polarice3.Goety.client.events.ClientEvents.queuePostBossMusic(
                    new com.Polarice3.Goety.client.audio.PostBossMusic(this.postBossMusic, this.mobEntity,
                            this.trueVolume, this.pitch));
        }
    }

    private boolean isBossInCombat() {
        if (this.mobEntity.isNoAi()) {
            return false;
        }

        var target = MiscCapHelper.getMobTarget(this.mobEntity);
        if (!this.mobEntity.isAggressive() && target == null) {
            return false;
        }

        boolean targetingPlayer = target instanceof Player;
        boolean targetingPlayerPet = target instanceof OwnableEntity ownable && ownable.getOwner() instanceof Player;
        boolean globalMusicBoss = this.mobEntity.getType().is(ModTags.EntityTypes.GLOBAL_MUSIC_BOSS);

        return targetingPlayer || targetingPlayerPet || globalMusicBoss;
    }
}
