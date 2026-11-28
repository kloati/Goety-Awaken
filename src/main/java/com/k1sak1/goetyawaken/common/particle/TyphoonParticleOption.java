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

public class TyphoonParticleOption implements ParticleOptions {

    public static final Codec<TyphoonParticleOption> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.FLOAT.fieldOf("r").forGetter(d -> d.red),
            Codec.FLOAT.fieldOf("g").forGetter(d -> d.green),
            Codec.FLOAT.fieldOf("b").forGetter(d -> d.blue),
            Codec.INT.fieldOf("sample").forGetter(d -> d.sample),
            Codec.FLOAT.fieldOf("height").forGetter(d -> d.height),
            Codec.INT.fieldOf("life").forGetter(d -> d.life),
            Codec.FLOAT.fieldOf("cX").forGetter(d -> d.centerX),
            Codec.FLOAT.fieldOf("cZ").forGetter(d -> d.centerZ),
            Codec.FLOAT.fieldOf("yaw").forGetter(d -> d.yaw),
            Codec.FLOAT.fieldOf("radius").forGetter(d -> d.radius),
            Codec.FLOAT.fieldOf("yawSpeed").forGetter(d -> d.yawSpeed),
            Codec.FLOAT.fieldOf("radiusSpeed").forGetter(d -> d.radiusSpeed),
            Codec.FLOAT.fieldOf("riseSpeed").forGetter(d -> d.riseSpeed))
            .apply(instance, TyphoonParticleOption::new));

    public static final Deserializer<TyphoonParticleOption> DESERIALIZER = new Deserializer<>() {
        @Override
        public TyphoonParticleOption fromCommand(ParticleType<TyphoonParticleOption> type, StringReader reader)
                throws CommandSyntaxException {
            reader.expect(' ');
            float red = reader.readFloat();
            reader.expect(' ');
            float green = reader.readFloat();
            reader.expect(' ');
            float blue = reader.readFloat();
            reader.expect(' ');
            int sample = reader.readInt();
            reader.expect(' ');
            float height = reader.readFloat();
            reader.expect(' ');
            int life = reader.readInt();
            reader.expect(' ');
            float centerX = reader.readFloat();
            reader.expect(' ');
            float centerZ = reader.readFloat();
            reader.expect(' ');
            float yaw = reader.readFloat();
            reader.expect(' ');
            float radius = reader.readFloat();
            reader.expect(' ');
            float yawSpeed = reader.readFloat();
            reader.expect(' ');
            float radiusSpeed = reader.readFloat();
            reader.expect(' ');
            float riseSpeed = reader.readFloat();
            return new TyphoonParticleOption(red, green, blue, sample, height, life, centerX, centerZ, yaw, radius,
                    yawSpeed, radiusSpeed, riseSpeed);
        }

        @Override
        public TyphoonParticleOption fromNetwork(ParticleType<TyphoonParticleOption> type, FriendlyByteBuf buffer) {
            return new TyphoonParticleOption(buffer.readFloat(), buffer.readFloat(), buffer.readFloat(),
                    buffer.readInt(), buffer.readFloat(), buffer.readInt(), buffer.readFloat(), buffer.readFloat(),
                    buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat(),
                    buffer.readFloat());
        }
    };

    private final float red;
    private final float green;
    private final float blue;
    private final int sample;
    private final float height;
    private final int life;
    private final float centerX;
    private final float centerZ;
    private final float yaw;
    private final float radius;
    private final float yawSpeed;
    private final float radiusSpeed;
    private final float riseSpeed;

    public TyphoonParticleOption(float red, float green, float blue, int sample, float height, int life,
            float centerX, float centerZ, float yaw, float radius, float yawSpeed, float radiusSpeed,
            float riseSpeed) {
        this.red = red;
        this.green = green;
        this.blue = blue;
        this.sample = sample;
        this.height = height;
        this.life = life;
        this.centerX = centerX;
        this.centerZ = centerZ;
        this.yaw = yaw;
        this.radius = radius;
        this.yawSpeed = yawSpeed;
        this.radiusSpeed = radiusSpeed;
        this.riseSpeed = riseSpeed;
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buffer) {
        buffer.writeFloat(this.red);
        buffer.writeFloat(this.green);
        buffer.writeFloat(this.blue);
        buffer.writeInt(this.sample);
        buffer.writeFloat(this.height);
        buffer.writeInt(this.life);
        buffer.writeFloat(this.centerX);
        buffer.writeFloat(this.centerZ);
        buffer.writeFloat(this.yaw);
        buffer.writeFloat(this.radius);
        buffer.writeFloat(this.yawSpeed);
        buffer.writeFloat(this.radiusSpeed);
        buffer.writeFloat(this.riseSpeed);
    }

    @Override
    public String writeToString() {
        return String.format(Locale.ROOT, "%s %.2f %.2f %.2f %d %.2f %d %.2f %.2f %.2f %.2f %.2f %.2f %.2f",
                BuiltInRegistries.PARTICLE_TYPE.getKey(this.getType()), this.red, this.green, this.blue,
                this.sample, this.height, this.life, this.centerX, this.centerZ, this.yaw, this.radius,
                this.yawSpeed, this.radiusSpeed, this.riseSpeed);
    }

    @Override
    public ParticleType<TyphoonParticleOption> getType() {
        return ModParticleTypes.TYPHOON.get();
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

    public int getSample() {
        return this.sample;
    }

    public float getHeight() {
        return this.height;
    }

    public int getLife() {
        return this.life;
    }

    public float getCenterX() {
        return this.centerX;
    }

    public float getCenterZ() {
        return this.centerZ;
    }

    public float getYaw() {
        return this.yaw;
    }

    public float getRadius() {
        return this.radius;
    }

    public float getYawSpeed() {
        return this.yawSpeed;
    }

    public float getRadiusSpeed() {
        return this.radiusSpeed;
    }

    public float getRiseSpeed() {
        return this.riseSpeed;
    }
}
