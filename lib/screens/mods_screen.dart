import 'dart:convert';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:shared_preferences/shared_preferences.dart';
import '../models/classflow_models.dart';
import '../data/widget_bg_styles.dart';
import '../models/theme_settings.dart';
import '../theme/palettes.dart';
import '../utils/theme_helper.dart';
import '../widgets/floating_nav_bar.dart';
import '../widgets/themed_background.dart';

class ModItem {
  const ModItem({
    required this.id,
    required this.name,
    required this.subtitle,
    required this.category,
    required this.raw,
  });

  final String id;
  final String name;
  final String subtitle;
  final String category;
  final Map<String, dynamic> raw;

  String get targetWidget => (raw['targetWidget'] as String?) ?? '';

  Map<String, dynamic> toJson() => {
        ...raw,
        'id': id,
        'name': name,
        'subtitle': subtitle,
        'category': category,
      };

  String toPrettyJson() => const JsonEncoder.withIndent('  ').convert(toJson());

  factory ModItem.fromJson(Map<String, dynamic> j) => ModItem(
        id: (j['id'] as String?) ??
            'mod_${DateTime.now().microsecondsSinceEpoch}',
        name: (j['name'] as String?) ?? 'Пользовательский мод',
        subtitle: (j['subtitle'] as String?) ?? 'Импортированный шаблон',
        category: (j['category'] as String?) ?? 'Виджеты',
        raw: Map<String, dynamic>.from(j),
      );
}

int? _parseHexColor(dynamic value) {
  if (value is int) return value;
  if (value is String) {
    var s = value.trim().replaceFirst('#', '');
    if (s.length == 6) s = 'FF$s';
    if (s.length == 8) return int.tryParse(s, radix: 16);
  }
  return null;
}

String _toHexArgb(int argb) =>
    '#${argb.toUnsigned(32).toRadixString(16).padLeft(8, '0').toUpperCase()}';

NavBarStyle? _parseNavStyle(dynamic value) {
  if (value is! String) return null;
  final target = value.trim().toLowerCase();
  for (final st in NavBarStyle.values) {
    if (st.name.toLowerCase() == target) return st;
  }
  return null;
}


const String kClassFlowModAiPrompt = '''Ты — генератор JSON-модов для Android-приложения cat_widgets (v5.6).
Выдай ТОЛЬКО валидный JSON-объект (без markdown-комментариев и пояснений) — либо один объект, либо массив объектов.

Обязательные поля каждого мода:
- "id": уникальная строка латиницей (snake_case)
- "name": короткое название на русском
- "subtitle": краткое описание (1 строка)
- "category": строго одно из: "Виджеты" | "Темы" | "Школа" | "Декор"

Поддерживаемые секции (можно комбинировать в одном моде):
1) Виджет "Яндекс Музыка 4×1":
   "targetWidget": "music4x1",
   "style": {
     "backgroundColor": "#3814161D",
     "borderColor": "#1AFFFFFF",
     "cornerRadiusDp": 26,
     "showArtist": true,
     "showCornerBadge": true,
     "textColor": "#FFFFFFFF",
     "subTextColor": "#BFFFFFFF",
     "bgStyle": "none"
   }
   (showCornerBadge: true/false — показывать ли звёздочку Яндекс Музыки в углу)
2) Единый движок виджетов (Школа 2×2/4×2/4×4/Lock, Температура 2×2, Система 4×2, Speedtest 4×2/2×2/4×1, Стек 4×2/4×1/2×2, Часы, Календарь, Погода, Прогресс, Солнце, Батарея 4×1, Кубик, Таймер сна, ИИ-чат, Мульти-папки):
   "targetWidget": "extra",
   "extraStyle": {
     "bgColor": "#202126",
     "alphaPercent": 80,
     "borderAlphaPercent": 10,
     "cornerDp": 24,
     "accentColor": "#3B82F6",
     "textColor": "#FFFFFF",
     "bgStyle": "none",
     "frostedGlass": true,
     "edgeLight": false,
     "solidPanels": false,
     "textScalePercent": 100
   }
   (cornerDp рекомендуемый диапазон: 0–26; textScalePercent: 75–140)
3) Нижний хотбар:
   "hotbar": {
     "style": "liquidGlass",
     "blur": 18,
     "opacity": 0.55,
     "rimOpacity": 0.25,
     "showLabels": true
   }
4) Новый простой виджет (2×2 / 4×1 / 4×2 — добавляется в библиотеку без пересборки APK!):
   "targetWidget": "custom",
   "customWidget": {
     "title": "",
     "text": "GilFrog",
     "subtitle": "",
     "align": "center",
     "textSp": 24,
     "bold": true,
     "tapPackage": "",
     "useCustomStyle": true,
     "bgStyle": "liquid_glass",
     "bgColor": "#131B2E",
     "alphaPercent": 88,
     "borderAlphaPercent": 16,
     "cornerDp": 24,
     "accentColor": "#60A5FA",
     "textColor": "#FFFFFF",
     "frostedGlass": true,
     "edgeLight": true,
     "solidPanels": false,
     "textScalePercent": 100
   }
   (Поддерживаются динамические токены в title/text/subtitle: {time}, {date}, {day}, {battery}, {temp}; align: "left" | "center" | "right"; textSp: 12–48; cornerDp: 0–36; tapPackage: package name приложения или "" для открытия настроек виджета.)

Доступные значения bgStyle (37 встроенных фонов: 25 текстурных + 12 однотонных, или "none"):
none, neon_cyber, liquid_glass, aurora, sakura_night, sunset, cosmic_nebula, winter_frost, emerald_glow, crimson_energy, obsidian_gold, lavender_mist, ocean_depth, carbon_stealth, amber_glow, mono_silver, indigo_silk, midnight_pine, rain_bokeh, glacial_glass, solar_eclipse, volcanic_basalt, burgundy_waves, arctic_ocean, biolum_mist, copper_dunes, solid_black, solid_graphite, solid_gray, solid_white, solid_pine, solid_emerald, solid_navy, solid_burgundy, solid_brown, solid_violet, solid_slate, solid_light_gray

Доступные значения hotbar.style:
capsule, soft, square, glass, liquidGlass

Цвета задавай в HEX "#RRGGBB" или "#AARRGGBB". Для полупрозрачного стекла ставь alphaPercent 20–50 и borderAlphaPercent 0–15 (чтобы не было резкой белой рамки).

Мой запрос на мод: [ОПИШИ СВОЙ СТИЛЬ / ЦВЕТА / ВИДЖЕТЫ]''';

const Map<String, Map<String, dynamic>> _kTemplates = {
  'Яндекс Музыка 4×1 (стекло)': {
    'id': 'yandex_music_glass_4x1',
    'name': 'Яндекс Музыка 4×1 (Стекло)',
    'subtitle': 'Прозрачное стекло без обложки, трек + артист + звезда',
    'category': 'Виджеты',
    'targetWidget': 'music4x1',
    'style': {
      'backgroundColor': '#3814161D',
      'borderColor': '#38FFFFFF',
      'cornerRadiusDp': 26,
      'showArtist': true,
      'showCornerBadge': true,
      'textColor': '#FFFFFFFF',
      'subTextColor': '#BFFFFFFF',
    },
    'autoRedirectPermission':
        'android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS',
  },
  'Экстра-виджеты (цвета)': {
    'id': 'extra_widgets_preset',
    'name': 'Свой стиль экстра-виджетов',
    'subtitle':
        'Цвета, прозрачность и скругление (Температура, Система, Часы, Календарь)',
    'category': 'Виджеты',
    'targetWidget': 'extra',
    'style': {
      'bgColor': '#202126',
      'alphaPercent': 92,
      'cornerDp': 24,
      'accentColor': '#3B82F6',
      'textColor': '#FFFFFF',
    },
  },
  'Хотбар Liquid Glass': {
    'id': 'hotbar_liquid_glass',
    'name': 'Liquid Glass хотбар',
    'subtitle': 'Настройка размытия, плотности и блика нижней панели',
    'category': 'Темы',
    'hotbar': {
      'style': 'liquidGlass',
      'blur': 18,
      'opacity': 0.55,
      'rimOpacity': 0.35,
      'showLabels': true,
    },
  },
  'Свой виджет (2×2 / 4×1 / 4×2)': {
    'id': 'gilfrog_2x2',
    'name': 'GilFrog',
    'subtitle': 'Простой виджет 2×2 с текстом по центру',
    'category': 'Декор',
    'targetWidget': 'custom',
    'customWidget': {
      'title': '',
      'text': 'GilFrog',
      'subtitle': '',
      'align': 'center',
      'textSp': 28,
      'bold': true,
      'tapPackage': '',
      'useCustomStyle': true,
      'bgStyle': 'liquid_glass',
      'bgColor': '#131B2E',
      'alphaPercent': 88,
      'borderAlphaPercent': 16,
      'cornerDp': 24,
      'accentColor': '#60A5FA',
      'textColor': '#FFFFFF',
      'frostedGlass': true,
      'edgeLight': true,
      'solidPanels': false,
      'textScalePercent': 100,
    },
  },
  'Пустой шаблон': {
    'id': 'custom_mod_1',
    'name': 'Мой мод',
    'subtitle': 'Описание мода',
    'category': 'Декор',
  },
};

class ModsScreen extends StatefulWidget {
  const ModsScreen({
    super.key,
    required this.settings,
    this.onUpdateTheme,
  });

  final AppSettings settings;
  final ValueChanged<ThemeSettings>? onUpdateTheme;

  @override
  State<ModsScreen> createState() => _ModsScreenState();
}

class _ModsScreenState extends State<ModsScreen> {
  static const _channel = MethodChannel('com.classflow.app/widgets');
  static const _enabledKey = 'cf_user_mods_enabled_v3';
  static const _customKey = 'cf_user_mods_list_v3';

  int _tab = 0; // 0 = Установленные, 1 = Добавить
  String _filter = 'Все';
  Set<String> _enabled = {};
  List<ModItem> _mods = [];

  @override
  void initState() {
    super.initState();
    _load();
  }

  Future<void> _load() async {
    final prefs = await SharedPreferences.getInstance();
    final savedEnabled = prefs.getStringList(_enabledKey);
    final savedMods = prefs.getString(_customKey);
    if (!mounted) return;
    setState(() {
      if (savedEnabled != null) _enabled = savedEnabled.toSet();
      if (savedMods != null && savedMods.isNotEmpty) {
        try {
          final list = jsonDecode(savedMods) as List<dynamic>;
          _mods = list
              .whereType<Map>()
              .map((m) => ModItem.fromJson(Map<String, dynamic>.from(m)))
              .toList();
        } catch (_) {}
      }
    });
  }

  Future<void> _save() async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.setStringList(_enabledKey, _enabled.toList());
    await prefs.setString(
      _customKey,
      jsonEncode(_mods.map((e) => e.toJson()).toList()),
    );
  }

  Future<String> _applyMod(
    ModItem mod, {
    required bool enable,
    bool allowRedirect = true,
  }) async {
    final raw = mod.raw;
    final applied = <String>[];
    final styleMap = raw['style'] is Map
        ? Map<String, dynamic>.from(raw['style'] as Map)
        : <String, dynamic>{};

    if (mod.targetWidget == 'music4x1' || raw.containsKey('musicStyle')) {
      final m = raw['musicStyle'] is Map
          ? Map<String, dynamic>.from(raw['musicStyle'] as Map)
          : styleMap;
      if (enable) {
        final cornerRaw = m['cornerRadiusDp'] ?? m['cornerDp'];
        await _channel.invokeMethod<void>('saveMusicWidgetPrefs', {
          'bgColor':
              _parseHexColor(m['backgroundColor'] ?? m['bgColor']) ?? 0x3814161D,
          'borderColor': _parseHexColor(m['borderColor']) ?? 0x38FFFFFF,
          'cornerDp': (cornerRaw as num?)?.toInt() ?? 26,
          'showArtist': (m['showArtist'] as bool?) ?? true,
          'showCornerBadge': (m['showCornerBadge'] as bool?) ?? true,
          'textColor': _parseHexColor(m['textColor']) ?? 0xFFFFFFFF,
          'subTextColor': _parseHexColor(m['subTextColor']) ?? 0xBFFFFFFF,
          'bgStyle': (m['bgStyle'] as String?) ?? 'none',
        });
        applied.add('Яндекс Музыка 4×1');
      } else {
        await _channel.invokeMethod<void>('resetMusicWidgetPrefs');
        applied.add('сброс Яндекс Музыки 4×1');
      }
    }

    if (mod.targetWidget == 'extra' || raw.containsKey('extraStyle')) {
      final e = raw['extraStyle'] is Map
          ? Map<String, dynamic>.from(raw['extraStyle'] as Map)
          : styleMap;
      if (enable) {
        final cornerRaw = e['cornerDp'] ?? e['cornerRadiusDp'];
        await _channel.invokeMethod<void>('saveExtraWidgetPrefs', {
          'bgColor':
              _parseHexColor(e['bgColor'] ?? e['backgroundColor']) ?? 0xFF202126,
          'alphaPercent': (e['alphaPercent'] as num?)?.toInt() ?? 88,
          'borderAlphaPercent': (e['borderAlphaPercent'] as num?)?.toInt() ?? 10,
          'cornerDp': (cornerRaw as num?)?.toInt() ?? 24,
          'accentColor': _parseHexColor(e['accentColor']) ?? 0xFF3B82F6,
          'textColor': _parseHexColor(e['textColor']) ?? 0xFFFFFFFF,
          'bgStyle': (e['bgStyle'] as String?) ?? 'none',
          'frostedGlass': (e['frostedGlass'] as bool?) ?? false,
          'customPhotoPath': (e['customPhotoPath'] as String?) ?? '',
          'edgeLight': (e['edgeLight'] as bool?) ?? false,
          'solidPanels': (e['solidPanels'] as bool?) ?? false,
          'textScalePercent': ((e['textScalePercent'] as num?)?.toInt() ?? 100)
              .clamp(75, 140),
        });
        applied.add('экстра-виджеты');
      }
    }

    if (mod.targetWidget == 'custom' || raw.containsKey('customWidget')) {
      final c = raw['customWidget'] is Map
          ? Map<String, dynamic>.from(raw['customWidget'] as Map)
          : styleMap;
      if (enable) {
        final cornerRaw = c['cornerDp'] ?? c['cornerRadiusDp'];
        await _channel.invokeMethod<void>('saveCustomWidgetMod', {
          'id': mod.id,
          'name': mod.name,
          'title': (c['title'] as String?) ?? '',
          'text': (c['text'] as String?) ?? mod.name,
          'subtitle': (c['subtitle'] as String?) ?? '',
          'align': (c['align'] as String?) ?? 'center',
          'textSp': ((c['textSp'] as num?)?.toInt() ?? 22).clamp(12, 48),
          'bold': (c['bold'] as bool?) ?? true,
          'tapPackage': (c['tapPackage'] as String?) ?? '',
          'useCustomStyle': (c['useCustomStyle'] as bool?) ?? true,
          'bgStyle': (c['bgStyle'] as String?) ?? 'none',
          'bgColor':
              _parseHexColor(c['bgColor'] ?? c['backgroundColor']) ?? 0xFF131B2E,
          'alphaPercent': ((c['alphaPercent'] as num?)?.toInt() ?? 88).clamp(0, 100),
          'borderAlphaPercent':
              ((c['borderAlphaPercent'] as num?)?.toInt() ?? 16).clamp(0, 100),
          'cornerDp': ((cornerRaw as num?)?.toInt() ?? 24).clamp(0, 36),
          'accentColor': _parseHexColor(c['accentColor']) ?? 0xFF60A5FA,
          'textColor': _parseHexColor(c['textColor']) ?? 0xFFFFFFFF,
          'frostedGlass': (c['frostedGlass'] as bool?) ?? true,
          'edgeLight': (c['edgeLight'] as bool?) ?? true,
          'solidPanels': (c['solidPanels'] as bool?) ?? false,
          'textScalePercent': ((c['textScalePercent'] as num?)?.toInt() ?? 100)
              .clamp(75, 140),
        });
        applied.add('свой виджет');
      } else {
        await _channel.invokeMethod<void>('deleteCustomWidgetMod', {
          'id': mod.id,
        });
        applied.add('удалён свой виджет');
      }
    }

    if (raw['hotbar'] is Map && widget.onUpdateTheme != null && enable) {
      final h = Map<String, dynamic>.from(raw['hotbar'] as Map);
      final ts = widget.settings.themeSettings;
      widget.onUpdateTheme!(
        ts.copyWith(
          navStyle: _parseNavStyle(h['style']) ?? ts.navStyle,
          navBlur: (h['blur'] as num?)?.toDouble() ?? ts.navBlur,
          navOpacity: (h['opacity'] as num?)?.toDouble() ?? ts.navOpacity,
          navRimOpacity: (h['rimOpacity'] as num?)?.toDouble() ?? ts.navRimOpacity,
          navShowLabels: (h['showLabels'] as bool?) ?? ts.navShowLabels,
        ),
      );
      applied.add('хотбар');
    }

    if (allowRedirect &&
        enable &&
        (mod.targetWidget == 'music4x1' ||
            (raw['autoRedirectPermission'] as String?)
                    ?.contains('NOTIFICATION_LISTENER') ==
                true)) {
      final granted =
          await _channel.invokeMethod<bool>('isNotificationAccessEnabled') ??
              false;
      if (!granted) {
        await _channel.invokeMethod<void>('openNotificationAccessSettings');
        return 'Мод применён (${applied.join(', ')}). Открыла настройки доступа к уведомлениям';
      }
    }

    if (applied.isEmpty) {
      return enable ? 'Мод «${mod.name}» добавлен' : 'Мод «${mod.name}» выключен';
    }
    return enable
        ? 'Применено: ${applied.join(', ')}'
        : 'Выключено: ${applied.join(', ')}';
  }

  Future<void> _reapplyAllEnabled() async {
    var count = 0;
    for (final mod in _mods) {
      if (!_enabled.contains(mod.id)) continue;
      try {
        await _applyMod(mod, enable: true, allowRedirect: false);
        count++;
      } catch (_) {}
    }
    if (!mounted) return;
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(content: Text('Переприменено активных модов: $count')),
    );
  }

  Future<void> _saveAndApplyItem(ModItem item, {bool allowRedirect = true}) async {
    setState(() {
      _mods.removeWhere((m) => m.id == item.id);
      _mods.insert(0, item);
      _enabled.add(item.id);
      _tab = 0;
    });
    await _save();
    try {
      final msg =
          await _applyMod(item, enable: true, allowRedirect: allowRedirect);
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(msg)));
    } catch (_) {}
  }

  Future<void> _installFromJsonString(String rawText) async {
    try {
      final decoded = jsonDecode(rawText.trim());
      final items = <ModItem>[];
      if (decoded is List) {
        for (final el in decoded) {
          if (el is Map) {
            items.add(ModItem.fromJson(Map<String, dynamic>.from(el)));
          }
        }
      } else if (decoded is Map) {
        final map = Map<String, dynamic>.from(decoded);
        if (map['mods'] is List) {
          for (final el in map['mods'] as List) {
            if (el is Map) {
              items.add(ModItem.fromJson(Map<String, dynamic>.from(el)));
            }
          }
        } else {
          items.add(ModItem.fromJson(map));
        }
      } else {
        throw const FormatException('Ожидается JSON-объект или массив модов');
      }

      if (items.isEmpty) {
        throw const FormatException('В файле не найдено ни одного мода');
      }

      setState(() {
        for (final item in items.reversed) {
          _mods.removeWhere((m) => m.id == item.id);
          _mods.insert(0, item);
          _enabled.add(item.id);
        }
        _tab = 0;
      });
      await _save();

      String lastMsg = 'Установлено модов: ${items.length}';
      for (final item in items) {
        lastMsg =
            await _applyMod(item, enable: true, allowRedirect: items.length == 1);
      }
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(lastMsg)));
    } catch (e) {
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('Ошибка JSON мода: $e')),
      );
    }
  }

  Future<void> _pickFile() async {
    try {
      final text = await _channel.invokeMethod<String>('pickJsonFile');
      if (text != null && text.trim().isNotEmpty) {
        await _installFromJsonString(text);
      }
    } catch (_) {
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Не удалось открыть файл')),
      );
    }
  }

  Future<void> _openConstructor(ModItem item) async {
    final result = await Navigator.of(context).push<ModItem>(
      MaterialPageRoute(
        builder: (_) => _ModConstructorScreen(
          settings: widget.settings,
          initialMod: item,
        ),
      ),
    );
    if (result != null) {
      await _saveAndApplyItem(result);
    }
  }

  Future<void> _openPasteDialog() async {
    final ctrl = TextEditingController();
    final ok = await showDialog<bool>(
      context: context,
      builder: (ctx) => AlertDialog(
        title: const Text('Вставить JSON мода'),
        content: SizedBox(
          width: double.maxFinite,
          child: TextField(
            controller: ctrl,
            maxLines: 10,
            style: const TextStyle(fontFamily: 'ClassFlowMono', fontSize: 12),
            decoration: const InputDecoration(
              hintText:
                  '{"name":"Мой мод","targetWidget":"music4x1","style":{"backgroundColor":"#3814161D"}}',
              border: OutlineInputBorder(),
            ),
          ),
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(ctx, false),
            child: const Text('Отмена'),
          ),
          FilledButton(
            onPressed: () => Navigator.pop(ctx, true),
            child: const Text('Установить'),
          ),
        ],
      ),
    );
    if (ok == true && ctrl.text.trim().isNotEmpty) {
      await _installFromJsonString(ctrl.text);
    }
  }

  Future<void> _duplicateMod(ModItem mod) async {
    final copyRaw = Map<String, dynamic>.from(mod.raw);
    final newId = '${mod.id}_copy_${DateTime.now().millisecondsSinceEpoch % 10000}';
    copyRaw['id'] = newId;
    copyRaw['name'] = '${mod.name} (копия)';
    final copy = ModItem.fromJson(copyRaw);
    setState(() {
      _mods.insert(0, copy);
    });
    await _save();
    if (!mounted) return;
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(content: Text('Создана копия «${copy.name}»')),
    );
  }

  Future<void> _exportMod(ModItem mod) async {
    try {
      final ok = await _channel.invokeMethod<bool>('saveTextFile', {
        'fileName': '${mod.id}.json',
        'content': mod.toPrettyJson(),
      });
      if (!mounted) return;
      if (ok == true) {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text('Сохранён ${mod.id}.json')),
        );
      }
    } catch (_) {
      await Clipboard.setData(ClipboardData(text: mod.toPrettyJson()));
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('JSON скопирован в буфер обмена')),
      );
    }
  }

  Future<void> _removeMod(ModItem mod) async {
    final wasOn = _enabled.contains(mod.id);
    setState(() {
      _mods.removeWhere((m) => m.id == mod.id);
      _enabled.remove(mod.id);
    });
    await _save();
    if (wasOn) {
      try {
        await _applyMod(mod, enable: false, allowRedirect: false);
      } catch (_) {}
    }
  }


  void _openGuideSheet() {
    final p = activePalette(widget.settings,
        platformBrightness: MediaQuery.platformBrightnessOf(context));
    showModalBottomSheet<void>(
      context: context,
      isScrollControlled: true,
      backgroundColor: p.surfaceSolid,
      shape: const RoundedRectangleBorder(
        borderRadius: BorderRadius.vertical(top: Radius.circular(24)),
      ),
      builder: (ctx) => DraggableScrollableSheet(
        expand: false,
        initialChildSize: 0.78,
        minChildSize: 0.5,
        maxChildSize: 0.94,
        builder: (_, ctrl) => ListView(
          controller: ctrl,
          padding: const EdgeInsets.fromLTRB(20, 14, 20, 28),
          children: [
            Center(
              child: Container(
                width: 40,
                height: 4,
                decoration: BoxDecoration(
                  color: Colors.white24,
                  borderRadius: BorderRadius.circular(2),
                ),
              ),
            ),
            const SizedBox(height: 14),
            Text(
              'Как создавать и ставить моды',
              style: TextStyle(fontSize: 18, fontWeight: FontWeight.w800, color: p.onBg),
            ),
            const SizedBox(height: 10),
            _guideStep(p, '1', 'Скопируй промпт ниже и вставь в любую нейросеть (Gemini, ChatGPT, Claude).'),
            _guideStep(p, '2', 'В самом конце промпта замени [ОПИШИ СВОЙ СТИЛЬ...] на то, что хочешь (цвета, стекло, фон).'),
            _guideStep(p, '3', 'Скопируй JSON-ответ или сохрани его как файл .json.'),
            _guideStep(p, '4', 'В «Моды» → вкладка «Добавить» нажми «ИМПОРТ .JSON ФАЙЛА» или вставь текст вручную, потом включи тумблер на карточке.'),
            const SizedBox(height: 12),
            Container(
              padding: const EdgeInsets.all(14),
              decoration: BoxDecoration(
                color: Colors.black.withValues(alpha: 0.35),
                borderRadius: BorderRadius.circular(16),
                border: Border.all(color: Colors.white.withValues(alpha: 0.12)),
              ),
              child: SelectableText(
                kClassFlowModAiPrompt,
                style: TextStyle(
                  fontSize: 11.5,
                  height: 1.4,
                  color: p.onBg,
                  fontFamily: 'monospace',
                ),
              ),
            ),
            const SizedBox(height: 14),
            SizedBox(
              width: double.infinity,
              child: FilledButton.icon(
                onPressed: () {
                  Clipboard.setData(const ClipboardData(text: kClassFlowModAiPrompt));
                  Navigator.pop(ctx);
                  ScaffoldMessenger.of(context).showSnackBar(
                    const SnackBar(content: Text('Промпт для ИИ скопирован — вставь его в нейросеть')),
                  );
                },
                style: FilledButton.styleFrom(
                  backgroundColor: p.accent,
                  foregroundColor: p.accentFg,
                  padding: const EdgeInsets.symmetric(vertical: 14),
                ),
                icon: const Icon(Icons.copy_rounded, size: 18),
                label: const Text('Копировать промпт для ИИ'),
              ),
            ),
          ],
        ),
      ),
    );
  }

  Widget _guideStep(ThemePalette p, String numText, String text) {
    return Padding(
      padding: const EdgeInsets.only(bottom: 8),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Container(
            width: 22,
            height: 22,
            alignment: Alignment.center,
            decoration: BoxDecoration(
              color: p.accent.withValues(alpha: 0.2),
              shape: BoxShape.circle,
            ),
            child: Text(
              numText,
              style: TextStyle(fontSize: 11.5, fontWeight: FontWeight.w800, color: p.accent),
            ),
          ),
          const SizedBox(width: 10),
          Expanded(
            child: Text(text, style: TextStyle(fontSize: 13, color: p.onBg, height: 1.35)),
          ),
        ],
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    final p = activePalette(widget.settings,
        platformBrightness: MediaQuery.platformBrightnessOf(context));
    final ts = widget.settings.themeSettings;
    final filtered = _filter == 'Все'
        ? _mods
        : _mods.where((m) => m.category == _filter).toList();
    const filters = ['Все', 'Виджеты', 'Темы', 'Школа', 'Декор'];

    return ThemedBackground(
      settings: ts,
      palette: p,
      child: Scaffold(
        backgroundColor: Colors.transparent,
        appBar: AppBar(
          backgroundColor: Colors.transparent,
          elevation: 0,
          centerTitle: true,
          title: Text(
            'МОДЫ',
            style: TextStyle(
              fontSize: 16,
              fontWeight: FontWeight.w800,
              letterSpacing: 1.4,
              color: p.onBg,
            ),
          ),
          actions: [
            IconButton(
              onPressed: _openGuideSheet,
              icon: Icon(Icons.auto_awesome_outlined, color: p.accent),
              tooltip: 'Гайд и промпт для ИИ',
            ),
            if (_mods.isNotEmpty && _tab == 0)
              IconButton(
                onPressed: _reapplyAllEnabled,
                icon: Icon(Icons.refresh_rounded, color: p.accent),
                tooltip: 'Переприменить все активные моды',
              ),
          ],
        ),
        body: _tab == 1
            ? ListView(
                padding: const EdgeInsets.all(16),
                children: [
                  InkWell(
                    onTap: _pickFile,
                    borderRadius: BorderRadius.circular(20),
                    child: Container(
                      padding: const EdgeInsets.all(22),
                      decoration: BoxDecoration(
                        color: p.surfaceSolid.withValues(alpha: ts.cardAlpha),
                        borderRadius: BorderRadius.circular(20),
                        border: Border.all(
                          color: p.accent.withValues(alpha: 0.7),
                          width: 1.5,
                        ),
                      ),
                      child: Column(
                        children: [
                          Icon(Icons.folder_open_rounded,
                              size: 40, color: p.accent),
                          const SizedBox(height: 10),
                          Text(
                            'ИМПОРТ .JSON ФАЙЛА',
                            style: TextStyle(
                              fontSize: 15.5,
                              fontWeight: FontWeight.w800,
                              color: p.onBg,
                            ),
                          ),
                          const SizedBox(height: 5),
                          Text(
                            'Одиночный мод или целый пак ([...] / {"mods":[...]}).',
                            textAlign: TextAlign.center,
                            style: TextStyle(fontSize: 12.5, color: p.muted),
                          ),
                        ],
                      ),
                    ),
                  ),
                  const SizedBox(height: 10),
                  OutlinedButton.icon(
                    onPressed: _openPasteDialog,
                    icon: const Icon(Icons.paste_rounded),
                    label: const Text('Вставить JSON текстом'),
                    style: OutlinedButton.styleFrom(
                      padding: const EdgeInsets.symmetric(vertical: 13),
                    ),
                  ),
                  const SizedBox(height: 20),
                  Text(
                    'Визуальный конструктор (с шаблона)',
                    style: TextStyle(
                      fontSize: 13.5,
                      fontWeight: FontWeight.w800,
                      color: p.onBg,
                    ),
                  ),
                  const SizedBox(height: 10),
                  ..._kTemplates.entries.map(
                    (e) => Padding(
                      padding: const EdgeInsets.only(bottom: 8),
                      child: InkWell(
                        borderRadius: BorderRadius.circular(18),
                        onTap: () => _openConstructor(
                          ModItem.fromJson(Map<String, dynamic>.from(e.value)),
                        ),
                        child: Container(
                          padding: const EdgeInsets.symmetric(
                              horizontal: 14, vertical: 14),
                          decoration: BoxDecoration(
                            color: p.surfaceSolid.withValues(alpha: ts.cardAlpha),
                            borderRadius: BorderRadius.circular(18),
                            border: Border.all(color: p.borderSubtle),
                          ),
                          child: Row(
                            children: [
                              Container(
                                width: 38,
                                height: 38,
                                decoration: BoxDecoration(
                                  color: p.accent.withValues(alpha: 0.14),
                                  borderRadius: BorderRadius.circular(11),
                                ),
                                child: Icon(
                                  e.key.contains('Музыка')
                                      ? Icons.music_note_rounded
                                      : e.key.contains('Хотбар')
                                          ? Icons.blur_on_rounded
                                          : Icons.tune_rounded,
                                  color: p.accent,
                                  size: 20,
                                ),
                              ),
                              const SizedBox(width: 12),
                              Expanded(
                                child: Text(
                                  e.key,
                                  style: TextStyle(
                                    fontSize: 13.5,
                                    color: p.onBg,
                                    fontWeight: FontWeight.w700,
                                  ),
                                ),
                              ),
                              Icon(Icons.chevron_right_rounded, color: p.muted),
                            ],
                          ),
                        ),
                      ),
                    ),
                  ),
                ],
              )
            : ListView(
                padding: const EdgeInsets.fromLTRB(16, 4, 16, 20),
                children: [
                  InkWell(
                    onTap: () => setState(() => _tab = 1),
                    borderRadius: BorderRadius.circular(18),
                    child: Container(
                      padding: const EdgeInsets.symmetric(
                          horizontal: 16, vertical: 14),
                      decoration: BoxDecoration(
                        color: p.surfaceSolid.withValues(alpha: ts.cardAlpha),
                        borderRadius: BorderRadius.circular(18),
                        border: Border.all(
                          color: p.accent.withValues(alpha: 0.55),
                          width: 1.2,
                        ),
                      ),
                      child: Row(
                        children: [
                          Container(
                            width: 40,
                            height: 40,
                            decoration: BoxDecoration(
                              color: p.accent.withValues(alpha: 0.16),
                              borderRadius: BorderRadius.circular(12),
                            ),
                            child: Icon(Icons.upload_file_rounded, color: p.accent),
                          ),
                          const SizedBox(width: 12),
                          Expanded(
                            child: Column(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: [
                                Text(
                                  'УСТАНОВИТЬ МОД (.JSON)',
                                  style: TextStyle(
                                    fontSize: 14,
                                    fontWeight: FontWeight.w800,
                                    color: p.onBg,
                                  ),
                                ),
                                Text(
                                  'Загрузить с телефона или собрать в конструкторе',
                                  style: TextStyle(fontSize: 12, color: p.muted),
                                ),
                              ],
                            ),
                          ),
                          Icon(Icons.chevron_right_rounded, color: p.muted),
                        ],
                      ),
                    ),
                  ),
                  const SizedBox(height: 14),
                  Wrap(
                    spacing: 8,
                    runSpacing: 6,
                    children: filters.map((f) {
                      final active = _filter == f;
                      return ChoiceChip(
                        label: Text(f),
                        selected: active,
                        onSelected: (_) => setState(() => _filter = f),
                        selectedColor: p.accent,
                        backgroundColor: p.surfaceSolid,
                        labelStyle: TextStyle(
                          fontSize: 12,
                          fontWeight: FontWeight.w600,
                          color: active ? p.accentFg : p.onBg,
                        ),
                        side: BorderSide(
                          color: active ? p.accent : p.borderSubtle,
                        ),
                        shape: RoundedRectangleBorder(
                          borderRadius: BorderRadius.circular(20),
                        ),
                      );
                    }).toList(),
                  ),
                  const SizedBox(height: 20),
                  if (filtered.isEmpty)
                    Container(
                      padding: const EdgeInsets.all(28),
                      decoration: BoxDecoration(
                        color: p.surfaceSolid.withValues(alpha: ts.cardAlpha),
                        borderRadius: BorderRadius.circular(20),
                        border: Border.all(color: p.borderSubtle),
                      ),
                      child: Column(
                        children: [
                          Icon(Icons.extension_outlined,
                              size: 40, color: p.muted),
                          const SizedBox(height: 12),
                          Text(
                            'Пока пусто',
                            style: TextStyle(
                              fontSize: 16,
                              fontWeight: FontWeight.w800,
                              color: p.onBg,
                            ),
                          ),
                          const SizedBox(height: 6),
                          Text(
                            'Закинь готовый .json мод во вкладке «Добавить» или сгенерируй свой через нейросеть по встроенному промпту.',
                            textAlign: TextAlign.center,
                            style: TextStyle(fontSize: 12.5, color: p.muted),
                          ),
                          const SizedBox(height: 14),
                          FilledButton.icon(
                            onPressed: _openGuideSheet,
                            style: FilledButton.styleFrom(
                              backgroundColor: p.accent,
                              foregroundColor: p.accentFg,
                            ),
                            icon: const Icon(Icons.copy_rounded, size: 17),
                            label: const Text('Гайд и промпт для ИИ'),
                          ),
                        ],
                      ),
                    )
                  else
                    ...filtered.map((mod) {
                      final on = _enabled.contains(mod.id);
                      final badge = switch (mod.targetWidget) {
                        'music4x1' => 'Яндекс Музыка 4×1',
                        'extra' => 'Экстра-виджеты',
                        'custom' => 'Свой виджет',
                        _ => mod.raw['hotbar'] is Map ? 'Хотбар' : mod.category,
                      };
                      return Container(
                        margin: const EdgeInsets.only(bottom: 10),
                        padding: const EdgeInsets.fromLTRB(12, 10, 8, 10),
                        decoration: BoxDecoration(
                          color: p.surfaceSolid.withValues(alpha: ts.cardAlpha),
                          borderRadius: BorderRadius.circular(18),
                          border: Border.all(
                            color: on
                                ? p.accent.withValues(alpha: 0.45)
                                : p.borderSubtle,
                          ),
                        ),
                        child: Row(
                          children: [
                            Expanded(
                              child: InkWell(
                                borderRadius: BorderRadius.circular(12),
                                onTap: () => _openConstructor(mod),
                                child: Row(
                                  children: [
                                    Container(
                                      width: 40,
                                      height: 40,
                                      decoration: BoxDecoration(
                                        color: p.accent.withValues(alpha: 0.14),
                                        borderRadius: BorderRadius.circular(12),
                                      ),
                                      child: Icon(
                                        mod.targetWidget == 'music4x1'
                                            ? Icons.music_note_rounded
                                            : mod.raw['hotbar'] is Map
                                                ? Icons.blur_on_rounded
                                                : Icons.extension_rounded,
                                        size: 21,
                                        color: p.accent,
                                      ),
                                    ),
                                    const SizedBox(width: 10),
                                    Expanded(
                                      child: Column(
                                        crossAxisAlignment:
                                            CrossAxisAlignment.start,
                                        children: [
                                          Text(
                                            mod.name,
                                            style: TextStyle(
                                              fontSize: 14,
                                              fontWeight: FontWeight.w700,
                                              color: p.onBg,
                                            ),
                                          ),
                                          Text(
                                            '$badge · ${mod.subtitle}',
                                            maxLines: 1,
                                            overflow: TextOverflow.ellipsis,
                                            style: TextStyle(
                                              fontSize: 12,
                                              color: p.muted,
                                            ),
                                          ),
                                        ],
                                      ),
                                    ),
                                  ],
                                ),
                              ),
                            ),
                            PopupMenuButton<String>(
                              icon: Icon(Icons.more_vert_rounded,
                                  color: p.muted, size: 20),
                              onSelected: (act) async {
                                if (act == 'edit') _openConstructor(mod);
                                if (act == 'copy') _duplicateMod(mod);
                                if (act == 'export') _exportMod(mod);
                                if (act == 'delete') _removeMod(mod);
                                if (act.startsWith('pin_')) {
                                  final size = act.substring(4);
                                  if (!_enabled.contains(mod.id)) {
                                    setState(() => _enabled.add(mod.id));
                                    await _save();
                                    await _applyMod(mod,
                                        enable: true, allowRedirect: false);
                                  }
                                  await _channel.invokeMethod<bool>(
                                      'pinWidget', {'size': size});
                                }
                              },
                              itemBuilder: (_) => [
                                if (mod.targetWidget == 'custom' ||
                                    mod.raw.containsKey('customWidget')) ...[
                                  const PopupMenuItem(
                                      value: 'pin_custom2x2',
                                      child: Text('На экран (2×2)')),
                                  const PopupMenuItem(
                                      value: 'pin_custom4x1',
                                      child: Text('На экран (4×1)')),
                                  const PopupMenuItem(
                                      value: 'pin_custom4x2',
                                      child: Text('На экран (4×2)')),
                                ],
                                const PopupMenuItem(
                                    value: 'edit', child: Text('Настроить')),
                                const PopupMenuItem(
                                    value: 'copy', child: Text('Дублировать')),
                                const PopupMenuItem(
                                    value: 'export',
                                    child: Text('Экспорт .json')),
                                const PopupMenuItem(
                                    value: 'delete', child: Text('Удалить')),
                              ],
                            ),
                            Switch(
                              value: on,
                              activeThumbColor: Colors.white,
                              activeTrackColor: p.accent,
                              onChanged: (v) async {
                                setState(() {
                                  if (v) {
                                    _enabled.add(mod.id);
                                  } else {
                                    _enabled.remove(mod.id);
                                  }
                                });
                                await _save();
                                try {
                                  final msg = await _applyMod(mod, enable: v);
                                  if (!mounted) return;
                                  ScaffoldMessenger.of(context)
                                      .showSnackBar(SnackBar(content: Text(msg)));
                                } catch (_) {}
                              },
                            ),
                          ],
                        ),
                      );
                    }),
                ],
              ),
        bottomNavigationBar: FloatingNavBar(
          palette: p,
          style: ts.navStyle,
          selectedIndex: _tab,
          onSelected: (i) => setState(() => _tab = i),
          items: const [
            FloatingNavItem(
              icon: Icons.layers_outlined,
              activeIcon: Icons.layers_rounded,
              label: 'Установленные',
            ),
            FloatingNavItem(
              icon: Icons.add_circle_outline,
              activeIcon: Icons.add_circle_rounded,
              label: 'Добавить',
            ),
          ],
        ),
      ),
    );
  }
}

class _ModConstructorScreen extends StatefulWidget {
  const _ModConstructorScreen({
    required this.settings,
    required this.initialMod,
  });

  final AppSettings settings;
  final ModItem initialMod;

  @override
  State<_ModConstructorScreen> createState() => _ModConstructorScreenState();
}

class _ModConstructorScreenState extends State<_ModConstructorScreen> {
  late TextEditingController _nameCtrl;
  late TextEditingController _subCtrl;
  late TextEditingController _jsonCtrl;
  bool _jsonMode = false;

  late String _id;
  late String _category;
  late String _target;
  late Map<String, dynamic> _raw;

  // Music 4x1 visual state
  int _mBgRgb = 0x14161D;
  double _mAlpha = 0.22;
  int _mBorderRgb = 0xFFFFFF;
  double _mBorderAlpha = 0.22;
  double _mCorner = 26;
  int _mText = 0xFFFFFFFF;
  int _mSub = 0xBFFFFFFF;
  bool _mArtist = true;
  bool _mBadge = true;
  String _mBgStyle = 'none';

  // Extra visual state
  int _eBg = 0xFF202126;
  double _eAlpha = 92;
  double _eCorner = 24;
  int _eAccent = 0xFF3B82F6;
  int _eText = 0xFFFFFFFF;
  String _eBgStyle = 'none';

  // Hotbar visual state
  NavBarStyle _hStyle = NavBarStyle.liquidGlass;
  double _hBlur = 18;
  double _hOpacity = 0.55;
  double _hRim = 0.35;
  bool _hLabels = true;

  @override
  void initState() {
    super.initState();
    final mod = widget.initialMod;
    _id = mod.id;
    _category = mod.category;
    _target = mod.targetWidget;
    _raw = Map<String, dynamic>.from(mod.raw);
    _nameCtrl = TextEditingController(text: mod.name);
    _subCtrl = TextEditingController(text: mod.subtitle);
    _jsonCtrl = TextEditingController(text: mod.toPrettyJson());

    final style = _raw['style'] is Map
        ? Map<String, dynamic>.from(_raw['style'] as Map)
        : <String, dynamic>{};

    if (_target == 'music4x1') {
      final bg = _parseHexColor(style['backgroundColor'] ?? style['bgColor']) ?? 0x3814161D;
      _mBgRgb = bg & 0x00FFFFFF;
      _mAlpha = ((bg >> 24) & 0xFF) / 255.0;
      final br = _parseHexColor(style['borderColor']) ?? 0x38FFFFFF;
      _mBorderRgb = br & 0x00FFFFFF;
      _mBorderAlpha = ((br >> 24) & 0xFF) / 255.0;
      _mCorner = ((style['cornerRadiusDp'] ?? style['cornerDp']) as num?)?.toDouble() ?? 26;
      _mText = _parseHexColor(style['textColor']) ?? 0xFFFFFFFF;
      _mSub = _parseHexColor(style['subTextColor']) ?? 0xBFFFFFFF;
      _mArtist = (style['showArtist'] as bool?) ?? true;
      _mBadge = (style['showCornerBadge'] as bool?) ?? true;
      _mBgStyle = (style['bgStyle'] as String?) ?? 'none';
    } else if (_target == 'extra') {
      _eBg = _parseHexColor(style['bgColor'] ?? style['backgroundColor']) ?? 0xFF202126;
      _eAlpha = (style['alphaPercent'] as num?)?.toDouble() ?? 92;
      _eCorner = ((style['cornerDp'] ?? style['cornerRadiusDp']) as num?)?.toDouble() ?? 24;
      _eAccent = _parseHexColor(style['accentColor']) ?? 0xFF3B82F6;
      _eText = _parseHexColor(style['textColor']) ?? 0xFFFFFFFF;
      _eBgStyle = (style['bgStyle'] as String?) ?? 'none';
    } else if (_raw['hotbar'] is Map) {
      final h = Map<String, dynamic>.from(_raw['hotbar'] as Map);
      _hStyle = _parseNavStyle(h['style']) ?? NavBarStyle.liquidGlass;
      _hBlur = (h['blur'] as num?)?.toDouble() ?? 18;
      _hOpacity = (h['opacity'] as num?)?.toDouble() ?? 0.55;
      _hRim = (h['rimOpacity'] as num?)?.toDouble() ?? 0.35;
      _hLabels = (h['showLabels'] as bool?) ?? true;
    }
  }

  ModItem _buildCurrentMod() {
    final nextRaw = Map<String, dynamic>.from(_raw);
    nextRaw['id'] = _id;
    nextRaw['name'] = _nameCtrl.text.trim().isEmpty ? 'Мой мод' : _nameCtrl.text.trim();
    nextRaw['subtitle'] = _subCtrl.text.trim();
    nextRaw['category'] = _category;

    if (_target == 'music4x1') {
      final bgArgb = ((_mAlpha * 255).round().clamp(0, 255) << 24) | _mBgRgb;
      final brArgb = ((_mBorderAlpha * 255).round().clamp(0, 255) << 24) | _mBorderRgb;
      nextRaw['targetWidget'] = 'music4x1';
      nextRaw['style'] = {
        'backgroundColor': _toHexArgb(bgArgb),
        'borderColor': _toHexArgb(brArgb),
        'cornerRadiusDp': _mCorner.round(),
        'showArtist': _mArtist,
        'showCornerBadge': _mBadge,
        'textColor': _toHexArgb(_mText),
        'subTextColor': _toHexArgb(_mSub),
        'bgStyle': _mBgStyle,
      };
    } else if (_target == 'extra') {
      nextRaw['targetWidget'] = 'extra';
      nextRaw['style'] = {
        'bgColor': _toHexArgb(_eBg),
        'alphaPercent': _eAlpha.round(),
        'cornerDp': _eCorner.round(),
        'accentColor': _toHexArgb(_eAccent),
        'textColor': _toHexArgb(_eText),
        'bgStyle': _eBgStyle,
      };
    } else if (_raw['hotbar'] is Map) {
      nextRaw['hotbar'] = {
        'style': _hStyle.name,
        'blur': _hBlur.round(),
        'opacity': double.parse(_hOpacity.toStringAsFixed(2)),
        'rimOpacity': double.parse(_hRim.toStringAsFixed(2)),
        'showLabels': _hLabels,
      };
    }
    return ModItem.fromJson(nextRaw);
  }

  void _saveAndClose() {
    if (_jsonMode) {
      try {
        final decoded = jsonDecode(_jsonCtrl.text.trim());
        if (decoded is! Map) throw const FormatException('Нужен JSON-объект');
        Navigator.pop(context, ModItem.fromJson(Map<String, dynamic>.from(decoded)));
      } catch (e) {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text('Ошибка JSON: $e')),
        );
      }
      return;
    }
    Navigator.pop(context, _buildCurrentMod());
  }

  Widget _swatchRow(List<int> colors, int selected, ValueChanged<int> onPick) {
    return Wrap(
      spacing: 10,
      runSpacing: 8,
      children: colors.map((c) {
        final isSel = (c & 0x00FFFFFF) == (selected & 0x00FFFFFF);
        return GestureDetector(
          onTap: () => onPick(c),
          child: Container(
            width: 32,
            height: 32,
            decoration: BoxDecoration(
              color: Color(c | 0xFF000000),
              shape: BoxShape.circle,
              border: Border.all(
                color: isSel ? Colors.white : Colors.white24,
                width: isSel ? 2.5 : 1,
              ),
            ),
          ),
        );
      }).toList(),
    );
  }


  Widget _bgStyleStrip(String selected, ValueChanged<String> onPick) {
    return SizedBox(
      height: 74,
      child: ListView.separated(
        scrollDirection: Axis.horizontal,
        itemCount: kAllWidgetBgStyles.length + 1,
        separatorBuilder: (_, __) => const SizedBox(width: 8),
        itemBuilder: (_, idx) {
          final isNone = idx == 0;
          final st = isNone ? null : kAllWidgetBgStyles[idx - 1];
          final key = isNone ? 'none' : st!.key;
          final label = isNone ? 'Стекло' : st!.label;
          final active = selected == key;
          return GestureDetector(
            onTap: () => onPick(key),
            child: Container(
              width: 86,
              decoration: BoxDecoration(
                borderRadius: BorderRadius.circular(14),
                border: Border.all(
                  color: active ? Colors.white : Colors.white24,
                  width: active ? 2.2 : 1,
                ),
                color: st?.solidColorHex != null
                    ? Color(st!.solidColorHex!)
                    : const Color(0xFF1E222B),
                image: (isNone || st?.solidColorHex != null)
                    ? null
                    : DecorationImage(
                        image: AssetImage(st!.assetPath),
                        fit: BoxFit.cover,
                      ),
              ),
              alignment: Alignment.bottomCenter,
              child: Container(
                width: double.infinity,
                padding: const EdgeInsets.symmetric(horizontal: 4, vertical: 3),
                decoration: BoxDecoration(
                  color: Colors.black.withValues(alpha: 0.55),
                  borderRadius: const BorderRadius.vertical(bottom: Radius.circular(12)),
                ),
                child: Text(
                  label,
                  maxLines: 1,
                  overflow: TextOverflow.ellipsis,
                  textAlign: TextAlign.center,
                  style: const TextStyle(color: Colors.white, fontSize: 10, fontWeight: FontWeight.w700),
                ),
              ),
            ),
          );
        },
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    final p = activePalette(widget.settings,
        platformBrightness: MediaQuery.platformBrightnessOf(context));
    final ts = widget.settings.themeSettings;

    final musicBg = Color(((_mAlpha * 255).round().clamp(0, 255) << 24) | _mBgRgb);
    final musicBorder =
        Color(((_mBorderAlpha * 255).round().clamp(0, 255) << 24) | _mBorderRgb);

    return ThemedBackground(
      settings: ts,
      palette: p,
      child: Scaffold(
        backgroundColor: Colors.transparent,
        appBar: AppBar(
          backgroundColor: Colors.transparent,
          elevation: 0,
          title: Text(
            'Конструктор мода',
            style: TextStyle(fontSize: 16, fontWeight: FontWeight.w800, color: p.onBg),
          ),
          actions: [
            TextButton.icon(
              onPressed: () {
                setState(() {
                  if (!_jsonMode) {
                    _jsonCtrl.text = _buildCurrentMod().toPrettyJson();
                  }
                  _jsonMode = !_jsonMode;
                });
              },
              icon: Icon(_jsonMode ? Icons.tune_rounded : Icons.code_rounded,
                  size: 18, color: p.accent),
              label: Text(_jsonMode ? 'Визуал' : 'JSON',
                  style: TextStyle(color: p.accent, fontWeight: FontWeight.w700)),
            ),
          ],
        ),
        body: _jsonMode
            ? Padding(
                padding: const EdgeInsets.all(16),
                child: TextField(
                  controller: _jsonCtrl,
                  expands: true,
                  maxLines: null,
                  style: TextStyle(
                    fontFamily: 'ClassFlowMono',
                    fontSize: 12.5,
                    color: p.onBg,
                  ),
                  decoration: InputDecoration(
                    filled: true,
                    fillColor: p.surfaceSolid.withValues(alpha: 0.92),
                    border: OutlineInputBorder(
                      borderRadius: BorderRadius.circular(18),
                    ),
                  ),
                ),
              )
            : ListView(
                padding: const EdgeInsets.fromLTRB(16, 4, 16, 24),
                children: [
                  // LIVE PREVIEW
                  if (_target == 'music4x1')
                    Container(
                      padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 12),
                      decoration: BoxDecoration(
                        color: musicBg,
                        borderRadius: BorderRadius.circular(_mCorner),
                        border: Border.all(color: musicBorder, width: 1.2),
                        image: findWidgetBgStyle(_mBgStyle) != null
                            ? DecorationImage(
                                image: AssetImage(findWidgetBgStyle(_mBgStyle)!.assetPath),
                                fit: BoxFit.cover,
                                colorFilter: ColorFilter.mode(Colors.black.withValues(alpha: 0.25), BlendMode.darken),
                              )
                            : null,
                      ),
                      child: Column(
                        children: [
                          Row(
                            children: [
                              Expanded(
                                child: Column(
                                  crossAxisAlignment: CrossAxisAlignment.start,
                                  children: [
                                    Text(
                                      'Hate. [E]',
                                      style: TextStyle(
                                        fontSize: 14,
                                        fontWeight: FontWeight.w700,
                                        color: Color(_mText),
                                      ),
                                    ),
                                    if (_mArtist)
                                      Text(
                                        'ThxSoMch',
                                        style: TextStyle(
                                          fontSize: 11.5,
                                          color: Color(_mSub),
                                        ),
                                      ),
                                  ],
                                ),
                              ),
                              if (_mBadge)
                                Icon(Icons.auto_awesome_rounded,
                                    size: 18, color: Color(_mText)),
                            ],
                          ),
                          const SizedBox(height: 10),
                          Row(
                            children: [
                              Icons.skip_previous_rounded,
                              Icons.play_arrow_rounded,
                              Icons.skip_next_rounded,
                              Icons.favorite_border_rounded,
                            ]
                                .map(
                                  (ic) => Expanded(
                                    child: Container(
                                      height: 28,
                                      margin: const EdgeInsets.symmetric(horizontal: 3),
                                      alignment: Alignment.center,
                                      decoration: BoxDecoration(
                                        color: Colors.white.withValues(alpha: 0.14),
                                        borderRadius: BorderRadius.circular(14),
                                      ),
                                      child: Icon(ic, color: Color(_mText), size: 17),
                                    ),
                                  ),
                                )
                                .toList(),
                          ),
                        ],
                      ),
                    )
                  else if (_target == 'extra')
                    Container(
                      padding: const EdgeInsets.all(16),
                      decoration: BoxDecoration(
                        color: Color(_eBg).withValues(alpha: _eAlpha / 100.0),
                        borderRadius: BorderRadius.circular(_eCorner),
                        border: Border.all(color: Colors.white.withValues(alpha: 0.16)),
                        image: findWidgetBgStyle(_eBgStyle) != null
                            ? DecorationImage(
                                image: AssetImage(findWidgetBgStyle(_eBgStyle)!.assetPath),
                                fit: BoxFit.cover,
                                colorFilter: ColorFilter.mode(Colors.black.withValues(alpha: 0.25), BlendMode.darken),
                              )
                            : null,
                      ),
                      child: Row(
                        mainAxisAlignment: MainAxisAlignment.spaceBetween,
                        children: [
                          Column(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              Text('ДЕКАБРЬ',
                                  style: TextStyle(
                                      fontSize: 11,
                                      fontWeight: FontWeight.w800,
                                      color: Color(_eAccent))),
                              Text('25',
                                  style: TextStyle(
                                      fontSize: 28,
                                      fontWeight: FontWeight.w900,
                                      color: Color(_eText))),
                            ],
                          ),
                          Text('36°C · CPU',
                              style: TextStyle(
                                  fontSize: 16,
                                  fontWeight: FontWeight.w800,
                                  color: Color(_eAccent))),
                        ],
                      ),
                    ),
                  const SizedBox(height: 16),
                  TextField(
                    controller: _nameCtrl,
                    decoration: const InputDecoration(
                      labelText: 'Название мода',
                      floatingLabelBehavior: FloatingLabelBehavior.always,
                      contentPadding: EdgeInsets.symmetric(horizontal: 14, vertical: 16),
                      border: OutlineInputBorder(),
                    ),
                  ),
                  const SizedBox(height: 14),
                  TextField(
                    controller: _subCtrl,
                    decoration: const InputDecoration(
                      labelText: 'Описание',
                      floatingLabelBehavior: FloatingLabelBehavior.always,
                      contentPadding: EdgeInsets.symmetric(horizontal: 14, vertical: 16),
                      border: OutlineInputBorder(),
                    ),
                  ),
                  const SizedBox(height: 16),
                  if (_target == 'music4x1') ...[
                    Text('Фон-тема (37 стилей)', style: TextStyle(color: p.muted, fontSize: 12.5, fontWeight: FontWeight.w700)),
                    const SizedBox(height: 8),
                    _bgStyleStrip(_mBgStyle, (k) => setState(() => _mBgStyle = k)),
                    const SizedBox(height: 12),
                    Text('Цвет стекла', style: TextStyle(color: p.muted, fontSize: 12.5, fontWeight: FontWeight.w700)),
                    const SizedBox(height: 8),
                    _swatchRow(
                      const [0x14161D, 0x000000, 0x1E293B, 0x2E1065, 0x064E3B, 0xFFFFFF],
                      _mBgRgb,
                      (c) => setState(() => _mBgRgb = c),
                    ),
                    const SizedBox(height: 10),
                    Text('Плотность стекла: ${(_mAlpha * 100).round()}%', style: TextStyle(color: p.onBg)),
                    Slider(value: _mAlpha, min: 0.05, max: 0.95, onChanged: (v) => setState(() => _mAlpha = v)),
                    Text('Блик рамки: ${(_mBorderAlpha * 100).round()}%', style: TextStyle(color: p.onBg)),
                    Slider(value: _mBorderAlpha, min: 0.0, max: 0.7, onChanged: (v) => setState(() => _mBorderAlpha = v)),
                    Text('Скругление углов: ${_mCorner.round()} dp', style: TextStyle(color: p.onBg)),
                    Slider(value: _mCorner, min: 4, max: 36, onChanged: (v) => setState(() => _mCorner = v)),
                    Text('Цвет текста', style: TextStyle(color: p.muted, fontSize: 12.5, fontWeight: FontWeight.w700)),
                    const SizedBox(height: 8),
                    _swatchRow(
                      const [0xFFFFFFFF, 0xFF93C5FD, 0xFFD8B4FE, 0xFF86EFAC, 0xFFFDE68A, 0xFF111827],
                      _mText,
                      (c) => setState(() => _mText = c),
                    ),
                    SwitchListTile(
                      contentPadding: EdgeInsets.zero,
                      title: Text('Показывать имя исполнителя', style: TextStyle(color: p.onBg)),
                      value: _mArtist,
                      onChanged: (v) => setState(() => _mArtist = v),
                    ),
                    SwitchListTile(
                      contentPadding: EdgeInsets.zero,
                      title: Text('Маленькая иконка звезды в углу', style: TextStyle(color: p.onBg)),
                      value: _mBadge,
                      onChanged: (v) => setState(() => _mBadge = v),
                    ),
                  ] else if (_target == 'extra') ...[
                    Text('Фон-тема (37 стилей)', style: TextStyle(color: p.muted, fontSize: 12.5, fontWeight: FontWeight.w700)),
                    const SizedBox(height: 8),
                    _bgStyleStrip(_eBgStyle, (k) => setState(() => _eBgStyle = k)),
                    const SizedBox(height: 12),
                    Text('Цвет фона', style: TextStyle(color: p.muted, fontSize: 12.5, fontWeight: FontWeight.w700)),
                    const SizedBox(height: 8),
                    _swatchRow(
                      const [0xFF202126, 0xFF0F1014, 0xFF1E293B, 0xFF2E1065, 0xFF064E3B],
                      _eBg,
                      (c) => setState(() => _eBg = c),
                    ),
                    const SizedBox(height: 10),
                    Text('Акцент', style: TextStyle(color: p.muted, fontSize: 12.5, fontWeight: FontWeight.w700)),
                    const SizedBox(height: 8),
                    _swatchRow(
                      const [0xFF3B82F6, 0xFFA855F7, 0xFF22C55E, 0xFFF59E0B, 0xFFEF4444, 0xFFFFFFFF],
                      _eAccent,
                      (c) => setState(() => _eAccent = c),
                    ),
                    const SizedBox(height: 10),
                    Text('Прозрачность: ${_eAlpha.round()}%', style: TextStyle(color: p.onBg)),
                    Slider(value: _eAlpha, min: 20, max: 100, onChanged: (v) => setState(() => _eAlpha = v)),
                    Text('Скругление: ${_eCorner.round()} dp', style: TextStyle(color: p.onBg)),
                    Slider(value: _eCorner, min: 6, max: 34, onChanged: (v) => setState(() => _eCorner = v)),
                  ] else if (_raw['hotbar'] is Map) ...[
                    Text('Стиль панели', style: TextStyle(color: p.muted, fontSize: 12.5, fontWeight: FontWeight.w700)),
                    const SizedBox(height: 8),
                    Wrap(
                      spacing: 8,
                      runSpacing: 8,
                      children: NavBarStyle.values.map((st) {
                        return ChoiceChip(
                          label: Text(st.label),
                          selected: _hStyle == st,
                          onSelected: (_) => setState(() => _hStyle = st),
                        );
                      }).toList(),
                    ),
                    const SizedBox(height: 12),
                    Text('Размытие: ${_hBlur.round()} px', style: TextStyle(color: p.onBg)),
                    Slider(value: _hBlur, min: 0, max: 26, onChanged: (v) => setState(() => _hBlur = v)),
                    Text('Плотность фона: ${(_hOpacity * 100).round()}%', style: TextStyle(color: p.onBg)),
                    Slider(value: _hOpacity, min: 0.2, max: 0.96, onChanged: (v) => setState(() => _hOpacity = v)),
                    Text('Яркость блика рамки: ${(_hRim * 100).round()}%', style: TextStyle(color: p.onBg)),
                    Slider(value: _hRim, min: 0.0, max: 0.6, onChanged: (v) => setState(() => _hRim = v)),
                    SwitchListTile(
                      contentPadding: EdgeInsets.zero,
                      title: Text('Подписи под иконками', style: TextStyle(color: p.onBg)),
                      value: _hLabels,
                      onChanged: (v) => setState(() => _hLabels = v),
                    ),
                  ],
                  const SizedBox(height: 20),
                  FilledButton.icon(
                    onPressed: _saveAndClose,
                    style: FilledButton.styleFrom(
                      backgroundColor: p.accent,
                      padding: const EdgeInsets.symmetric(vertical: 14),
                    ),
                    icon: const Icon(Icons.check_rounded),
                    label: const Text('Сохранить и применить'),
                  ),
                ],
              ),
        bottomNavigationBar: _jsonMode
            ? Padding(
                padding: const EdgeInsets.fromLTRB(16, 0, 16, 16),
                child: FilledButton.icon(
                  onPressed: _saveAndClose,
                  icon: const Icon(Icons.check_rounded),
                  label: const Text('Сохранить JSON и применить'),
                ),
              )
            : null,
      ),
    );
  }
}
