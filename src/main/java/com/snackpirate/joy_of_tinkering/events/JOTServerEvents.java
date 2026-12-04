package com.snackpirate.joy_of_tinkering.events;

import be.florens.expandability.api.forge.LivingFluidCollisionEvent;
import be.florens.expandability.api.forge.PlayerSwimEvent;
import com.snackpirate.joy_of_tinkering.JoyOfTinkering;
import com.snackpirate.joy_of_tinkering.data.tags.JOTEntityTags;
import com.snackpirate.joy_of_tinkering.data.tools.JOTToolDefinitionProvider;
import com.snackpirate.joy_of_tinkering.data.tags.JOTItemTags;
import com.snackpirate.joy_of_tinkering.registries.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.SculkShriekerBlockEntity;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import net.minecraftforge.event.entity.EntityTeleportEvent;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import slimeknights.tconstruct.common.Sounds;
import slimeknights.tconstruct.common.TinkerEffect;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.fluids.TinkerFluids;
import slimeknights.tconstruct.fluids.util.ConstantFluidContainerWrapper;
import slimeknights.tconstruct.library.events.teleport.ReturningTeleportEvent;
import slimeknights.tconstruct.library.json.LevelingValue;
import slimeknights.tconstruct.library.materials.MaterialRegistry;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.ModifierManager;
import slimeknights.tconstruct.library.modifiers.hook.mining.BreakSpeedContext;
import slimeknights.tconstruct.library.modifiers.util.ModifierDeferredRegister;
import slimeknights.tconstruct.library.recipe.FluidValues;
import slimeknights.tconstruct.library.tools.definition.module.mining.IsEffectiveToolHook;
import slimeknights.tconstruct.library.tools.helper.ToolDamageUtil;
import slimeknights.tconstruct.library.tools.helper.ToolHarvestLogic;
import slimeknights.tconstruct.library.tools.item.armor.ModifiableArmorItem;
import slimeknights.tconstruct.library.tools.nbt.MaterialNBT;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.utils.BlockSideHitListener;
import slimeknights.tconstruct.tools.data.material.MaterialIds;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Mod.EventBusSubscriber(modid = JoyOfTinkering.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class JOTServerEvents {
	@SubscribeEvent
	static void bucketPickup(PlayerInteractEvent.EntityInteractSpecific event) {
		if (event.getEntity().isHolding(Items.BUCKET) && event.getTarget() instanceof Slime slime && slime.isTiny()) {
			Item bucketItem = switch (slime.getType().getDescriptionId()) {
				case "entity.minecraft.slime" -> JOTItems.BUCKET_OF_SLIME.asItem();
				case "entity.minecraft.magma_cube" -> JOTItems.BUCKET_OF_MAGMA_CUBE.asItem();
				case "entity.tconstruct.terracube" -> JOTItems.BUCKET_OF_TERRACUBE.asItem();
				case "entity.tconstruct.sky_slime" -> JOTItems.BUCKET_OF_SKYSLIME.asItem();
				case "entity.tconstruct.ender_slime" -> JOTItems.BUCKET_OF_ENDERSLIME.asItem();
				default -> Items.BUCKET;
			};
			if (!bucketItem.equals(Items.BUCKET)) {
				event.getLevel().playSound(event.getEntity(), event.getPos(), SoundEvents.BUCKET_FILL, SoundSource.NEUTRAL, 1, 1);
				event.getTarget().remove(Entity.RemovalReason.DISCARDED);

				if (!event.getEntity().level().isClientSide()) {
					if (event.getEntity().getAbilities().instabuild) {
						event.getEntity().addItem(new ItemStack(bucketItem));
					} else {
						InteractionHand hand = event.getEntity().getItemInHand(InteractionHand.MAIN_HAND).is(Items.BUCKET) ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
						event.getEntity().setItemInHand(hand, new ItemStack(bucketItem));
						//if there's no cooldown, the right click picks up the slime then immediately dumps it back out
						event.getEntity().getCooldowns().addCooldown(bucketItem, 1);
					}
				}
				event.setCanceled(true);
			}
		}
	}
	@SubscribeEvent
	static void fluidCaps(AttachCapabilitiesEvent<ItemStack> event) {
		ItemStack stack = event.getObject();
		itemPouring(event, stack, JOTItems.powderSnowBottle.get(), TinkerFluids.powderedSnow.get(), FluidValues.BOTTLE, Items.GLASS_BOTTLE.getDefaultInstance());
	}
	public static void itemPouring(AttachCapabilitiesEvent<ItemStack> event, ItemStack itemStack, Item input, Fluid fluidObject, int amount, ItemStack output) {
		if (itemStack.getItem().equals(input)) {
			event.addCapability(
					JoyOfTinkering.id("pouring_capability_" + ForgeRegistries.ITEMS.getKey(input).getPath()),
					new ConstantFluidContainerWrapper(new FluidStack(fluidObject, amount), itemStack, output)
			);
		}
	}

    @SubscribeEvent
    static void livingHurt(LivingHurtEvent event) {
		LivingEntity entity = event.getEntity();
		//magmadaptive lavaproofing
        if (entity.hasEffect(JOTEffects.MAGMADAPTATION.get()) && event.getSource().equals(event.getEntity().damageSources().lava())) {
            event.setCanceled(true);
        }
		float originalDamage = event.getAmount();
		DamageSource source = event.getSource();
		//overheat modifier
		if (source.is(TinkerTags.DamageTypes.FIRE_PROTECTION)) {
			int level = TinkerEffect.getLevel(entity, JOTEffects.overheat);
//			JoyOfTinkering.LOGGER.info("overheat level {}", level);
			if (level > 0) {
				originalDamage *= (1 + (level / 5f)); //level 1 = 20%, 2 = 40%, etc
			}
		}
		event.setAmount(originalDamage);
    }

	@SubscribeEvent
	static void magmadaptiveLavaSwimming(PlayerSwimEvent event) {
		if (event.getEntity().hasEffect(JOTEffects.MAGMADAPTATION.get()) && event.getEntity().isInLava()) {
			event.setResult(Event.Result.ALLOW);
		}
	}

	@SubscribeEvent
	static void handleFluidCollisionHook(LivingFluidCollisionEvent event) {
		if (!event.getEntity().getItemBySlot(EquipmentSlot.FEET).is(TinkerTags.Items.BOOTS)) return;
		ToolStack tool = ToolStack.from(event.getEntity().getItemBySlot(EquipmentSlot.FEET));
		for (ModifierEntry entry: tool.getModifierList()) {
			if (entry.getHook(JOTModifierHooks.FLUID_COLLISION).shouldCollide(tool, entry, event.getEntity(), EquipmentSlot.FEET, event.getFluidState().getType())) event.setResult(Event.Result.ALLOW);
		}
	}
	@SubscribeEvent
	static void handleHarvestCheckHook(PlayerEvent.HarvestCheck event) {
		if (!event.getEntity().getItemBySlot(EquipmentSlot.CHEST).is(TinkerTags.Items.CHESTPLATES)) return;
		ToolStack tool = ToolStack.from(event.getEntity().getItemBySlot(EquipmentSlot.CHEST));
		for (ModifierEntry entry: tool.getModifierList()) {
			if (entry.getHook(JOTModifierHooks.HARVEST_CHECK).canHarvest(tool, entry, event.getEntity(), EquipmentSlot.CHEST, event)) event.setCanHarvest(true);
		}
	}
	@SubscribeEvent
//			(priority = EventPriority.LOWEST) //runs after tinkers because of chestplate haste
	static void breakSpeedOnChestplates(PlayerEvent.BreakSpeed event) {
		Player player = event.getEntity();
		// tool break speed hook
		ItemStack stack = player.getItemBySlot(EquipmentSlot.CHEST);
		if (!player.hasItemInSlot(EquipmentSlot.MAINHAND) && !player.hasItemInSlot(EquipmentSlot.OFFHAND)) {
			ToolStack tool = ToolStack.from(stack);
			if (tool.getModifierLevel(JOTModifierIds.fistMining) < 1) return;
			if (!tool.isBroken()) {
				List<ModifierEntry> modifiers = tool.getModifierList();
				if (!modifiers.isEmpty()) {
					// build context
					BreakSpeedContext context = new BreakSpeedContext.Event(
							event,
							BlockSideHitListener.getSideHit(event.getEntity()),
							IsEffectiveToolHook.isEffective(tool, event.getState()),
							BreakSpeedContext.getMiningModifier(event.getEntity())
					);

					// run each modifier hook
					float speed = event.getNewSpeed();
					for (ModifierEntry entry : tool.getModifierList()) {
						speed = entry.getHook(ModifierHooks.BREAK_SPEED).modifyBreakSpeed(tool, entry, context, speed);
						// if any modifier cancels mining, stop right here
						if (speed < 0 || event.isCanceled()) {
							break;
						}
					}
					// update the speed
					player.swing(InteractionHand.OFF_HAND);
					event.setNewSpeed(speed);
				}
			}
		}

		// armor haste shouldn't affect armor mining, if that makes sense
//		double armorMultiplier = player.getAttributeValue(TinkerAttributes.MINING_SPEED_MULTIPLIER.get()) + player.getAttributeValue(TinkerAttributes.MINING_SPEED_MULTIPLIER.get());
//		if (armorMultiplier >= 0) {
//			event.setNewSpeed((float) (event.getNewSpeed() * armorMultiplier));
//		}
	}
	@SubscribeEvent
	static void blockBreakChestplate(BlockEvent.BreakEvent event) {
		Player player = event.getPlayer();
		// tool break speed hook
		ItemStack stack = player.getItemBySlot(EquipmentSlot.CHEST);
		if (stack.is(TinkerTags.Items.HARVEST)) {
			ToolStack.from(stack);
			// modifiers using additive boosts may want info on the original boosts provided
			ToolHarvestLogic.mineBlock(stack, event.getPlayer().level(), event.getState(), event.getPos(), event.getPlayer());
		}
	}

	@SubscribeEvent
	static void knockfrontKnockback(LivingKnockBackEvent event) {
		if (event.getEntity().getItemBySlot(EquipmentSlot.HEAD).is(TinkerTags.Items.HELMETS) && ToolStack.from(event.getEntity().getItemBySlot(EquipmentSlot.HEAD)).getModifierLevel(JOTModifierIds.skyward) > 0) {
//			event.setRatioX(-event.getRatioX());
//			event.setRatioZ(-event.getRatioZ());
			event.getEntity().push(0, event.getStrength(), 0);
			event.setStrength(0f);
		}
	}
	@SubscribeEvent
	static void getGunAmmo(LivingGetProjectileEvent event) {
		if (event.getProjectileWeaponItemStack().is(JOTItemTags.MOD_GUNS)) {
//			JoyOfTinkering.LOGGER.info("ammo: {}", event.getProjectileItemStack());
			//if the player is in creative and does not have a bullet in the inventory
			if (event.getEntity() instanceof Player p && p.getAbilities().instabuild && !event.getProjectileItemStack().is(JOTItems.BULLET.get())) {
				ToolStack bullets = ToolStack.createTool(JOTItems.BULLET.get(), JOTToolDefinitionProvider.BULLET, MaterialNBT.of(MaterialRegistry.getMaterial(MaterialIds.flint), MaterialRegistry.getMaterial(MaterialIds.iron), MaterialRegistry.getMaterial(MaterialIds.gunpowder)));
				ItemStack stack = bullets.createStack();
				stack.setCount(1);
				event.setProjectileItemStack(stack);
			}
		}
	}
	private static final LevelingValue chance = LevelingValue.eachLevel(0.035f);
	@SubscribeEvent
	static void greedyBoots(LivingDropsEvent event) {
		if (event.getSource().getEntity() instanceof Player player && player.getItemBySlot(EquipmentSlot.FEET).getItem() instanceof ModifiableArmorItem) {
			ToolStack tool = ToolStack.from(player.getItemBySlot(EquipmentSlot.FEET));
			int greedLevel = tool.getModifierLevel(JOTModifierIds.greed);
//			ArrayList<ItemStack> items = new ArrayList<>(event.getDrops().stream().map(ItemEntity::getItem).toList());

			if (event.getEntity() instanceof Mob mob && !mob.getType().is(JOTEntityTags.GREED_IMMUNE)) {
//			JoyOfTinkering.LOGGER.info("greed 3");
				for (EquipmentSlot slot: EquipmentSlot.values()) {
					if (!mob.getItemBySlot(slot).isEmpty() && mob.getEquipmentDropChance(slot) != 2) {
//					JoyOfTinkering.LOGGER.info("greed 4 slot {}", slot.getName());
						ItemStack item = mob.getItemBySlot(slot);
						event.getDrops().removeIf((entity) -> entity.getItem().equals(item, false));
						float chanceToDrop = mob.getEquipmentDropChance(slot) + (0.01f*event.getLootingLevel()) + chance.compute(greedLevel);
//					JoyOfTinkering.LOGGER.info("chance to drop {} + {} + {}", mob.getEquipmentDropChance(slot), (0.01f*context.getLootingModifier()), chance.compute(modifier.getLevel()));
						if (event.getEntity().getRandom().nextFloat() < chanceToDrop) {
//						JoyOfTinkering.LOGGER.info("success");
							event.getDrops().add(mob.spawnAtLocation(item));
						}
					}
				}
			}
		}
	}

	@SubscribeEvent
	static void dropSculkbone(LivingDropsEvent event) {
		LivingEntity living = event.getEntity();
		if (living.getType().is(EntityTypeTags.SKELETONS) && living.wasExperienceConsumed()) { //experienced consumed only happens when sculk eats the entity
			Collection<ItemEntity> drops = event.getDrops();
			int numBones = drops.stream().map(ItemEntity::getItem).filter(stack -> stack.is(JOTItemTags.lootableBones)).mapToInt(ItemStack::getCount).sum();
//			JoyOfTinkering.LOGGER.info("num bones {}", numBones);
			drops.removeIf(entity -> entity.getItem().is(JOTItemTags.lootableBones));
			living.spawnAtLocation(new ItemStack(JOTItems.sculkbone, numBones));
		}
	}

	@SubscribeEvent
	static void harvestMelanchor(PlayerInteractEvent.RightClickBlock event) {
		Player player = event.getEntity();
		if (player.getItemInHand(event.getHand()).is(Items.GLASS_BOTTLE) || player.getItemInHand(event.getHand()).is(Items.BUCKET)) {
//			JoyOfTinkering.LOGGER.info("bottle click");
			if (player.level().getBlockState(event.getPos()).is(Blocks.SCULK_SHRIEKER)) {
//				JoyOfTinkering.LOGGER.info("shrieker click");
				player.level().playSound(player, event.getPos(), SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS);
				player.swing(event.getHand());
				if (event.getLevel() instanceof ServerLevel server) {
					((SculkShriekerBlockEntity) player.level().getBlockEntity(event.getPos())).tryShriek(server, (ServerPlayer) player);
				}
				if (event.getItemStack().is(Items.GLASS_BOTTLE)) {
					if (!player.getAbilities().instabuild) event.getItemStack().shrink(1);
					if (event.getItemStack().isEmpty()) {
						player.setItemInHand(event.getHand(), JOTItems.melanchorBottle.get().getDefaultInstance());
					} else {
						player.addItem(JOTItems.melanchorBottle.get().getDefaultInstance());
					}
				} else if (event.getItemStack().is(Items.BUCKET)) {
					if (!player.getAbilities().instabuild) event.getItemStack().shrink(1);
					if (event.getItemStack().isEmpty()) {
						player.setItemInHand(event.getHand(), JOTFluids.melanchor.getBucket().getDefaultInstance());
					} else {
						player.addItem(JOTFluids.melanchor.getBucket().getDefaultInstance());
					}
				}
			}
		}
	}
//	@SuppressWarnings({"deprecation", "OverrideOnly"})
//	@SubscribeEvent(priority = EventPriority.LOW)
//	static void spawnLavaLoafers(MobSpawnEvent.FinalizeSpawn event) {
//		Mob mob = event.getEntity();
//		EntityType<?> type = mob.getType();
//		ServerLevelAccessor level = event.getLevel();
//		if ((type == EntityType.PIGLIN || type == EntityType.ZOMBIFIED_PIGLIN) && level.getRandom().nextFloat() < 0.075f) {
//			event.setCanceled(true);
//			RandomSource random = level.getRandom();
//			mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), event.getSpawnType(), event.getSpawnData(), event.getSpawnTag());
//			mob.setItemSlot(EquipmentSlot.FEET, ToolBuildHandler.buildItemRandomMaterials(TAItems.LAVA_LOAFERS.get(), random));
//		}
//	}

//	@SubscribeEvent
//	static void stickinessMovement(TickEvent.PlayerTickEvent event) {
//		Player entity = event.player;
//		if (entity.getAttributeValue(JOTAttributes.stickiness.get()) > 0) {
////			if (entity.horizontalCollision) JoyOfTinkering.LOGGER.info("horiz");
////			if (entity.minorHorizontalCollision) JoyOfTinkering.LOGGER.info("minor");
//		}
//	}

	@net.minecraftforge.fml.common.Mod.EventBusSubscriber(modid = JoyOfTinkering.MOD_ID, bus = net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus.MOD)
	private static class Mod {
		@SubscribeEvent
		static void entityAttributes(EntityAttributeModificationEvent event) {
			addToAll(event, JOTAttributes.stickiness);
		}
		private static void addToAll(EntityAttributeModificationEvent event, RegistryObject<Attribute> attribute) {
			addToAll(event, attribute, attribute.get().getDefaultValue());
		}
		private static void addToAll(EntityAttributeModificationEvent event, RegistryObject<Attribute> attribute, double defaultValue) {
			Attribute attr = attribute.get();
			for (EntityType<? extends LivingEntity> entity : event.getTypes()) {
				event.add(entity, attr, defaultValue);
			}
		}
	}
}
