package xyz.w4ve.beacongrid;

import java.util.Map;

/**
 * The mod's own two languages, picked in the settings rather than by the game's language so it can
 * be switched without leaving the world. English is the default and the fallback.
 */
public final class Lang {
	public static final String[] CODES = { "en", "es" };

	private static final Map<String, String> ES = Map.ofEntries(
			Map.entry("title", "BeaconGrid"),
			Map.entry("radius", "Radio del faro  (separación %d)"),
			Map.entry("position", "Un faro va en X, Z"),
			Map.entry("at_feet", "Faro donde estoy"),
			Map.entry("follow_y", "Seguir mi altura"),
			Map.entry("fixed_y", "Altura fija"),
			Map.entry("area_corners", "Esquinas del área: x1 z1 / x2 z2"),
			Map.entry("cover", "Cubrir esta área"),
			Map.entry("area_missing", "Rellena las dos esquinas (x z, x z)"),
			Map.entry("area_result", "%d faros (%d x %d), sobran %d x %d bloques"),
			Map.entry("overlay", "Superposición"),
			Map.entry("lines", "Líneas de la cuadrícula"),
			Map.entry("markers", "Marcadores de faros"),
			Map.entry("tint", "Colorear mi celda"),
			Map.entry("info", "Texto informativo"),
			Map.entry("see_through", "Ver a través del terreno"),
			Map.entry("range", "Celdas a tu alrededor / distancia máx."),
			Map.entry("marker_height", "Altura del marcador"),
			Map.entry("language", "Idioma: Español"),
			Map.entry("on", "sí"),
			Map.entry("off", "no"),
			Map.entry("done", "Hecho"),
			Map.entry("hud_header", "BeaconGrid  radio %d  separación %d"),
			Map.entry("hud_cell", "Celda %d, %d  faro en %d, %d"),
			Map.entry("hud_offset", "Desfase %d, %d  borde a %d"),
			Map.entry("msg_on", "BeaconGrid activado"),
			Map.entry("msg_off", "BeaconGrid desactivado"),
			Map.entry("msg_anchor", "Posición de faro fijada en %d, %d"));

	private static final Map<String, String> EN = Map.ofEntries(
			Map.entry("title", "BeaconGrid"),
			Map.entry("radius", "Beacon radius  (spacing %d)"),
			Map.entry("position", "A beacon goes at X, Z"),
			Map.entry("at_feet", "Beacon at my feet"),
			Map.entry("follow_y", "Follow my height"),
			Map.entry("fixed_y", "Fixed height"),
			Map.entry("area_corners", "Area corners: x1 z1 / x2 z2"),
			Map.entry("cover", "Cover this area"),
			Map.entry("area_missing", "Fill in both corners (x z, x z)"),
			Map.entry("area_result", "%d beacons (%d x %d), spare %d x %d blocks"),
			Map.entry("overlay", "Overlay"),
			Map.entry("lines", "Grid lines"),
			Map.entry("markers", "Beacon markers"),
			Map.entry("tint", "Tint my cell"),
			Map.entry("info", "Info text"),
			Map.entry("see_through", "See through terrain"),
			Map.entry("range", "Cells around you / max distance"),
			Map.entry("marker_height", "Marker height"),
			Map.entry("language", "Language: English"),
			Map.entry("on", "on"),
			Map.entry("off", "off"),
			Map.entry("done", "Done"),
			Map.entry("hud_header", "BeaconGrid  radius %d  spacing %d"),
			Map.entry("hud_cell", "Cell %d, %d  beacon at %d, %d"),
			Map.entry("hud_offset", "Offset %d, %d  edge %d away"),
			Map.entry("msg_on", "BeaconGrid on"),
			Map.entry("msg_off", "BeaconGrid off"),
			Map.entry("msg_anchor", "Beacon position set at %d, %d"));

	private Lang() {
	}

	public static String t(String key, Object... args) {
		Map<String, String> table = "es".equals(GridConfig.get().language) ? ES : EN;
		String text = table.getOrDefault(key, EN.getOrDefault(key, key));
		return args.length == 0 ? text : String.format(text, args);
	}

	/** The other language, for the settings button. */
	public static String next(String current) {
		return "es".equals(current) ? "en" : "es";
	}
}
