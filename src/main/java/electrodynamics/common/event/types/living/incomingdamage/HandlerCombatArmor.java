package electrodynamics.common.event.types.living.incomingdamage;

import java.util.ArrayList;
import java.util.List;

import electrodynamics.prefab.utilities.ElectroEntityUtils;
import electrodynamics.registers.ElectrodynamicsItems;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import voltaic.api.gas.GasStack;
import voltaic.common.event.type.AbstractIncomingDamageHandler;
import voltaic.registers.VoltaicDataComponentTypes;

public class HandlerCombatArmor extends AbstractIncomingDamageHandler {

    private static final net.minecraft.world.item.Item[] COMBAT_ARMOR = { ElectrodynamicsItems.ITEM_COMBATHELMET.get(),
	    ElectrodynamicsItems.ITEM_COMBATCHESTPLATE.get(),
	    ElectrodynamicsItems.ITEM_COMBATLEGGINGS.get(),
	    ElectrodynamicsItems.ITEM_COMBATBOOTS.get() };

    @Override
    public void handle(LivingIncomingDamageEvent event) {

	if (!event.getSource().is(DamageTypeTags.IS_FIRE))
	    return;

        if (!compareArmor(event.getEntity(), COMBAT_ARMOR))return;
        ItemStack leggings=event.getEntity().getItemBySlot(net.minecraft.world.entity.EquipmentSlot.LEGS);
        GasStack gas=leggings.getOrDefault(VoltaicDataComponentTypes.GAS_STACK,GasStack.EMPTY).copy();

	if (gas.isEmpty())
	    return;

	gas.shrink(1);

	leggings.set(VoltaicDataComponentTypes.GAS_STACK, gas);

	event.setCanceled(true);

    }

    private static boolean compareArmor(net.minecraft.world.entity.LivingEntity entity, net.minecraft.world.item.Item[] armor) {
        return entity.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).is(armor[0])
                && entity.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST).is(armor[1])
                && entity.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.LEGS).is(armor[2])
                && entity.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.FEET).is(armor[3]);
    }
}
