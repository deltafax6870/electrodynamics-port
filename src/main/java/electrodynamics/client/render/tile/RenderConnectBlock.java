package electrodynamics.client.render.tile;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import voltaic.client.render.AbstractTileRenderer;
import voltaic.common.block.states.VoltaicBlockStates;
import voltaic.prefab.tile.types.GenericConnectTile;

public class RenderConnectBlock extends AbstractTileRenderer<GenericConnectTile> {

    public RenderConnectBlock(Context context) {
	super(context);
    }

    @Override
    public void render(GenericConnectTile tile, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource,
	    int packedLight, int packedOverlay, Vec3 cameraPos) {
	BlockState state = tile.getBlockState();

	if (!state.getValue(VoltaicBlockStates.HAS_SCAFFOLDING))
	    return;

	BlockState blockToRender;

	if (tile.isCamoAir()) {
	    blockToRender = tile.getScaffoldBlock();
	} else {
	    blockToRender = tile.getCamoBlock();
	}

        var model=new net.minecraft.client.renderer.block.BlockModelRenderState();
        minecraft().getBlockModelResolver().update(model,blockToRender,net.minecraft.client.renderer.block.model.BlockDisplayContext.create());
        ((voltaic.client.render.nativebridge.NativeRenderBuffers)bufferSource).captureBlock(model,poseStack.last(),packedLight,packedOverlay);

    }

}
