package portchecks.electrodynamics;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.client.event.ClientTickEvent;
@net.neoforged.fml.common.Mod(value="electrodynamics_checks",dist=net.neoforged.api.distmarker.Dist.CLIENT)
public final class NativeClientChecks {
 private boolean requested,placed,opened,closed,captured,captureRequested;private int tileFrames,rodFrames,blastFrames,worldFrames;private boolean worldGeometry;private int ticks;private BlockPos battery;private int items,models;
 private volatile Throwable failure;
 public NativeClientChecks(){net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(this::tick);net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(this::extract);net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(this::submit);}
 private void extract(net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent event){
  for(var state:event.getRenderState().blockEntityRenderStates)if(state instanceof voltaic.client.render.nativebridge.NativeTileRenderState tile&&tile.geometry!=null&&!tile.geometry.draws().isEmpty())tileFrames++;
  for(var state:event.getRenderState().entityRenderStates){
   if(state instanceof electrodynamics.client.render.entity.RenderMetalRod.RenderMetalRodState rod&&rod.geometry!=null&&!rod.geometry.draws().isEmpty())rodFrames++;
   if(state instanceof electrodynamics.client.render.entity.RenderEnergyBlast.RenderEnergyBlastState blast&&blast.geometry!=null&&!blast.geometry.draws().isEmpty())blastFrames++;
  }
 }
 private void submit(net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent event){
  try{var field=electrodynamics.client.ElectrodynamicsClientEvents.class.getDeclaredField("LEVEL_GEOMETRY");field.setAccessible(true);var key=(net.minecraft.util.context.ContextKey<voltaic.client.render.nativebridge.NativeRenderBuffers.Snapshot>)field.get(null);var snapshot=event.getLevelRenderState().getRenderData(key);if(snapshot!=null&&!snapshot.draws().isEmpty())worldFrames++;}catch(ReflectiveOperationException e){failure=e;}
 }

 private static void check(boolean value,String message){if(!value)throw new AssertionError(message);}
 private void tick(ClientTickEvent.Post event){
  var client=Minecraft.getInstance();if(failure!=null)throw new AssertionError("Native client fixture failed",failure);if(client.getOverlay()!=null)return;
  if(captured){try{Files.writeString(Path.of("native-client.passed"),"Native item definitions, standalone models, machine scene and actual battery GUI passed.\n");}catch(Exception e){throw new RuntimeException(e);}System.out.println("NATIVE_ELECTRO_CLIENT_PASSED items="+items+" standalone_models="+models+" battery_gui="+closed+" tile_frames="+tileFrames+" rod_frames="+rodFrames+" blast_frames="+blastFrames+" world_frames="+worldFrames);client.stop();return;}
  if(!requested){
   if(!(client.screen instanceof TitleScreen))return;
   var fallback=client.getModelManager().getItemModel(Identifier.parse("electrodynamics_checks:deliberately_missing"));
   for(var item:BuiltInRegistries.ITEM){var id=BuiltInRegistries.ITEM.getKey(item);if(!id.getNamespace().equals("electrodynamics"))continue;check(client.getModelManager().getItemModel(id)!=fallback,"Missing item definition "+id);items++;}
   try{
    for(var field:electrodynamics.client.ElectrodynamicsClientRegister.class.getFields())if(net.neoforged.neoforge.client.model.standalone.StandaloneModelKey.class.isAssignableFrom(field.getType())){
     var key=(net.neoforged.neoforge.client.model.standalone.StandaloneModelKey<?>)field.get(null);check(client.getModelManager().getStandaloneModel(key)!=null,"Missing standalone model "+field.getName());models++;
    }
   }catch(ReflectiveOperationException e){throw new RuntimeException(e);}
   check(items>100&&models>10,"Incomplete registries");requested=true;
   var settings=new net.minecraft.world.level.LevelSettings("Native Electrodynamics validation",net.minecraft.world.level.GameType.CREATIVE,new net.minecraft.world.level.LevelSettings.DifficultySettings(net.minecraft.world.Difficulty.PEACEFUL,false,false),true,net.minecraft.world.level.WorldDataConfiguration.DEFAULT);
   client.createWorldOpenFlows().createFreshLevel("native-electro-"+System.currentTimeMillis(),settings,new net.minecraft.world.level.levelgen.WorldOptions(12345L,false,false),net.minecraft.world.level.levelgen.presets.WorldPresets::createFlatWorldDimensions,client.screen);return;
  }
  if(client.level==null||client.player==null)return;
  if(!placed){placed=true;client.player.setYRot(0);client.player.setXRot(10);
   client.getSingleplayerServer().execute(()->{try{
    var server=client.getSingleplayerServer();var player=server.getPlayerList().getPlayers().getFirst();var origin=player.blockPosition().offset(0,0,3);
    int i=0;for(var name:List.of("batterybox","wiremill","fluidpipepump","gaspipepump","advancedsolarpanel","quarry")){
     var block=BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("electrodynamics",name));check(block!=net.minecraft.world.level.block.Blocks.AIR,"Missing block "+name);
     var pos=origin.offset(i++*2-4,0,0);server.overworld().setBlockAndUpdate(pos,block.defaultBlockState());if(name.equals("batterybox"))battery=pos;
    }
    var rod=new electrodynamics.common.entity.projectile.types.EntityMetalRod(electrodynamics.registers.ElectrodynamicsEntities.ENTITY_METALROD.get(),server.overworld());rod.setPos(player.getX()-1,player.getY()+2.2,player.getZ()+5);rod.setNoGravity(true);server.overworld().addFreshEntity(rod);
    var blast=new electrodynamics.common.entity.projectile.types.EntityEnergyBlast(electrodynamics.registers.ElectrodynamicsEntities.ENTITY_ENERGYBLAST.get(),server.overworld());blast.setPos(player.getX()+1,player.getY()+2.2,player.getZ()+5);blast.setNoGravity(true);server.overworld().addFreshEntity(blast);
   }catch(Throwable e){failure=e;}});return;
  }
  if(battery!=null&&!worldGeometry){worldGeometry=true;electrodynamics.client.event.levelstage.HandlerSeismicScanner.addBlock(battery);electrodynamics.client.event.levelstage.HandlerMarkerLines.addLines(battery,List.of(new AABB(battery).inflate(0.1)));}
  if(++ticks<100||battery==null)return;
  if(!opened){opened=true;var pos=battery;client.getSingleplayerServer().execute(()->{
   try{var server=client.getSingleplayerServer();var player=server.getPlayerList().getPlayers().getFirst();var tile=server.overworld().getBlockEntity(pos);check(tile instanceof voltaic.prefab.tile.GenericTile,"Battery tile missing");server.overworld().getBlockState(pos).useWithoutItem(server.overworld(),player,new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(pos),Direction.NORTH,pos,false));}
   catch(Throwable e){failure=e;}
  });return;}
  if(!closed){if(ticks>220)throw new AssertionError("Battery GUI did not open");if(!(client.screen instanceof voltaic.prefab.screen.GenericScreen<?>))return;
   check(client.screen.width>0&&client.screen.height>0,"Invalid native screen size");if(ticks<140)return;closed=true;client.player.closeContainer();return;}
  if(ticks<180||captureRequested)return;
  check(tileFrames>3&&rodFrames>3&&blastFrames>3&&worldFrames>3,"Native geometry coverage missing: "+tileFrames+"/"+rodFrames+"/"+blastFrames+"/"+worldFrames);
  captureRequested=true;
  Screenshot.takeScreenshot(client.getMainRenderTarget(),image->{try(image){image.writeToFile(Path.of("native-client.png"));captured=true;}catch(Throwable e){failure=e;}});
 }
}
