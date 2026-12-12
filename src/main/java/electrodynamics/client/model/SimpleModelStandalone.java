package electrodynamics.client.model;

import javax.annotation.Nonnull;

import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;
import net.neoforged.neoforge.client.model.standalone.UnbakedStandaloneModel;

/**
 * Standalone-model unbaker for the plain {@link BlockStateModelPart} geometry
 * that Electrodynamics draws on top of tile entities (battery-box shells,
 * mixer/crusher handles, quarry wheels, ...).
 *
 * <p>
 * MC 1.21.5 removed {@code StandaloneModelBaker}:
 * {@code ModelEvent.RegisterStandalone} now takes an
 * {@link UnbakedStandaloneModel} that declares its own dependencies and returns
 * whatever it bakes, mirroring how vanilla bakes block models. Each model file
 * here is an ordinary (parented) block model with no block-state variants, so
 * it is baked once with the identity rotation - exactly as Volt's
 * {@code CableModelLoader} bakes its un-rotated {@code none} sub model. The
 * {@link StandaloneModelKey} under which the result is registered and looked up
 * carries the same id, so identity matching between registration and lookup is
 * preserved.
 */
public record SimpleModelStandalone(Identifier modelId) implements UnbakedStandaloneModel<BlockStateModelPart> {

    @Override
    public BlockStateModelPart bake(@Nonnull ModelBaker baker, net.minecraft.client.resources.model.ModelDebugName debugName) {
	return net.minecraft.client.resources.model.SimpleModelWrapper.bake(baker, modelId, BlockModelRotation.IDENTITY);
    }

    @Override
    public void resolveDependencies(@Nonnull Resolver resolver) {
	resolver.markDependency(modelId);
    }
}