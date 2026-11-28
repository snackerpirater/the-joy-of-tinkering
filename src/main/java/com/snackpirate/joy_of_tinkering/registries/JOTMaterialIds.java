package com.snackpirate.joy_of_tinkering.registries;

import com.snackpirate.joy_of_tinkering.JoyOfTinkering;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;
import slimeknights.tconstruct.tools.data.material.MaterialIds;

public class JOTMaterialIds {
	public static final MaterialId slimebronze = createMaterial("slimebronze");
	public static final MaterialId sugar = createMaterial("sugar");
	public static final MaterialId shimmervine = createMaterial("shimmervine");
	public static final MaterialId glowBerryVine = createMaterial("glow_berry_vine");
	public static final MaterialVariantId twistedShimmervine = MaterialVariantId.create(shimmervine, "twisting");
	public static final MaterialVariantId crimsonShimmervine = MaterialVariantId.create(shimmervine, "weeping");
	public static final MaterialId melanchor = createMaterial("melanchor");
	public static final MaterialId reverberite = createMaterial("reverberite");
	public static final MaterialId sculkbone = createMaterial("sculkbone");
    private static MaterialId createMaterial(String name) {
		return new MaterialId(JoyOfTinkering.id(name));
	}

}
