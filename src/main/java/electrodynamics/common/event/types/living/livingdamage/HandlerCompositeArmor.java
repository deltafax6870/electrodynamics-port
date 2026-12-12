package electrodynamics.common.event.types.living.livingdamage;

import java.util.ArrayList;
import java.util.List;

import electrodynamics.prefab.utilities.ElectroEntityUtils;
import electrodynamics.registers.ElectrodynamicsItems;
import electrodynamics.registers.ElectrodynamicsSounds;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import voltaic.common.event.type.AbstractLivingDamageHandler;
import voltaic.registers.VoltaicDataComponentTypes;

public class HandlerCompositeArmor extends AbstractLivingDamageHandler {

    private static final float LETHAL_DAMAGE_AMOUNT = 18.0f;

    private static final net.minecraft.world.item.Item[] COMPOSITE_ARMOR = { ElectrodynamicsItems.ITEM_COMPOSITEHELMET.get(),
	    ElectrodynamicsItems.ITEM_COMPOSITECHESTPLATE.get(),
	    ElectrodynamicsItems.ITEM_COMPOSITELEGGINGS.get(),
	    ElectrodynamicsItems.ITEM_COMPOSITEBOOTS.get() };
    private static final net.minecraft.world.item.Item[] COMBAT_ARMOR = { ElectrodynamicsItems.ITEM_COMBATHELMET.get(),
	    ElectrodynamicsItems.ITEM_COMBATCHESTPLATE.get(),
	    ElectrodynamicsItems.ITEM_COMBATLEGGINGS.get(),
	    ElectrodynamicsItems.ITEM_COMBATBOOTS.get() };

    @Override
    public void handle(LivingDamageEvent.Pre event) {
	if (event.getSource().is(DamageTypes.FALL))
	    return;

        if (compareArmor(event.getEntity(), COMPOSITE_ARMOR) || compareArmor(event.getEntity(), COMBAT_ARMOR)) {
            ItemStack stack = event.getEntity().getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST);
	    int stored = stack.getOrDefault(VoltaicDataComponentTypes.PLATES, 0);
	    if (event.getOriginalDamage() >= LETHAL_DAMAGE_AMOUNT && stored > 0) {
		event.setNewDamage((float) Math.sqrt(event.getOriginalDamage()));
		stack.set(VoltaicDataComponentTypes.PLATES, stored - 1);
		event.getEntity().level().playSound(null, event.getEntity().blockPosition(),
			ElectrodynamicsSounds.SOUND_CERAMICPLATEBREAKING.get(), SoundSource.PLAYERS, 1, 1);
	    }
	}

    }

    private static boolean compareArmor(net.minecraft.world.entity.LivingEntity entity, net.minecraft.world.item.Item[] armor) {
        return entity.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).is(armor[0])
                && entity.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST).is(armor[1])
                && entity.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.LEGS).is(armor[2])
                && entity.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.FEET).is(armor[3]);
    }
}
