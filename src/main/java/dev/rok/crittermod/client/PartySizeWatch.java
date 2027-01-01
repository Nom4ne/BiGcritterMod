package dev.rok.crittermod.client;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Warns once per visit when the Safari has fewer than four players, yourself included. */
public final class PartySizeWatch {

	private static final int MIN_PLAYERS = 4;
	/** The tab list's own header, e.g. "Players (4)". */
	private static final Pattern PLAYERS = Pattern.compile("Players \\((\\d+)\\)");

	private static boolean checked;

	private PartySizeWatch() {
	}

	/** The server's area line is enough; the mapped position can lag behind it. */
	private static boolean arrived() {
		String area = SafariLocation.area();
		return SafariLocation.inside()
			|| (area != null && area.contains("Safari") && !area.contains("Entr"));
	}

	public static void tick() {
		if (!SafariLocation.inSafari()) {
			checked = false;
			return;
		}
		if (checked || !arrived()) return;

		for (String entry : SafariLocation.tabListEntries()) {
			Matcher matcher = PLAYERS.matcher(entry);
			if (!matcher.matches()) continue;
			checked = true;
			int players = Integer.parseInt(matcher.group(1));
			if (players < MIN_PLAYERS && ConfigManager.get().alerts.fewPlayersAlert) {
				FullScreenAlert.show("FEW PLAYERS!", players + " in this Safari",
					"fewer than " + MIN_PLAYERS, FullScreenAlert.FEW_PLAYERS);
			}
			return;
		}
	}
}
