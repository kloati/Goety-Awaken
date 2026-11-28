package com.k1sak1.goetyawaken.common.particle;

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

public class ProphetLightningParticleOption implements ParticleOptions {

    public static final int REVEAL_TICKS = 3;

    public static final Deserializer<ProphetLightningParticleOption> DESERIALIZER = new Deserializer<ProphetLightningParticleOption>() {
        @Override
        public ProphetLightningParticleOption fromCommand(ParticleType<ProphetLightningParticleOption> particleType,
                StringReader reader) throws CommandSyntaxException {
            reader.expect(' ');
            float r = (float) reader.readDouble();
            reader.expect(' ');
            float g = (float) reader.readDouble();
            reader.expect(' ');
            float b = (float) reader.readDouble();
            reader.expect(' ');
            int duration = reader.readInt();
            reader.expect(' ');
            float height = (float) reader.readDouble();
            reader.expect(' ');
            float width = (float) reader.readDouble();
            reader.expect(' ');
            float thickness = (float) reader.readDouble();
            return new ProphetLightningParticleOption(r, g, b, duration, height, width, thickness);
        }

        @Override
        public ProphetLightningParticleOption fromNetwork(ParticleType<ProphetLightningParticleOption> particleType,
                FriendlyByteBuf buffer) {
            return new ProphetLightningParticleOption(buffer.readFloat(), buffer.readFloat(), buffer.readFloat(),
                    buffer.readInt(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat());
        }
    };

    public static final Codec<ProphetLightningParticleOption> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.FLOAT.fieldOf("r").forGetter(ProphetLightningParticleOption::getR),
            Codec.FLOAT.fieldOf("g").forGetter(ProphetLightningParticleOption::getG),
            Codec.FLOAT.fieldOf("b").forGetter(ProphetLightningParticleOption::getB),
            Codec.INT.fieldOf("duration").forGetter(ProphetLightningParticleOption::getDuration),
            Codec.FLOAT.fieldOf("height").forGetter(ProphetLightningParticleOption::getHeight),
            Codec.FLOAT.fieldOf("width").forGetter(ProphetLightningParticleOption::getWidth),
            Codec.FLOAT.fieldOf("thickness").forGetter(ProphetLightningParticleOption::getThickness)
    ).apply(instance, ProphetLightningParticleOption::new));

    private final float r;
    private final float g;
    private final float b;
    private final int duration;
    private final float height;
    private final float width;
    private final float thickness;

    public ProphetLightningParticleOption(float r, float g, float b, int duration, float height, float width,
            float thickness) {
        this.r = r;
        this.g = g;
        this.b = b;
        this.duration = duration;
        this.height = height;
        this.width = width;
        this.thickness = thickness;
    }

    @Override
    public ParticleType<?> getType() {
        return ModParticleTypes.PROPHET_LIGHTNING.get();
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buffer) {
        buffer.writeFloat(this.r);
        buffer.writeFloat(this.g);
        buffer.writeFloat(this.b);
        buffer.writeInt(this.duration);
        buffer.writeFloat(this.height);
        buffer.writeFloat(this.width);
        buffer.writeFloat(this.thickness);
    }

    @Override
    public String writeToString() {
        return String.format(Locale.ROOT, "%s %.3f %.3f %.3f %d %.2f %.2f %.2f",
                BuiltInRegistries.PARTICLE_TYPE.getKey(this.getType()), this.r, this.g, this.b, this.duration,
                this.height, this.width, this.thickness);
    }

    public float getR() {
        return this.r;
    }

    public float getG() {
        return this.g;
    }

    public float getB() {
        return this.b;
    }

    public int getDuration() {
        return this.duration;
    }

    public float getHeight() {
        return this.height;
    }

    public float getWidth() {
        return this.width;
    }

    public float getThickness() {
        return this.thickness;
    }
}