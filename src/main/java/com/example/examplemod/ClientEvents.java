package com.example.examplemod;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;

import java.awt.Color;

@EventBusSubscriber(modid = ExampleMod.MODID, value = Dist.CLIENT)
public class ClientEvents {

    @SubscribeEvent
    public static void onBlockHighlight(RenderHighlightEvent.Block event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;

        BlockPos pos = event.getTarget().getBlockPos();
        BlockState state = mc.level.getBlockState(pos);
        if (state.isAir()) return;

        event.setCanceled(true);

        float r, g, b;
        float a = Config.ALPHA.get().floatValue();

        if (Config.RAINBOW_MODE.get()) {
            double speed = Config.RAINBOW_SPEED.get();
            float hue = (float) ((System.currentTimeMillis() * speed % 3000.0) / 3000.0);
            int rgb = Color.HSBtoRGB(hue, 0.85f, 1.0f);
            r = ((rgb >> 16) & 0xFF) / 255.0f;
            g = ((rgb >> 8) & 0xFF) / 255.0f;
            b = (rgb & 0xFF) / 255.0f;
        } else {
            try {
                Color color = Color.decode(Config.HEX_COLOR.get());
                r = color.getRed() / 255.0f;
                g = color.getGreen() / 255.0f;
                b = color.getBlue() / 255.0f;
            } catch (Exception e) {
                r = 1.0f; g = 1.0f; b = 1.0f;
            }
        }

        Vec3 camPos = event.getCamera().getPosition();
        double dx = pos.getX() - camPos.x;
        double dy = pos.getY() - camPos.y;
        double dz = pos.getZ() - camPos.z;

        VoxelShape shape = state.getShape(mc.level, pos, CollisionContext.of(mc.player));
        PoseStack.Pose pose = event.getPoseStack().last();
        VertexConsumer consumer = event.getMultiBufferSource().getBuffer(RenderType.lines());

        shape.forAllEdges((x1, y1, z1, x2, y2, z2) -> {
            float fx1 = (float) (x1 + dx);
            float fy1 = (float) (y1 + dy);
            float fz1 = (float) (z1 + dz);
            float fx2 = (float) (x2 + dx);
            float fy2 = (float) (y2 + dy);
            float fz2 = (float) (z2 + dz);

            float vx = fx2 - fx1;
            float vy = fy2 - fy1;
            float vz = fz2 - fz1;
            float len = (float) Math.sqrt(vx * vx + vy * vy + vz * vz);
            if (len > 0.0001f) {
                vx /= len;
                vy /= len;
                vz /= len;
            } else {
                vx = 0.0f;
                vy = 1.0f;
                vz = 0.0f;
            }

            consumer.addVertex(pose, fx1, fy1, fz1)
                    .setColor(r, g, b, a)
                    .setNormal(pose, vx, vy, vz);
            consumer.addVertex(pose, fx2, fy2, fz2)
                    .setColor(r, g, b, a)
                    .setNormal(pose, vx, vy, vz);
        });
    }
}
