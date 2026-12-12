package electrodynamics.prefab.utilities;
import net.minecraft.world.entity.player.Player;
import net.minecraft.sounds.*;
public final class NativePlayerNotifications {
 private NativePlayerNotifications(){}
 public static void play(Player player,SoundEvent sound,SoundSource source,float volume,float pitch){
  if(player instanceof net.minecraft.server.level.ServerPlayer server){server.connection.send(new net.minecraft.network.protocol.game.ClientboundSoundPacket(net.minecraft.core.Holder.direct(sound),source,player.getX(),player.getY(),player.getZ(),volume,pitch,player.getRandom().nextLong()));}
  else player.playSound(sound,volume,pitch);
 }
}
