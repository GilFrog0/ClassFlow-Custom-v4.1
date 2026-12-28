class WidgetBgStyle {
  const WidgetBgStyle({
    required this.key,
    required this.label,
    required this.assetPath,
    required this.accentHex,
    this.solidColorHex,
  });

  final String key;
  final String label;
  final String assetPath;
  final int accentHex;
  final int? solidColorHex;

  bool get isSolid => solidColorHex != null;
}

const List<WidgetBgStyle> kWidgetBgStyles = [
  WidgetBgStyle(key: 'neon_cyber', label: 'Неон Кибер', assetPath: 'assets/widget_bgs/cf_bg_neon_cyber.jpg', accentHex: 0xFF22D3EE),
  WidgetBgStyle(key: 'liquid_glass', label: 'Жидкое стекло', assetPath: 'assets/widget_bgs/cf_bg_liquid_glass.jpg', accentHex: 0xFFCBD5E1),
  WidgetBgStyle(key: 'aurora', label: 'Аврора', assetPath: 'assets/widget_bgs/cf_bg_aurora.jpg', accentHex: 0xFF34D399),
  WidgetBgStyle(key: 'sakura_night', label: 'Ночная сакура', assetPath: 'assets/widget_bgs/cf_bg_sakura_night.jpg', accentHex: 0xFFF472B6),
  WidgetBgStyle(key: 'sunset', label: 'Закат', assetPath: 'assets/widget_bgs/cf_bg_sunset.jpg', accentHex: 0xFFFB923C),
  WidgetBgStyle(key: 'cosmic_nebula', label: 'Космос', assetPath: 'assets/widget_bgs/cf_bg_cosmic_nebula.jpg', accentHex: 0xFFA78BFA),
  WidgetBgStyle(key: 'winter_frost', label: 'Мороз', assetPath: 'assets/widget_bgs/cf_bg_winter_frost.jpg', accentHex: 0xFF7DD3FC),
  WidgetBgStyle(key: 'emerald_glow', label: 'Изумруд', assetPath: 'assets/widget_bgs/cf_bg_emerald_glow.jpg', accentHex: 0xFF10B981),
  WidgetBgStyle(key: 'crimson_energy', label: 'Багряный', assetPath: 'assets/widget_bgs/cf_bg_crimson_energy.jpg', accentHex: 0xFFF87171),
  WidgetBgStyle(key: 'obsidian_gold', label: 'Чёрное золото', assetPath: 'assets/widget_bgs/cf_bg_obsidian_gold.jpg', accentHex: 0xFFFBBF24),
  WidgetBgStyle(key: 'lavender_mist', label: 'Лаванда', assetPath: 'assets/widget_bgs/cf_bg_lavender_mist.jpg', accentHex: 0xFFC084FC),
  WidgetBgStyle(key: 'ocean_depth', label: 'Океан', assetPath: 'assets/widget_bgs/cf_bg_ocean_depth.jpg', accentHex: 0xFF38BDF8),
  WidgetBgStyle(key: 'carbon_stealth', label: 'Карбон', assetPath: 'assets/widget_bgs/cf_bg_carbon_stealth.jpg', accentHex: 0xFF60A5FA),
  WidgetBgStyle(key: 'amber_glow', label: 'Янтарь', assetPath: 'assets/widget_bgs/cf_bg_amber_glow.jpg', accentHex: 0xFFF59E0B),
  WidgetBgStyle(key: 'mono_silver', label: 'Монохром', assetPath: 'assets/widget_bgs/cf_bg_mono_silver.jpg', accentHex: 0xFFE2E8F0),
  WidgetBgStyle(key: 'indigo_silk', label: 'Индиго-шёлк', assetPath: 'assets/widget_bgs/cf_bg_indigo_silk.jpg', accentHex: 0xFF6366F1),
  WidgetBgStyle(key: 'midnight_pine', label: 'Полночный лес', assetPath: 'assets/widget_bgs/cf_bg_midnight_pine.jpg', accentHex: 0xFF2DD4BF),
  WidgetBgStyle(key: 'rain_bokeh', label: 'Ночной боке', assetPath: 'assets/widget_bgs/cf_bg_rain_bokeh.jpg', accentHex: 0xFF38BDF8),
  WidgetBgStyle(key: 'glacial_glass', label: 'Лёд и стекло', assetPath: 'assets/widget_bgs/cf_bg_glacial_glass.jpg', accentHex: 0xFFBAE6FD),
  WidgetBgStyle(key: 'solar_eclipse', label: 'Затмение', assetPath: 'assets/widget_bgs/cf_bg_solar_eclipse.jpg', accentHex: 0xFFFDE047),
  WidgetBgStyle(key: 'volcanic_basalt', label: 'Вулканический', assetPath: 'assets/widget_bgs/cf_bg_volcanic_basalt.jpg', accentHex: 0xFFF97316),
  WidgetBgStyle(key: 'burgundy_waves', label: 'Бордовый шёлк', assetPath: 'assets/widget_bgs/cf_bg_burgundy_waves.jpg', accentHex: 0xFFFB7185),
  WidgetBgStyle(key: 'arctic_ocean', label: 'Арктика', assetPath: 'assets/widget_bgs/cf_bg_arctic_ocean.jpg', accentHex: 0xFF0EA5E9),
  WidgetBgStyle(key: 'biolum_mist', label: 'Биолюминесценция', assetPath: 'assets/widget_bgs/cf_bg_biolum_mist.jpg', accentHex: 0xFF22D3EE),
  WidgetBgStyle(key: 'copper_dunes', label: 'Медные дюны', assetPath: 'assets/widget_bgs/cf_bg_copper_dunes.jpg', accentHex: 0xFFEA9156),
];

const List<WidgetBgStyle> kWidgetSolidBgStyles = [
  WidgetBgStyle(key: 'solid_black', label: 'Чёрный', assetPath: '', accentHex: 0xFF60A5FA, solidColorHex: 0xFF111318),
  WidgetBgStyle(key: 'solid_graphite', label: 'Графит', assetPath: '', accentHex: 0xFF94A3B8, solidColorHex: 0xFF262930),
  WidgetBgStyle(key: 'solid_gray', label: 'Серый', assetPath: '', accentHex: 0xFFCBD5E1, solidColorHex: 0xFF4B4E54),
  WidgetBgStyle(key: 'solid_white', label: 'Белый', assetPath: '', accentHex: 0xFF2563EB, solidColorHex: 0xFFF1F2F4),
  WidgetBgStyle(key: 'solid_pine', label: 'Хвойный', assetPath: '', accentHex: 0xFF34D399, solidColorHex: 0xFF234031),
  WidgetBgStyle(key: 'solid_emerald', label: 'Изумруд', assetPath: '', accentHex: 0xFF10B981, solidColorHex: 0xFF2F5D46),
  WidgetBgStyle(key: 'solid_navy', label: 'Тёмно-синий', assetPath: '', accentHex: 0xFF60A5FA, solidColorHex: 0xFF21344D),
  WidgetBgStyle(key: 'solid_burgundy', label: 'Бордовый', assetPath: '', accentHex: 0xFFFB7185, solidColorHex: 0xFF5B323C),
  WidgetBgStyle(key: 'solid_brown', label: 'Коричневый', assetPath: '', accentHex: 0xFFF59E0B, solidColorHex: 0xFF554330),
  WidgetBgStyle(key: 'solid_violet', label: 'Фиолетовый', assetPath: '', accentHex: 0xFFC084FC, solidColorHex: 0xFF5C4973),
  WidgetBgStyle(key: 'solid_slate', label: 'Сланцевый', assetPath: '', accentHex: 0xFF38BDF8, solidColorHex: 0xFF425052),
  WidgetBgStyle(key: 'solid_light_gray', label: 'Светло-серый', assetPath: '', accentHex: 0xFF1E293B, solidColorHex: 0xFFA9ADB0),
];

List<WidgetBgStyle> get kAllWidgetBgStyles => [
  ...kWidgetBgStyles,
  ...kWidgetSolidBgStyles,
];

WidgetBgStyle? findWidgetBgStyle(String? key) {
  if (key == null || key.isEmpty || key == 'none') return null;
  for (final s in kWidgetBgStyles) {
    if (s.key == key) return s;
  }
  for (final s in kWidgetSolidBgStyles) {
    if (s.key == key) return s;
  }
  return null;
}
