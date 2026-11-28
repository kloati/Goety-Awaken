package com.k1sak1.goetyawaken.common.particle;

import com.k1sak1.goetyawaken.init.ModParticleTypes;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

import java.util.Locale;

public class TyphoonElementParticleOption implements ParticleOptions {

    public static final Codec<TyphoonElementParticleOption> CODEC = RecordCodecBuilder.create(instance -> instance
            .group(
                    ParticleTypes.CODEC.fieldOf("inner").forGetter(d -> d.inner),
                    Codec.FLOAT.fieldOf("cX").forGetter(d -> d.centerX),
                    Codec.FLOAT.fieldOf("cZ").forGetter(d -> d.centerZ),
                    Codec.FLOAT.fieldOf("yaw").forGetter(d -> d.yaw),
                    Codec.FLOAT.fieldOf("radius").forGetter(d -> d.radius),
                    Codec.FLOAT.fieldOf("yawSpeed").forGetter(d -> d.yawSpeed),
                    Codec.FLOAT.fieldOf("radiusSpeed").forGetter(d -> d.radiusSpeed),
                    Codec.FLOAT.fieldOf("riseSpeed").forGetter(d -> d.riseSpeed),
                    Codec.INT.fieldOf("life").forGetter(d -> d.life))
            .apply(instance, TyphoonElementParticleOption::new));

    public static final Deserializer<TyphoonElementParticleOption> DESERIALIZER = new Deserializer<>() {
        @Override
        public TyphoonElementParticleOption fromCommand(ParticleType<TyphoonElementParticleOption> type,
                StringReader reader) throws CommandSyntaxException {
            reader.expect(' ');
            ResourceLocation id = ResourceLocation.read(reader);
            ParticleType<?> innerType = BuiltInRegistries.PARTICLE_TYPE.get(id);
            if (innerType == null) {
                throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownArgument().createWithContext(reader);
            }
            ParticleOptions inner = readInnerFromCommand(innerType, reader);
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
            reader.expect(' ');
            int life = reader.readInt();
            return new TyphoonElementParticleOption(inner, centerX, centerZ, yaw, radius, yawSpeed, radiusSpeed,
                    riseSpeed, life);
        }

        @Override
        public TyphoonElementParticleOption fromNetwork(ParticleType<TyphoonElementParticleOption> type,
                FriendlyByteBuf buffer) {
            ParticleOptions inner = readInnerFromNetwork(buffer);
            return new TyphoonElementParticleOption(inner, buffer.readFloat(), buffer.readFloat(),
                    buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat(),
                    buffer.readFloat(), buffer.readInt());
        }
    };

    @SuppressWarnings("unchecked")
    private static ParticleOptions readInnerFromNetwork(FriendlyByteBuf buffer) {
        ParticleType<?> innerType = BuiltInRegistries.PARTICLE_TYPE.byId(buffer.readInt());
        ParticleType<ParticleOptions> casted = (ParticleType<ParticleOptions>) innerType;
        return casted.getDeserializer().fromNetwork(casted, buffer);
    }

    @SuppressWarnings("unchecked")
    private static ParticleOptions readInnerFromCommand(ParticleType<?> innerType, StringReader reader)
            throws CommandSyntaxException {
        ParticleType<ParticleOptions> casted = (ParticleType<ParticleOptions>) innerType;
        return casted.getDeserializer().fromCommand(casted, reader);
    }

    private final ParticleOptions inner;
    private final float centerX;
    private final float centerZ;
    private final float yaw;
    private final float radius;
    private final float yawSpeed;
    private final float radiusSpeed;
    private final float riseSpeed;
    private final int life;

    public TyphoonElementParticleOption(ParticleOptions inner, float centerX, float centerZ, float yaw, float radius,
            float yawSpeed, float radiusSpeed, float riseSpeed, int life) {
        this.inner = inner;
        this.centerX = centerX;
        this.centerZ = centerZ;
        this.yaw = yaw;
        this.radius = radius;
        this.yawSpeed = yawSpeed;
        this.radiusSpeed = radiusSpeed;
        this.riseSpeed = riseSpeed;
        this.life = life;
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buffer) {
        buffer.writeInt(BuiltInRegistries.PARTICLE_TYPE.getId(this.inner.getType()));
        this.inner.writeToNetwork(buffer);
        buffer.writeFloat(this.centerX);
        buffer.writeFloat(this.centerZ);
        buffer.writeFloat(this.yaw);
        buffer.writeFloat(this.radius);
        buffer.writeFloat(this.yawSpeed);
        buffer.writeFloat(this.radiusSpeed);
        buffer.writeFloat(this.riseSpeed);
        buffer.writeInt(this.life);
    }

    @Override
    public String writeToString() {
        return String.format(Locale.ROOT, "%s %s %.2f %.2f %.2f %.2f %.2f %.2f %.2f %d",
                BuiltInRegistries.PARTICLE_TYPE.getKey(this.getType()),
                this.inner.writeToString(), this.centerX, this.centerZ, this.yaw, this.radius,
                this.yawSpeed, this.radiusSpeed, this.riseSpeed, this.life);
    }

    @Override
    public ParticleType<TyphoonElementParticleOption> getType() {
        return ModParticleTypes.TYPHOON_ELEMENT.get();
    }

    public ParticleOptions getInner() {
        return this.inner;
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

    public int getLife() {
        return this.life;
    }
}
