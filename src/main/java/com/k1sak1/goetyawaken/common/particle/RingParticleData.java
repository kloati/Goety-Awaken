package com.k1sak1.goetyawaken.common.particle;

import com.k1sak1.goetyawaken.init.ModParticleTypes;
import java.util.Locale;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;

public class RingParticleData implements ParticleOptions {

    @SuppressWarnings("deprecation")
    public static final Deserializer<RingParticleData> DESERIALIZER = new Deserializer<RingParticleData>() {
        public RingParticleData fromCommand(ParticleType<RingParticleData> particleType,
                com.mojang.brigadier.StringReader reader)
                throws com.mojang.brigadier.exceptions.CommandSyntaxException {
            reader.expect(' ');
            float yaw = (float) reader.readDouble();
            reader.expect(' ');
            float pitch = (float) reader.readDouble();
            reader.expect(' ');
            float r = (float) reader.readDouble();
            reader.expect(' ');
            float g = (float) reader.readDouble();
            reader.expect(' ');
            float b = (float) reader.readDouble();
            reader.expect(' ');
            float a = (float) reader.readDouble();
            reader.expect(' ');
            float scale = (float) reader.readDouble();
            reader.expect(' ');
            int duration = reader.readInt();
            reader.expect(' ');
            boolean facesCamera = reader.readBoolean();
            return new RingParticleData(yaw, pitch, duration, r, g, b, a, scale, facesCamera, RingBehavior.GROW);
        }

        public RingParticleData fromNetwork(ParticleType<RingParticleData> particleType, FriendlyByteBuf buffer) {
            return new RingParticleData(buffer.readFloat(), buffer.readFloat(), buffer.readInt(),
                    buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat(),
                    buffer.readFloat(), buffer.readBoolean(), buffer.readEnum(RingBehavior.class));
        }
    };

    private final float yaw;
    private final float pitch;
    private final float r;
    private final float g;
    private final float b;
    private final float a;
    private final float scale;
    private final int duration;
    private final boolean facesCamera;
    private final RingBehavior behavior;

    public RingParticleData(float yaw, float pitch, int duration, float r, float g, float b, float a, float scale,
            boolean facesCamera, RingBehavior behavior) {
        this.yaw = yaw;
        this.pitch = pitch;
        this.r = r;
        this.g = g;
        this.b = b;
        this.a = a;
        this.scale = scale;
        this.duration = duration;
        this.facesCamera = facesCamera;
        this.behavior = behavior;
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buffer) {
        buffer.writeFloat(this.yaw);
        buffer.writeFloat(this.pitch);
        buffer.writeInt(this.duration);
        buffer.writeFloat(this.r);
        buffer.writeFloat(this.g);
        buffer.writeFloat(this.b);
        buffer.writeFloat(this.a);
        buffer.writeFloat(this.scale);
        buffer.writeBoolean(this.facesCamera);
        buffer.writeEnum(this.behavior);
    }

    @Override
    public String writeToString() {
        return String.format(Locale.ROOT, "%s %.2f %.2f %.2f %.2f %.2f %.2f %.2f %d %b %s",
                net.minecraft.core.registries.BuiltInRegistries.PARTICLE_TYPE.getKey(this.getType()),
                this.yaw, this.pitch, this.r, this.g, this.b, this.scale, this.a,
                this.duration, this.facesCamera, this.behavior);
    }

    @Override
    public ParticleType<RingParticleData> getType() {
        return ModParticleTypes.RING.get();
    }

    public float getYaw() {
        return this.yaw;
    }

    public float getPitch() {
        return this.pitch;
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

    public float getA() {
        return this.a;
    }

    public float getScale() {
        return this.scale;
    }

    public int getDuration() {
        return this.duration;
    }

    public boolean getFacesCamera() {
        return this.facesCamera;
    }

    public RingBehavior getBehavior() {
        return this.behavior;
    }

    public static com.mojang.serialization.Codec<RingParticleData> CODEC(ParticleType<RingParticleData> particleType) {
        return com.mojang.serialization.codecs.RecordCodecBuilder.create((codecBuilder) -> codecBuilder.group(
                com.mojang.serialization.Codec.FLOAT.fieldOf("yaw").forGetter(RingParticleData::getYaw),
                com.mojang.serialization.Codec.FLOAT.fieldOf("pitch").forGetter(RingParticleData::getPitch),
                com.mojang.serialization.Codec.FLOAT.fieldOf("r").forGetter(RingParticleData::getR),
                com.mojang.serialization.Codec.FLOAT.fieldOf("g").forGetter(RingParticleData::getG),
                com.mojang.serialization.Codec.FLOAT.fieldOf("b").forGetter(RingParticleData::getB),
                com.mojang.serialization.Codec.FLOAT.fieldOf("a").forGetter(RingParticleData::getA),
                com.mojang.serialization.Codec.FLOAT.fieldOf("scale").forGetter(RingParticleData::getScale),
                com.mojang.serialization.Codec.INT.fieldOf("duration").forGetter(RingParticleData::getDuration),
                com.mojang.serialization.Codec.BOOL.fieldOf("facesCamera").forGetter(RingParticleData::getFacesCamera),
                com.mojang.serialization.Codec.STRING.fieldOf("behavior")
                        .forGetter((ringData) -> ringData.getBehavior().toString()))
                .apply(codecBuilder,
                        (yaw, pitch, r, g, b, a, scale, duration, facesCamera, behavior) -> new RingParticleData(yaw,
                                pitch, duration, r, g, b, a, scale, facesCamera,
                                RingBehavior.valueOf(behavior))));
    }
}
