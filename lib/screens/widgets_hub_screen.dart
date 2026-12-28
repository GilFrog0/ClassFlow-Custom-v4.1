import 'package:flutter/material.dart';
import 'package:image_picker/image_picker.dart';
import 'package:flutter/services.dart';
import '../models/classflow_models.dart';
import '../data/widget_bg_styles.dart';
import '../models/theme_settings.dart';
import '../theme/palettes.dart';
import '../utils/theme_helper.dart';
import '../widgets/floating_nav_bar.dart';
import '../widgets/themed_background.dart';
import 'mods_screen.dart';
import 'widgets_screen.dart';

class _WidgetVariant {
  const _WidgetVariant({
    required this.sizeLabel,
    required this.title,
    required this.subtitle,
    required this.pinKey,
    required this.icon,
    required this.aspectRatio,
  });

  final String sizeLabel;
  final String title;
  final String subtitle;
  final String pinKey;
  final IconData icon;
  final double aspectRatio;
}

class _WidgetCategory {
  const _WidgetCategory({
    required this.id,
    required this.title,
    required this.sizesSummary,
    required this.icon,
    required this.variants,
  });

  final String id;
  final String title;
  final String sizesSummary;
  final IconData icon;
  final List<_WidgetVariant> variants;
}

const _kCategories = <_WidgetCategory>[
  _WidgetCategory(
    id: 'music',
    title: 'ЯНДЕКС МУЗЫКА',
    sizesSummary: '4×1 · Прозрачное стекло, без обложки',
    icon: Icons.music_note_rounded,
    variants: [
      _WidgetVariant(
        sizeLabel: '4×1',
        title: 'ЯНДЕКС МУЗЫКА 4×1',
        subtitle: 'Стеклянный плеер без обложки: трек, артист, кнопки и угол со звездой',
        pinKey: 'music4x1',
        icon: Icons.music_note_rounded,
        aspectRatio: 4.0,
      ),
    ],
  ),
  _WidgetCategory(
    id: 'school',
    title: 'ШКОЛА',
    sizesSummary: '2×2 · 4×2 · 4×4 · Экран блокировки',
    icon: Icons.school_rounded,
    variants: [
      _WidgetVariant(
        sizeLabel: '4×2',
        title: 'ШКОЛА 4×2',
        subtitle: 'Текущий урок, кабинет, время и кольцо таймера',
        pinKey: '4x2',
        icon: Icons.view_agenda_rounded,
        aspectRatio: 2.0,
      ),
      _WidgetVariant(
        sizeLabel: '2×2',
        title: 'ШКОЛА 2×2',
        subtitle: 'Компактный таймер до звонка',
        pinKey: '2x2',
        icon: Icons.crop_square_rounded,
        aspectRatio: 1.0,
      ),
      _WidgetVariant(
        sizeLabel: '4×4',
        title: 'ШКОЛА 4×4',
        subtitle: 'Подробное расписание на день',
        pinKey: '4x4',
        icon: Icons.grid_view_rounded,
        aspectRatio: 1.0,
      ),
      _WidgetVariant(
        sizeLabel: 'Lock',
        title: 'ЭКРАН БЛОКИРОВКИ',
        subtitle: 'Компактная строка для Lock Screen',
        pinKey: 'lock',
        icon: Icons.lock_clock_rounded,
        aspectRatio: 2.6,
      ),
    ],
  ),
  _WidgetCategory(
    id: 'folder',
    title: 'ПАПКИ И МУЛЬТИ-ПАПКИ',
    sizesSummary: '2×1 · 4×1 · 2×2 · 3×3 · 4×2 · Независимые зоны',
    icon: Icons.folder_rounded,
    variants: [
      _WidgetVariant(
        sizeLabel: '2×1 (2 папки)',
        title: 'ДВОЙНАЯ ПАПКА 2×1',
        subtitle: 'Слева одна папка, справа другая — полностью независимые',
        pinKey: 'splitFolder2x1',
        icon: Icons.view_column_rounded,
        aspectRatio: 2.2,
      ),
      _WidgetVariant(
        sizeLabel: '4×1 (4 папки)',
        title: 'МУЛЬТИ-ПАПКА 4×1',
        subtitle: '4 независимые папки в одной полосе',
        pinKey: 'splitFolder4x1',
        icon: Icons.view_week_rounded,
        aspectRatio: 3.6,
      ),
      _WidgetVariant(
        sizeLabel: '2×2 (4 папки)',
        title: 'МУЛЬТИ-ПАПКА 2×2',
        subtitle: '4 разные папки в компактном квадрате',
        pinKey: 'splitFolder2x2',
        icon: Icons.dashboard_rounded,
        aspectRatio: 1.0,
      ),
      _WidgetVariant(
        sizeLabel: '4×2 (4 папки)',
        title: 'МУЛЬТИ-ПАПКА 4×2',
        subtitle: '4 большие карточки папок с превью иконок и названиями',
        pinKey: 'splitFolder4x2',
        icon: Icons.grid_view_rounded,
        aspectRatio: 2.0,
      ),
      _WidgetVariant(
        sizeLabel: '3×3',
        title: 'ПАПКА 3×3',
        subtitle: 'До 9 приложений, отдельная настройка для каждой папки',
        pinKey: 'folder3x3',
        icon: Icons.apps_rounded,
        aspectRatio: 1.0,
      ),
      _WidgetVariant(
        sizeLabel: '2×2',
        title: 'ПАПКА 2×2',
        subtitle: 'До 4 приложений в компактной сетке',
        pinKey: 'folder2x2',
        icon: Icons.grid_on_rounded,
        aspectRatio: 1.0,
      ),
    ],
  ),
  _WidgetCategory(
    id: 'media',
    title: 'ГАЛЕРЕЯ',
    sizesSummary: '2×2 · Статичное фото без нагрузки на ОЗУ',
    icon: Icons.photo_rounded,
    variants: [
      _WidgetVariant(
        sizeLabel: '2×2',
        title: 'ГАЛЕРЕЯ 2×2',
        subtitle: 'Выбранное фото с диска',
        pinKey: 'media2x2',
        icon: Icons.photo_rounded,
        aspectRatio: 1.0,
      ),
    ],
  ),
  _WidgetCategory(
    id: 'temp',
    title: 'ТЕМПЕРАТУРА',
    sizesSummary: '2×2 · Батарея и CPU',
    icon: Icons.thermostat_rounded,
    variants: [
      _WidgetVariant(
        sizeLabel: '2×2',
        title: 'ТЕМПЕРАТУРА 2×2',
        subtitle: 'Реальная температура батареи и датчиков CPU',
        pinKey: 'temp2x2',
        icon: Icons.thermostat_rounded,
        aspectRatio: 1.0,
      ),
    ],
  ),
  _WidgetCategory(
    id: 'system',
    title: 'СИСТЕМА',
    sizesSummary: '4×2 · Батарея, CPU и ОЗУ',
    icon: Icons.memory_rounded,
    variants: [
      _WidgetVariant(
        sizeLabel: '4×2',
        title: 'СИСТЕМА 4×2',
        subtitle: 'Заряд, температура, нагрузка CPU и память ОЗУ',
        pinKey: 'system4x2',
        icon: Icons.memory_rounded,
        aspectRatio: 2.0,
      ),
    ],
  ),
  _WidgetCategory(
    id: 'stack',
    title: 'СТЕК-ВИДЖЕТ',
    sizesSummary: '4×2 · 4×1 · 2×2 · 9 карточек, Slide+Fade',
    icon: Icons.layers_rounded,
    variants: [
      _WidgetVariant(
        sizeLabel: '4×2',
        title: 'СТЕК 4×2',
        subtitle: 'Часы, Speedtest, Батарея, Температура, Школа и др. в одном виджете',
        pinKey: 'stack4x2',
        icon: Icons.layers_rounded,
        aspectRatio: 2.0,
      ),
      _WidgetVariant(
        sizeLabel: '4×1',
        title: 'СТЕК 4×1',
        subtitle: 'Компактная полоса с переключением карточек',
        pinKey: 'stack4x1',
        icon: Icons.view_stream_rounded,
        aspectRatio: 3.6,
      ),
      _WidgetVariant(
        sizeLabel: '2×2',
        title: 'СТЕК 2×2',
        subtitle: 'Квадратный стек карточек для HyperOS 4 и One UI 7',
        pinKey: 'stack2x2',
        icon: Icons.filter_none_rounded,
        aspectRatio: 1.0,
      ),
    ],
  ),
  _WidgetCategory(
    id: 'speedtest',
    title: 'SPEEDTEST',
    sizesSummary: '4×2 · 2×2 · 4×1 · Скорость, Ping и Jitter',
    icon: Icons.speed_rounded,
    variants: [
      _WidgetVariant(
        sizeLabel: '4×2',
        title: 'SPEEDTEST 4×2',
        subtitle: 'Скачать, загрузить, Ping и Jitter · тап или таймер от 5 мин',
        pinKey: 'speedtest4x2',
        icon: Icons.speed_rounded,
        aspectRatio: 2.0,
      ),
      _WidgetVariant(
        sizeLabel: '2×2',
        title: 'SPEEDTEST 2×2',
        subtitle: 'Компактный квадрат со скоростью и Ping',
        pinKey: 'speedtest2x2',
        icon: Icons.speed_rounded,
        aspectRatio: 1.0,
      ),
      _WidgetVariant(
        sizeLabel: '4×1',
        title: 'SPEEDTEST 4×1',
        subtitle: 'Узкая полоса DL / UL / Ping',
        pinKey: 'speedtest4x1',
        icon: Icons.speed_rounded,
        aspectRatio: 3.6,
      ),
    ],
  ),
  _WidgetCategory(
    id: 'clock',
    title: 'ЧАСЫ',
    sizesSummary: '2×2 · Крупные цифры',
    icon: Icons.schedule_rounded,
    variants: [
      _WidgetVariant(
        sizeLabel: '2×2',
        title: 'ЧАСЫ 2×2',
        subtitle: 'Чистые цифровые часы',
        pinKey: 'clock2x2',
        icon: Icons.schedule_rounded,
        aspectRatio: 1.0,
      ),
    ],
  ),
  _WidgetCategory(
    id: 'calendar',
    title: 'КАЛЕНДАРЬ',
    sizesSummary: '2×2 · Дата и день недели',
    icon: Icons.calendar_today_rounded,
    variants: [
      _WidgetVariant(
        sizeLabel: '2×2',
        title: 'КАЛЕНДАРЬ 2×2',
        subtitle: 'Месяц, число и день недели',
        pinKey: 'calendar2x2',
        icon: Icons.calendar_today_rounded,
        aspectRatio: 1.0,
      ),
    ],
  ),
  _WidgetCategory(
    id: 'mascot',
    title: 'МОРДОЧКА',
    sizesSummary: '2×2 · Декор-виджет',
    icon: Icons.pets_rounded,
    variants: [
      _WidgetVariant(
        sizeLabel: '2×2',
        title: 'МОРДОЧКА 2×2',
        subtitle: 'Фирменный декор-виджет с мордочкой',
        pinKey: 'mascot2x2',
        icon: Icons.pets_rounded,
        aspectRatio: 1.0,
      ),
    ],
  ),
  _WidgetCategory(
    id: 'progress',
    title: 'ПРОГРЕСС ДНЯ И ГОДА',
    sizesSummary: '2×2 · Осталось дней и %',
    icon: Icons.donut_large_rounded,
    variants: [
      _WidgetVariant(
        sizeLabel: '2×2',
        title: 'ПРОГРЕСС 2×2',
        subtitle: 'Процент года, остаток дней и прогресс текущего дня',
        pinKey: 'progress2x2',
        icon: Icons.donut_large_rounded,
        aspectRatio: 1.0,
      ),
    ],
  ),
  _WidgetCategory(
    id: 'sun_moon',
    title: 'СОЛНЦЕ И ЛУНА',
    sizesSummary: '2×2 · Оффлайн дуга дня',
    icon: Icons.wb_twilight_rounded,
    variants: [
      _WidgetVariant(
        sizeLabel: '2×2',
        title: 'СОЛНЦЕ И ЛУНА 2×2',
        subtitle: 'Дуга солнца, рассвет/закат и фаза луны для Бишкека',
        pinKey: 'sunMoon2x2',
        icon: Icons.wb_twilight_rounded,
        aspectRatio: 1.0,
      ),
    ],
  ),
  _WidgetCategory(
    id: 'battery_rings',
    title: 'КОЛЬЦА БАТАРЕИ',
    sizesSummary: '4×1 · Телефон и Bluetooth',
    icon: Icons.battery_charging_full_rounded,
    variants: [
      _WidgetVariant(
        sizeLabel: '4×1',
        title: 'КОЛЬЦА БАТАРЕИ 4×1',
        subtitle: 'Заряд телефона и подключённого Bluetooth-устройства',
        pinKey: 'batteryRings4x1',
        icon: Icons.battery_charging_full_rounded,
        aspectRatio: 3.6,
      ),
    ],
  ),
  _WidgetCategory(
    id: 'weather_aqi',
    title: 'ПОГОДА И AQI',
    sizesSummary: '2×2 · Температура и воздух (Бишкек)',
    icon: Icons.air_rounded,
    variants: [
      _WidgetVariant(
        sizeLabel: '2×2',
        title: 'ПОГОДА И AQI 2×2',
        subtitle: 'Свежие данные Open-Meteo без ключа и рекламы',
        pinKey: 'weatherAqi2x2',
        icon: Icons.air_rounded,
        aspectRatio: 1.0,
      ),
    ],
  ),
  _WidgetCategory(
    id: 'dice',
    title: 'КУБИК · ИГРА',
    sizesSummary: '2×2 · Случайная игра из 13',
    icon: Icons.casino_rounded,
    variants: [
      _WidgetVariant(
        sizeLabel: '2×2',
        title: 'КУБИК · ИГРА 2×2',
        subtitle: 'Нажми на виджет — выпадет число 1–6 и игра',
        pinKey: 'dice2x2',
        icon: Icons.casino_rounded,
        aspectRatio: 1.0,
      ),
    ],
  ),
  _WidgetCategory(
    id: 'sleep_timer',
    title: 'ТАЙМЕР СНА И ЗВУК',
    sizesSummary: '2×1 · 15/30/45/60 мин + громкость',
    icon: Icons.bedtime_rounded,
    variants: [
      _WidgetVariant(
        sizeLabel: '2×1',
        title: 'ТАЙМЕР СНА 2×1',
        subtitle: 'Переключение минут сна и быстрый вызов громкости',
        pinKey: 'sleepTimer2x1',
        icon: Icons.bedtime_rounded,
        aspectRatio: 2.2,
      ),
    ],
  ),
  _WidgetCategory(
    id: 'ai_pill',
    title: 'БЫСТРЫЙ ИИ-ЧАТ',
    sizesSummary: '4×1 · Пилюля запуска',
    icon: Icons.auto_awesome_rounded,
    variants: [
      _WidgetVariant(
        sizeLabel: '4×1',
        title: 'БЫСТРЫЙ ИИ 4×1',
        subtitle: 'Стеклянная строка запуска ИИ-ассистента в 1 тап',
        pinKey: 'aiPill4x1',
        icon: Icons.auto_awesome_rounded,
        aspectRatio: 4.0,
      ),
    ],
  ),
];

class WidgetsHubScreen extends StatefulWidget {
  const WidgetsHubScreen({
    super.key,
    required this.settings,
    required this.schedule,
    required this.bells,
    required this.onUpdateTheme,
  });

  final AppSettings settings;
  final WeeklySchedule schedule;
  final List<BellSlot> bells;
  final ValueChanged<ThemeSettings> onUpdateTheme;

  @override
  State<WidgetsHubScreen> createState() => _WidgetsHubScreenState();
}

class _WidgetsHubScreenState extends State<WidgetsHubScreen> {
  static const _channel = MethodChannel('com.classflow.app/widgets');
  int _tab = 0; // 0 = Главная, 1 = Настройки, 2 = Хотбар
  String _selectedSettingsTarget = 'extra'; // folder | extra | school | media
  int _previewBackdrop = 0; // 0=dark, 1=light, 2=gradient

  // Active independent folder widgets from Kotlin
  List<Map<String, dynamic>> _folders = [];
  bool _loadingFolders = false;
  bool _notifAccessGranted = false;

  // Extra widget customization prefs
  int _extraBg = 0xFF202126;
  int _extraAlpha = 88;
  int _extraBorderAlpha = 10;
  int _extraCorner = 24;
  // Per-widget overrides: widgetKey -> {enabled, alphaPercent, borderAlphaPercent, cornerDp}
  final Map<String, Map<String, dynamic>> _widgetOverrides = {};
  int _extraAccent = 0xFF3B82F6;
  int _extraText = 0xFFFFFFFF;
  String _extraBgStyle = 'none';
  bool _extraFrosted = false;
  String _extraCustomPhoto = '';
  bool _extraEdgeLight = false;
  bool _extraSolidPanels = false;
  int _extraTextScale = 100;
  int _speedtestInterval = 0;
  bool _btPermGranted = false;

  // Music widget quick-toggle prefs (mirrors Kotlin MusicWidgetPrefs)
  int _musicBgColor = 0x3814161D;
  int _musicBorderColor = 0x38FFFFFF;
  int _musicCornerDp = 26;
  bool _musicShowArtist = true;
  bool _musicShowBadge = true;
  int _musicTextColor = 0xFFFFFFFF;
  int _musicSubTextColor = 0xBFFFFFFF;
  String _musicBgStyle = 'none';

  // Extensible Stack Widget prefs (mirrors Kotlin StackWidgetPrefs)
  List<String> _stackCards = ['clock', 'speedtest', 'battery', 'temp', 'school'];
  List<Map<String, String>> _stackAvailable = [
    {'id': 'clock', 'title': 'Часы', 'subtitle': 'Время и дата'},
    {'id': 'speedtest', 'title': 'Speedtest', 'subtitle': 'DL / UL / Ping'},
    {'id': 'battery', 'title': 'Батарея', 'subtitle': 'Телефон и Bluetooth'},
    {'id': 'temp', 'title': 'Температура', 'subtitle': 'Батарея и CPU'},
    {'id': 'system', 'title': 'Система', 'subtitle': 'ОЗУ и батарея'},
    {'id': 'school', 'title': 'Школа', 'subtitle': 'Текущий или следующий урок'},
    {'id': 'calendar', 'title': 'Календарь', 'subtitle': 'Сегодняшняя дата'},
    {'id': 'progress', 'title': 'Прогресс', 'subtitle': 'День и год в %'},
    {'id': 'music', 'title': 'Музыка', 'subtitle': 'Текущий трек'},
  ];
  String _stackSwitchMode = 'arrows';
  bool _stackHideControls = false;
  bool _stackLooping = true;
  String _stackTransition = 'slide_fade';
  List<Map<String, dynamic>> _stackInstances = [];

  // Dedicated per-widget customization prefs
  String _weatherCity = 'Бишкек';
  double _weatherLat = 42.8746;
  double _weatherLon = 74.5698;
  String _aiPillPrompt = 'Спросить ИИ-ассистента...';
  late final TextEditingController _aiPillCtrl =
      TextEditingController(text: _aiPillPrompt);
  bool _progressShowYear = true;
  bool _progressShowDay = true;
  String _dicePool = 'all';
  int _sleepDefaultMins = 15;

  @override
  void initState() {
    super.initState();
    _loadNativeState();
  }

  @override
  void dispose() {
    _aiPillCtrl.dispose();
    super.dispose();
  }

  Future<void> _loadNativeState() async {
    setState(() => _loadingFolders = true);
    try {
      final fList = await _channel.invokeMethod<List<dynamic>>('getActiveFolderWidgets');
      if (fList != null && mounted) {
        _folders = fList
            .whereType<Map>()
            .map((m) => Map<String, dynamic>.from(m))
            .toList();
      }
      final na = await _channel.invokeMethod<bool>('isNotificationAccessEnabled');
      if (na != null && mounted) _notifAccessGranted = na;
      final ep = await _channel.invokeMethod<Map<dynamic, dynamic>>('getExtraWidgetPrefs');
      if (ep != null && mounted) {
        _extraBg = (ep['bgColor'] as num?)?.toInt() ?? _extraBg;
        _extraAlpha = (ep['alphaPercent'] as num?)?.toInt() ?? _extraAlpha;
        _extraBorderAlpha = (ep['borderAlphaPercent'] as num?)?.toInt() ?? _extraBorderAlpha;
        _extraCorner = (ep['cornerDp'] as num?)?.toInt() ?? _extraCorner;
        _extraAccent = (ep['accentColor'] as num?)?.toInt() ?? _extraAccent;
        _extraText = (ep['textColor'] as num?)?.toInt() ?? _extraText;
        _extraBgStyle = (ep['bgStyle'] as String?) ?? _extraBgStyle;
        _extraFrosted = (ep['frostedGlass'] as bool?) ?? _extraFrosted;
        _extraCustomPhoto = (ep['customPhotoPath'] as String?) ?? _extraCustomPhoto;
        _extraEdgeLight = (ep['edgeLight'] as bool?) ?? _extraEdgeLight;
        _extraSolidPanels = (ep['solidPanels'] as bool?) ?? _extraSolidPanels;
        _extraTextScale = ((ep['textScalePercent'] as num?)?.toInt() ?? _extraTextScale).clamp(75, 140);
      }
      final stp = await _channel.invokeMethod<Map<dynamic, dynamic>>('getSpeedtestPrefs');
      if (stp != null && mounted) {
        _speedtestInterval = (stp['intervalMinutes'] as num?)?.toInt() ?? _speedtestInterval;
      }
      final btOk = await _channel.invokeMethod<bool>('hasBluetoothPermission');
      if (btOk != null && mounted) _btPermGranted = btOk;
      final mp = await _channel.invokeMethod<Map<dynamic, dynamic>>('getMusicWidgetPrefs');
      if (mp != null && mounted) {
        _musicBgColor = (mp['bgColor'] as num?)?.toInt() ?? _musicBgColor;
        _musicBorderColor = (mp['borderColor'] as num?)?.toInt() ?? _musicBorderColor;
        _musicCornerDp = (mp['cornerDp'] as num?)?.toInt() ?? _musicCornerDp;
        _musicShowArtist = (mp['showArtist'] as bool?) ?? _musicShowArtist;
        _musicShowBadge = (mp['showCornerBadge'] as bool?) ?? _musicShowBadge;
        _musicTextColor = (mp['textColor'] as num?)?.toInt() ?? _musicTextColor;
        _musicSubTextColor = (mp['subTextColor'] as num?)?.toInt() ?? _musicSubTextColor;
        _musicBgStyle = (mp['bgStyle'] as String?) ?? _musicBgStyle;
      }
      try {
        final rawInst = await _channel.invokeListMethod<dynamic>('getStackInstances');
        if (rawInst != null && mounted) {
          _stackInstances = rawInst
              .whereType<Map>()
              .map((m) => Map<String, dynamic>.from(m))
              .toList();
        }
      } catch (_) {}
      final sk = await _channel.invokeMethod<Map<dynamic, dynamic>>('getStackWidgetPrefs');
      if (sk != null && mounted) {
        final rawCards = sk['cards'] as List<dynamic>?;
        if (rawCards != null && rawCards.isNotEmpty) {
          _stackCards = rawCards.map((e) => e.toString()).toList();
        }
        _stackSwitchMode = (sk['switchMode'] as String?) ?? _stackSwitchMode;
        _stackHideControls = (sk['hideControls'] as bool?) ?? _stackHideControls;
        _stackLooping = (sk['looping'] as bool?) ?? _stackLooping;
        _stackTransition = (sk['transition'] as String?) ?? _stackTransition;
        final avail = sk['availableCards'] as List<dynamic>?;
        if (avail != null && avail.isNotEmpty) {
          _stackAvailable = avail
              .whereType<Map>()
              .map((m) => {
                    'id': (m['id'] ?? '').toString(),
                    'title': (m['title'] ?? '').toString(),
                    'subtitle': (m['subtitle'] ?? '').toString(),
                  })
              .where((m) => m['id']!.isNotEmpty)
              .toList();
        }
      }
      final cp = await _channel.invokeMethod<Map<dynamic, dynamic>>('getWidgetCustomPrefs');
      if (cp != null && mounted) {
        _weatherCity = (cp['weatherCity'] as String?) ?? _weatherCity;
        _weatherLat = (cp['weatherLat'] as num?)?.toDouble() ?? _weatherLat;
        _weatherLon = (cp['weatherLon'] as num?)?.toDouble() ?? _weatherLon;
        _aiPillPrompt = (cp['aiPillPrompt'] as String?) ?? _aiPillPrompt;
        _aiPillCtrl.text = _aiPillPrompt;
        _progressShowYear = (cp['progressShowYear'] as bool?) ?? _progressShowYear;
        _progressShowDay = (cp['progressShowDay'] as bool?) ?? _progressShowDay;
        _dicePool = (cp['dicePool'] as String?) ?? _dicePool;
        _sleepDefaultMins = (cp['sleepDefaultMins'] as num?)?.toInt() ?? _sleepDefaultMins;
      }
      for (final wk in ['folder', 'stack', 'school', 'music', 'temp', 'system', 'speedtest', 'weather', 'progress', 'sun_moon', 'battery', 'dice', 'sleep', 'ai_pill']) {
        final ov = await _channel.invokeMethod<Map<dynamic, dynamic>>('getWidgetStyleOverride', {'widgetKey': wk});
        if (ov != null && mounted) {
          _widgetOverrides[wk] = {
            'enabled': (ov['enabled'] as bool?) ?? false,
            'bgColor': (ov['bgColor'] as num?)?.toInt() ?? _extraBg,
            'alphaPercent': (ov['alphaPercent'] as num?)?.toInt() ?? _extraAlpha,
            'borderAlphaPercent': (ov['borderAlphaPercent'] as num?)?.toInt() ?? _extraBorderAlpha,
            'cornerDp': (ov['cornerDp'] as num?)?.toInt() ?? _extraCorner,
            'accentColor': (ov['accentColor'] as num?)?.toInt() ?? _extraAccent,
            'textColor': (ov['textColor'] as num?)?.toInt() ?? _extraText,
            'bgStyle': (ov['bgStyle'] as String?) ?? _extraBgStyle,
            'frostedGlass': (ov['frostedGlass'] as bool?) ?? _extraFrosted,
            'customPhotoPath': (ov['customPhotoPath'] as String?) ?? _extraCustomPhoto,
            'edgeLight': (ov['edgeLight'] as bool?) ?? _extraEdgeLight,
            'solidPanels': (ov['solidPanels'] as bool?) ?? _extraSolidPanels,
            'textScalePercent': ((ov['textScalePercent'] as num?)?.toInt() ?? _extraTextScale).clamp(75, 140),
          };
        }
      }
    } catch (_) {}
    if (mounted) setState(() => _loadingFolders = false);
  }

  Future<void> _pin(String pinKey, String label) async {
    try {
      if (pinKey == 'music4x1') {
        final granted = await _channel.invokeMethod<bool>('isNotificationAccessEnabled') ?? false;
        if (mounted) setState(() => _notifAccessGranted = granted);
        if (!granted) {
          if (mounted) {
            ScaffoldMessenger.of(context).showSnackBar(
              const SnackBar(
                content: Text('Включи доступ к уведомлениям для ClassFlow — сейчас открою настройки'),
              ),
            );
          }
          await _channel.invokeMethod<void>('openNotificationAccessSettings');
        }
      }
      final ok = await _channel.invokeMethod<bool>('pinWidget', {'size': pinKey});
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text(
            ok == true
                ? 'Запрос на добавление «$label» отправлен на рабочий стол'
                : 'Удерживай рабочий стол → Виджеты → cat_widgets → $label',
          ),
        ),
      );
      if (pinKey.startsWith('folder') || pinKey.startsWith('splitFolder')) {
        Future.delayed(const Duration(seconds: 2), _loadNativeState);
      }
    } catch (_) {}
  }

  Future<void> _openFolderConfig(int? widgetId, {bool isContainer = false}) async {
    try {
      await _channel.invokeMethod<void>(
        'openFolderConfig',
        widgetId != null ? {'widgetId': widgetId, 'isContainer': isContainer} : {'isContainer': isContainer},
      );
      Future.delayed(const Duration(seconds: 1), _loadNativeState);
    } catch (_) {}
  }

  Future<void> _saveExtraPrefs() async {
    try {
      await _channel.invokeMethod<void>('saveExtraWidgetPrefs', {
        'bgColor': _extraBg,
        'alphaPercent': _extraAlpha,
        'borderAlphaPercent': _extraBorderAlpha,
        'cornerDp': _extraCorner,
        'accentColor': _extraAccent,
        'textColor': _extraText,
        'bgStyle': _extraBgStyle,
        'frostedGlass': _extraFrosted,
        'customPhotoPath': _extraCustomPhoto,
        'edgeLight': _extraEdgeLight,
        'solidPanels': _extraSolidPanels,
        'textScalePercent': _extraTextScale,
      });
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Стиль применён ко всем виджетам и мульти-папкам')),
      );
    } catch (_) {}
  }

  Future<void> _saveCustomPrefs({String msg = 'Настройки виджета сохранены'}) async {
    try {
      await _channel.invokeMethod<void>('saveWidgetCustomPrefs', {
        'weatherCity': _weatherCity,
        'weatherLat': _weatherLat,
        'weatherLon': _weatherLon,
        'aiPillPrompt': _aiPillPrompt.trim().isEmpty ? 'Спросить ИИ-ассистента...' : _aiPillPrompt.trim(),
        'progressShowYear': _progressShowYear,
        'progressShowDay': _progressShowDay,
        'dicePool': _dicePool,
        'sleepDefaultMins': _sleepDefaultMins,
      });
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(msg)));
    } catch (_) {}
  }


  Map<String, dynamic> _ovOf(String widgetKey) => _widgetOverrides.putIfAbsent(
        widgetKey,
        () => {
          'enabled': false,
          'bgColor': _extraBg,
          'alphaPercent': _extraAlpha,
          'borderAlphaPercent': _extraBorderAlpha,
          'cornerDp': _extraCorner,
          'accentColor': _extraAccent,
          'textColor': _extraText,
          'bgStyle': _extraBgStyle,
          'frostedGlass': _extraFrosted,
          'customPhotoPath': _extraCustomPhoto,
          'edgeLight': _extraEdgeLight,
          'solidPanels': _extraSolidPanels,
          'textScalePercent': _extraTextScale,
        },
      );

  Future<void> _saveWidgetOverride(String widgetKey, {bool silent = false}) async {
    final ov = _ovOf(widgetKey);
    try {
      await _channel.invokeMethod<void>('saveWidgetStyleOverride', {
        'widgetKey': widgetKey,
        'enabled': ov['enabled'] == true,
        'bgColor': (ov['bgColor'] as int?) ?? _extraBg,
        'alphaPercent': (ov['alphaPercent'] as int?) ?? _extraAlpha,
        'borderAlphaPercent': (ov['borderAlphaPercent'] as int?) ?? _extraBorderAlpha,
        'cornerDp': (ov['cornerDp'] as int?) ?? _extraCorner,
        'accentColor': (ov['accentColor'] as int?) ?? _extraAccent,
        'textColor': (ov['textColor'] as int?) ?? _extraText,
        'bgStyle': (ov['bgStyle'] as String?) ?? _extraBgStyle,
        'frostedGlass': (ov['frostedGlass'] as bool?) ?? _extraFrosted,
        'customPhotoPath': (ov['customPhotoPath'] as String?) ?? _extraCustomPhoto,
        'edgeLight': (ov['edgeLight'] as bool?) ?? _extraEdgeLight,
        'solidPanels': (ov['solidPanels'] as bool?) ?? _extraSolidPanels,
        'textScalePercent': ((ov['textScalePercent'] as int?) ?? _extraTextScale).clamp(75, 140),
      });
      if (!mounted || silent) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          duration: const Duration(milliseconds: 1400),
          content: Text(
            ov['enabled'] == true
                ? 'Свой стиль включён и сохраняется автоматически'
                : 'Виджет снова использует общий стиль',
          ),
        ),
      );
    } catch (_) {}
  }

  (String, String, IconData) _previewMetaFor(String widgetKey) => switch (widgetKey) {
        'school' => ('МАТЕМАТИКА', '08:00 · Каб. 204', Icons.school_rounded),
        'music' => ('ЯНДЕКС МУЗЫКА', 'Трек · Исполнитель', Icons.music_note_rounded),
        'weather' => (_weatherCity.toUpperCase(), '-15° · AQI', Icons.air_rounded),
        'progress' => ('ГОД · ДЕНЬ', '98%', Icons.donut_large_rounded),
        'sun_moon' => ('08:29 · 16:42', 'Растёт', Icons.wb_twilight_rounded),
        'temp' => ('ТЕМПЕРАТУРА', '36°C · CPU 58°C', Icons.thermostat_rounded),
        'system' => ('СИСТЕМА 4×2', 'ОЗУ · Батарея · CPU', Icons.memory_rounded),
        'speedtest' => ('SPEEDTEST', 'Ping 20 мс · Jitter 3 мс', Icons.speed_rounded),
        'battery' => ('БАТАРЕЯ', '84% ⚡', Icons.battery_charging_full_rounded),
        'dice' => ('КУБИК', '6 · Шахматы', Icons.casino_rounded),
        'sleep' => ('ТАЙМЕР СНА', '$_sleepDefaultMins мин', Icons.bedtime_rounded),
        'ai_pill' => ('ИИ-ЧАТ', _aiPillPrompt.isEmpty ? 'Спросить...' : _aiPillPrompt, Icons.auto_awesome_rounded),
        _ => ('ВИДЖЕТ', 'Превью', Icons.widgets_rounded),
      };

  Widget _perWidgetSlidersSection(ThemePalette p, String widgetKey) {
    const bgSwatches = [0xFF202126, 0xFF0F1014, 0xFF1E293B, 0xFF2E1065, 0xFF064E3B];
    const accentSwatches = [0xFF3B82F6, 0xFFA855F7, 0xFF22C55E, 0xFFF59E0B, 0xFFEF4444, 0xFFFFFFFF];
    const textSwatches = [0xFFFFFFFF, 0xFF93C5FD, 0xFFD8B4FE, 0xFF86EFAC, 0xFFFDE68A];
    final ov = _ovOf(widgetKey);
    final enabled = ov['enabled'] == true;
    final bgColor = (ov['bgColor'] as int?) ?? _extraBg;
    final accentColor = (ov['accentColor'] as int?) ?? _extraAccent;
    final textColor = (ov['textColor'] as int?) ?? _extraText;
    final bgStyle = (ov['bgStyle'] as String?) ?? _extraBgStyle;
    final frosted = (ov['frostedGlass'] as bool?) ?? _extraFrosted;
    final alpha = ((ov['alphaPercent'] as int?) ?? _extraAlpha).clamp(0, 100);
    final borderAlpha = ((ov['borderAlphaPercent'] as int?) ?? _extraBorderAlpha).clamp(0, 100);
    final corner = ((ov['cornerDp'] as int?) ?? _extraCorner).clamp(0, 26);
    final meta = _previewMetaFor(widgetKey);

    final previewBgDecoration = switch (_previewBackdrop) {
      1 => BoxDecoration(
          borderRadius: BorderRadius.circular(18),
          gradient: const LinearGradient(
            begin: Alignment.topLeft,
            end: Alignment.bottomRight,
            colors: [Color(0xFFE2E8F0), Color(0xFFCBD5E1)],
          ),
        ),
      2 => BoxDecoration(
          borderRadius: BorderRadius.circular(18),
          gradient: const LinearGradient(
            begin: Alignment.topLeft,
            end: Alignment.bottomRight,
            colors: [Color(0xFF1D4ED8), Color(0xFF7C3AED), Color(0xFFEC4899)],
          ),
        ),
      _ => BoxDecoration(
          borderRadius: BorderRadius.circular(18),
          gradient: const LinearGradient(
            begin: Alignment.topLeft,
            end: Alignment.bottomRight,
            colors: [Color(0xFF0B1020), Color(0xFF151926)],
          ),
        ),
    };

    Widget modeTab(String label, bool active, VoidCallback onTap) {
      return Expanded(
        child: InkWell(
          borderRadius: BorderRadius.circular(12),
          onTap: onTap,
          child: AnimatedContainer(
            duration: const Duration(milliseconds: 160),
            padding: const EdgeInsets.symmetric(vertical: 9),
            decoration: BoxDecoration(
              color: active ? p.accent : Colors.transparent,
              borderRadius: BorderRadius.circular(12),
            ),
            alignment: Alignment.center,
            child: Text(
              label,
              style: TextStyle(
                fontSize: 12.5,
                fontWeight: FontWeight.w800,
                color: active ? p.accentFg : p.muted,
              ),
            ),
          ),
        ),
      );
    }

    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        const SizedBox(height: 16),
        Divider(height: 1, color: Colors.white.withValues(alpha: 0.08)),
        const SizedBox(height: 14),
        Text(
          'Стиль этого виджета',
          style: TextStyle(color: p.onBg, fontSize: 13.5, fontWeight: FontWeight.w800),
        ),
        const SizedBox(height: 8),
        Container(
          padding: const EdgeInsets.all(4),
          decoration: BoxDecoration(
            color: Colors.white.withValues(alpha: 0.06),
            borderRadius: BorderRadius.circular(15),
            border: Border.all(color: Colors.white.withValues(alpha: 0.08)),
          ),
          child: Row(
            children: [
              modeTab('Общий стиль', !enabled, () {
                if (!enabled) return;
                setState(() => ov['enabled'] = false);
                _saveWidgetOverride(widgetKey);
              }),
              modeTab('Свой стиль', enabled, () {
                if (enabled) return;
                setState(() => ov['enabled'] = true);
                _saveWidgetOverride(widgetKey);
              }),
            ],
          ),
        ),
        if (enabled) ...[
          const SizedBox(height: 12),
          Container(
            width: double.infinity,
            padding: const EdgeInsets.all(10),
            decoration: previewBgDecoration,
            child: Container(
              width: double.infinity,
              padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 12),
              decoration: BoxDecoration(
                color: Color(bgColor).withValues(alpha: alpha / 100.0),
                borderRadius: BorderRadius.circular(corner.toDouble()),
                border: Border.all(
                  color: Colors.white.withValues(alpha: borderAlpha / 100.0),
                  width: 1.0,
                ),
                gradient: frosted
                    ? LinearGradient(
                        begin: Alignment.topLeft,
                        end: Alignment.bottomRight,
                        colors: [
                          Colors.white.withValues(alpha: 0.16),
                          Color(bgColor).withValues(alpha: alpha / 100.0),
                          Colors.white.withValues(alpha: 0.08),
                        ],
                      )
                    : null,
                image: findWidgetBgStyle(bgStyle) != null
                    ? DecorationImage(
                        image: AssetImage(findWidgetBgStyle(bgStyle)!.assetPath),
                        fit: BoxFit.cover,
                        colorFilter: ColorFilter.mode(Colors.black.withValues(alpha: 0.25), BlendMode.darken),
                      )
                    : null,
              ),
              child: Row(
                children: [
                  Icon(meta.$3, color: Color(accentColor), size: 22),
                  const SizedBox(width: 12),
                  Expanded(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text(
                          meta.$1,
                          maxLines: 1,
                          overflow: TextOverflow.ellipsis,
                          style: TextStyle(
                            fontSize: 10.5,
                            fontWeight: FontWeight.w800,
                            color: Color(accentColor),
                          ),
                        ),
                        Text(
                          meta.$2,
                          maxLines: 1,
                          overflow: TextOverflow.ellipsis,
                          style: TextStyle(
                            fontSize: 16,
                            fontWeight: FontWeight.w900,
                            color: Color(textColor),
                          ),
                        ),
                      ],
                    ),
                  ),
                ],
              ),
            ),
          ),
          const SizedBox(height: 8),
          Row(
            children: [
              Text('Фон превью:', style: TextStyle(fontSize: 11.5, color: p.muted)),
              const SizedBox(width: 8),
              for (final (idx, label) in [(0, 'Тёмный'), (1, 'Светлый'), (2, 'Обои')])
                Padding(
                  padding: const EdgeInsets.only(right: 6),
                  child: ChoiceChip(
                    label: Text(label, style: const TextStyle(fontSize: 11)),
                    selected: _previewBackdrop == idx,
                    visualDensity: VisualDensity.compact,
                    onSelected: (_) => setState(() => _previewBackdrop = idx),
                  ),
                ),
            ],
          ),
          const SizedBox(height: 12),
          Row(
            children: [
              Expanded(
                child: OutlinedButton.icon(
                  onPressed: () async {
                    final picked = await ImagePicker().pickImage(source: ImageSource.gallery, maxWidth: 1280, imageQuality: 90);
                    if (picked != null && mounted) {
                      setState(() => ov['customPhotoPath'] = picked.path);
                      await _saveWidgetOverride(widgetKey);
                    }
                  },
                  icon: const Icon(Icons.photo_library_outlined, size: 17),
                  label: Text(((ov['customPhotoPath'] as String?) ?? '').isEmpty ? 'Своё фото из галереи' : 'Сменить фото'),
                ),
              ),
              if (((ov['customPhotoPath'] as String?) ?? '').isNotEmpty) ...[
                const SizedBox(width: 6),
                IconButton(
                  tooltip: 'Убрать фото',
                  onPressed: () async {
                    setState(() => ov['customPhotoPath'] = '');
                    await _saveWidgetOverride(widgetKey);
                  },
                  icon: Icon(Icons.close_rounded, color: p.muted),
                ),
              ],
            ],
          ),
          const SizedBox(height: 6),
          SwitchListTile(
            contentPadding: EdgeInsets.zero,
            dense: true,
            title: Text('Edge Light (кромка)', style: TextStyle(color: p.onBg, fontSize: 12.5, fontWeight: FontWeight.w700)),
            value: (ov['edgeLight'] as bool?) ?? _extraEdgeLight,
            onChanged: (v) {
              setState(() => ov['edgeLight'] = v);
              _saveWidgetOverride(widgetKey, silent: true);
            },
          ),
          SwitchListTile(
            contentPadding: EdgeInsets.zero,
            dense: true,
            title: Text('Сплошная панель', style: TextStyle(color: p.onBg, fontSize: 12.5, fontWeight: FontWeight.w700)),
            value: (ov['solidPanels'] as bool?) ?? _extraSolidPanels,
            onChanged: (v) {
              setState(() => ov['solidPanels'] = v);
              _saveWidgetOverride(widgetKey, silent: true);
            },
          ),
          const SizedBox(height: 8),
          Text('Готовый фон (25 стилей)', style: TextStyle(fontSize: 12, fontWeight: FontWeight.w700, color: p.muted)),
          const SizedBox(height: 8),
          SizedBox(
            height: 76,
            child: ListView.separated(
              scrollDirection: Axis.horizontal,
              itemCount: kWidgetBgStyles.length + 1,
              separatorBuilder: (_, __) => const SizedBox(width: 8),
              itemBuilder: (_, idx) {
                final isNone = idx == 0;
                final st = isNone ? null : kWidgetBgStyles[idx - 1];
                final key = isNone ? 'none' : st!.key;
                final active = bgStyle == key;
                return GestureDetector(
                  onTap: () {
                    setState(() => ov['bgStyle'] = key);
                    _saveWidgetOverride(widgetKey, silent: true);
                  },
                  child: Container(
                    width: 92,
                    decoration: BoxDecoration(
                      borderRadius: BorderRadius.circular(14),
                      border: Border.all(color: active ? Colors.white : Colors.white24, width: active ? 2.2 : 1),
                      color: const Color(0xFF1E222B),
                      image: isNone ? null : DecorationImage(image: AssetImage(st!.assetPath), fit: BoxFit.cover),
                    ),
                    alignment: Alignment.bottomCenter,
                    child: Container(
                      width: double.infinity,
                      padding: const EdgeInsets.symmetric(horizontal: 4, vertical: 3),
                      decoration: BoxDecoration(
                        color: Colors.black.withValues(alpha: 0.58),
                        borderRadius: const BorderRadius.vertical(bottom: Radius.circular(12)),
                      ),
                      child: Text(
                        isNone ? 'Цвет' : st!.label,
                        maxLines: 2,
                        overflow: TextOverflow.ellipsis,
                        textAlign: TextAlign.center,
                        style: const TextStyle(color: Colors.white, fontSize: 10, height: 1.15, fontWeight: FontWeight.w700),
                      ),
                    ),
                  ),
                );
              },
            ),
          ),
          const SizedBox(height: 12),
          Text('Однотонные (12 цветов)', style: TextStyle(fontSize: 12, fontWeight: FontWeight.w700, color: p.muted)),
          const SizedBox(height: 8),
          SizedBox(
            height: 62,
            child: ListView.separated(
              scrollDirection: Axis.horizontal,
              itemCount: kWidgetSolidBgStyles.length,
              separatorBuilder: (_, __) => const SizedBox(width: 8),
              itemBuilder: (_, idx) {
                final st = kWidgetSolidBgStyles[idx];
                final active = bgStyle == st.key;
                final isLight = st.key == 'solid_white' || st.key == 'solid_light_gray';
                return GestureDetector(
                  onTap: () {
                    setState(() => ov['bgStyle'] = st.key);
                    _saveWidgetOverride(widgetKey, silent: true);
                  },
                  child: Container(
                    width: 84,
                    decoration: BoxDecoration(
                      borderRadius: BorderRadius.circular(14),
                      border: Border.all(color: active ? p.accent : Colors.white24, width: active ? 2.4 : 1),
                      color: Color(st.solidColorHex!),
                    ),
                    alignment: Alignment.bottomCenter,
                    child: Container(
                      width: double.infinity,
                      padding: const EdgeInsets.symmetric(horizontal: 4, vertical: 3),
                      decoration: BoxDecoration(
                        color: isLight ? Colors.black.withValues(alpha: 0.45) : Colors.black.withValues(alpha: 0.35),
                        borderRadius: const BorderRadius.vertical(bottom: Radius.circular(12)),
                      ),
                      child: Text(
                        st.label,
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
          ),
          const SizedBox(height: 12),
          Text('Цвет акцента', style: TextStyle(fontSize: 12, fontWeight: FontWeight.w700, color: p.muted)),
          const SizedBox(height: 6),
          Wrap(
            spacing: 10,
            children: accentSwatches.map((c) {
              final sel = accentColor == c;
              return GestureDetector(
                onTap: () {
                  setState(() => ov['accentColor'] = c);
                  _saveWidgetOverride(widgetKey, silent: true);
                },
                child: Container(
                  width: 30,
                  height: 30,
                  decoration: BoxDecoration(
                    color: Color(c),
                    shape: BoxShape.circle,
                    border: Border.all(color: sel ? Colors.white : Colors.white24, width: sel ? 2.4 : 1),
                  ),
                ),
              );
            }).toList(),
          ),
          const SizedBox(height: 12),
          Text('Цвет текста', style: TextStyle(fontSize: 12, fontWeight: FontWeight.w700, color: p.muted)),
          const SizedBox(height: 6),
          Wrap(
            spacing: 10,
            children: textSwatches.map((c) {
              final sel = textColor == c;
              return GestureDetector(
                onTap: () {
                  setState(() => ov['textColor'] = c);
                  _saveWidgetOverride(widgetKey, silent: true);
                },
                child: Container(
                  width: 30,
                  height: 30,
                  decoration: BoxDecoration(
                    color: Color(c),
                    shape: BoxShape.circle,
                    border: Border.all(color: sel ? Colors.white : Colors.white24, width: sel ? 2.4 : 1),
                  ),
                ),
              );
            }).toList(),
          ),
          const SizedBox(height: 12),
          Text('Фон карточки', style: TextStyle(fontSize: 12, fontWeight: FontWeight.w700, color: p.muted)),
          const SizedBox(height: 6),
          Wrap(
            spacing: 10,
            children: bgSwatches.map((c) {
              final sel = bgColor == c;
              return GestureDetector(
                onTap: () {
                  setState(() => ov['bgColor'] = c);
                  _saveWidgetOverride(widgetKey, silent: true);
                },
                child: Container(
                  width: 30,
                  height: 30,
                  decoration: BoxDecoration(
                    color: Color(c),
                    shape: BoxShape.circle,
                    border: Border.all(color: sel ? Colors.white : Colors.white24, width: sel ? 2.4 : 1),
                  ),
                ),
              );
            }).toList(),
          ),
          const SizedBox(height: 12),
          Row(
            mainAxisAlignment: MainAxisAlignment.spaceBetween,
            children: [
              Text('Прозрачность фона', style: TextStyle(fontSize: 12, color: p.onBg)),
              Text('$alpha%', style: TextStyle(fontSize: 12, fontWeight: FontWeight.w700, color: p.accent)),
            ],
          ),
          Slider(
            value: alpha.toDouble(),
            min: 0,
            max: 100,
            onChanged: (v) => setState(() => ov['alphaPercent'] = v.round()),
            onChangeEnd: (_) => _saveWidgetOverride(widgetKey, silent: true),
          ),
          Row(
            mainAxisAlignment: MainAxisAlignment.spaceBetween,
            children: [
              Text('Прозрачность контура', style: TextStyle(fontSize: 12, color: p.onBg)),
              Text('$borderAlpha%', style: TextStyle(fontSize: 12, fontWeight: FontWeight.w700, color: p.accent)),
            ],
          ),
          Slider(
            value: borderAlpha.toDouble(),
            min: 0,
            max: 100,
            onChanged: (v) => setState(() => ov['borderAlphaPercent'] = v.round()),
            onChangeEnd: (_) => _saveWidgetOverride(widgetKey, silent: true),
          ),
          Row(
            mainAxisAlignment: MainAxisAlignment.spaceBetween,
            children: [
              Text('Скругление', style: TextStyle(fontSize: 12, color: p.onBg)),
              Text('$corner dp', style: TextStyle(fontSize: 12, fontWeight: FontWeight.w700, color: p.accent)),
            ],
          ),
          Slider(
            value: corner.toDouble(),
            min: 0,
            max: 26,
            onChanged: (v) => setState(() => ov['cornerDp'] = v.round()),
            onChangeEnd: (_) => _saveWidgetOverride(widgetKey, silent: true),
          ),
          Text(
            'Масштаб текста (размер): ${((ov['textScalePercent'] as int?) ?? _extraTextScale).clamp(75, 140)}%',
            style: TextStyle(fontSize: 12.5, color: p.onBg),
          ),
          Slider(
            value: ((ov['textScalePercent'] as int?) ?? _extraTextScale).clamp(75, 140).toDouble(),
            min: 75,
            max: 140,
            divisions: 13,
            onChanged: (v) => setState(() => ov['textScalePercent'] = v.round()),
            onChangeEnd: (_) => _saveWidgetOverride(widgetKey, silent: true),
          ),
          SwitchListTile(
            contentPadding: EdgeInsets.zero,
            title: Text('Матовое стекло', style: TextStyle(fontSize: 13, fontWeight: FontWeight.w700, color: p.onBg)),
            subtitle: Text('Мягкая матовая текстура и блик для этого виджета', style: TextStyle(fontSize: 11.5, color: p.muted)),
            value: frosted,
            onChanged: (v) {
              setState(() => ov['frostedGlass'] = v);
              _saveWidgetOverride(widgetKey, silent: true);
            },
          ),
          Align(
            alignment: Alignment.centerRight,
            child: TextButton.icon(
              onPressed: () {
                setState(() {
                  ov['enabled'] = false;
                  ov['bgColor'] = _extraBg;
                  ov['accentColor'] = _extraAccent;
                  ov['textColor'] = _extraText;
                  ov['bgStyle'] = _extraBgStyle;
                  ov['frostedGlass'] = _extraFrosted;
                  ov['alphaPercent'] = _extraAlpha;
                  ov['borderAlphaPercent'] = _extraBorderAlpha;
                  ov['cornerDp'] = _extraCorner;
                });
                _saveWidgetOverride(widgetKey);
              },
              icon: const Icon(Icons.restart_alt_rounded, size: 16),
              label: const Text('Сбросить к общему', style: TextStyle(fontSize: 12)),
            ),
          ),
          Text(
            'Изменения сохраняются автоматически.',
            style: TextStyle(fontSize: 11, color: p.muted),
          ),
        ] else
          Padding(
            padding: const EdgeInsets.only(top: 8),
            child: Text(
              'Сейчас виджет наследует общий стиль из вкладки «Стиль (все)».',
              style: TextStyle(fontSize: 12, color: p.muted),
            ),
          ),
      ],
    );
  }

  Future<void> _refreshWeatherNow() async {
    try {
      await _channel.invokeMethod<void>('refreshWeatherWidget');
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Запрос на обновление погоды отправлен')),
      );
    } catch (_) {}
  }

  void _onAddCategory(_WidgetCategory cat) {
    if (cat.variants.length == 1) {
      final v = cat.variants.first;
      _pin(v.pinKey, v.title);
      return;
    }
    Navigator.of(context).push(
      MaterialPageRoute(
        builder: (_) => _WidgetVariantPickerScreen(
          settings: widget.settings,
          category: cat,
          onPin: _pin,
        ),
      ),
    );
  }

  void _updateTs(ThemeSettings Function(ThemeSettings ts) fn) {
    widget.onUpdateTheme(fn(widget.settings.themeSettings));
  }

  @override
  Widget build(BuildContext context) {
    final p = activePalette(
      widget.settings,
      platformBrightness: MediaQuery.platformBrightnessOf(context),
    );
    final ts = widget.settings.themeSettings;

    final body = switch (_tab) {
      0 => _buildMainCatalog(p),
      1 => _buildSettingsTab(p),
      _ => _buildHotbarTab(p, ts),
    };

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
            switch (_tab) {
              0 => 'ВИДЖЕТЫ',
              1 => 'НАСТРОЙКИ ВИДЖЕТОВ',
              _ => 'ХОТБАР',
            },
            style: TextStyle(
              fontSize: 15,
              fontWeight: FontWeight.w800,
              letterSpacing: 1.8,
              color: p.onBg,
            ),
          ),
          actions: [
            if (_tab == 1)
              IconButton(
                onPressed: _loadNativeState,
                icon: Icon(Icons.refresh_rounded, color: p.accent),
                tooltip: 'Обновить список папок',
              ),
          ],
        ),
        body: body,
        bottomNavigationBar: FloatingNavBar(
          palette: p,
          style: ts.navStyle,
          blurSigma: ts.navBlur,
          opacity: ts.navOpacity,
          rimOpacity: ts.navRimOpacity,
          showLabels: ts.navShowLabels,
          scrollable: false,
          selectedIndex: _tab,
          onSelected: (i) {
            if (i == 3) {
              Navigator.of(context).push(
                MaterialPageRoute(
                  builder: (_) => ModsScreen(
                    settings: widget.settings,
                    onUpdateTheme: widget.onUpdateTheme,
                  ),
                ),
              );
              return;
            }
            setState(() => _tab = i);
            if (i == 1) _loadNativeState();
          },
          items: const [
            FloatingNavItem(
              icon: Icons.home_outlined,
              activeIcon: Icons.home_rounded,
              label: 'Главная',
              activeColor: Color(0xFF3B82F6),
            ),
            FloatingNavItem(
              icon: Icons.tune_rounded,
              activeIcon: Icons.tune_rounded,
              label: 'Настройки',
              activeColor: Color(0xFFF59E0B),
            ),
            FloatingNavItem(
              icon: Icons.blur_on_rounded,
              activeIcon: Icons.blur_on_rounded,
              label: 'Хотбар',
              activeColor: Color(0xFF22C55E),
            ),
            FloatingNavItem(
              icon: Icons.extension_outlined,
              activeIcon: Icons.extension_rounded,
              label: 'Моды',
              activeColor: Color(0xFFA855F7),
            ),
          ],
        ),
      ),
    );
  }

  // Sketch #1: Stacked category cards + purple circular add button
  Widget _buildMainCatalog(ThemePalette p) {
    return ListView.separated(
      padding: const EdgeInsets.fromLTRB(16, 8, 16, 20),
      itemCount: _kCategories.length,
      separatorBuilder: (_, __) => const SizedBox(height: 12),
      itemBuilder: (context, idx) {
        final cat = _kCategories[idx];
        final multi = cat.variants.length > 1;
        return Container(
          padding: const EdgeInsets.symmetric(horizontal: 18, vertical: 16),
          decoration: BoxDecoration(
            color: p.surfaceSolid.withValues(alpha: 0.94),
            borderRadius: BorderRadius.circular(24),
            border: Border.all(
              color: Colors.white.withValues(alpha: 0.08),
              width: 1,
            ),
          ),
          child: Row(
            children: [
              Container(
                width: 46,
                height: 46,
                decoration: BoxDecoration(
                  color: p.accent.withValues(alpha: 0.14),
                  borderRadius: BorderRadius.circular(14),
                ),
                child: Icon(cat.icon, color: p.accent, size: 24),
              ),
              const SizedBox(width: 14),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      cat.title,
                      style: TextStyle(
                        fontSize: 15,
                        fontWeight: FontWeight.w800,
                        letterSpacing: 0.6,
                        color: p.onBg,
                      ),
                    ),
                    const SizedBox(height: 4),
                    Text(
                      cat.sizesSummary,
                      style: TextStyle(
                        fontSize: 12,
                        color: p.muted,
                      ),
                    ),
                  ],
                ),
              ),
              const SizedBox(width: 10),
              // Purple circle Add button (Sketch #1)
              Material(
                color: const Color(0xFFA855F7).withValues(alpha: 0.2),
                shape: const CircleBorder(
                  side: BorderSide(color: Color(0xFFA855F7), width: 2.2),
                ),
                child: InkWell(
                  customBorder: const CircleBorder(),
                  onTap: () => _onAddCategory(cat),
                  child: SizedBox(
                    width: 44,
                    height: 44,
                    child: Icon(
                      multi ? Icons.arrow_forward_rounded : Icons.add_rounded,
                      color: const Color(0xFFD8B4FE),
                      size: 22,
                    ),
                  ),
                ),
              ),
            ],
          ),
        );
      },
    );
  }

  // Scrollable pill selector covering ALL widgets & multi-folders
  Widget _buildSettingsTab(ThemePalette p) {
    final targets = <(String, String, IconData)>[
      ('extra', 'Стиль (все)', Icons.palette_rounded),
      ('school', 'Школа', Icons.school_rounded),
      ('music', 'Музыка', Icons.music_note_rounded),
      ('folder', 'Папки', Icons.folder_rounded),
      ('temp', 'Темп 2×2', Icons.thermostat_rounded),
      ('system', 'Система 4×2', Icons.memory_rounded),
      ('stack', 'Стек', Icons.layers_rounded),
      ('speedtest', 'Speedtest', Icons.speed_rounded),
      ('weather', 'Погода', Icons.air_rounded),
      ('progress', 'Прогресс', Icons.donut_large_rounded),
      ('sun_moon', 'Солнце', Icons.wb_twilight_rounded),
      ('battery', 'Батарея', Icons.battery_charging_full_rounded),
      ('media', 'Галерея', Icons.photo_rounded),
      ('ai_pill', 'ИИ-чат', Icons.auto_awesome_rounded),
      ('dice', 'Кубик', Icons.casino_rounded),
      ('sleep', 'Таймер сна', Icons.bedtime_rounded),
    ];

    return ListView(
      padding: const EdgeInsets.fromLTRB(16, 6, 16, 24),
      children: [
        Text(
          'Выбери виджет для детальной настройки',
          style: TextStyle(fontSize: 13, color: p.muted),
        ),
        const SizedBox(height: 10),
        SizedBox(
          height: 64,
          child: ListView.separated(
            scrollDirection: Axis.horizontal,
            itemCount: targets.length,
            separatorBuilder: (_, __) => const SizedBox(width: 8),
            itemBuilder: (_, idx) {
              final t = targets[idx];
              final active = _selectedSettingsTarget == t.$1;
              return InkWell(
                borderRadius: BorderRadius.circular(18),
                onTap: () => setState(() => _selectedSettingsTarget = t.$1),
                child: AnimatedContainer(
                  duration: const Duration(milliseconds: 180),
                  padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 8),
                  decoration: BoxDecoration(
                    color: active
                        ? p.accent.withValues(alpha: 0.22)
                        : p.surfaceSolid.withValues(alpha: 0.94),
                    borderRadius: BorderRadius.circular(18),
                    border: Border.all(
                      color: active ? p.accent : Colors.white.withValues(alpha: 0.09),
                      width: active ? 1.5 : 1,
                    ),
                  ),
                  child: Column(
                    mainAxisAlignment: MainAxisAlignment.center,
                    children: [
                      Icon(t.$3, size: 19, color: active ? p.accent : p.muted),
                      const SizedBox(height: 3),
                      Text(
                        t.$2,
                        style: TextStyle(
                          fontSize: 11.5,
                          fontWeight: active ? FontWeight.w800 : FontWeight.w500,
                          color: active ? p.onBg : p.muted,
                        ),
                      ),
                    ],
                  ),
                ),
              );
            },
          ),
        ),
        const SizedBox(height: 14),
        AnimatedSwitcher(
          duration: const Duration(milliseconds: 220),
          child: Container(
            key: ValueKey(_selectedSettingsTarget),
            padding: const EdgeInsets.all(18),
            decoration: BoxDecoration(
              color: p.surfaceSolid.withValues(alpha: 0.94),
              borderRadius: BorderRadius.circular(24),
              border: Border.all(color: Colors.white.withValues(alpha: 0.09)),
            ),
            child: switch (_selectedSettingsTarget) {
              'folder' => _folderSettingsCard(p),
              'extra' => _extraSettingsCard(p),
              'temp' => _tempSettingsCard(p),
              'system' => _systemSettingsCard(p),
              'stack' => _stackSettingsCard(p),
              'speedtest' => _speedtestSettingsCard(p),
              'weather' => _weatherSettingsCard(p),
              'progress' => _progressSettingsCard(p),
              'sun_moon' => _sunMoonSettingsCard(p),
              'battery' => _batterySettingsCard(p),
              'dice' => _diceSettingsCard(p),
              'sleep' => _sleepSettingsCard(p),
              'ai_pill' => _aiPillSettingsCard(p),
              'media' => _mediaSettingsCard(p),
              'music' => _musicSettingsCard(p),
              _ => _schoolSettingsCard(p),
            },
          ),
        ),
      ],
    );
  }

  Widget _folderSettingsCard(ThemePalette p) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text(
          'Независимые папки',
          style: TextStyle(fontSize: 16, fontWeight: FontWeight.w800, color: p.onBg),
        ),
        const SizedBox(height: 6),
        Text(
          'Каждая добавленная папка хранится отдельно (по своему ID) и не копирует первую.',
          style: TextStyle(fontSize: 12.5, color: p.muted),
        ),
        const SizedBox(height: 14),
        if (_loadingFolders)
          const Center(child: Padding(padding: EdgeInsets.all(16), child: CircularProgressIndicator()))
        else if (_folders.isEmpty)
          Container(
            width: double.infinity,
            padding: const EdgeInsets.all(16),
            decoration: BoxDecoration(
              color: Colors.white.withValues(alpha: 0.04),
              borderRadius: BorderRadius.circular(16),
            ),
            child: Text(
              'Пока на рабочем столе нет ни одной папки.\nПерейди во вкладку «Главная» → «ПАПКА» → нажми фиолетовую кнопку.',
              style: TextStyle(fontSize: 12.5, color: p.muted),
            ),
          )
        else
          ...List.generate(_folders.length, (i) {
            final f = _folders[i];
            final id = (f['id'] as num?)?.toInt() ?? 0;
            final kind = (f['kind'] as String?) ?? '3×3';
            final title = (f['title'] as String?) ?? '';
            final count = (f['count'] as num?)?.toInt() ?? 0;
            final isContainer = (f['isContainer'] as bool?) ?? false;
            return Padding(
              padding: EdgeInsets.only(bottom: 8, left: isContainer ? 0 : 12),
              child: Container(
                padding: const EdgeInsets.all(13),
                decoration: BoxDecoration(
                  color: isContainer
                      ? p.accent.withValues(alpha: 0.12)
                      : Colors.white.withValues(alpha: 0.045),
                  borderRadius: BorderRadius.circular(16),
                  border: Border.all(
                    color: isContainer
                        ? p.accent.withValues(alpha: 0.45)
                        : Colors.white.withValues(alpha: 0.08),
                  ),
                ),
                child: Row(
                  children: [
                    Icon(
                      isContainer ? Icons.dashboard_rounded : Icons.folder_open_rounded,
                      color: p.accent,
                      size: 21,
                    ),
                    const SizedBox(width: 12),
                    Expanded(
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Text(
                            title.isNotEmpty ? title : 'Папка #${i + 1} ($kind)',
                            style: TextStyle(
                              fontSize: 13.5,
                              fontWeight: isContainer ? FontWeight.w800 : FontWeight.w700,
                              color: p.onBg,
                            ),
                          ),
                          const SizedBox(height: 2),
                          Text(
                            isContainer
                                ? 'Весь виджет ($kind) · общий фон, контур, углы'
                                : 'Ячейка $kind · приложений: $count',
                            style: TextStyle(fontSize: 11.5, color: p.muted),
                          ),
                        ],
                      ),
                    ),
                    FilledButton(
                      onPressed: () => _openFolderConfig(id, isContainer: isContainer),
                      style: FilledButton.styleFrom(
                        backgroundColor: isContainer ? p.accent : p.surfaceSolid,
                        foregroundColor: isContainer ? p.accentFg : p.onBg,
                        padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 8),
                      ),
                      child: Text(isContainer ? 'Виджет' : 'Ячейка'),
                    ),
                  ],
                ),
              ),
            );
          }),
        const SizedBox(height: 12),
        Wrap(
          spacing: 8,
          runSpacing: 8,
          children: [
            OutlinedButton.icon(
              onPressed: () => _pin('splitFolder2x1', 'ДВОЙНАЯ ПАПКА 2×1'),
              icon: const Icon(Icons.view_column_rounded, size: 16),
              label: const Text('Мульти 2×1'),
            ),
            OutlinedButton.icon(
              onPressed: () => _pin('splitFolder4x1', 'МУЛЬТИ-ПАПКА 4×1'),
              icon: const Icon(Icons.view_week_rounded, size: 16),
              label: const Text('Мульти 4×1'),
            ),
            OutlinedButton.icon(
              onPressed: () => _pin('splitFolder2x2', 'МУЛЬТИ-ПАПКА 2×2'),
              icon: const Icon(Icons.dashboard_rounded, size: 16),
              label: const Text('Мульти 2×2'),
            ),
            OutlinedButton.icon(
              onPressed: () => _pin('splitFolder4x2', 'МУЛЬТИ-ПАПКА 4×2'),
              icon: const Icon(Icons.grid_view_rounded, size: 16),
              label: const Text('Мульти 4×2'),
            ),
            OutlinedButton.icon(
              onPressed: () => _pin('folder3x3', 'ПАПКА 3×3'),
              icon: const Icon(Icons.add_rounded, size: 16),
              label: const Text('Папка 3×3'),
            ),
            OutlinedButton.icon(
              onPressed: () => _pin('folder2x2', 'ПАПКА 2×2'),
              icon: const Icon(Icons.add_rounded, size: 16),
              label: const Text('Папка 2×2'),
            ),
          ],
        ),
      ],
    );
  }

  Widget _extraSettingsCard(ThemePalette p) {
    const bgSwatches = [0xFF202126, 0xFF0F1014, 0xFF1E293B, 0xFF2E1065, 0xFF064E3B];
    const accentSwatches = [0xFF3B82F6, 0xFFA855F7, 0xFF22C55E, 0xFFF59E0B, 0xFFEF4444, 0xFFFFFFFF];
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text(
          'Цвета и стиль (Температура, Система, Часы, Календарь)',
          style: TextStyle(fontSize: 15, fontWeight: FontWeight.w800, color: p.onBg),
        ),
        const SizedBox(height: 14),
        // Live mini preview
        Container(
          width: double.infinity,
          padding: const EdgeInsets.all(16),
          decoration: BoxDecoration(
            color: Color(_extraBg).withValues(alpha: _extraAlpha / 100.0),
            borderRadius: BorderRadius.circular(_extraCorner.toDouble()),
            border: Border.all(color: Colors.white.withValues(alpha: _extraBorderAlpha / 100.0), width: 1.0),
            gradient: _extraFrosted
                ? LinearGradient(
                    begin: Alignment.topLeft,
                    end: Alignment.bottomRight,
                    colors: [
                      Colors.white.withValues(alpha: 0.16),
                      Color(_extraBg).withValues(alpha: _extraAlpha / 100.0),
                      Colors.white.withValues(alpha: 0.08),
                    ],
                  )
                : null,
            image: findWidgetBgStyle(_extraBgStyle) != null
                ? DecorationImage(
                    image: AssetImage(findWidgetBgStyle(_extraBgStyle)!.assetPath),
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
                  Text(
                    'ДЕКАБРЬ',
                    style: TextStyle(
                      fontSize: 11,
                      fontWeight: FontWeight.w800,
                      color: Color(_extraAccent),
                    ),
                  ),
                  Text(
                    '24',
                    style: TextStyle(
                      fontSize: 28,
                      fontWeight: FontWeight.w900,
                      color: Color(_extraText),
                    ),
                  ),
                ],
              ),
              Text(
                '34°C · CPU',
                style: TextStyle(
                  fontSize: 16,
                  fontWeight: FontWeight.w800,
                  color: Color(_extraAccent),
                ),
              ),
            ],
          ),
        ),
        const SizedBox(height: 16),
        Text('Готовый фон (25 стилей)', style: TextStyle(fontSize: 12.5, fontWeight: FontWeight.w700, color: p.muted)),
        const SizedBox(height: 8),
        SizedBox(
          height: 80,
          child: ListView.separated(
            scrollDirection: Axis.horizontal,
            itemCount: kWidgetBgStyles.length + 1,
            separatorBuilder: (_, __) => const SizedBox(width: 8),
            itemBuilder: (_, idx) {
              final isNone = idx == 0;
              final st = isNone ? null : kWidgetBgStyles[idx - 1];
              final key = isNone ? 'none' : st!.key;
              final active = _extraBgStyle == key;
              return GestureDetector(
                onTap: () => setState(() => _extraBgStyle = key),
                child: Container(
                  width: 96,
                  decoration: BoxDecoration(
                    borderRadius: BorderRadius.circular(14),
                    border: Border.all(color: active ? Colors.white : Colors.white24, width: active ? 2.2 : 1),
                    color: const Color(0xFF1E222B),
                    image: isNone ? null : DecorationImage(image: AssetImage(st!.assetPath), fit: BoxFit.cover),
                  ),
                  alignment: Alignment.bottomCenter,
                  child: Container(
                    width: double.infinity,
                    padding: const EdgeInsets.symmetric(horizontal: 5, vertical: 4),
                    decoration: BoxDecoration(
                      color: Colors.black.withValues(alpha: 0.58),
                      borderRadius: const BorderRadius.vertical(bottom: Radius.circular(12)),
                    ),
                    child: Text(
                      isNone ? 'Цвет' : st!.label,
                      maxLines: 2,
                      overflow: TextOverflow.ellipsis,
                      textAlign: TextAlign.center,
                      style: const TextStyle(color: Colors.white, fontSize: 10, height: 1.15, fontWeight: FontWeight.w700),
                    ),
                  ),
                ),
              );
            },
          ),
        ),
        const SizedBox(height: 12),
        Text('Однотонные (12 цветов)', style: TextStyle(fontSize: 12.5, fontWeight: FontWeight.w700, color: p.muted)),
        const SizedBox(height: 8),
        SizedBox(
          height: 64,
          child: ListView.separated(
            scrollDirection: Axis.horizontal,
            itemCount: kWidgetSolidBgStyles.length,
            separatorBuilder: (_, __) => const SizedBox(width: 8),
            itemBuilder: (_, idx) {
              final st = kWidgetSolidBgStyles[idx];
              final active = _extraBgStyle == st.key;
              return GestureDetector(
                onTap: () => setState(() => _extraBgStyle = st.key),
                child: Container(
                  width: 86,
                  decoration: BoxDecoration(
                    borderRadius: BorderRadius.circular(14),
                    border: Border.all(color: active ? p.accent : Colors.white24, width: active ? 2.4 : 1),
                    color: Color(st.solidColorHex!),
                  ),
                  alignment: Alignment.bottomCenter,
                  child: Container(
                    width: double.infinity,
                    padding: const EdgeInsets.symmetric(horizontal: 4, vertical: 3),
                    decoration: BoxDecoration(
                      color: Colors.black.withValues(alpha: 0.42),
                      borderRadius: const BorderRadius.vertical(bottom: Radius.circular(12)),
                    ),
                    child: Text(
                      st.label,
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
        ),
        const SizedBox(height: 14),
        Text('Цвет акцента', style: TextStyle(fontSize: 12.5, fontWeight: FontWeight.w700, color: p.muted)),
        const SizedBox(height: 8),
        Wrap(
          spacing: 10,
          children: accentSwatches.map((c) {
            final sel = _extraAccent == c;
            return GestureDetector(
              onTap: () => setState(() => _extraAccent = c),
              child: Container(
                width: 32,
                height: 32,
                decoration: BoxDecoration(
                  color: Color(c),
                  shape: BoxShape.circle,
                  border: Border.all(
                    color: sel ? Colors.white : Colors.white24,
                    width: sel ? 2.5 : 1,
                  ),
                ),
              ),
            );
          }).toList(),
        ),
        const SizedBox(height: 14),
        Text('Цвет текста', style: TextStyle(fontSize: 12.5, fontWeight: FontWeight.w700, color: p.muted)),
        const SizedBox(height: 8),
        Wrap(
          spacing: 10,
          children: [0xFFFFFFFF, 0xFF93C5FD, 0xFFD8B4FE, 0xFF86EFAC, 0xFFFDE68A].map((c) {
            final sel = _extraText == c;
            return GestureDetector(
              onTap: () => setState(() => _extraText = c),
              child: Container(
                width: 32,
                height: 32,
                decoration: BoxDecoration(
                  color: Color(c),
                  shape: BoxShape.circle,
                  border: Border.all(
                    color: sel ? p.accent : Colors.white24,
                    width: sel ? 2.5 : 1,
                  ),
                ),
              ),
            );
          }).toList(),
        ),
        const SizedBox(height: 14),
        Text('Фон карточки', style: TextStyle(fontSize: 12.5, fontWeight: FontWeight.w700, color: p.muted)),
        const SizedBox(height: 8),
        Wrap(
          spacing: 10,
          children: bgSwatches.map((c) {
            final sel = _extraBg == c;
            return GestureDetector(
              onTap: () => setState(() => _extraBg = c),
              child: Container(
                width: 32,
                height: 32,
                decoration: BoxDecoration(
                  color: Color(c),
                  shape: BoxShape.circle,
                  border: Border.all(
                    color: sel ? Colors.white : Colors.white24,
                    width: sel ? 2.5 : 1,
                  ),
                ),
              ),
            );
          }).toList(),
        ),
        const SizedBox(height: 14),
        Text('Прозрачность фона: $_extraAlpha%', style: TextStyle(fontSize: 12.5, color: p.onBg)),
        Slider(
          value: _extraAlpha.toDouble(),
          min: 0,
          max: 100,
          onChanged: (v) => setState(() => _extraAlpha = v.round()),
        ),
        Text('Прозрачность контура: $_extraBorderAlpha%', style: TextStyle(fontSize: 12.5, color: p.onBg)),
        Slider(
          value: _extraBorderAlpha.toDouble(),
          min: 0,
          max: 100,
          onChanged: (v) => setState(() => _extraBorderAlpha = v.round()),
        ),
        Text('Скругление: ${_extraCorner.clamp(0, 26)} dp', style: TextStyle(fontSize: 12.5, color: p.onBg)),
        Slider(
          value: _extraCorner.clamp(0, 26).toDouble(),
          min: 0,
          max: 26,
          onChanged: (v) => setState(() => _extraCorner = v.round()),
        ),
        Text('Масштаб текста (размер): $_extraTextScale%', style: TextStyle(fontSize: 12.5, color: p.onBg)),
        Slider(
          value: _extraTextScale.clamp(75, 140).toDouble(),
          min: 75,
          max: 140,
          divisions: 13,
          onChanged: (v) => setState(() => _extraTextScale = v.round()),
        ),
        Row(
          children: [
            Expanded(
              child: OutlinedButton.icon(
                onPressed: () async {
                  final picked = await ImagePicker().pickImage(source: ImageSource.gallery, maxWidth: 1280, imageQuality: 90);
                  if (picked != null && mounted) {
                    setState(() => _extraCustomPhoto = picked.path);
                    await _saveExtraPrefs();
                  }
                },
                icon: const Icon(Icons.photo_library_outlined, size: 18),
                label: Text(_extraCustomPhoto.isEmpty ? 'Своё фото на фон' : 'Сменить фото'),
              ),
            ),
            if (_extraCustomPhoto.isNotEmpty) ...[
              const SizedBox(width: 8),
              IconButton(
                tooltip: 'Убрать фото',
                onPressed: () async {
                  setState(() => _extraCustomPhoto = '');
                  await _saveExtraPrefs();
                },
                icon: Icon(Icons.close_rounded, color: p.muted),
              ),
            ],
          ],
        ),
        const SizedBox(height: 6),
        SwitchListTile(
          contentPadding: EdgeInsets.zero,
          title: Text('Жидкое стекло (двойной 1 px блик)', style: TextStyle(color: p.onBg, fontSize: 13.5, fontWeight: FontWeight.w700)),
          subtitle: Text('Мягкая матовая текстура и двойная грань стекла без живого блюра', style: TextStyle(color: p.muted, fontSize: 11.5)),
          value: _extraFrosted,
          onChanged: (v) => setState(() => _extraFrosted = v),
        ),
        SwitchListTile(
          contentPadding: EdgeInsets.zero,
          title: Text('Edge Light (светящаяся кромка)', style: TextStyle(color: p.onBg, fontSize: 13.5, fontWeight: FontWeight.w700)),
          subtitle: Text('Адаптивная акцентная обводка по краям виджета', style: TextStyle(color: p.muted, fontSize: 11.5)),
          value: _extraEdgeLight,
          onChanged: (v) => setState(() => _extraEdgeLight = v),
        ),
        SwitchListTile(
          contentPadding: EdgeInsets.zero,
          title: Text('Сплошные панели', style: TextStyle(color: p.onBg, fontSize: 13.5, fontWeight: FontWeight.w700)),
          subtitle: Text('Строгий однотонный фон без стекла и картинок', style: TextStyle(color: p.muted, fontSize: 11.5)),
          value: _extraSolidPanels,
          onChanged: (v) => setState(() => _extraSolidPanels = v),
        ),
        const SizedBox(height: 8),
        SizedBox(
          width: double.infinity,
          child: FilledButton.icon(
            onPressed: _saveExtraPrefs,
            style: FilledButton.styleFrom(backgroundColor: p.accent),
            icon: const Icon(Icons.check_rounded),
            label: const Text('Применить ко всем экстра-виджетам'),
          ),
        ),
      ],
    );
  }

  Widget _weatherSettingsCard(ThemePalette p) {
    const cities = <(String, double, double)>[
      ('Бишкек', 42.8746, 74.5698),
      ('Ош', 40.5140, 72.8161),
      ('Алматы', 43.2220, 76.8512),
      ('Ташкент', 41.2995, 69.2401),
      ('Москва', 55.7558, 37.6173),
      ('Санкт-Петербург', 59.9343, 30.3351),
    ];
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text('Погода и AQI 2×2', style: TextStyle(fontSize: 16, fontWeight: FontWeight.w800, color: p.onBg)),
        const SizedBox(height: 6),
        Text(
          'Данные Open-Meteo без ключа. Выбранный город также используется для расчёта рассвета и заката.',
          style: TextStyle(fontSize: 12.5, color: p.muted),
        ),
        const SizedBox(height: 14),
        Wrap(
          spacing: 8,
          runSpacing: 8,
          children: cities.map((c) {
            final sel = _weatherCity == c.$1;
            return ChoiceChip(
              label: Text(c.$1),
              selected: sel,
              selectedColor: p.accent.withValues(alpha: 0.25),
              onSelected: (_) => setState(() {
                _weatherCity = c.$1;
                _weatherLat = c.$2;
                _weatherLon = c.$3;
              }),
            );
          }).toList(),
        ),
        const SizedBox(height: 16),
        Row(
          children: [
            Expanded(
              child: FilledButton.icon(
                onPressed: () => _saveCustomPrefs(msg: 'Город обновлён: $_weatherCity'),
                style: FilledButton.styleFrom(backgroundColor: p.accent),
                icon: const Icon(Icons.check_rounded, size: 18),
                label: const Text('Сохранить'),
              ),
            ),
            const SizedBox(width: 10),
            Expanded(
              child: OutlinedButton.icon(
                onPressed: _refreshWeatherNow,
                icon: const Icon(Icons.refresh_rounded, size: 18),
                label: const Text('Обновить'),
              ),
            ),
          ],
        ),
        const SizedBox(height: 8),
        SizedBox(
          width: double.infinity,
          child: TextButton.icon(
            onPressed: () => _pin('weatherAqi2x2', 'ПОГОДА И AQI 2×2'),
            icon: const Icon(Icons.add_rounded, size: 18),
            label: const Text('Добавить на рабочий стол'),
          ),
        ),
        _perWidgetSlidersSection(p, 'weather'),
      ],
    );
  }

  Future<void> _saveSpeedtestInterval(int minutes) async {
    setState(() => _speedtestInterval = minutes);
    try {
      await _channel.invokeMethod<void>('saveSpeedtestPrefs', {'intervalMinutes': minutes});
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text(
            minutes == 0
                ? 'Speedtest: запуск только вручную по тапу'
                : 'Speedtest: автозапуск каждые $minutes мин',
          ),
        ),
      );
    } catch (_) {}
  }

  Future<void> _runSpeedtestNow() async {
    try {
      await _channel.invokeMethod<void>('runSpeedtestNow');
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Замер скорости запущен — смотри виджет Speedtest')),
      );
    } catch (_) {}
  }

  Widget _tempSettingsCard(ThemePalette p) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text('Температура 2×2', style: TextStyle(fontSize: 16, fontWeight: FontWeight.w800, color: p.onBg)),
        const SizedBox(height: 6),
        Text(
          'Реальная температура батареи и датчиков CPU. Ниже можно выбрать свой фон, обои, рамку и масштаб текста именно для этого виджета.',
          style: TextStyle(fontSize: 12.5, color: p.muted),
        ),
        const SizedBox(height: 10),
        SizedBox(
          width: double.infinity,
          child: FilledButton.icon(
            onPressed: () => _pin('temp2x2', 'ТЕМПЕРАТУРА 2×2'),
            style: FilledButton.styleFrom(backgroundColor: p.accent),
            icon: const Icon(Icons.add_rounded, size: 18),
            label: const Text('Добавить на рабочий стол'),
          ),
        ),
        _perWidgetSlidersSection(p, 'temp'),
      ],
    );
  }

  Widget _systemSettingsCard(ThemePalette p) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text('Температура и система 4×2 (2×4)', style: TextStyle(fontSize: 16, fontWeight: FontWeight.w800, color: p.onBg)),
        const SizedBox(height: 6),
        Text(
          'Заряд, температура батареи и CPU, а также занятая ОЗУ. Включи «Свой стиль» ниже для отдельных обоев, прозрачности и размера текста.',
          style: TextStyle(fontSize: 12.5, color: p.muted),
        ),
        const SizedBox(height: 10),
        SizedBox(
          width: double.infinity,
          child: FilledButton.icon(
            onPressed: () => _pin('system4x2', 'СИСТЕМА 4×2'),
            style: FilledButton.styleFrom(backgroundColor: p.accent),
            icon: const Icon(Icons.add_rounded, size: 18),
            label: const Text('Добавить на рабочий стол'),
          ),
        ),
        _perWidgetSlidersSection(p, 'system'),
      ],
    );
  }

  Future<void> _saveStackPrefs() async {
    try {
      await _channel.invokeMethod<void>('saveStackWidgetPrefs', {
        'cards': _stackCards,
        'switchMode': _stackSwitchMode,
        'hideControls': _stackHideControls,
        'looping': _stackLooping,
        'transition': _stackTransition,
      });
    } catch (_) {}
  }

  Future<void> _refreshStackInstances() async {
    try {
      final rawInst = await _channel.invokeListMethod<dynamic>('getStackInstances');
      if (rawInst != null && mounted) {
        setState(() {
          _stackInstances = rawInst
              .whereType<Map>()
              .map((m) => Map<String, dynamic>.from(m))
              .toList();
        });
      }
    } catch (_) {}
  }

  Future<void> _openStackConfig(int widgetId) async {
    try {
      await _channel.invokeMethod<void>('openStackConfig', {'widgetId': widgetId});
      Future.delayed(const Duration(seconds: 1), _refreshStackInstances);
    } catch (_) {}
  }

  Widget _stackSettingsCard(ThemePalette p) {
    final ordered = <Map<String, String>>[];
    for (final id in _stackCards) {
      final found = _stackAvailable.where((m) => m['id'] == id).toList();
      if (found.isNotEmpty) ordered.add(found.first);
    }
    for (final m in _stackAvailable) {
      if (!_stackCards.contains(m['id'])) ordered.add(m);
    }

    const modes = <(String, String)>[
      ('arrows', 'Стрелки'),
      ('dots', 'Точки'),
      ('edge', 'Края'),
    ];
    const transitions = <(String, String)>[
      ('slide_fade', 'Slide + Fade'),
      ('fade', 'Fade'),
      ('slide', 'Slide'),
      ('instant', 'Мгновенно'),
    ];

    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Row(
          children: [
            Expanded(
              child: Text(
                'Установленные стеки',
                style: TextStyle(fontSize: 16, fontWeight: FontWeight.w800, color: p.onBg),
              ),
            ),
            IconButton(
              tooltip: 'Обновить список',
              onPressed: _refreshStackInstances,
              icon: Icon(Icons.refresh_rounded, color: p.accent, size: 20),
            ),
          ],
        ),
        Text(
          'Каждый стек на рабочем столе настраивается отдельно — как папки: свои виджеты, порядок, фон, анимация и размер текста.',
          style: TextStyle(fontSize: 12.5, color: p.muted),
        ),
        const SizedBox(height: 10),
        if (_stackInstances.isEmpty)
          Container(
            width: double.infinity,
            padding: const EdgeInsets.all(14),
            decoration: BoxDecoration(
              color: Colors.white.withValues(alpha: 0.05),
              borderRadius: BorderRadius.circular(14),
              border: Border.all(color: Colors.white.withValues(alpha: 0.12)),
            ),
            child: Text(
              'Пока нет добавленных стеков. Добавь стек 4×2, 4×1 или 2×2 на рабочий стол — настройки откроются сразу.',
              style: TextStyle(fontSize: 12.5, color: p.muted),
            ),
          )
        else
          ..._stackInstances.map((inst) {
            final wid = (inst['id'] as num?)?.toInt() ?? 0;
            final size = (inst['size'] as String?) ?? '4×2';
            final rawTitle = (inst['title'] as String?)?.trim() ?? '';
            final title = rawTitle.isNotEmpty ? rawTitle : 'Стек $size (#$wid)';
            final count = (inst['cardsCount'] as num?)?.toInt() ?? 0;
            final custom = inst['useCustomStyle'] == true;
            return Container(
              margin: const EdgeInsets.only(bottom: 8),
              padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 10),
              decoration: BoxDecoration(
                color: const Color(0xFF131B2E),
                borderRadius: BorderRadius.circular(14),
                border: Border.all(color: custom ? p.accent.withValues(alpha: 0.6) : const Color(0xFF24324D)),
              ),
              child: Row(
                children: [
                  Container(
                    padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 4),
                    decoration: BoxDecoration(
                      color: p.accent.withValues(alpha: 0.18),
                      borderRadius: BorderRadius.circular(8),
                    ),
                    child: Text(size, style: TextStyle(fontSize: 11.5, fontWeight: FontWeight.w800, color: p.accent)),
                  ),
                  const SizedBox(width: 10),
                  Expanded(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text(title, style: TextStyle(fontSize: 13.5, fontWeight: FontWeight.w700, color: p.onBg)),
                        Text(
                          '$count карточ. · ${custom ? "свой стиль" : "общий шаблон"}',
                          style: TextStyle(fontSize: 11.5, color: p.muted),
                        ),
                      ],
                    ),
                  ),
                  FilledButton.tonal(
                    onPressed: () => _openStackConfig(wid),
                    style: FilledButton.styleFrom(
                      padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 6),
                      minimumSize: Size.zero,
                    ),
                    child: const Text('Настроить', style: TextStyle(fontSize: 12)),
                  ),
                ],
              ),
            );
          }),
        const SizedBox(height: 16),
        Text('Шаблон для новых стеков', style: TextStyle(fontSize: 15, fontWeight: FontWeight.w800, color: p.onBg)),
        const SizedBox(height: 4),
        Text(
          'Эти настройки применяются к новым стекам до индивидуальной настройки. Перетащи карточки для изменения порядка.',
          style: TextStyle(fontSize: 12, color: p.muted),
        ),
        const SizedBox(height: 12),
        SizedBox(
          height: 290,
          child: ReorderableListView.builder(
            itemCount: ordered.length,
            onReorder: (oldIndex, newIndex) {
              setState(() {
                if (newIndex > oldIndex) newIndex -= 1;
                final item = ordered.removeAt(oldIndex);
                ordered.insert(newIndex, item);
                final enabledSet = _stackCards.toSet();
                _stackAvailable = List<Map<String, String>>.from(ordered);
                _stackCards = ordered
                    .map((m) => m['id']!)
                    .where((id) => enabledSet.contains(id))
                    .toList();
                if (_stackCards.isEmpty) _stackCards = ['clock'];
              });
              _saveStackPrefs();
            },
            itemBuilder: (_, idx) {
              final m = ordered[idx];
              final id = m['id']!;
              final checked = _stackCards.contains(id);
              return Container(
                key: ValueKey('stack_item_$id'),
                margin: const EdgeInsets.only(bottom: 6),
                decoration: BoxDecoration(
                  color: Colors.white.withValues(alpha: checked ? 0.08 : 0.03),
                  borderRadius: BorderRadius.circular(14),
                  border: Border.all(
                    color: checked ? p.accent.withValues(alpha: 0.45) : Colors.white.withValues(alpha: 0.07),
                  ),
                ),
                child: ListTile(
                  dense: true,
                  contentPadding: const EdgeInsets.symmetric(horizontal: 10),
                  leading: Checkbox(
                    value: checked,
                    onChanged: (v) {
                      setState(() {
                        if (v == true) {
                          if (!_stackCards.contains(id)) _stackCards.add(id);
                        } else {
                          if (_stackCards.length > 1) _stackCards.remove(id);
                        }
                      });
                      _saveStackPrefs();
                    },
                  ),
                  title: Text(m['title'] ?? id, style: TextStyle(color: p.onBg, fontSize: 13, fontWeight: FontWeight.w700)),
                  subtitle: Text(m['subtitle'] ?? '', style: TextStyle(color: p.muted, fontSize: 11)),
                  trailing: Icon(Icons.drag_handle_rounded, color: p.muted, size: 20),
                ),
              );
            },
          ),
        ),
        const SizedBox(height: 10),
        Text('Режим переключения', style: TextStyle(fontSize: 12.5, fontWeight: FontWeight.w700, color: p.muted)),
        const SizedBox(height: 6),
        Wrap(
          spacing: 8,
          children: modes.map((md) {
            final sel = _stackSwitchMode == md.$1;
            return ChoiceChip(
              label: Text(md.$2),
              selected: sel,
              selectedColor: p.accent.withValues(alpha: 0.25),
              onSelected: (_) {
                setState(() => _stackSwitchMode = md.$1);
                _saveStackPrefs();
              },
            );
          }).toList(),
        ),
        const SizedBox(height: 8),
        Text('Анимация перехода', style: TextStyle(fontSize: 12.5, fontWeight: FontWeight.w700, color: p.muted)),
        const SizedBox(height: 6),
        Wrap(
          spacing: 8,
          runSpacing: 6,
          children: transitions.map((tr) {
            final sel = _stackTransition == tr.$1;
            return ChoiceChip(
              label: Text(tr.$2),
              selected: sel,
              selectedColor: p.accent.withValues(alpha: 0.25),
              onSelected: (_) {
                setState(() => _stackTransition = tr.$1);
                _saveStackPrefs();
              },
            );
          }).toList(),
        ),
        const SizedBox(height: 6),
        SwitchListTile(
          contentPadding: EdgeInsets.zero,
          title: Text('Скрыть стрелки и точки', style: TextStyle(color: p.onBg, fontSize: 13.5)),
          subtitle: Text('Минималистичный вид, переключение тапом по краям', style: TextStyle(color: p.muted, fontSize: 11.5)),
          value: _stackHideControls,
          onChanged: (v) {
            setState(() => _stackHideControls = v);
            _saveStackPrefs();
          },
        ),
        SwitchListTile(
          contentPadding: EdgeInsets.zero,
          title: Text('Зацикливание', style: TextStyle(color: p.onBg, fontSize: 13.5)),
          value: _stackLooping,
          onChanged: (v) {
            setState(() => _stackLooping = v);
            _saveStackPrefs();
          },
        ),
        const SizedBox(height: 8),
        Row(
          children: [
            Expanded(
              child: FilledButton.icon(
                onPressed: () => _pin('stack4x2', 'СТЕК 4×2'),
                style: FilledButton.styleFrom(backgroundColor: p.accent),
                icon: const Icon(Icons.add_rounded, size: 16),
                label: const Text('4×2'),
              ),
            ),
            const SizedBox(width: 8),
            Expanded(
              child: OutlinedButton.icon(
                onPressed: () => _pin('stack4x1', 'СТЕК 4×1'),
                icon: const Icon(Icons.add_rounded, size: 16),
                label: const Text('4×1'),
              ),
            ),
            const SizedBox(width: 8),
            Expanded(
              child: OutlinedButton.icon(
                onPressed: () => _pin('stack2x2', 'СТЕК 2×2'),
                icon: const Icon(Icons.add_rounded, size: 16),
                label: const Text('2×2'),
              ),
            ),
          ],
        ),
        _perWidgetSlidersSection(p, 'stack'),
      ],
    );
  }

  Widget _speedtestSettingsCard(ThemePalette p) {
    final options = <(int, String)>[
      (0, 'Только тап'),
      (5, '5 мин'),
      (15, '15 мин'),
      (30, '30 мин'),
      (60, '60 мин'),
    ];
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text('Speedtest (4×2 · 2×2 · 4×1)', style: TextStyle(fontSize: 16, fontWeight: FontWeight.w800, color: p.onBg)),
        const SizedBox(height: 6),
        Text(
          'Показывает Скачать (Mbps), Загрузить (Mbps), Ping и Jitter прямо на рабочем столе в стиле Liquid Glass.',
          style: TextStyle(fontSize: 12.5, color: p.muted),
        ),
        const SizedBox(height: 12),
        Container(
          width: double.infinity,
          padding: const EdgeInsets.all(12),
          decoration: BoxDecoration(
            color: const Color(0xFFF59E0B).withValues(alpha: 0.14),
            borderRadius: BorderRadius.circular(14),
            border: Border.all(color: const Color(0xFFF59E0B).withValues(alpha: 0.45)),
          ),
          child: const Row(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Icon(Icons.warning_amber_rounded, color: Color(0xFFFBBF24), size: 18),
              SizedBox(width: 8),
              Expanded(
                child: Text(
                  'Чем меньше время повторного запуска, тем выше нагрузка на батарею, ОЗУ и расход трафика.',
                  style: TextStyle(color: Color(0xFFFDE68A), fontSize: 12, height: 1.35, fontWeight: FontWeight.w600),
                ),
              ),
            ],
          ),
        ),
        const SizedBox(height: 12),
        Text('Интервал автозапуска', style: TextStyle(fontSize: 12.5, fontWeight: FontWeight.w700, color: p.muted)),
        const SizedBox(height: 8),
        Wrap(
          spacing: 8,
          runSpacing: 8,
          children: options.map((opt) {
            final sel = _speedtestInterval == opt.$1;
            return ChoiceChip(
              label: Text(opt.$2),
              selected: sel,
              selectedColor: p.accent.withValues(alpha: 0.25),
              onSelected: (_) => _saveSpeedtestInterval(opt.$1),
            );
          }).toList(),
        ),
        const SizedBox(height: 8),
        Text(
          'HyperOS 4 / One UI 7: для стабильной работы таймера на 5 мин отключи ограничение батареи и разреши автозапуск для cat_widgets.',
          style: TextStyle(fontSize: 11.5, color: p.muted),
        ),
        const SizedBox(height: 12),
        Row(
          children: [
            Expanded(
              child: FilledButton.icon(
                onPressed: _runSpeedtestNow,
                style: FilledButton.styleFrom(backgroundColor: p.accent),
                icon: const Icon(Icons.speed_rounded, size: 18),
                label: const Text('Тест сейчас'),
              ),
            ),
            const SizedBox(width: 10),
            Expanded(
              child: OutlinedButton.icon(
                onPressed: () => _pin('speedtest4x2', 'SPEEDTEST 4×2'),
                icon: const Icon(Icons.add_rounded, size: 18),
                label: const Text('На экран'),
              ),
            ),
          ],
        ),
        const SizedBox(height: 8),
        Row(
          children: [
            Expanded(
              child: OutlinedButton.icon(
                onPressed: () => _pin('speedtest2x2', 'SPEEDTEST 2×2'),
                icon: const Icon(Icons.add_rounded, size: 16),
                label: const Text('2×2'),
              ),
            ),
            const SizedBox(width: 10),
            Expanded(
              child: OutlinedButton.icon(
                onPressed: () => _pin('speedtest4x1', 'SPEEDTEST 4×1'),
                icon: const Icon(Icons.add_rounded, size: 16),
                label: const Text('4×1'),
              ),
            ),
          ],
        ),
        _perWidgetSlidersSection(p, 'speedtest'),
      ],
    );
  }

  Widget _progressSettingsCard(ThemePalette p) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text('Прогресс дня и года 2×2', style: TextStyle(fontSize: 16, fontWeight: FontWeight.w800, color: p.onBg)),
        const SizedBox(height: 8),
        SwitchListTile(
          contentPadding: EdgeInsets.zero,
          title: Text('Показывать прогресс года (%)', style: TextStyle(color: p.onBg, fontSize: 13.5)),
          value: _progressShowYear,
          onChanged: (v) => setState(() => _progressShowYear = v),
        ),
        SwitchListTile(
          contentPadding: EdgeInsets.zero,
          title: Text('Показывать прогресс дня (%)', style: TextStyle(color: p.onBg, fontSize: 13.5)),
          value: _progressShowDay,
          onChanged: (v) => setState(() => _progressShowDay = v),
        ),
        const SizedBox(height: 10),
        SizedBox(
          width: double.infinity,
          child: FilledButton.icon(
            onPressed: () => _saveCustomPrefs(msg: 'Настройки прогресса применены'),
            style: FilledButton.styleFrom(backgroundColor: p.accent),
            icon: const Icon(Icons.check_rounded, size: 18),
            label: const Text('Применить'),
          ),
        ),
        const SizedBox(height: 8),
        SizedBox(
          width: double.infinity,
          child: OutlinedButton.icon(
            onPressed: () => _pin('progress2x2', 'ПРОГРЕСС 2×2'),
            icon: const Icon(Icons.add_rounded, size: 18),
            label: const Text('Добавить на рабочий стол'),
          ),
        ),
        _perWidgetSlidersSection(p, 'progress'),
      ],
    );
  }

  Widget _sunMoonSettingsCard(ThemePalette p) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text('Солнце и луна 2×2', style: TextStyle(fontSize: 16, fontWeight: FontWeight.w800, color: p.onBg)),
        const SizedBox(height: 6),
        Text(
          'Оффлайн-расчёт дуги солнца и фазы луны. Текущий регион: $_weatherCity (${_weatherLat.toStringAsFixed(2)}°N).',
          style: TextStyle(fontSize: 12.5, color: p.muted),
        ),
        const SizedBox(height: 14),
        SizedBox(
          width: double.infinity,
          child: OutlinedButton.icon(
            onPressed: () => setState(() => _selectedSettingsTarget = 'weather'),
            icon: const Icon(Icons.location_on_outlined, size: 18),
            label: const Text('Сменить город'),
          ),
        ),
        const SizedBox(height: 8),
        SizedBox(
          width: double.infinity,
          child: FilledButton.icon(
            onPressed: () => _pin('sunMoon2x2', 'СОЛНЦЕ И ЛУНА 2×2'),
            style: FilledButton.styleFrom(backgroundColor: p.accent),
            icon: const Icon(Icons.add_rounded, size: 18),
            label: const Text('Добавить на рабочий стол'),
          ),
        ),
        _perWidgetSlidersSection(p, 'sun_moon'),
      ],
    );
  }

  Widget _batterySettingsCard(ThemePalette p) {
    const accents = [0xFF3B82F6, 0xFF10B981, 0xFFA855F7, 0xFFF59E0B, 0xFFEF4444];
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text('Кольца батареи 4×1', style: TextStyle(fontSize: 16, fontWeight: FontWeight.w800, color: p.onBg)),
        const SizedBox(height: 6),
        Text(
          'Показывает заряд телефона и подключённого Bluetooth-устройства. Цвет кольца телефона синхронизируется с акцентом.',
          style: TextStyle(fontSize: 12.5, color: p.muted),
        ),
        const SizedBox(height: 14),
        Wrap(
          spacing: 10,
          children: accents.map((c) {
            final sel = _extraAccent == c;
            return GestureDetector(
              onTap: () => setState(() => _extraAccent = c),
              child: Container(
                width: 34,
                height: 34,
                decoration: BoxDecoration(
                  color: Color(c),
                  shape: BoxShape.circle,
                  border: Border.all(color: sel ? Colors.white : Colors.white24, width: sel ? 2.5 : 1),
                ),
              ),
            );
          }).toList(),
        ),
        const SizedBox(height: 16),
        SizedBox(
          width: double.infinity,
          child: FilledButton.icon(
            onPressed: _saveExtraPrefs,
            style: FilledButton.styleFrom(backgroundColor: p.accent),
            icon: const Icon(Icons.check_rounded, size: 18),
            label: const Text('Применить цвет'),
          ),
        ),
        const SizedBox(height: 8),
        SizedBox(
          width: double.infinity,
          child: OutlinedButton.icon(
            onPressed: () => _pin('batteryRings4x1', 'КОЛЬЦА БАТАРЕИ 4×1'),
            icon: const Icon(Icons.add_rounded, size: 18),
            label: const Text('Добавить на рабочий стол'),
          ),
        ),
        const SizedBox(height: 8),
        SizedBox(
          width: double.infinity,
          child: OutlinedButton.icon(
            onPressed: () async {
              try {
                await _channel.invokeMethod<bool>('requestBluetoothPermission');
                for (final ms in [700, 1800, 3500]) {
                  Future.delayed(Duration(milliseconds: ms), () async {
                    final ok = await _channel.invokeMethod<bool>('hasBluetoothPermission');
                    if (mounted && ok != null && ok != _btPermGranted) {
                      setState(() => _btPermGranted = ok);
                    }
                  });
                }
              } catch (_) {}
            },
            icon: Icon(
              _btPermGranted ? Icons.bluetooth_connected_rounded : Icons.bluetooth_rounded,
              size: 18,
              color: _btPermGranted ? const Color(0xFF4ADE80) : p.accent,
            ),
            label: Text(
              _btPermGranted
                  ? 'Разрешение Bluetooth выдано'
                  : 'Выдать разрешение Bluetooth для заряда',
            ),
          ),
        ),
        _perWidgetSlidersSection(p, 'battery'),
      ],
    );
  }

  Widget _diceSettingsCard(ThemePalette p) {
    const pools = <(String, String)>[
      ('all', 'Все 13 игр'),
      ('board', 'Настольные'),
      ('duels', 'Дуэли'),
      ('logic', 'Карты и логика'),
    ];
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text('Кубик · игра 2×2', style: TextStyle(fontSize: 16, fontWeight: FontWeight.w800, color: p.onBg)),
        const SizedBox(height: 6),
        Text(
          'Выбери, из какой категории кубик будет советовать игру при нажатии.',
          style: TextStyle(fontSize: 12.5, color: p.muted),
        ),
        const SizedBox(height: 12),
        Wrap(
          spacing: 8,
          runSpacing: 8,
          children: pools.map((pl) {
            final sel = _dicePool == pl.$1;
            return ChoiceChip(
              label: Text(pl.$2),
              selected: sel,
              selectedColor: p.accent.withValues(alpha: 0.25),
              onSelected: (_) => setState(() => _dicePool = pl.$1),
            );
          }).toList(),
        ),
        const SizedBox(height: 16),
        SizedBox(
          width: double.infinity,
          child: FilledButton.icon(
            onPressed: () => _saveCustomPrefs(msg: 'Категория кубика сохранена'),
            style: FilledButton.styleFrom(backgroundColor: p.accent),
            icon: const Icon(Icons.check_rounded, size: 18),
            label: const Text('Сохранить'),
          ),
        ),
        const SizedBox(height: 8),
        SizedBox(
          width: double.infinity,
          child: OutlinedButton.icon(
            onPressed: () => _pin('dice2x2', 'КУБИК · ИГРА 2×2'),
            icon: const Icon(Icons.add_rounded, size: 18),
            label: const Text('Добавить на рабочий стол'),
          ),
        ),
        _perWidgetSlidersSection(p, 'dice'),
      ],
    );
  }

  Widget _sleepSettingsCard(ThemePalette p) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text('Таймер сна и звук 2×1', style: TextStyle(fontSize: 16, fontWeight: FontWeight.w800, color: p.onBg)),
        const SizedBox(height: 6),
        Text(
          'Начальное значение при первом нажатии на кнопку таймера.',
          style: TextStyle(fontSize: 12.5, color: p.muted),
        ),
        const SizedBox(height: 12),
        Wrap(
          spacing: 8,
          children: [15, 30, 45, 60].map((m) {
            final sel = _sleepDefaultMins == m;
            return ChoiceChip(
              label: Text('$m мин'),
              selected: sel,
              selectedColor: p.accent.withValues(alpha: 0.25),
              onSelected: (_) => setState(() => _sleepDefaultMins = m),
            );
          }).toList(),
        ),
        const SizedBox(height: 16),
        SizedBox(
          width: double.infinity,
          child: FilledButton.icon(
            onPressed: () => _saveCustomPrefs(msg: 'Стартовый шаг таймера: $_sleepDefaultMins мин'),
            style: FilledButton.styleFrom(backgroundColor: p.accent),
            icon: const Icon(Icons.check_rounded, size: 18),
            label: const Text('Сохранить'),
          ),
        ),
        const SizedBox(height: 8),
        SizedBox(
          width: double.infinity,
          child: OutlinedButton.icon(
            onPressed: () => _pin('sleepTimer2x1', 'ТАЙМЕР СНА 2×1'),
            icon: const Icon(Icons.add_rounded, size: 18),
            label: const Text('Добавить на рабочий стол'),
          ),
        ),
        _perWidgetSlidersSection(p, 'sleep'),
      ],
    );
  }

  Widget _aiPillSettingsCard(ThemePalette p) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text('Быстрый ИИ-чат 4×1', style: TextStyle(fontSize: 16, fontWeight: FontWeight.w800, color: p.onBg)),
        const SizedBox(height: 6),
        Text('Текст на стеклянной пилюле запуска.', style: TextStyle(fontSize: 12.5, color: p.muted)),
        const SizedBox(height: 12),
        Container(
          width: double.infinity,
          padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 14),
          decoration: BoxDecoration(
            color: Color(_extraBg).withValues(alpha: _extraAlpha / 100.0),
            borderRadius: BorderRadius.circular(28),
            border: Border.all(color: Colors.white.withValues(alpha: 0.14)),
          ),
          child: Row(
            children: [
              Icon(Icons.auto_awesome_rounded, size: 18, color: Color(_extraAccent)),
              const SizedBox(width: 10),
              Expanded(
                child: Text(
                  _aiPillPrompt.isEmpty ? 'Спросить ИИ-ассистента...' : _aiPillPrompt,
                  maxLines: 1,
                  overflow: TextOverflow.ellipsis,
                  style: TextStyle(fontSize: 13.5, fontWeight: FontWeight.w600, color: Color(_extraText)),
                ),
              ),
            ],
          ),
        ),
        const SizedBox(height: 12),
        TextField(
          controller: _aiPillCtrl,
          maxLength: 40,
          style: TextStyle(color: p.onBg),
          decoration: InputDecoration(
            labelText: 'Надпись на виджете',
            filled: true,
            fillColor: Colors.white.withValues(alpha: 0.05),
            border: OutlineInputBorder(borderRadius: BorderRadius.circular(14)),
          ),
          onChanged: (v) => setState(() => _aiPillPrompt = v),
        ),
        const SizedBox(height: 8),
        SizedBox(
          width: double.infinity,
          child: FilledButton.icon(
            onPressed: () => _saveCustomPrefs(msg: 'Надпись ИИ-виджета обновлена'),
            style: FilledButton.styleFrom(backgroundColor: p.accent),
            icon: const Icon(Icons.check_rounded, size: 18),
            label: const Text('Применить'),
          ),
        ),
        const SizedBox(height: 8),
        SizedBox(
          width: double.infinity,
          child: OutlinedButton.icon(
            onPressed: () => _pin('aiPill4x1', 'БЫСТРЫЙ ИИ 4×1'),
            icon: const Icon(Icons.add_rounded, size: 18),
            label: const Text('Добавить на рабочий стол'),
          ),
        ),
        _perWidgetSlidersSection(p, 'ai_pill'),
      ],
    );
  }

  Widget _musicSettingsCard(ThemePalette p) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text(
          'Яндекс Музыка 4×1 (стекло)',
          style: TextStyle(fontSize: 16, fontWeight: FontWeight.w800, color: p.onBg),
        ),
        const SizedBox(height: 10),
        if (_notifAccessGranted)
          Container(
            padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 6),
            decoration: BoxDecoration(
              color: const Color(0xFF22C55E).withValues(alpha: 0.14),
              borderRadius: BorderRadius.circular(12),
              border: Border.all(color: const Color(0xFF4ADE80).withValues(alpha: 0.35)),
            ),
            child: Row(
              children: [
                const Icon(Icons.check_circle_rounded, color: Color(0xFF4ADE80), size: 18),
                const SizedBox(width: 8),
                const Expanded(
                  child: Text(
                    'Доступ к уведомлениям включён',
                    style: TextStyle(fontSize: 12, fontWeight: FontWeight.w700, color: Color(0xFF4ADE80)),
                  ),
                ),
                TextButton(
                  style: TextButton.styleFrom(
                    visualDensity: VisualDensity.compact,
                    padding: const EdgeInsets.symmetric(horizontal: 8),
                  ),
                  onPressed: () async {
                    try {
                      await _channel.invokeMethod<void>('openNotificationAccessSettings');
                    } catch (_) {}
                  },
                  child: const Text('Настроить →', style: TextStyle(fontSize: 12)),
                ),
              ],
            ),
          )
        else ...[
          Text(
            'Нужен доступ к уведомлениям, чтобы перехватывать текущий трек и кнопки плеера.',
            style: TextStyle(fontSize: 12.5, color: p.muted),
          ),
          const SizedBox(height: 10),
          SizedBox(
            width: double.infinity,
            child: FilledButton.icon(
              onPressed: () async {
                try {
                  await _channel.invokeMethod<void>('openNotificationAccessSettings');
                } catch (_) {}
              },
              style: FilledButton.styleFrom(backgroundColor: p.accent),
              icon: const Icon(Icons.settings_rounded),
              label: const Text('Включить доступ автоматически'),
            ),
          ),
        ],
        const SizedBox(height: 10),
        SizedBox(
          width: double.infinity,
          child: OutlinedButton.icon(
            onPressed: () => _pin('music4x1', 'ЯНДЕКС МУЗЫКА 4×1'),
            icon: const Icon(Icons.add_rounded),
            label: const Text('Добавить виджет 4×1 на рабочий стол'),
          ),
        ),
        const SizedBox(height: 6),
        SwitchListTile(
          contentPadding: EdgeInsets.zero,
          title: Text('Показывать звёздочку', style: TextStyle(color: p.onBg, fontSize: 13.5)),
          subtitle: Text('Значок Яндекс Музыки в углу виджета 4×1', style: TextStyle(color: p.muted, fontSize: 11.5)),
          value: _musicShowBadge,
          onChanged: (v) async {
            setState(() => _musicShowBadge = v);
            try {
              await _channel.invokeMethod<void>('saveMusicWidgetPrefs', {
                'bgColor': _musicBgColor,
                'borderColor': _musicBorderColor,
                'cornerDp': _musicCornerDp,
                'showArtist': _musicShowArtist,
                'showCornerBadge': v,
                'textColor': _musicTextColor,
                'subTextColor': _musicSubTextColor,
                'bgStyle': _musicBgStyle,
              });
            } catch (_) {}
          },
        ),
        _perWidgetSlidersSection(p, 'music'),
      ],
    );
  }

  Widget _mediaSettingsCard(ThemePalette p) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text(
          'Виджет «Галерея 2×2»',
          style: TextStyle(fontSize: 16, fontWeight: FontWeight.w800, color: p.onBg),
        ),
        const SizedBox(height: 6),
        Text(
          'Статичное фото без видео и без фонового расхода ОЗУ.',
          style: TextStyle(fontSize: 12.5, color: p.muted),
        ),
        const SizedBox(height: 16),
        SizedBox(
          width: double.infinity,
          child: FilledButton.icon(
            onPressed: () async {
              try {
                await _channel.invokeMethod<void>('openMediaConfig');
              } catch (_) {}
            },
            style: FilledButton.styleFrom(backgroundColor: p.accent),
            icon: const Icon(Icons.photo_library_rounded),
            label: const Text('Выбрать фото и стиль'),
          ),
        ),
      ],
    );
  }

  Widget _schoolSettingsCard(ThemePalette p) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text(
          'Школьные виджеты (2×2, 4×2, 4×4, Lock)',
          style: TextStyle(fontSize: 16, fontWeight: FontWeight.w800, color: p.onBg),
        ),
        const SizedBox(height: 6),
        Text(
          'Настрой прозрачность и скругление прямо здесь, либо перейди к расписанию и макетам.',
          style: TextStyle(fontSize: 12.5, color: p.muted),
        ),
        const SizedBox(height: 12),
        SizedBox(
          width: double.infinity,
          child: OutlinedButton.icon(
            onPressed: () {
              Navigator.of(context).push(
                MaterialPageRoute(
                  builder: (_) => WidgetsScreen(
                    settings: widget.settings,
                    schedule: widget.schedule,
                    bells: widget.bells,
                    onUpdateTheme: widget.onUpdateTheme,
                  ),
                ),
              );
            },
            icon: const Icon(Icons.dashboard_customize_rounded, size: 18),
            label: const Text('Расписание и макет школы'),
          ),
        ),
        _perWidgetSlidersSection(p, 'school'),
      ],
    );
  }

  // Dedicated Liquid Glass Hotbar tuning tab!
  Widget _buildHotbarTab(ThemePalette p, ThemeSettings ts) {
    return ListView(
      padding: const EdgeInsets.fromLTRB(16, 6, 16, 20),
      children: [
        Container(
          padding: const EdgeInsets.all(18),
          decoration: BoxDecoration(
            color: p.surfaceSolid.withValues(alpha: 0.94),
            borderRadius: BorderRadius.circular(24),
            border: Border.all(color: Colors.white.withValues(alpha: 0.09)),
          ),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text(
                'Стиль нижней панели',
                style: TextStyle(fontSize: 16, fontWeight: FontWeight.w800, color: p.onBg),
              ),
              const SizedBox(height: 12),
              Wrap(
                spacing: 8,
                runSpacing: 8,
                children: NavBarStyle.values.map((st) {
                  final sel = ts.navStyle == st;
                  return ChoiceChip(
                    label: Text(st.label),
                    selected: sel,
                    selectedColor: p.accent.withValues(alpha: 0.25),
                    onSelected: (_) => _updateTs((s) => s.copyWith(navStyle: st)),
                  );
                }).toList(),
              ),
              const SizedBox(height: 10),
              Text(
                (ts.navStyle == NavBarStyle.glass || ts.navStyle == NavBarStyle.liquidGlass)
                    ? 'Стиль «${ts.navStyle.label}» использует размытие и стеклянный блик.'
                    : 'Выбрана форма «${ts.navStyle.label}» (без режима стекла). Для двойного блика выбери «Жидкое стекло».',
                style: TextStyle(fontSize: 11.5, color: p.muted),
              ),
              if (ts.navStyle == NavBarStyle.glass || ts.navStyle == NavBarStyle.liquidGlass) ...[
                const SizedBox(height: 12),
                Text(
                  'Размытие стекла: ${ts.navBlur.round()} px',
                  style: TextStyle(fontSize: 13, color: p.onBg),
                ),
                Slider(
                  value: ts.navBlur,
                  min: 0,
                  max: 26,
                  onChanged: (v) => _updateTs((s) => s.copyWith(navBlur: v)),
                ),
              ],
              Text(
                'Плотность фона: ${(ts.navOpacity * 100).round()}%',
                style: TextStyle(fontSize: 13, color: p.onBg),
              ),
              Slider(
                value: ts.navOpacity,
                min: 0.2,
                max: 0.96,
                onChanged: (v) => _updateTs((s) => s.copyWith(navOpacity: v)),
              ),
              Text(
                'Яркость блика рамки: ${(ts.navRimOpacity * 100).round()}%',
                style: TextStyle(fontSize: 13, color: p.onBg),
              ),
              Slider(
                value: ts.navRimOpacity,
                min: 0.0,
                max: 0.6,
                onChanged: (v) => _updateTs((s) => s.copyWith(navRimOpacity: v)),
              ),
              SwitchListTile(
                contentPadding: EdgeInsets.zero,
                title: Text('Показывать подписи под иконками', style: TextStyle(color: p.onBg, fontSize: 13.5)),
                value: ts.navShowLabels,
                onChanged: (v) => _updateTs((s) => s.copyWith(navShowLabels: v)),
              ),
            ],
          ),
        ),
      ],
    );
  }
}

// Separate variant picker screen when a category has multiple sizes (Sketch #1!)
class _WidgetVariantPickerScreen extends StatelessWidget {
  const _WidgetVariantPickerScreen({
    required this.settings,
    required this.category,
    required this.onPin,
  });

  final AppSettings settings;
  final _WidgetCategory category;
  final Future<void> Function(String pinKey, String label) onPin;

  @override
  Widget build(BuildContext context) {
    final p = activePalette(
      settings,
      platformBrightness: MediaQuery.platformBrightnessOf(context),
    );
    final ts = settings.themeSettings;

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
            '${category.title} · Выбор размера',
            maxLines: 1,
            overflow: TextOverflow.ellipsis,
            style: TextStyle(fontSize: 14, fontWeight: FontWeight.w800, color: p.onBg),
          ),
        ),
        body: ListView.separated(
          padding: const EdgeInsets.all(16),
          itemCount: category.variants.length,
          separatorBuilder: (_, __) => const SizedBox(height: 14),
          itemBuilder: (_, idx) {
            final v = category.variants[idx];
            return Container(
              padding: const EdgeInsets.all(16),
              decoration: BoxDecoration(
                color: p.surfaceSolid.withValues(alpha: 0.94),
                borderRadius: BorderRadius.circular(24),
                border: Border.all(color: Colors.white.withValues(alpha: 0.09)),
              ),
              child: Row(
                children: [
                  Container(
                    width: v.aspectRatio > 1.5 ? 94 : 84,
                    height: 60,
                    decoration: BoxDecoration(
                      color: p.accent.withValues(alpha: 0.14),
                      borderRadius: BorderRadius.circular(16),
                      border: Border.all(color: p.accent.withValues(alpha: 0.5)),
                    ),
                    child: Column(
                      mainAxisAlignment: MainAxisAlignment.center,
                      children: [
                        Icon(v.icon, color: p.accent, size: 22),
                        const SizedBox(height: 2),
                        Text(
                          v.sizeLabel,
                          maxLines: 1,
                          softWrap: false,
                          overflow: TextOverflow.ellipsis,
                          textAlign: TextAlign.center,
                          style: TextStyle(
                            fontSize: 10,
                            fontWeight: FontWeight.w800,
                            color: p.onBg,
                          ),
                        ),
                      ],
                    ),
                  ),
                  const SizedBox(width: 14),
                  Expanded(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text(
                          v.title,
                          maxLines: 1,
                          overflow: TextOverflow.ellipsis,
                          style: TextStyle(fontSize: 14.5, fontWeight: FontWeight.w800, color: p.onBg),
                        ),
                        const SizedBox(height: 4),
                        Text(
                          v.subtitle,
                          style: TextStyle(fontSize: 12, color: p.muted),
                        ),
                      ],
                    ),
                  ),
                  const SizedBox(width: 10),
                  FilledButton(
                    onPressed: () => onPin(v.pinKey, v.title),
                    style: FilledButton.styleFrom(
                      backgroundColor: const Color(0xFFA855F7),
                      padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 10),
                    ),
                    child: const Text('Добавить'),
                  ),
                ],
              ),
            );
          },
        ),
      ),
    );
  }
}
