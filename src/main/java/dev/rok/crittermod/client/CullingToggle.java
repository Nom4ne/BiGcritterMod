package dev.rok.crittermod.client;

import dev.rok.crittermod.CritterMod;

import java.lang.reflect.Field;

/**
 * Switches Entity Culling off inside the Safari and puts it back on leaving.
 * Done by reflection, so the mod still runs without Entity Culling installed.
 * MoreCulling is left alone: it culls blocks, signs, paintings and the like, not mobs.
 */
public final class CullingToggle {

	private static final String CLASS = "dev.tr7zw.entityculling.versionless.EntityCullingVersionlessBase";

	private static boolean switchedOff;
	private static boolean unavailable;

	private CullingToggle() {
	}

	public static void tick() {
		if (unavailable) return;
		boolean wanted = ConfigManager.get().alerts.safariNoCulling;
		if (!switchedOff && wanted && SafariLocation.inside()) {
			// Only remembered as ours if it was on, so a player's own "off" survives.
			if (read()) switchedOff = write(false);
		} else if (switchedOff && (!wanted || !SafariLocation.inSafari())) {
			write(true);
			switchedOff = false;
		}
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
