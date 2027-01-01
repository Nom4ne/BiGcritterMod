package dev.rok.crittermod.client;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Warns once per visit when the Safari has fewer than three players, yourself included. */
public final class PartySizeWatch {

	private static final int MIN_PLAYERS = 3;
	/** The tab list's own header, e.g. "Players (4)". */
	private static final Pattern PLAYERS = Pattern.compile("Players \\((\\d+)\\)");

	private static boolean checked;

	private PartySizeWatch() {
	}

	public static void tick() {
		if (!SafariLocation.inSafari()) {
			checked = false;
			return;
		}
		if (checked || !SafariLocation.inside()) return;

		for (String entry : SafariLocation.tabListEntries()) {
			Matcher matcher = PLAYERS.matcher(entry);
			if (!matcher.matches()) continue;
			checked = true;
			int players = Integer.parseInt(matcher.group(1));
			if (players < MIN_PLAYERS && ConfigManager.get().alerts.fewPlayersAlert) {
				FullScreenAlert.show("FEW PLAYERS!", players + " in this Safari",
					"fewer than " + MIN_PLAYERS, 0xFF5555);
			}
			return;
		}
	}
}
