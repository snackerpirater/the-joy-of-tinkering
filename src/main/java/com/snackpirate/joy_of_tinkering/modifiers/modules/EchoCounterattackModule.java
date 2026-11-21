package com.snackpirate.joy_of_tinkering.modifiers.modules;

import com.snackpirate.joy_of_tinkering.JoyOfTinkering;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import slimeknights.mantle.data.loadable.primitive.IntLoadable;
import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.mantle.data.predicate.IJsonPredicate;
import slimeknights.tconstruct.library.json.LevelingInt;
import slimeknights.tconstruct.library.json.LevelingValue;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.armor.OnAttackedModifierHook;
import slimeknights.tconstruct.library.modifiers.modules.ModifierModule;
import slimeknights.tconstruct.library.modifiers.modules.technical.SlotInChargeModule;
import slimeknights.tconstruct.library.modifiers.modules.util.ModifierCondition;
import slimeknights.tconstruct.library.module.HookProvider;
import slimeknights.tconstruct.library.module.ModuleHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.capability.TinkerDataCapability;
import slimeknights.tconstruct.library.tools.context.EquipmentContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.tools.modules.armor.CounterModule;

import java.util.List;

public record EchoCounterattackModule(
		LevelingValue chance,
		LevelingValue constant,
		LevelingInt maxTargets,
		LevelingValue random,
		int durabilityUsage,
		ModifierCondition<IToolStackView> condition
) implements ModifierModule, OnAttackedModifierHook {

	public static final RecordLoadable<EchoCounterattackModule> LOADER = RecordLoadable.create(
			LevelingValue.LOADABLE.requiredField("chance", EchoCounterattackModule::chance),
			LevelingValue.LOADABLE.requiredField("constant_damage", EchoCounterattackModule::constant),
			LevelingInt.LOADABLE.requiredField("max_targets", EchoCounterattackModule::maxTargets),
			LevelingValue.LOADABLE.requiredField("random_damage", EchoCounterattackModule::random),
			IntLoadable.FROM_ZERO.requiredField("durability_usage", EchoCounterattackModule::durabilityUsage),
			ModifierCondition.TOOL_LOADABLE.requiredField("tool_condition", EchoCounterattackModule::condition),
			EchoCounterattackModule::new
	);

	private static final TinkerDataCapability.TinkerDataKey<SlotInChargeModule.SlotInCharge> SLOT_IN_CHARGE = TinkerDataCapability.TinkerDataKey.of(JoyOfTinkering.id("echoic"));

	public static final List<ModuleHook<?>> HOOKS = HookProvider.<EchoCounterattackModule>defaultHooks(ModifierHooks.ON_ATTACKED);

	@Override
	public RecordLoadable<? extends ModifierModule> getLoader() {
		return LOADER;
	}

	@Override
	public void onAttacked(IToolStackView tool, ModifierEntry modifier, EquipmentContext context, EquipmentSlot slotType, DamageSource source, float amount, boolean isDirectDamage) {
		int level = SlotInChargeModule.getLevel(context.getTinkerData(), SLOT_IN_CHARGE, slotType);
		//run everything through one slot so we don't have multiple attacks coming from different slots at once
		//an enemy hitting the armor gets a portion of the damage reflected toward said enemy
		//15% chance per level
		//max # of levels is 18?
		if (level != 0 && condition.matches(tool, modifier)) {
			JoyOfTinkering.LOGGER.info("on attacked {}, {}", amount, level);
		}
	}
	@Override
	public List<ModuleHook<?>> getDefaultHooks() {
		return HOOKS;
	}

	@Override
	public void addModules(ModuleHookMap.Builder builder) {
		builder.addModule(new SlotInChargeModule(SLOT_IN_CHARGE));
	}
}
