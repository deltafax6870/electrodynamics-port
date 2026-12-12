package electrodynamics.prefab.utilities;

import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.capabilities.*;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.transfer.*;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.*;

/** Authored item policies run on detached copies; ItemAccess owns every transaction and rollback. */
@SuppressWarnings("removal")
public final class NativeItemCapabilities {
    private NativeItemCapabilities() {}
    private static final java.util.Map<net.minecraft.world.item.Item,Function<ItemStack,IItemHandler>> AUTHORED_ITEMS=new java.util.concurrent.ConcurrentHashMap<>();
    public static IItemHandler authoredItems(ItemStack stack){var factory=AUTHORED_ITEMS.get(stack.getItem());return factory==null?null:factory.apply(stack);}

    public static void registerEnergy(RegisterCapabilitiesEvent event, BiFunction<ItemStack,Void,IEnergyStorage> factory, ItemLike... items) {
        event.registerItem(Capabilities.Energy.ITEM,(stack,access)->factory.apply(stack.copy(),null)==null?null:energy(access,s->factory.apply(s,null)),items);
    }
    public static void registerFluid(RegisterCapabilitiesEvent event, BiFunction<ItemStack,Void,IFluidHandlerItem> factory, ItemLike... items) {
        event.registerItem(Capabilities.Fluid.ITEM,(stack,access)->fluid(access,s->factory.apply(s,null)),items);
    }
    public static void registerItems(RegisterCapabilitiesEvent event, BiFunction<ItemStack,Void,IItemHandler> factory, ItemLike... items) {
        Function<ItemStack,IItemHandler> policy=stack->factory.apply(stack,null);
        for(var item:items)AUTHORED_ITEMS.put(item.asItem(),policy);
        event.registerItem(Capabilities.Item.ITEM,(stack,access)->items(access,policy),items);
    }
    private static ItemStack owner(ItemAccess access) {return access.getResource().toStack(1);}
    private static boolean replace(ItemAccess access,ItemStack updated,TransactionContext tx) {
        return !updated.isEmpty() && access.exchange(ItemResource.of(updated),1,tx)==1;
    }
    public static EnergyHandler energy(ItemAccess storage,Function<ItemStack,IEnergyStorage> factory) {
        var access=storage.oneByOne();
        return new EnergyHandler() {
            @Override public long getAmountAsLong(){return access.getAmount()==0?0:factory.apply(owner(access)).getEnergyStored();}
            @Override public long getCapacityAsLong(){return access.getAmount()==0?0:factory.apply(owner(access)).getMaxEnergyStored();}
            private int transfer(int amount,TransactionContext tx,boolean insert) {
                TransferPreconditions.checkNonNegative(amount);if(amount==0||access.getAmount()==0)return 0;
                var copy=owner(access);var handler=factory.apply(copy);
                int changed=insert?handler.receiveEnergy(amount,false):handler.extractEnergy(amount,false);
                return changed>0&&replace(access,copy,tx)?changed:0;
            }
            @Override public int insert(int amount,TransactionContext tx){return transfer(amount,tx,true);}
            @Override public int extract(int amount,TransactionContext tx){return transfer(amount,tx,false);}
        };
    }
    public static ResourceHandler<FluidResource> fluid(ItemAccess storage,Function<ItemStack,IFluidHandlerItem> factory) {
        var access=storage.oneByOne();
        return new ResourceHandler<>() {
            private IFluidHandlerItem read(){return factory.apply(owner(access));}
            @Override public int size(){return access.getAmount()==0?0:read().getTanks();}
            @Override public FluidResource getResource(int index){return FluidResource.of(read().getFluidInTank(index));}
            @Override public long getAmountAsLong(int index){return read().getFluidInTank(index).getAmount();}
            @Override public long getCapacityAsLong(int index,FluidResource resource){return read().getTankCapacity(index);}
            @Override public boolean isValid(int index,FluidResource resource){return !resource.isEmpty()&&read().isFluidValid(index,resource.toStack(1));}
            private int transfer(int index,FluidResource resource,int amount,TransactionContext tx,boolean insert) {
                TransferPreconditions.checkNonEmptyNonNegative(resource,amount);java.util.Objects.checkIndex(index,size());
                if(amount==0)return 0;var handler=read();
                // Authored handlers have one tank; keep indexed calls from reaching an unrelated tank.
                if(handler.getTanks()!=1)throw new IllegalStateException("A multi-tank item needs indexed native policies");
                int changed=insert?handler.fill(resource.toStack(amount),net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE):handler.drain(resource.toStack(amount),net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE).getAmount();
                return changed>0&&replace(access,handler.getContainer(),tx)?changed:0;
            }
            @Override public int insert(int index,FluidResource resource,int amount,TransactionContext tx){return transfer(index,resource,amount,tx,true);}
            @Override public int extract(int index,FluidResource resource,int amount,TransactionContext tx){return transfer(index,resource,amount,tx,false);}
        };
    }
    public static ResourceHandler<ItemResource> items(ItemAccess storage,Function<ItemStack,IItemHandler> factory) {
        var access=storage.oneByOne();
        return new ResourceHandler<>() {
            private IItemHandler read(){return factory.apply(owner(access));}
            @Override public int size(){return access.getAmount()==0?0:read().getSlots();}
            @Override public ItemResource getResource(int index){return ItemResource.of(read().getStackInSlot(index));}
            @Override public long getAmountAsLong(int index){return read().getStackInSlot(index).getCount();}
            @Override public long getCapacityAsLong(int index,ItemResource resource){return read().getSlotLimit(index);}
            @Override public boolean isValid(int index,ItemResource resource){return !resource.isEmpty()&&read().isItemValid(index,resource.toStack(1));}
            private int transfer(int index,ItemResource resource,int amount,TransactionContext tx,boolean insert) {
                TransferPreconditions.checkNonEmptyNonNegative(resource,amount);java.util.Objects.checkIndex(index,size());
                if(amount==0)return 0;var copy=owner(access);var handler=factory.apply(copy);int changed;
                if(insert)changed=amount-handler.insertItem(index,resource.toStack(amount),false).getCount();
                else {if(!resource.equals(ItemResource.of(handler.getStackInSlot(index))))return 0;changed=handler.extractItem(index,amount,false).getCount();}
                return changed>0&&replace(access,copy,tx)?changed:0;
            }
            @Override public int insert(int index,ItemResource resource,int amount,TransactionContext tx){return transfer(index,resource,amount,tx,true);}
            @Override public int extract(int index,ItemResource resource,int amount,TransactionContext tx){return transfer(index,resource,amount,tx,false);}
        };
    }
    public static IEnergyStorage legacyEnergy(ItemStack stack) {
        if(stack.isEmpty())return null;var nativeHandler=ItemAccess.forStack(stack).getCapability(Capabilities.Energy.ITEM);
        return nativeHandler==null?null:IEnergyStorage.of(nativeHandler);
    }
    public static IItemHandler legacyItems(ItemStack stack) {
        if(stack.isEmpty())return null;var nativeHandler=ItemAccess.forStack(stack).getCapability(Capabilities.Item.ITEM);
        return nativeHandler==null?null:IItemHandler.of(nativeHandler);
    }
}
