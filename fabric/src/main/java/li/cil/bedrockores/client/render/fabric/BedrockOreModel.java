/* SPDX-License-Identifier: MIT */

package li.cil.bedrockores.client.render.fabric;

import net.fabricmc.fabric.api.blockgetter.v2.FabricBlockGetter;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.client.renderer.v1.model.FabricBlockStateModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public final class BedrockOreModel implements BlockStateModel, FabricBlockStateModel {
    private static final Direction[] FACES = new Direction[Direction.values().length + 1];

    static {
        System.arraycopy(Direction.values(), 0, FACES, 0, Direction.values().length);
    }

    private final Material.Baked particle;

    public BedrockOreModel(final Material.Baked particle) {
        this.particle = particle;
    }

    // --------------------------------------------------------------------- //
    // FabricBlockStateModel

    @Override
    public void emitQuads(final QuadEmitter emitter, final BlockAndTintGetter blockView, final BlockPos pos, final BlockState state, final RandomSource random, final Predicate<Direction> cullTest) {
        final var oreModel = getOreModel(blockView, pos);
        if (oreModel == null) {
            return;
        }

        final var parts = new ArrayList<BlockStateModelPart>();
        oreModel.collectParts(random, parts);

        for (final var part : parts) {
            for (final var face : FACES) {
                for (final var quad : part.getQuads(face)) {
                    emitter.fromBakedQuad(quad);
                    emitter.cullFace(face);
                    emitter.emit();
                }
            }
        }
    }

    @Override
    public Material.Baked particleMaterial(final BlockAndTintGetter blockView, final BlockPos pos, final BlockState state) {
        final var oreModel = getOreModel(blockView, pos);
        return oreModel == null ? particle : oreModel.particleMaterial();
    }

    @Override
    public int materialFlags(final BlockAndTintGetter blockView, final BlockPos pos, final BlockState state, final RandomSource random) {
        final var oreModel = getOreModel(blockView, pos);
        return oreModel == null ? 0 : oreModel.materialFlags();
    }

    @Nullable
    @Override
    public Object createGeometryKey(final BlockAndTintGetter blockView, final BlockPos pos, final BlockState state, final RandomSource random) {
        return getOreBlockState(blockView, pos);
    }

    // --------------------------------------------------------------------- //
    // BlockStateModel

    @Override
    public void collectParts(final RandomSource random, final List<BlockStateModelPart> parts) {
        // Position-blind callers get nothing; everything interesting needs the block entity.
    }

    @Override
    public Material.Baked particleMaterial() {
        return particle;
    }

    @Override
    public int materialFlags() {
        return 0;
    }

    // --------------------------------------------------------------------- //

    @Nullable
    private static BlockStateModel getOreModel(final BlockAndTintGetter blockView, final BlockPos pos) {
        final var oreState = getOreBlockState(blockView, pos);
        if (oreState == null) {
            return null;
        }
        return Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(oreState);
    }

    @Nullable
    private static BlockState getOreBlockState(final BlockAndTintGetter blockView, final BlockPos pos) {
        if (!(blockView instanceof final FabricBlockGetter fabricBlockGetter)) {
            return null;
        }

        if (!(fabricBlockGetter.getBlockEntityRenderData(pos) instanceof final BlockState oreState)) {
            return null;
        }

        return oreState.isAir() ? null : oreState;
    }
}
