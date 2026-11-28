package com.k1sak1.goetyawaken.common.particle;

import com.Polarice3.Goety.utils.ColorUtil;
import com.k1sak1.goetyawaken.init.ModParticleTypes;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;

import java.util.Locale;

public class SeismicGatherParticleOption implements ParticleOptions {

    public static final Codec<SeismicGatherParticleOption> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.FLOAT.fieldOf("red").forGetter(d -> d.red),
            Codec.FLOAT.fieldOf("green").forGetter(d -> d.green),
            Codec.FLOAT.fieldOf("blue").forGetter(d -> d.blue),
            Codec.INT.fieldOf("width").forGetter(d -> d.width),
            Codec.FLOAT.fieldOf("height").forGetter(d -> d.height),
            Codec.INT.fieldOf("life").forGetter(d -> d.life),
            Codec.FLOAT.fieldOf("coreHeight").forGetter(d -> d.coreHeight),
            Codec.INT.fieldOf("ownerId").forGetter(d -> d.ownerId))
            .apply(instance, SeismicGatherParticleOption::new));

    public static final Deserializer<SeismicGatherParticleOption> DESERIALIZER = new Deserializer<>() {
        @Override
        public SeismicGatherParticleOption fromCommand(ParticleType<SeismicGatherParticleOption> type,
                StringReader reader) throws CommandSyntaxException {
            reader.expect(' ');
            float red = reader.readFloat();
            reader.expect(' ');
            float green = reader.readFloat();
            reader.expect(' ');
            float blue = reader.readFloat();
            reader.expect(' ');
            int width = reader.readInt();
            reader.expect(' ');
            float height = reader.readFloat();
            reader.expect(' ');
            int life = reader.readInt();
            reader.expect(' ');
            float coreHeight = reader.readFloat();
            reader.expect(' ');
            int ownerId = reader.readInt();
            return new SeismicGatherParticleOption(red, green, blue, width, height, life, coreHeight, ownerId);
        }

        @Override
        public SeismicGatherParticleOption fromNetwork(ParticleType<SeismicGatherParticleOption> type,
                FriendlyByteBuf buffer) {
            return new SeismicGatherParticleOption(buffer.readFloat(), buffer.readFloat(), buffer.readFloat(),
                    buffer.readInt(), buffer.readFloat(), buffer.readInt(), buffer.readFloat(), buffer.readInt());
        }
    };

    private final float red;
    private final float green;
    private final float blue;
    private final int width;
    private final float height;
    private final int life;
    private final float coreHeight;
    private final int ownerId;

    public SeismicGatherParticleOption(float red, float green, float blue, int width, float height, int life,
            float coreHeight, int ownerId) {
        this.red = red;
        this.green = green;
        this.blue = blue;
        this.width = width;
        this.height = height;
        this.life = life;
        this.coreHeight = coreHeight;
        this.ownerId = ownerId;
    }

    public SeismicGatherParticleOption(ColorUtil color, int width, float height, int life, float coreHeight,
            int ownerId) {
        this(color.red(), color.green(), color.blue(), width, height, life, coreHeight, ownerId);
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buffer) {
        buffer.writeFloat(this.red);
        buffer.writeFloat(this.green);
        buffer.writeFloat(this.blue);
        buffer.writeInt(this.width);
        buffer.writeFloat(this.height);
        buffer.writeInt(this.life);
        buffer.writeFloat(this.coreHeight);
        buffer.writeInt(this.ownerId);
    }

    @Override
    public String writeToString() {
        return String.format(Locale.ROOT, "%s %.2f %.2f %.2f %d %.2f %d %.2f %d",
                BuiltInRegistries.PARTICLE_TYPE.getKey(this.getType()), this.red, this.green, this.blue,
                this.width, this.height, this.life, this.coreHeight, this.ownerId);
    }

    @Override
    public ParticleType<SeismicGatherParticleOption> getType() {
        return ModParticleTypes.SEISMIC_GATHER.get();
    }

    public float getRed() {
        return this.red;
    }

    public float getGreen() {
        return this.green;
    }

    public float getBlue() {
        return this.blue;
    }

    public int getWidth() {
        return this.width;
    }

    public float getHeight() {
        return this.height;
    }

    public int getLife() {
        return this.life;
    }

    public float getCoreHeight() {
        return this.coreHeight;
    }

    public int getOwnerId() {
        return this.ownerId;
    }
}
