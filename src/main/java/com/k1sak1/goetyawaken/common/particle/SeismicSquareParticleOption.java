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

public class SeismicSquareParticleOption implements ParticleOptions {

    public static final ColorUtil WAVE_GOLD = new ColorUtil(1.0F, 0.72F, 0.24F);

    public static final Codec<SeismicSquareParticleOption> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.FLOAT.fieldOf("red").forGetter(option -> option.red),
            Codec.FLOAT.fieldOf("green").forGetter(option -> option.green),
            Codec.FLOAT.fieldOf("blue").forGetter(option -> option.blue),
            Codec.FLOAT.fieldOf("halfSize").forGetter(option -> option.halfSize),
            Codec.FLOAT.fieldOf("height").forGetter(option -> option.height),
            Codec.FLOAT.fieldOf("band").forGetter(option -> option.band),
            Codec.FLOAT.fieldOf("phase").forGetter(option -> option.phase),
            Codec.INT.fieldOf("lifespan").forGetter(option -> option.lifespan))
            .apply(instance, SeismicSquareParticleOption::new));

    public static final Deserializer<SeismicSquareParticleOption> DESERIALIZER = new Deserializer<>() {
        @Override
        public SeismicSquareParticleOption fromCommand(ParticleType<SeismicSquareParticleOption> type,
                StringReader reader) throws CommandSyntaxException {
            reader.expect(' ');
            float red = reader.readFloat();
            reader.expect(' ');
            float green = reader.readFloat();
            reader.expect(' ');
            float blue = reader.readFloat();
            reader.expect(' ');
            float halfSize = reader.readFloat();
            reader.expect(' ');
            float height = reader.readFloat();
            reader.expect(' ');
            float band = reader.readFloat();
            reader.expect(' ');
            float phase = reader.readFloat();
            reader.expect(' ');
            int lifespan = reader.readInt();
            return new SeismicSquareParticleOption(red, green, blue, halfSize, height, band, phase, lifespan);
        }

        @Override
        public SeismicSquareParticleOption fromNetwork(ParticleType<SeismicSquareParticleOption> type,
                FriendlyByteBuf buffer) {
            return new SeismicSquareParticleOption(buffer.readFloat(), buffer.readFloat(), buffer.readFloat(),
                    buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat(),
                    buffer.readInt());
        }
    };

    private final float red;
    private final float green;
    private final float blue;
    private final float halfSize;
    private final float height;
    private final float band;
    private final float phase;
    private final int lifespan;

    public SeismicSquareParticleOption(float red, float green, float blue, float halfSize, float height, float band,
            float phase, int lifespan) {
        this.red = red;
        this.green = green;
        this.blue = blue;
        this.halfSize = halfSize;
        this.height = height;
        this.band = band;
        this.phase = phase;
        this.lifespan = lifespan;
    }

    public SeismicSquareParticleOption(ColorUtil color, float halfSize, float height, float band, float phase,
            int lifespan) {
        this(color.red, color.green, color.blue, halfSize, height, band, phase, lifespan);
    }

    public SeismicSquareParticleOption(ColorUtil color, float halfSize, float height, float band, int lifespan) {
        this(color, halfSize, height, band, 0.0F, lifespan);
    }

    public static SeismicSquareParticleOption waveIndicator(float halfSize, float height, float band, float phase,
            int lifespan) {
        return new SeismicSquareParticleOption(WAVE_GOLD, halfSize, height, band, phase, lifespan);
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buffer) {
        buffer.writeFloat(this.red);
        buffer.writeFloat(this.green);
        buffer.writeFloat(this.blue);
        buffer.writeFloat(this.halfSize);
        buffer.writeFloat(this.height);
        buffer.writeFloat(this.band);
        buffer.writeFloat(this.phase);
        buffer.writeInt(this.lifespan);
    }

    @Override
    public String writeToString() {
        return String.format(Locale.ROOT, "%s %.2f %.2f %.2f %.2f %.2f %.2f %.2f %s",
                BuiltInRegistries.PARTICLE_TYPE.getKey(this.getType()), this.red, this.green, this.blue,
                this.halfSize, this.height, this.band, this.phase, this.lifespan);
    }

    @Override
    public ParticleType<SeismicSquareParticleOption> getType() {
        return ModParticleTypes.SEISMIC_SQUARE.get();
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

    public float getHalfSize() {
        return this.halfSize;
    }

    public float getHeight() {
        return this.height;
    }

    public float getBand() {
        return this.band;
    }

    public float getPhase() {
        return this.phase;
    }

    public int getLifespan() {
        return this.lifespan;
    }
}
