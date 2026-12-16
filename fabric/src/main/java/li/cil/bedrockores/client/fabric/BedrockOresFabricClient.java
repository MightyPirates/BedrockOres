/* SPDX-License-Identifier: MIT */

package li.cil.bedrockores.client.fabric;

import li.cil.bedrockores.client.ClientSetup;
import li.cil.bedrockores.client.render.InfoRenderer;
import li.cil.bedrockores.client.render.fabric.BedrockOreUnbakedModel;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.model.loading.v1.CustomUnbakedBlockStateModel;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;

public final class BedrockOresFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientSetup.initialize();

        CustomUnbakedBlockStateModel.register(BedrockOreUnbakedModel.ID, BedrockOreUnbakedModel.CODEC);

        LevelRenderEvents.COLLECT_SUBMITS.register(context -> InfoRenderer.render(
                context.poseStack(),
                context.levelState().cameraRenderState,
                context.submitNodeCollector()));
    }
}
