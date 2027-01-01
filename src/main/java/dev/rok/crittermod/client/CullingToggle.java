package dev.rok.crittermod.client;

import dev.rok.crittermod.CritterMod;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Switches Entity Culling off inside the Safari and puts it back on leaving.
 * Done by reflection, so the mod still runs without Entity Culling installed.
 * MoreCulling options are switched off and restored the same way.
 */
public final class CullingToggle {

	private static final String CLASS = "dev.tr7zw.entityculling.versionless.EntityCullingVersionlessBase";

	private static boolean switchedOff;
	private static boolean unavailable;

	private CullingToggle() {
	}

	public static void tick() {
		boolean wanted = ConfigManager.get().alerts.safariNoCulling;
		moreCulling(wanted);
		if (unavailable) return;
		if (!switchedOff && wanted && SafariLocation.inside()) {
			// Only remembered as ours if it was on, so a player's own "off" survives.
			if (read()) switchedOff = write(false);
		} else if (switchedOff && (!wanted || !SafariLocation.inSafari())) {
			write(true);
			switchedOff = false;
		}
	}

	private static final String[] MORE_CULLING = {"signTextCulling", "rainCulling",
		"useBlockStateCulling", "useCustomItemFrameRenderer", "itemFrameMapCulling",
		"useItemFrame3FaceCulling", "paintingCulling", "endGatewayCulling"};
	/** MoreCulling options that were on before we switched them off. */
	private static final List<Field> turnedOff = new ArrayList<>();
	private static boolean moreOff;

	private static void moreCulling(boolean wanted) {
		boolean off = !moreOff && wanted && SafariLocation.inside();
		boolean on = moreOff && (!wanted || !SafariLocation.inSafari());
		if (!off && !on) return;
		try {
			Object config = Class.forName("ca.fxco.moreculling.MoreCulling").getField("CONFIG").get(null);
			if (off) {
				for (String name : MORE_CULLING) {
					Field option = config.getClass().getField(name);
					if (!option.getBoolean(config)) continue;
					option.setBoolean(config, false);
					turnedOff.add(option);
				}
			} else {
				for (Field option : turnedOff) option.setBoolean(config, true);
				turnedOff.clear();
			}
		} catch (ReflectiveOperationException e) {
			CritterMod.LOGGER.debug("MoreCulling not toggled", e);
		}
		moreOff = off;
	}

	private static Field field() throws ReflectiveOperationException {
		return Class.forName(CLASS).getField("enabled");
	}

	private static boolean read() {
		try {
			return field().getBoolean(null);
		} catch (ReflectiveOperationException e) {
			unavailable = true;
			CritterMod.LOGGER.info("Entity Culling not found, nothing to switch off");
			return false;
		}
	}

	private static boolean write(boolean value) {
		try {
			field().setBoolean(null, value);
			return true;
		} catch (ReflectiveOperationException e) {
			unavailable = true;
			CritterMod.LOGGER.warn("Could not toggle Entity Culling", e);
			return false;
		}
	}
}
