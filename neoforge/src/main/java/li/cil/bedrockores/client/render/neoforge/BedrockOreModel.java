/* SPDX-License-Identifier: MIT */

package li.cil.bedrockores.client.render.neoforge;

import li.cil.bedrockores.common.block.entity.BedrockOreBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.DynamicBlockStateModel;

import javax.annotation.Nullable;
import java.util.List;

public final class BedrockOreModel implements DynamicBlockStateModel {
    private final Material.Baked particle;

    public BedrockOreModel(final Material.Baked particle) {
        this.particle = particle;
    }

    // --------------------------------------------------------------------- //

    @Override
    public void collectParts(final BlockAndTintGetter level, final BlockPos pos, final BlockState state, final RandomSource random, final List<BlockStateModelPart> parts) {
        final var oreState = getOreBlockState(level, pos);
        if (oreState == null) {
            return;
        }

        getModel(oreState).collectParts(level, pos, oreState, random, parts);
    }

    @Override
    @SuppressWarnings("deprecation")
    public Material.Baked particleMaterial() {
        return particle;
    }

    @Override
    @SuppressWarnings("deprecation")
    public int materialFlags() {
        return 0;
    }

    @Override
    public Material.Baked particleMaterial(final BlockAndTintGetter level, final BlockPos pos, final BlockState state) {
        final var oreState = getOreBlockState(level, pos);
        return oreState == null ? particle : getModel(oreState).particleMaterial(level, pos, oreState);
    }

    @Override
    public int materialFlags(final BlockAndTintGetter level, final BlockPos pos, final BlockState state) {
        final var oreState = getOreBlockState(level, pos);
        return oreState == null ? 0 : getModel(oreState).materialFlags(level, pos, oreState);
    }

    @Nullable
    @Override
    public Object createGeometryKey(final BlockAndTintGetter level, final BlockPos pos, final BlockState state, final RandomSource random) {
        return getOreBlockState(level, pos);
    }

    // --------------------------------------------------------------------- //

    private static BlockStateModel getModel(final BlockState state) {
        return Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(state);
    }

    @Nullable
    private static BlockState getOreBlockState(final BlockAndTintGetter level, final BlockPos pos) {
        if (!(level.getBlockEntity(pos) instanceof final BedrockOreBlockEntity bedrockOre)) {
            return null;
        }

        final var oreState = bedrockOre.getOreBlockState();
        return oreState.isAir() ? null : oreState;
    }
}
