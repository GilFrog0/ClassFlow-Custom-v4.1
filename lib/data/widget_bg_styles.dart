class WidgetBgStyle {
  const WidgetBgStyle({
    required this.key,
    required this.label,
    required this.assetPath,
    required this.accentHex,
  });

  final String key;
  final String label;
  final String assetPath;
  final int accentHex;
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
];

WidgetBgStyle? findWidgetBgStyle(String? key) {
  if (key == null || key.isEmpty || key == 'none') return null;
  for (final s in kWidgetBgStyles) {
    if (s.key == key) return s;
  }
  return null;
}
