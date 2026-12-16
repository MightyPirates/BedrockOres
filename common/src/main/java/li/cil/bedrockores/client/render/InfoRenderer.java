/* SPDX-License-Identifier: MIT */

package li.cil.bedrockores.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import li.cil.bedrockores.common.block.entity.BlockEntityWithInfo;
import li.cil.bedrockores.common.config.Settings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class InfoRenderer {
    private static final Vec3 LABEL_ATTACHMENT = new Vec3(0.5, 1, 0.5);

    public static void render(final PoseStack stack, final CameraRenderState camera, final SubmitNodeCollector collector) {
        final var mc = Minecraft.getInstance();
        final var player = mc.player;
        if (player == null) {
            return;
        }

        final var level = player.level();

        if (Settings.uiOnlyWhenSneaking.get() && !player.isCrouching()) {
            return;
        }

        if (!(mc.hitResult instanceof final BlockHitResult hit)) {
            return;
        }

        final var blockPos = hit.getBlockPos();
        if (!(level.getBlockEntity(blockPos) instanceof final BlockEntityWithInfo info)) {
            return;
        }

        final var text = info.getLookAtInfo();
        if (text == null) {
            return;
        }

        stack.pushPose();

        stack.translate(
                blockPos.getX() - camera.pos.x,
                blockPos.getY() - camera.pos.y,
                blockPos.getZ() - camera.pos.z);

        collector.submitNameTag(stack, LABEL_ATTACHMENT, 0, text, true, LightCoordsUtil.FULL_BRIGHT, camera);

        stack.popPose();
    }

    private InfoRenderer() {
    }
}
