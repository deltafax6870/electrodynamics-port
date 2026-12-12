package electrodynamics.prefab.utilities;
import net.minecraft.core.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
@SuppressWarnings("removal")
public final class NativeCapabilityQueries {
 private NativeCapabilityQueries(){}
 public static IFluidHandler fluidBlock(Level level,BlockPos pos,BlockState state,BlockEntity entity,Direction side){return voltaic.prefab.utilities.NativeCapabilities.fluidBlock(level,pos,state,entity,side);}
 public static IItemHandler itemBlock(Level level,BlockPos pos,BlockState state,BlockEntity entity,Direction side){return voltaic.prefab.utilities.NativeCapabilities.itemBlock(level,pos,state,entity,side);}
 public static IEnergyStorage energyBlock(Level level,BlockPos pos,BlockState state,BlockEntity entity,Direction side){var handler=level.getCapability(Capabilities.Energy.BLOCK,pos,state,entity,side);return handler==null?null:IEnergyStorage.of(handler);}
}
