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

public class AltarGatherParticleOption implements ParticleOptions {

    public static final Codec<AltarGatherParticleOption> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.FLOAT.fieldOf("red").forGetter(d -> d.red),
            Codec.FLOAT.fieldOf("green").forGetter(d -> d.green),
            Codec.FLOAT.fieldOf("blue").forGetter(d -> d.blue),
            Codec.INT.fieldOf("width").forGetter(d -> d.width),
            Codec.FLOAT.fieldOf("height").forGetter(d -> d.height),
            Codec.INT.fieldOf("life").forGetter(d -> d.life),
            Codec.DOUBLE.fieldOf("targetX").forGetter(d -> d.targetX),
            Codec.DOUBLE.fieldOf("targetY").forGetter(d -> d.targetY),
            Codec.DOUBLE.fieldOf("targetZ").forGetter(d -> d.targetZ))
            .apply(instance, AltarGatherParticleOption::new));

    public static final Deserializer<AltarGatherParticleOption> DESERIALIZER = new Deserializer<>() {
        @Override
        public AltarGatherParticleOption fromCommand(ParticleType<AltarGatherParticleOption> type, StringReader reader)
                throws CommandSyntaxException {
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
            double targetX = reader.readDouble();
            reader.expect(' ');
            double targetY = reader.readDouble();
            reader.expect(' ');
            double targetZ = reader.readDouble();
            return new AltarGatherParticleOption(red, green, blue, width, height, life, targetX, targetY, targetZ);
        }

        @Override
        public AltarGatherParticleOption fromNetwork(ParticleType<AltarGatherParticleOption> type,
                FriendlyByteBuf buffer) {
            return new AltarGatherParticleOption(buffer.readFloat(), buffer.readFloat(), buffer.readFloat(),
                    buffer.readInt(), buffer.readFloat(), buffer.readInt(),
                    buffer.readDouble(), buffer.readDouble(), buffer.readDouble());
        }
    };

    private final float red;
    private final float green;
    private final float blue;
    private final int width;
    private final float height;
    private final int life;
    private final double targetX;
    private final double targetY;
    private final double targetZ;

    public AltarGatherParticleOption(float red, float green, float blue, int width, float height, int life,
            double targetX, double targetY, double targetZ) {
        this.red = red;
        this.green = green;
        this.blue = blue;
        this.width = width;
        this.height = height;
        this.life = life;
        this.targetX = targetX;
        this.targetY = targetY;
        this.targetZ = targetZ;
    }

    public AltarGatherParticleOption(ColorUtil color, int width, float height, int life,
            double targetX, double targetY, double targetZ) {
        this(color.red(), color.green(), color.blue(), width, height, life, targetX, targetY, targetZ);
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buffer) {
        buffer.writeFloat(this.red);
        buffer.writeFloat(this.green);
        buffer.writeFloat(this.blue);
        buffer.writeInt(this.width);
        buffer.writeFloat(this.height);
        buffer.writeInt(this.life);
        buffer.writeDouble(this.targetX);
        buffer.writeDouble(this.targetY);
        buffer.writeDouble(this.targetZ);
    }

    @Override
    public String writeToString() {
        return String.format(Locale.ROOT, "%s %.2f %.2f %.2f %d %.2f %d %.2f %.2f %.2f",
                BuiltInRegistries.PARTICLE_TYPE.getKey(this.getType()), this.red, this.green, this.blue,
                this.width, this.height, this.life, this.targetX, this.targetY, this.targetZ);
    }

    @Override
    public ParticleType<AltarGatherParticleOption> getType() {
        return ModParticleTypes.ALTAR_GATHER.get();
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

    public double getTargetX() {
        return this.targetX;
    }

    public double getTargetY() {
        return this.targetY;
    }

    public double getTargetZ() {
        return this.targetZ;
    }
}
