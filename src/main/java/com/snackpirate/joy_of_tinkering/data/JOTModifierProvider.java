package com.snackpirate.joy_of_tinkering.data;

import com.snackpirate.joy_of_tinkering.JoyOfTinkering;
import com.snackpirate.joy_of_tinkering.data.tags.JOTBlockTags;
import com.snackpirate.joy_of_tinkering.items.tools.JOTToolStats;
import com.snackpirate.joy_of_tinkering.modifiers.modules.*;
import com.snackpirate.joy_of_tinkering.registries.JOTEffects;
import net.minecraft.data.PackOutput;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.level.block.Blocks;
import slimeknights.mantle.client.TooltipKey;
import slimeknights.mantle.data.predicate.block.BlockPredicate;
import slimeknights.mantle.data.predicate.entity.LivingEntityPredicate;
import slimeknights.mantle.data.predicate.item.ItemPredicate;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.data.tinkering.AbstractModifierProvider;
import slimeknights.tconstruct.library.json.LevelingInt;
import slimeknights.tconstruct.library.json.LevelingValue;
import slimeknights.tconstruct.library.json.RandomLevelingValue;
import slimeknights.tconstruct.library.json.predicate.tool.ToolContextPredicate;
import slimeknights.tconstruct.library.json.predicate.tool.ToolStackPredicate;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.modules.armor.MobDisguiseModule;
import slimeknights.tconstruct.library.modifiers.modules.behavior.AttributeModule;
import slimeknights.tconstruct.library.modifiers.modules.build.ModifierRequirementsModule;
import slimeknights.tconstruct.library.modifiers.modules.build.StatBoostModule;
import slimeknights.tconstruct.library.modifiers.modules.capacity.OverslimeModule;
import slimeknights.tconstruct.library.modifiers.modules.combat.MobEffectModule;
import slimeknights.tconstruct.library.modifiers.modules.util.ModifierCondition;
import slimeknights.tconstruct.library.modifiers.util.ModifierLevelDisplay;
import slimeknights.tconstruct.library.recipe.partbuilder.Pattern;
import slimeknights.tconstruct.library.tools.capability.inventory.InventoryMenuModule;
import slimeknights.tconstruct.library.tools.capability.inventory.InventoryModule;
import slimeknights.tconstruct.library.tools.stat.ToolStats;
import slimeknights.tconstruct.shared.TinkerAttributes;
import slimeknights.tconstruct.tools.TinkerModifiers;
import slimeknights.tconstruct.tools.data.ModifierIds;
import slimeknights.tconstruct.tools.modules.CraftCountModule;
import slimeknights.tconstruct.tools.modules.armor.FieryCounterModule;
import slimeknights.tconstruct.tools.modules.cosmetic.BannerModule;
import slimeknights.tconstruct.world.TinkerWorld;

import java.util.Set;

import static com.snackpirate.joy_of_tinkering.registries.JOTModifierIds.*;

public class JOTModifierProvider extends AbstractModifierProvider {

	public static final ToolStackPredicate HAS_OVERSLIME = ToolStackPredicate.simple((tool) -> tool.getPersistentData().getInt(TinkerModifiers.overslime.getId()) > 3);

	public JOTModifierProvider(PackOutput packOutput) {
		super(packOutput);
	}

	@Override
	protected void addModifiers() {
		buildModifier(wellRead).priority(95)
				.addModule(new WellReadModule(Set.of(TooltipKey.NORMAL, TooltipKey.SHIFT)))
				.addModule(InventoryModule.builder().pattern(new Pattern(JoyOfTinkering.id("book"))).filter(ItemPredicate.tag(TinkerTags.Items.BOOKS)).slots(0, 1))
//				.addModule(InventoryMenuModule.SHIFT)
				.build();
		buildModifier(delicate)
				.addModule(new SingleInstaBreakModule(BlockPredicate.ANY))
				.priority(50) //after momentum and fist minging
				.levelDisplay(ModifierLevelDisplay.NO_LEVELS)
				.build();
		buildModifier(aquambulant)
				.addModule(new FluidWalkerModule(BlockPredicate.set(Blocks.WATER), new LevelingInt(3, -1), 0.05f))
				.levelDisplay(ModifierLevelDisplay.DEFAULT)
				.build();
		buildModifier(surfaceStrider)
				.addModule(new FluidWalkerModule(BlockPredicate.tag(JOTBlockTags.SURFACE_STRIDER_FLUIDS), new LevelingInt(0,0), 0.1f))
				.levelDisplay(ModifierLevelDisplay.NO_LEVELS)
				.build();
		buildModifier(fistMining)
				.addModule(FistMiningModule.INSTANCE)
				.levelDisplay(ModifierLevelDisplay.NO_LEVELS)
				.priority(71)
				.build();
		buildModifier(terraguard)
				.levelDisplay(ModifierLevelDisplay.SINGLE_LEVEL)
				.addModule(TerraguardModule.INSTANCE)
				.build();
		buildModifier(terracubeDisguise)
				.levelDisplay(ModifierLevelDisplay.NO_LEVELS)
				.addModule(new MobDisguiseModule(TinkerWorld.terracubeEntity.get()))
				.build();
		buildModifier(oversharing)
				.levelDisplay(ModifierLevelDisplay.SINGLE_LEVEL)
				.addModule(OversharingModule.INSTANCE)
				.addModule(StatBoostModule.add(OverslimeModule.OVERSLIME_STAT).eachLevel(50))
				.build();
		buildModifier(slimeDisguise)
				.levelDisplay(ModifierLevelDisplay.NO_LEVELS)
				.addModule(new MobDisguiseModule(EntityType.SLIME))
				.build();
        buildModifier(magmadaptive)
                .levelDisplay(ModifierLevelDisplay.SINGLE_LEVEL)
                .addModule(new MagmadaptiveModule(LevelingInt.eachLevel(400), LevelingInt.eachLevel(2400)))
				.build();
        buildModifier(magmaCubeDisguise)
                .levelDisplay(ModifierLevelDisplay.NO_LEVELS)
                .addModule(new MobDisguiseModule(EntityType.MAGMA_CUBE))
				.build();
		buildModifier(endrobe)
				.levelDisplay(ModifierLevelDisplay.SINGLE_LEVEL)
				.addModule(new EndrobeModule(Set.of(TooltipKey.NORMAL)))
				.addModule(EndrobeInventoryModule.builder().key(endrobe).slotsPerLevel(3))
				.addModule(InventoryMenuModule.SHIFT)
				.build();
		buildModifier(enderslimeDisguise)
				.levelDisplay(ModifierLevelDisplay.NO_LEVELS)
				.addModule(new MobDisguiseModule(TinkerWorld.enderSlimeEntity.get()))
				.build();
		buildModifier(skyslimeDisguise)
				.levelDisplay(ModifierLevelDisplay.NO_LEVELS)
				.addModule(new MobDisguiseModule(TinkerWorld.skySlimeEntity.get()))
				.build();
		buildModifier(surplus)
				.levelDisplay(ModifierLevelDisplay.NO_LEVELS)
				.addModule(new CraftCountModule(LevelingValue.flat(1.34f)))
				.addModule(StatBoostModule.add(ToolStats.PROJECTILE_DAMAGE).flat(-0.5f))
				.build();
		buildModifier(scarce)
				.levelDisplay(ModifierLevelDisplay.NO_LEVELS)
				.addModule(new CraftCountModule(LevelingValue.flat(0.67f)))
				.addModule(StatBoostModule.add(ToolStats.PROJECTILE_DAMAGE).flat(0.5f))
				.build();
		buildModifier(gunflinger)
				.levelDisplay(ModifierLevelDisplay.NO_LEVELS)
				.addModule(GunflingerModule.INSTANCE)
				.build();

		buildModifier(bulkBandolier)
				.priority(60)
				.addModule(BandolierInventoryModule.builder().pattern(new Pattern(JoyOfTinkering.id("bullet"))).slots(0, 3))
				.addModule(new BulkBandolierModule(true))
				.addModule(InventoryMenuModule.ANY)
				.build();
		buildModifier(trickBandolier)
				.priority(70)
				.addModule(BandolierInventoryModule.builder().pattern(new Pattern(JoyOfTinkering.id("tipped_bullet"))).flatLimit(32).slotsPerLevel(3))
				.addModule(TrickBandolierModule.INSTANCE)
				.addModule(InventoryMenuModule.ANY)
				.build();

		buildModifier(extended)
				.addModule(StatBoostModule.add(JOTToolStats.MAX_AMMO).eachLevel(1))
				.build();
		buildModifier(overheat)
				.addModule(new OverheatModule(LevelingValue.eachLevel(5)))
				.addModule(MobEffectModule.builder(JOTEffects.overheat.get()).tool(ToolStackPredicate.and(HAS_OVERSLIME, ToolStackPredicate.context(ToolContextPredicate.fallback(ItemPredicate.tag(TinkerTags.Items.AMMO))).inverted())).time(RandomLevelingValue.perLevel(0, 100)).level(RandomLevelingValue.perLevel(0, 1)).build())
				.addModule(MobEffectModule.builder(JOTEffects.overheat.get()).tool(ToolStackPredicate.context(ToolContextPredicate.fallback(ItemPredicate.tag(TinkerTags.Items.AMMO)))).level(RandomLevelingValue.flat(2)).chance(LevelingValue.flat(1)).time(RandomLevelingValue.flat(100)).build())
				.addModule(FieryCounterModule.builder().tool(ToolStackPredicate.and(HAS_OVERSLIME, ToolStackPredicate.context(ToolContextPredicate.fallback(ItemPredicate.tag(TinkerTags.Items.ARMOR))))).chance(LevelingValue.flat(0.15f)).constant(LevelingValue.eachLevel(2.5f)).durabilityUsage(3).randomFlat(2).build())
				.build();
		buildModifier(headbutt)
				.addModule(new HeadbuttModule(LevelingValue.eachLevel(0.5f), 0.9f, 1.5f, LivingEntityPredicate.ANY, ModifierCondition.ANY_TOOL))
				.levelDisplay(ModifierLevelDisplay.SINGLE_LEVEL)
				.build();
		buildModifier(junkshot)
				.addModule(JunkshotModule.INSTANCE)
				.levelDisplay(ModifierLevelDisplay.NO_LEVELS)
				.build();
		buildModifier(southpaw)
				.addModule(SouthpawModule.INSTANCE)
				.levelDisplay(ModifierLevelDisplay.NO_LEVELS)
				.build();
		buildModifier(crackshot)
				.addModule(new CrackshotModule(LivingEntityPredicate.ANY, LevelingValue.eachLevel(0.1f)))
				.build();
		buildModifier(burstFire)
				.addModule(BurstfireModule.INSTANCE)
//				.addModule(StatBoostModule.multiplyAll(ToolStats.PROJECTILE_DAMAGE).eachLevel(-0.2f))
				.levelDisplay(new ModifierLevelDisplay.UniqueForLevels(5, true))
				.build();
		buildModifier(kaboom)
				.addModule(FireOnCritModule.INSTANCE)
				.addModule(StatBoostModule.add(JOTToolStats.MAX_AMMO).flat(-2f))
				.levelDisplay(ModifierLevelDisplay.NO_LEVELS)
				.build();
		buildModifier(greed)
				//max without greed: 8.5% + 6% looting 6 = 14.5%
				//max with greed: 8.5% + 5% looting 5 + 3.5% = 17%
				.addModule(new DropMobEquipmentModule(LevelingValue.eachLevel(0.035f))) //base is 8.5%, looting is +1% or 0.01
				.levelDisplay(ModifierLevelDisplay.SINGLE_LEVEL)
				.build();
		buildModifier(crushing)
				.addModule(MobEffectModule.builder(MobEffects.MOVEMENT_SLOWDOWN).level(RandomLevelingValue.perLevel(0, 1f)).time(RandomLevelingValue.random(60, 20)).build(), ModifierHooks.MELEE_HIT, ModifierHooks.MONSTER_MELEE_HIT)
				.addModule(MobEffectModule.builder(MobEffects.WEAKNESS).time(RandomLevelingValue.random(60, 20)).build(), ModifierHooks.MELEE_HIT, ModifierHooks.MONSTER_MELEE_HIT)
				.build();
		buildModifier(testPlacement)
				.addModule(new PlaceBlockFromToolInventoryModule(0, 0))
				.addModule(InventoryModule.builder().slots(3, 3))
				.addModule(InventoryMenuModule.SHIFT)
				.build();
		buildModifier(elytraBanner.getId())
				.addModule(ModifierRequirementsModule.builder().requireModifier(ModifierIds.wings, 1).translationKey("modifier.joy_of_tinkering.elytra_banner.requirement").build())
				.addModule(BannerModule.INSTANCE)
				.levelDisplay(ModifierLevelDisplay.NO_LEVELS)
				.build();
		buildModifier(greedy)
				.addModule(new DropMobEquipmentModule(LevelingValue.flat(0.035f)))
				.addModule(AttributeModule.builder(TinkerAttributes.EXPERIENCE_MULTIPLIER, AttributeModifier.Operation.MULTIPLY_BASE).minLevel(2).flat(0.25f))
				.levelDisplay(new ModifierLevelDisplay.UniqueForLevels(2))
				.build();

		buildModifier(echoic)
				.addModule(new EchoMeleeHitsModule(LevelingValue.flat(1f), LevelingValue.flat(0.75f), new LevelingInt(1, 1)))
				.addModule(MobEffectModule.builder(JOTEffects.echoing.get()).chance(LevelingValue.ONE).applyBeforeMelee(true).time(RandomLevelingValue.perLevel(60f, 40f)).buildWeapon())
                .addModule(new EchoProjectileHitsModule(LevelingValue.flat(1f), LevelingValue.flat(1f), LevelingInt.flat(3)))
				.addModule(new EchoCounterattackModule(LevelingValue.flat(1f), LevelingValue.flat(1), LevelingInt.flat(3), LevelingValue.ZERO, 1, ModifierCondition.ANY_TOOL))
//                .addModule(MobEffectModule.builder(JOTEffects.echoing.get()).chance(LevelingValue.ONE).applyBeforeMelee(true).time(RandomLevelingValue.perLevel(60f, 40f)).buildWeapon())
                .build();

		buildModifier(scooping)
				.levelDisplay(ModifierLevelDisplay.NO_LEVELS)
				.build();

		buildModifier(chopping)
				.levelDisplay(ModifierLevelDisplay.NO_LEVELS)
				.build();
	}

	@Override
	public String getName() {
		return "Joy Of Tinkering Modifier Provider";
	}
}
