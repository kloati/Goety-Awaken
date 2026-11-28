package com.k1sak1.goetyawaken.client.renderer.trail;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Vector3f;

public final class HaloTrailView {

    private final Matrix3f inverseRotation = new Matrix3f();
    private final Vector3f root = new Vector3f();
    private Vec3 origin = Vec3.ZERO;

    public void update(Entity entity, float partialTicks, PoseStack poseStack) {
        this.inverseRotation.set(poseStack.last().pose()).invert();
        poseStack.last().pose().getTranslation(this.root);
        this.origin = entity.getPosition(partialTicks);
    }

    public Vec3 toWorld(PoseStack modelPose) {
        Vector3f offset = modelPose.last().pose().getTranslation(new Vector3f());
        offset.sub(this.root);
        this.inverseRotation.transform(offset);
        return this.origin.add(offset.x, offset.y, offset.z);
    }
}
