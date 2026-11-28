package com.snackpirate.joy_of_tinkering.data.materials;

import com.snackpirate.joy_of_tinkering.JoyOfTinkering;
import com.snackpirate.joy_of_tinkering.items.tools.FiringMechanismMaterialStats;
import com.snackpirate.joy_of_tinkering.items.tools.GunBarrelMaterialStats;
import com.snackpirate.joy_of_tinkering.items.tools.JOTToolStats;
import com.snackpirate.joy_of_tinkering.items.tools.PropellantMaterialStats;
import com.snackpirate.joy_of_tinkering.registries.JOTMaterialIds;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;
import slimeknights.tconstruct.library.client.data.material.AbstractMaterialRenderInfoProvider;
import slimeknights.tconstruct.library.client.data.material.AbstractMaterialSpriteProvider;
import slimeknights.tconstruct.library.client.data.spritetransformer.GreyToColorMapping;
import slimeknights.tconstruct.library.client.data.spritetransformer.GreyToSpriteTransformer;
import slimeknights.tconstruct.library.client.data.spritetransformer.RecolorSpriteTransformer;
import slimeknights.tconstruct.tools.data.material.MaterialIds;
import slimeknights.tconstruct.tools.stats.StatlessMaterialStats;

import static com.snackpirate.joy_of_tinkering.registries.JOTMaterialIds.*;

public class JOTMaterialSprites extends AbstractMaterialSpriteProvider {
	@Override
	public String getName() {
		return "Joy Of Tinkering Material Sprite Provider";
	}

	@Override
	protected void addAllMaterials() {

		buildMaterial(slimebronze).meleeHarvest().ranged().armor().maille().repairKit()
				.statType(JOTToolStats.Statless.BULLET_CASING)
				.statType(GunBarrelMaterialStats.ID)
				.statType(FiringMechanismMaterialStats.ID)
				.fallbacks("slime_metal", "metal")
				.transformer(new RecolorSpriteTransformer(GreyToColorMapping.builderFromBlack()
						.addARGB(63,  0xFF683603)
						.addARGB(102, 0xFF905408)
						.addARGB(140, 0xFFd45516)
						.addARGB(178, 0xFFff6313)
						.addARGB(216, 0xFFff8f3b)
						.addARGB(255, 0xFFffb480)
						.build()));
		buildMaterial(sugar)
				.statType(PropellantMaterialStats.ID)
				.fallbacks("crystal")
				.transformer(new RecolorSpriteTransformer(GreyToColorMapping.builderFromBlack()
						.addARGB(63,  0xFF535468)
						.addARGB(102, 0xFF84849f)
						.addARGB(140, 0xFFbab9cb)
						.addARGB(178, 0xFFd5d5df)
						.addARGB(216, 0xFFeaeaea)
						.addARGB(255, 0xFFffffff)
						.build()));
		buildMaterial(shimmervine)
				.statType(StatlessMaterialStats.BINDING, StatlessMaterialStats.BOWSTRING).cuirass().repairKit().laces()
				.fallbacks("primitive", "cloth")
				.transformer(new RecolorSpriteTransformer(GreyToColorMapping.builderFromBlack()
						.addARGB(63,  0xFF005300)
						.addARGB(102, 0xFF007b18)
						.addARGB(140, 0xFF00aa2c)
						.addARGB(178, 0xFF17dd62)
						.addARGB(216, 0xFF41f384)
						.addARGB(255, 0xFFaffdcd)
						.build()));
		buildMaterial(twistedShimmervine)
				.statType(StatlessMaterialStats.BINDING, StatlessMaterialStats.BOWSTRING).cuirass().repairKit().laces()
				.fallbacks("primitive", "cloth")
				.transformer(new RecolorSpriteTransformer(GreyToColorMapping.builderFromBlack()
						.addARGB(63,  0xFF005582)
						.addARGB(102, 0xFF1681e7)
						.addARGB(140, 0xFF44aeff)
						.addARGB(178, 0xFF7dbfff)
						.addARGB(216, 0xFFb3d5ff)
						.addARGB(255, 0xFFf0ffff)
						.build()));

		buildMaterial(crimsonShimmervine)
				.statType(StatlessMaterialStats.BINDING, StatlessMaterialStats.BOWSTRING).cuirass().repairKit().laces()
				.fallbacks("primitive", "cloth")
				.transformer(new RecolorSpriteTransformer(GreyToColorMapping.builderFromBlack()
						.addARGB(63,  0xFF933249)
						.addARGB(102, 0xFFd24d54)
						.addARGB(140, 0xFFff6c69)
						.addARGB(178, 0xFFff866f)
						.addARGB(216, 0xFFffa180)
						.addARGB(255, 0xFFffc6ac)
						.build()));

		ResourceLocation glowBerryTexture = JoyOfTinkering.id("item/material/glow_berry");
		ResourceLocation glowBerryOutline = JoyOfTinkering.id("item/material/glow_berry_outline");
		ResourceLocation glowBerryOutline2 = JoyOfTinkering.id("item/material/glow_berry_outline_2");
		buildMaterial(glowBerryVine)
				.statType(StatlessMaterialStats.BINDING, StatlessMaterialStats.BOWSTRING).cuirass().repairKit().laces()
				.fallbacks("primitive", "cloth")
				.transformer(GreyToSpriteTransformer.builderFromBlack()
						.addTexture(63,  glowBerryOutline2)
						.addTexture(102, glowBerryOutline)
						.addTexture(140, glowBerryTexture)
						.addTexture(178, glowBerryTexture)
						.addTexture(216, glowBerryTexture)
						.addTexture(255, glowBerryTexture)
						.build());

        buildMaterial(reverberite).meleeHarvest().ranged().repairKit()
                .statType(JOTToolStats.Statless.BULLET_CASING)
                .statType(GunBarrelMaterialStats.ID)
                .statType(FiringMechanismMaterialStats.ID)
                .fallbacks("crystalline", "metal_contrast", "metal")
                .transformer(new RecolorSpriteTransformer(GreyToColorMapping.builderFromBlack()
                        .addARGB(63,  0xFF29a6eb)
                        .addARGB(102, 0xFF29dfeb)
                        .addARGB(140, 0xFF111b21)
                        .addARGB(178, 0xFF052a32)
                        .addARGB(216, 0xFF034150)
                        .addARGB(255, 0xFF0a5060)
                        .build()));
		ResourceLocation sculkboneBorder = JoyOfTinkering.id("item/material/sculkbone_border");
		buildMaterial(sculkbone)
				.meleeHarvest().ranged().shieldCore().arrowShaft().ribcage()
				.fallbacks("bone")
				.transformer(GreyToSpriteTransformer.builderFromBlack()
						.addARGB(63, 0xFF40576c)
						.addARGB(102, 0xFF6e757b)
						.addARGB(140, 0xFF8ba087)
						.addARGB(178, 0xFFa2af86)
						.addARGB(216, 0xFFbbc39b)
						.addARGB(255, 0xFFd1d6b6)
						.build()
				);
		buildMaterial(melanchor)
				.slime().arrowHead()
				.fallbacks("slime")
				.transformer(new RecolorSpriteTransformer(GreyToColorMapping.builderFromBlack()
						.addARGB(63,  0xFF212121)
						.addARGB(102, 0xFF22272e)
						.addARGB(140, 0xFF28394d)
						.addARGB(178, 0xFF314558)
						.addARGB(216, 0xFF466279)
						.addARGB(255, 0xFF587b98)
						.build()));

	}
	public static class RenderInfo extends AbstractMaterialRenderInfoProvider {

		public RenderInfo(PackOutput packOutput, @Nullable AbstractMaterialSpriteProvider materialSprites, @Nullable ExistingFileHelper existingFileHelper) {
			super(packOutput, materialSprites, existingFileHelper);
		}

		@Override
		protected void addMaterialRenderInfo() {
			buildRenderInfo(slimebronze).color(0xff6313).fallbacks("slime_metal", "metal");
			buildRenderInfo(shimmervine).color(0x41f384).fallbacks("primitive", "cloth").luminosity(9);
			buildRenderInfo(glowBerryVine).color(0x70922d).fallbacks("primitive", "cloth").luminosity(9);
			buildRenderInfo(crimsonShimmervine).color(0xff866f).fallbacks("primitive", "cloth").luminosity(9);
			buildRenderInfo(twistedShimmervine).color(0x05dfc6).fallbacks("primitive", "cloth").luminosity(9);
			buildRenderInfo(sugar).color(0xffffff).fallbacks("crystal");
            buildRenderInfo(reverberite).color(0x007782).fallbacks("crystalline", "metal_contrast", "metal").luminosity(7);
			buildRenderInfo(sculkbone).color(0xd1d6b6).fallbacks("bone");
			buildRenderInfo(melanchor).color(0x466279).fallbacks("slime");
		}

		@Override
		public String getName() {
			return "Joy Of Tinkering Material Render Info Provider";
		}
	}
}
