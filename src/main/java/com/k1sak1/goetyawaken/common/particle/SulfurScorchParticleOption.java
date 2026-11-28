package com.k1sak1.goetyawaken.common.particle;

import com.k1sak1.goetyawaken.init.ModParticleTypes;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;

import java.util.Locale;

public class SulfurScorchParticleOption implements ParticleOptions {

    public static final Codec<SulfurScorchParticleOption> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Direction.CODEC.fieldOf("face").forGetter(option -> option.face),
            Codec.FLOAT.fieldOf("rotation").forGetter(option -> option.rotation),
            Codec.FLOAT.fieldOf("scale").forGetter(option -> option.scale),
            Codec.INT.fieldOf("life").forGetter(option -> option.life))
            .apply(instance, SulfurScorchParticleOption::new));

    public static final Deserializer<SulfurScorchParticleOption> DESERIALIZER = new Deserializer<>() {
        @Override
        public SulfurScorchParticleOption fromCommand(ParticleType<SulfurScorchParticleOption> type,
                StringReader reader) throws CommandSyntaxException {
            reader.expect(' ');
            Direction face = Direction.from3DDataValue(reader.readInt());
            reader.expect(' ');
            float rotation = reader.readFloat();
            reader.expect(' ');
            float scale = reader.readFloat();
            reader.expect(' ');
            int life = reader.readInt();
            return new SulfurScorchParticleOption(face, rotation, scale, life);
        }

        @Override
        public SulfurScorchParticleOption fromNetwork(ParticleType<SulfurScorchParticleOption> type,
                FriendlyByteBuf buffer) {
            return new SulfurScorchParticleOption(buffer.readEnum(Direction.class), buffer.readFloat(),
                    buffer.readFloat(), buffer.readInt());
        }
    };

    private final Direction face;
    private final float rotation;
    private final float scale;
    private final int life;

    public SulfurScorchParticleOption(Direction face, float rotation, float scale, int life) {
        this.face = face;
        this.rotation = rotation;
        this.scale = scale;
        this.life = life;
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buffer) {
        buffer.writeEnum(this.face);
        buffer.writeFloat(this.rotation);
        buffer.writeFloat(this.scale);
        buffer.writeInt(this.life);
    }

    @Override
    public String writeToString() {
        return String.format(Locale.ROOT, "%s %s %.3f %.3f %d",
                BuiltInRegistries.PARTICLE_TYPE.getKey(this.getType()), this.face.getName(), this.rotation,
                this.scale, this.life);
    }

    @Override
    public ParticleType<SulfurScorchParticleOption> getType() {
        return ModParticleTypes.SULFUR_SCORCH.get();
    }

    public Direction getFace() {
        return this.face;
    }

    public float getRotation() {
        return this.rotation;
    }

    public float getScale() {
        return this.scale;
    }

    public int getLife() {
        return this.life;
    }
}
