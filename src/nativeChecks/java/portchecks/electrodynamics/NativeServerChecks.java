package portchecks.electrodynamics;
import net.minecraft.world.item.*;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import electrodynamics.registers.ElectrodynamicsItems;
@net.neoforged.fml.common.Mod("electrodynamics_checks")
public final class NativeServerChecks {
 public NativeServerChecks(){net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(this::started);}
 private static void check(boolean value,String message){if(!value)throw new AssertionError(message);}
 private void started(net.neoforged.neoforge.event.server.ServerStartedEvent event){
  var server=event.getServer();if(!server.isDedicatedServer())return;
  server.execute(()->{try{
   long recipes=server.getRecipeManager().getRecipes().stream().filter(r->r.id().identifier().getNamespace().equals("electrodynamics")).count();
   check(recipes>100,"Incomplete machine recipes: "+recipes);
   var battery=new ItemStack(ElectrodynamicsItems.ITEM_BATTERY.get());
   var access=ItemAccess.forStack(battery);var energy=access.getCapability(Capabilities.Energy.ITEM);check(energy!=null,"Missing battery capability");
   try(var tx=Transaction.openRoot()){check(energy.insert(100,tx)>0,"Battery rejected energy");check(energy.getAmountAsLong()>0,"Tentative energy missing");}
   check(energy.getAmountAsLong()==0,"Aborted item energy leaked");
   try(var tx=Transaction.openRoot()){check(energy.insert(100,tx)>0,"Battery rejected committed energy");tx.commit();}
   check(energy.getAmountAsLong()>0,"Committed item energy missing");
   var canister=new ItemStack(ElectrodynamicsItems.ITEM_CANISTERREINFORCED.get());var fluid=ItemAccess.forStack(canister).getCapability(Capabilities.Fluid.ITEM);
   check(fluid!=null,"Missing canister capability");var water=FluidResource.of(Fluids.WATER);
   try(var tx=Transaction.openRoot()){check(fluid.insert(0,water,500,tx)==500,"Canister fill failed");}
   check(fluid.getAmountAsLong(0)==0,"Aborted canister fill leaked");
   try(var tx=Transaction.openRoot()){check(fluid.insert(0,water,500,tx)==500,"Canister commit failed");tx.commit();}
   check(fluid.getAmountAsLong(0)==500,"Committed canister fill missing");
   var drill=new ItemStack(ElectrodynamicsItems.ITEM_ELECTRICDRILL.get());var drillAccess=ItemAccess.forStack(drill);var slots=drillAccess.getCapability(Capabilities.Item.ITEM);
   check(slots!=null&&slots.size()>0,"Missing drill upgrade inventory");
   var upgrade=net.neoforged.neoforge.transfer.item.ItemResource.of(voltaic.registers.VoltaicItems.ITEMS_UPGRADE.getValue(voltaic.common.item.subtype.SubtypeItemUpgrade.basicspeed));
   try(var tx=Transaction.openRoot()){check(slots.insert(0,upgrade,1,tx)==1,"Drill upgrade rejected");check(drillAccess.getResource().toStack(1).getOrDefault(voltaic.registers.VoltaicDataComponentTypes.SPEED,1.0)>1,"Tentative upgrade callback missing");check(drill.getOrDefault(voltaic.registers.VoltaicDataComponentTypes.SPEED,1.0)==1,"Tentative upgrade changed the original item");}
   check(drill.getOrDefault(voltaic.registers.VoltaicDataComponentTypes.SPEED,1.0)==1,"Aborted upgrade modifier leaked");
   try(var tx=Transaction.openRoot()){check(slots.insert(0,upgrade,1,tx)==1,"Committed drill upgrade rejected");tx.commit();}
   check(drill.getOrDefault(voltaic.registers.VoltaicDataComponentTypes.SPEED,1.0)>1,"Committed drill modifier missing");
   var level=server.overworld();var pos=new net.minecraft.core.BlockPos(0,90,0);
   var block=net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(net.minecraft.resources.Identifier.parse("electrodynamics:batterybox"));
   level.setBlockAndUpdate(pos,block.defaultBlockState());var tile=(electrodynamics.common.tile.electricitygrid.batteries.TileBatteryBox)level.getBlockEntity(pos);
   check(tile!=null,"Battery block entity missing");var input=level.getCapability(Capabilities.Energy.BLOCK,pos,tile.getFacing());var output=level.getCapability(Capabilities.Energy.BLOCK,pos,tile.getFacing().getOpposite());
   check(input!=null&&output!=null,"Battery sided energy capability missing");
   long baseline=input.getAmountAsLong();var persisted=java.nio.file.Path.of("native-battery.expected");
   if(java.nio.file.Files.isRegularFile(persisted))check(baseline==Long.parseLong(java.nio.file.Files.readString(persisted).trim()),"Battery energy did not survive save/reopen");
   try(var outer=Transaction.openRoot()){
    check(input.insert(100,outer)==100,"Battery input rejected");check(output.insert(1,outer)==0,"Output side accepted input");check(input.extract(1,outer)==0,"Input side allowed extraction");
    try(var inner=Transaction.open(outer)){check(output.extract(20,inner)==20,"Shared battery output unavailable");inner.commit();}
    check(input.getAmountAsLong()==baseline+80,"Sided battery journals diverged");
   }
   check(input.getAmountAsLong()==baseline,"Aborted block energy leaked");
   try(var tx=Transaction.openRoot()){check(input.insert(200,tx)==200,"Battery commit rejected");tx.commit();}
   check(output.getAmountAsLong()==baseline+200,"Committed shared battery energy missing");
   java.nio.file.Files.writeString(persisted,Long.toString(baseline+200));
   System.out.println("NATIVE_ELECTRO_SERVER_PASSED recipes="+recipes+" energy/fluid rollback and commit passed");
   java.nio.file.Files.writeString(java.nio.file.Path.of("native-server.passed"),"Actual native recipes, item capabilities and transactional storage passed.\n");
  }catch(Exception e){throw new IllegalStateException(e);}finally{server.halt(false);}});
 }
}
