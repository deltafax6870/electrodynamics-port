package electrodynamics.common.block.connect;

import java.util.HashSet;

import javax.annotation.Nullable;

import com.mojang.serialization.MapCodec;

import electrodynamics.Electrodynamics;
import electrodynamics.common.tile.electricitygrid.TileLogisticalWire;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import voltaic.api.network.cable.type.IWire;
import voltaic.common.block.states.VoltaicBlockStates;
import voltaic.prefab.utilities.math.Color;

public class BlockLogisticalWire extends BlockWire {

    public static final Color REDSTONE_ON = new Color(211, 5, 5, 255);
    public static final Color REDSTONE_OFF = new Color(124, 25, 25, 255);

    public static final HashSet<Block> WIRES = new HashSet<>();

    public BlockLogisticalWire(IWire wire, Identifier id) {
	super(wire, id);
	WIRES.add(this);
	stateDefinition.any().setValue(VoltaicBlockStates.LIT, false);
    }

    @Override
    public void createBlockStateDefinition(Builder<Block, BlockState> builder) {
	super.createBlockStateDefinition(builder);
	builder.add(VoltaicBlockStates.LIT);
    }

    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext context) {
	BlockState superState = super.getStateForPlacement(context);
	if (superState == null)
	    return null;

	return superState.setValue(VoltaicBlockStates.LIT, false);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
	return new TileLogisticalWire(pos, state);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
	throw new UnsupportedOperationException("Need to implement CODEC");
    }

    @EventBusSubscriber(value = Dist.CLIENT, modid = Electrodynamics.ID)
    private static class ColorHandler {

	@SubscribeEvent
	public static void registerColoredBlocks(RegisterColorHandlersEvent.BlockTintSources event) {
	    WIRES.forEach(block -> event.register(java.util.List.of(
                state -> ((BlockLogisticalWire)block).wire.getWireColor().getColor().color(),
                new net.minecraft.client.color.block.BlockTintSource() {
                    @Override public int color(BlockState state){return state.getValue(VoltaicBlockStates.LIT)?REDSTONE_ON.color():REDSTONE_OFF.color();}
                    @Override public java.util.Set<net.minecraft.world.level.block.state.properties.Property<?>> relevantProperties(){return java.util.Set.of(VoltaicBlockStates.LIT);}
                }),block));
	}
    }

}
