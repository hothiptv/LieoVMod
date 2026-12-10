package com.example.examplemod;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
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
        AABB box = shape.isEmpty() ? new AABB(0, 0, 0, 1, 1, 1) : shape.bounds();
        VertexConsumer consumer = event.getMultiBufferSource().getBuffer(RenderType.lines());

        LevelRenderer.renderLineBox(
                event.getPoseStack(),
                consumer,
                box.minX + dx,
                box.minY + dy,
                box.minZ + dz,
                box.maxX + dx,
                box.maxY + dy,
                box.maxZ + dz,
                r, g, b, a
        );
    }
}
