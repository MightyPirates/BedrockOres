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
        final var oreModel = getOreModel(level, pos);
        if (oreModel == null) {
            return;
        }

        oreModel.collectParts(level, pos, state, random, parts);
    }

    @Override
    public Material.Baked particleMaterial() {
        return particle;
    }

    @Override
    public int materialFlags() {
        return 0;
    }

    @Override
    public Material.Baked particleMaterial(final BlockAndTintGetter level, final BlockPos pos, final BlockState state) {
        final var oreModel = getOreModel(level, pos);
        return oreModel == null ? particle : oreModel.particleMaterial();
    }

    @Override
    public int materialFlags(final BlockAndTintGetter level, final BlockPos pos, final BlockState state) {
        final var oreModel = getOreModel(level, pos);
        return oreModel == null ? 0 : oreModel.materialFlags();
    }

    @Nullable
    @Override
    public Object createGeometryKey(final BlockAndTintGetter level, final BlockPos pos, final BlockState state, final RandomSource random) {
        return getOreBlockState(level, pos);
    }

    // --------------------------------------------------------------------- //

    @Nullable
    private static BlockStateModel getOreModel(final BlockAndTintGetter level, final BlockPos pos) {
        final var oreState = getOreBlockState(level, pos);
        if (oreState == null) {
            return null;
        }
        return Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(oreState);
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
