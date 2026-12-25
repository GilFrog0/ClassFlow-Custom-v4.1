import 'dart:io';
import 'dart:math' as math;
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:image_picker/image_picker.dart';
import '../models/classflow_models.dart';
import '../theme/palettes.dart';
import '../utils/theme_helper.dart';
import '../widgets/themed_background.dart';

class _KbTheme {
  final String id;
  final String label;
  final String? asset;
  final Color bg;
  final Color keyBg;
  final Color fg;
  final Color accent;
  const _KbTheme({
    required this.id,
    required this.label,
    required this.asset,
    required this.bg,
    required this.keyBg,
    required this.fg,
    required this.accent,
  });
}

const List<_KbTheme> _kStarterThemes = [
  _KbTheme(
    id: 'dark',
    label: 'Графит',
    asset: null,
    bg: Color(0xFF14161D),
    keyBg: Color(0xFF2B2F3A),
    fg: Colors.white,
    accent: Color(0xFF3B82F6),
  ),
  _KbTheme(
    id: 'liquid_glass',
    label: 'Жидкое стекло',
    asset: 'assets/widget_bgs/cf_bg_liquid_glass.jpg',
    bg: Color(0xFF1A202C),
    keyBg: Color(0xAA2A303E),
    fg: Colors.white,
    accent: Color(0xFF3B82F6),
  ),
  _KbTheme(
    id: 'winter_frost',
    label: 'Зимний мороз',
    asset: 'assets/widget_bgs/cf_bg_winter_frost.jpg',
    bg: Color(0xFFE2E8F0),
    keyBg: Color(0xDDFFFFFF),
    fg: Color(0xFF0F172A),
    accent: Color(0xFF2563EB),
  ),
  _KbTheme(
    id: 'aurora',
    label: 'Аврора',
    asset: 'assets/widget_bgs/cf_bg_aurora.jpg',
    bg: Color(0xFF0B1F2E),
    keyBg: Color(0xB8142030),
    fg: Colors.white,
    accent: Color(0xFF2DD4BF),
  ),
  _KbTheme(
    id: 'sakura',
    label: 'Ночная сакура',
    asset: 'assets/widget_bgs/cf_bg_sakura_night.jpg',
    bg: Color(0xFF261221),
    keyBg: Color(0xB8301C2A),
    fg: Colors.white,
    accent: Color(0xFFF472B6),
  ),
  _KbTheme(
    id: 'neon_cyber',
    label: 'Неон Кибер',
    asset: 'assets/widget_bgs/cf_bg_neon_cyber.jpg',
    bg: Color(0xFF160E2A),
    keyBg: Color(0xC218142C),
    fg: Colors.white,
    accent: Color(0xFFA855F7),
  ),
];

class KeyboardHubScreen extends StatefulWidget {
  final AppSettings settings;
  const KeyboardHubScreen({super.key, required this.settings});

  @override
  State<KeyboardHubScreen> createState() => _KeyboardHubScreenState();
}

class _KeyboardHubScreenState extends State<KeyboardHubScreen> {
  static const _channel = MethodChannel('com.classflow.app/widgets');

  bool _kbEnabled = false;
  bool _kbSelected = false;

  bool _langRu = true;
  bool _langEn = true;
  String _activeLang = 'ru';
  bool _numberRow = true;
  bool _editorToolbar = false;
  bool _extraSymbols = false;
  bool _keyPreview = true;
  bool _cursorSwipe = true;
  bool _showGlobe = true;
  bool _globeLeft = true;
  bool _separateComma = true;
  bool _commaRightOfGlobe = true;
  bool _haptic = true;
  bool _sound = false;
  bool _spaceLangSwipe = true;
  bool _backspaceWordSwipe = true;
  bool _suggestionBar = true;
  bool _clipboardEnabled = true;
  bool _learnWords = true;
  bool _blockProfanity = false;
  int _heightDp = 256;
  int _bottomPaddingDp = 8;
  int _keyAlphaPercent = 88;
  String _themeId = 'dark';
  String _customPhotoPath = '';
  String _animEffect = 'none'; // none | snow | leaves | rain
  List<String> _customWords = [];
  List<String> _blacklist = [];

  @override
  void initState() {
    super.initState();
    _loadAll();
  }

  Future<void> _loadAll() async {
    try {
      final status = await _channel.invokeMethod<Map<dynamic, dynamic>>('getKeyboardStatus');
      if (status != null && mounted) {
        _kbEnabled = (status['enabled'] as bool?) ?? false;
        _kbSelected = (status['selected'] as bool?) ?? false;
      }
      final m = await _channel.invokeMethod<Map<dynamic, dynamic>>('getKeyboardPrefs');
      if (m != null && mounted) {
        _langRu = (m['langRu'] as bool?) ?? _langRu;
        _langEn = (m['langEn'] as bool?) ?? _langEn;
        _activeLang = (m['activeLang'] as String?) ?? _activeLang;
        _numberRow = (m['numberRow'] as bool?) ?? _numberRow;
        _editorToolbar = (m['editorToolbar'] as bool?) ?? _editorToolbar;
        _extraSymbols = (m['extraSymbols'] as bool?) ?? _extraSymbols;
        _keyPreview = (m['keyPreview'] as bool?) ?? _keyPreview;
        _cursorSwipe = (m['cursorSwipe'] as bool?) ?? _cursorSwipe;
        _showGlobe = (m['showGlobe'] as bool?) ?? _showGlobe;
        _globeLeft = (m['globeLeft'] as bool?) ?? _globeLeft;
        _separateComma = (m['separateComma'] as bool?) ?? _separateComma;
        _commaRightOfGlobe = (m['commaRightOfGlobe'] as bool?) ?? _commaRightOfGlobe;
        _haptic = (m['haptic'] as bool?) ?? _haptic;
        _sound = (m['sound'] as bool?) ?? _sound;
        _spaceLangSwipe = (m['spaceLangSwipe'] as bool?) ?? _spaceLangSwipe;
        _backspaceWordSwipe = (m['backspaceWordSwipe'] as bool?) ?? _backspaceWordSwipe;
        _suggestionBar = (m['suggestionBar'] as bool?) ?? _suggestionBar;
        _clipboardEnabled = (m['clipboardEnabled'] as bool?) ?? _clipboardEnabled;
        _learnWords = (m['learnWords'] as bool?) ?? _learnWords;
        _blockProfanity = (m['blockProfanity'] as bool?) ?? _blockProfanity;
        _heightDp = (m['heightDp'] as num?)?.toInt() ?? _heightDp;
        _bottomPaddingDp = (m['bottomPaddingDp'] as num?)?.toInt() ?? _bottomPaddingDp;
        _keyAlphaPercent = (m['keyAlphaPercent'] as num?)?.toInt() ?? _keyAlphaPercent;
        _themeId = (m['themeId'] as String?) ?? _themeId;
        _customPhotoPath = (m['customPhotoPath'] as String?) ?? _customPhotoPath;
        _animEffect = (m['animEffect'] as String?) ?? _animEffect;
        _customWords = ((m['customWords'] as List<dynamic>?) ?? []).map((e) => e.toString()).toList();
        _blacklist = ((m['blacklist'] as List<dynamic>?) ?? []).map((e) => e.toString()).toList();
      }
    } catch (_) {}
    if (mounted) setState(() {});
  }

  Future<void> _save() async {
    try {
      await _channel.invokeMethod<void>('saveKeyboardPrefs', {
        'langRu': _langRu,
        'langEn': _langEn,
        'activeLang': _activeLang,
        'numberRow': _numberRow,
        'editorToolbar': _editorToolbar,
        'extraSymbols': _extraSymbols,
        'keyPreview': _keyPreview,
        'cursorSwipe': _cursorSwipe,
        'showGlobe': _showGlobe,
        'globeLeft': _globeLeft,
        'separateComma': _separateComma,
        'commaRightOfGlobe': _commaRightOfGlobe,
        'haptic': _haptic,
        'sound': _sound,
        'spaceLangSwipe': _spaceLangSwipe,
        'backspaceWordSwipe': _backspaceWordSwipe,
        'suggestionBar': _suggestionBar,
        'clipboardEnabled': _clipboardEnabled,
        'learnWords': _learnWords,
        'blockProfanity': _blockProfanity,
        'heightDp': _heightDp,
        'bottomPaddingDp': _bottomPaddingDp,
        'keyAlphaPercent': _keyAlphaPercent,
        'themeId': _themeId,
        'customPhotoPath': _customPhotoPath,
        'animEffect': _animEffect,
        'customWords': _customWords,
        'blacklist': _blacklist,
      });
    } catch (_) {}
  }

  void _update(VoidCallback fn) {
    setState(fn);
    _save();
  }

  _KbTheme get _currentTheme =>
      _kStarterThemes.firstWhere((t) => t.id == _themeId, orElse: () => _kStarterThemes.first);

  Widget _betaBadge(ThemePalette p) => Container(
        padding: const EdgeInsets.symmetric(horizontal: 7, vertical: 2),
        decoration: BoxDecoration(
          color: p.accent.withValues(alpha: 0.18),
          borderRadius: BorderRadius.circular(8),
          border: Border.all(color: p.accent.withValues(alpha: 0.45)),
        ),
        child: Text(
          'БЕТА • ОТКЛЮЧЕНО',
          style: TextStyle(
            fontSize: 9,
            fontWeight: FontWeight.w800,
            letterSpacing: 0.5,
            color: p.accent,
          ),
        ),
      );

  Widget _wrapWithFab(ThemePalette p, Widget body, String title) {
    return ThemedBackground(
      settings: widget.settings.themeSettings,
      palette: p,
      child: Scaffold(
        backgroundColor: Colors.transparent,
        appBar: AppBar(
          backgroundColor: Colors.transparent,
          elevation: 0,
          title: Text(
            title,
            style: TextStyle(fontSize: 17, fontWeight: FontWeight.w800, color: p.onBg),
          ),
        ),
        body: body,
        floatingActionButton: FloatingActionButton(
          backgroundColor: const Color(0xFF3B82F6),
          foregroundColor: Colors.white,
          shape: const CircleBorder(),
          tooltip: 'Предпросмотр клавиатуры',
          onPressed: () => _openPreviewSheet(p),
          child: const Icon(Icons.keyboard_rounded, size: 26),
        ),
      ),
    );
  }

  void _openSubPage(String title, Widget Function(ThemePalette p, StateSetter setLocal) builder) {
    Navigator.of(context).push(
      MaterialPageRoute(
        builder: (_) => StatefulBuilder(
          builder: (ctx, setLocal) {
            final p = activePalette(widget.settings, platformBrightness: MediaQuery.platformBrightnessOf(ctx));
            return _wrapWithFab(
              p,
              ListView(
                padding: const EdgeInsets.fromLTRB(16, 8, 16, 96),
                children: [builder(p, setLocal)],
              ),
              title,
            );
          },
        ),
      ),
    );
  }

  void _openPreviewSheet(ThemePalette p) {
    final ctrl = TextEditingController();
    var previewLang = _activeLang;
    var previewShift = false;
    var previewText = '';
    showModalBottomSheet<void>(
      context: context,
      isScrollControlled: true,
      backgroundColor: Colors.transparent,
      builder: (ctx) => StatefulBuilder(
        builder: (ctx, setModal) {
          final theme = _currentTheme;
          final rows = previewLang == 'en'
              ? const [
                  ['q', 'w', 'e', 'r', 't', 'y', 'u', 'i', 'o', 'p'],
                  ['a', 's', 'd', 'f', 'g', 'h', 'j', 'k', 'l'],
                  ['z', 'x', 'c', 'v', 'b', 'n', 'm'],
                ]
              : const [
                  ['й', 'ц', 'у', 'к', 'е', 'н', 'г', 'ш', 'щ', 'з', 'х'],
                  ['ф', 'ы', 'в', 'а', 'п', 'р', 'о', 'л', 'д', 'ж', 'э'],
                  ['я', 'ч', 'с', 'м', 'и', 'т', 'ь', 'б', 'ю'],
                ];
          final customFile = _themeId == 'custom_photo' && _customPhotoPath.isNotEmpty
              ? File(_customPhotoPath)
              : null;

          return SafeArea(
            child: Container(
              margin: const EdgeInsets.only(top: 48),
              decoration: BoxDecoration(
                color: p.surfaceSolid,
                borderRadius: const BorderRadius.vertical(top: Radius.circular(24)),
                border: Border.all(color: Colors.white.withValues(alpha: 0.12)),
              ),
              child: Column(
                mainAxisSize: MainAxisSize.min,
                children: [
                  const SizedBox(height: 10),
                  Container(
                    width: 40,
                    height: 4,
                    decoration: BoxDecoration(
                      color: Colors.white24,
                      borderRadius: BorderRadius.circular(4),
                    ),
                  ),
                  Padding(
                    padding: const EdgeInsets.fromLTRB(16, 12, 16, 10),
                    child: Row(
                      children: [
                        Expanded(
                          child: Container(
                            padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 10),
                            decoration: BoxDecoration(
                              color: Colors.white.withValues(alpha: 0.06),
                              borderRadius: BorderRadius.circular(14),
                              border: Border.all(color: Colors.white.withValues(alpha: 0.1)),
                            ),
                            child: Text(
                              previewText.isEmpty ? 'Попробуй понажимать клавиши...' : previewText,
                              maxLines: 2,
                              overflow: TextOverflow.ellipsis,
                              style: TextStyle(
                                fontSize: 14,
                                color: previewText.isEmpty ? p.muted : p.onBg,
                              ),
                            ),
                          ),
                        ),
                        const SizedBox(width: 8),
                        IconButton(
                          tooltip: 'Очистить',
                          onPressed: () {
                            ctrl.clear();
                            setModal(() => previewText = '');
                          },
                          icon: Icon(Icons.close_rounded, color: p.muted),
                        ),
                      ],
                    ),
                  ),
                  // Interactive keyboard preview surface
                  ClipRRect(
                    borderRadius: const BorderRadius.vertical(top: Radius.circular(16)),
                    child: Container(
                      width: double.infinity,
                      decoration: BoxDecoration(
                        color: theme.bg,
                        image: (customFile != null && customFile.existsSync())
                            ? DecorationImage(
                                image: FileImage(customFile),
                                fit: BoxFit.cover,
                                colorFilter: ColorFilter.mode(Colors.black.withValues(alpha: 0.25), BlendMode.darken),
                              )
                            : theme.asset != null
                                ? DecorationImage(
                                    image: AssetImage(theme.asset!),
                                    fit: BoxFit.cover,
                                    colorFilter: ColorFilter.mode(
                                      theme.id == 'winter_frost'
                                          ? Colors.white.withValues(alpha: 0.15)
                                          : Colors.black.withValues(alpha: 0.28),
                                      theme.id == 'winter_frost' ? BlendMode.lighten : BlendMode.darken,
                                    ),
                                  )
                                : null,
                      ),
                      child: Stack(
                        children: [
                          if (_animEffect != 'none')
                            Positioned.fill(
                              child: IgnorePointer(
                                child: _PreviewParticles(effect: _animEffect),
                              ),
                            ),
                          Padding(
                            padding: EdgeInsets.fromLTRB(4, 6, 4, (_bottomPaddingDp + 8).toDouble()),
                            child: Column(
                              mainAxisSize: MainAxisSize.min,
                              children: [
                                if (_suggestionBar)
                                  Padding(
                                    padding: const EdgeInsets.only(bottom: 4),
                                    child: Row(
                                      mainAxisAlignment: MainAxisAlignment.spaceAround,
                                      children: [
                                        for (final ic in ['⚙', '😀', '📋', '↔', '🎨', '🎤'])
                                          Text(ic, style: TextStyle(fontSize: 15, color: theme.fg)),
                                      ],
                                    ),
                                  ),
                                if (_editorToolbar)
                                  Padding(
                                    padding: const EdgeInsets.only(bottom: 4),
                                    child: Row(
                                      children: [
                                        for (final lbl in ['←', '↑', '↓', '→', 'Всё', 'Копир.', 'Встав.'])
                                          Expanded(
                                            child: Container(
                                              margin: const EdgeInsets.symmetric(horizontal: 2),
                                              height: 24,
                                              alignment: Alignment.center,
                                              decoration: BoxDecoration(
                                                color: theme.keyBg.withValues(alpha: _keyAlphaPercent / 100.0),
                                                borderRadius: BorderRadius.circular(5),
                                              ),
                                              child: Text(lbl, style: TextStyle(fontSize: 10, color: theme.fg)),
                                            ),
                                          ),
                                      ],
                                    ),
                                  ),
                                if (_numberRow)
                                  _previewRow(
                                    const ['1', '2', '3', '4', '5', '6', '7', '8', '9', '0'],
                                    theme,
                                    30,
                                    (ch) => setModal(() => previewText += ch),
                                  ),
                                for (int r = 0; r < rows.length; r++)
                                  r == 2
                                      ? Row(
                                          children: [
                                            _previewFnKey('⇧', 1.3, theme, previewShift, () {
                                              setModal(() => previewShift = !previewShift);
                                            }),
                                            ...rows[r].map((k) {
                                              final ch = previewShift ? k.toUpperCase() : k;
                                              return _previewCharKey(ch, theme, 38, () {
                                                if (_haptic) HapticFeedback.lightImpact();
                                                setModal(() {
                                                  previewText += ch;
                                                  if (previewShift) previewShift = false;
                                                });
                                              });
                                            }),
                                            _previewFnKey('⌫', 1.3, theme, false, () {
                                              if (previewText.isNotEmpty) {
                                                setModal(() => previewText = previewText.substring(0, previewText.length - 1));
                                              }
                                            }),
                                          ],
                                        )
                                      : _previewRow(
                                          rows[r].map((k) => previewShift ? k.toUpperCase() : k).toList(),
                                          theme,
                                          38,
                                          (ch) {
                                            if (_haptic) HapticFeedback.lightImpact();
                                            setModal(() {
                                              previewText += ch;
                                              if (previewShift) previewShift = false;
                                            });
                                          },
                                        ),
                                Row(
                                  children: [
                                    _previewFnKey('#!?', 1.3, theme, false, () {}),
                                    if (_showGlobe && _globeLeft)
                                      _previewFnKey('🌐', 0.95, theme, false, () {
                                        setModal(() => previewLang = previewLang == 'ru' ? 'en' : 'ru');
                                      }),
                                    if (_separateComma && _commaRightOfGlobe)
                                      _previewCharKey(',', theme, 38, () => setModal(() => previewText += ',')),
                                    Expanded(
                                      flex: 36,
                                      child: GestureDetector(
                                        onTap: () => setModal(() => previewText += ' '),
                                        child: Container(
                                          height: 38,
                                          margin: const EdgeInsets.symmetric(horizontal: 2, vertical: 3),
                                          alignment: Alignment.center,
                                          decoration: BoxDecoration(
                                            color: theme.keyBg.withValues(alpha: _keyAlphaPercent / 100.0),
                                            borderRadius: BorderRadius.circular(8),
                                          ),
                                          child: Text(
                                            previewLang == 'en' ? '‹ English ›' : '‹ Русский ›',
                                            style: TextStyle(fontSize: 11.5, color: theme.fg.withValues(alpha: 0.72)),
                                          ),
                                        ),
                                      ),
                                    ),
                                    if (_separateComma && !_commaRightOfGlobe)
                                      _previewCharKey(',', theme, 38, () => setModal(() => previewText += ',')),
                                    if (_showGlobe && !_globeLeft)
                                      _previewFnKey('🌐', 0.95, theme, false, () {
                                        setModal(() => previewLang = previewLang == 'ru' ? 'en' : 'ru');
                                      }),
                                    _previewCharKey('.', theme, 38, () => setModal(() => previewText += '.')),
                                    _previewFnKey('↵', 1.35, theme, true, () => setModal(() => previewText += '\n')),
                                  ],
                                ),
                              ],
                            ),
                          ),
                        ],
                      ),
                    ),
                  ),
                ],
              ),
            ),
          );
        },
      ),
    );
  }

  Widget _previewRow(List<String> keys, _KbTheme t, double h, ValueChanged<String> onTap) => Row(
        children: keys.map((k) => _previewCharKey(k, t, h, () => onTap(k))).toList(),
      );

  Widget _previewCharKey(String ch, _KbTheme t, double h, VoidCallback onTap) => Expanded(
        flex: 10,
        child: GestureDetector(
          onTap: onTap,
          child: Container(
            height: h,
            margin: const EdgeInsets.symmetric(horizontal: 2, vertical: 3),
            alignment: Alignment.center,
            decoration: BoxDecoration(
              color: t.keyBg.withValues(alpha: _keyAlphaPercent / 100.0),
              borderRadius: BorderRadius.circular(7),
              border: Border.all(color: Colors.white.withValues(alpha: t.id == 'winter_frost' ? 0.25 : 0.12)),
            ),
            child: Text(ch, style: TextStyle(fontSize: 15, fontWeight: FontWeight.w500, color: t.fg)),
          ),
        ),
      );

  Widget _previewFnKey(String label, double flex, _KbTheme t, bool active, VoidCallback onTap) => Expanded(
        flex: (flex * 10).round(),
        child: GestureDetector(
          onTap: onTap,
          child: Container(
            height: 38,
            margin: const EdgeInsets.symmetric(horizontal: 2, vertical: 3),
            alignment: Alignment.center,
            decoration: BoxDecoration(
              color: active ? t.accent : t.keyBg.withValues(alpha: (_keyAlphaPercent / 100.0) * 0.85),
              borderRadius: BorderRadius.circular(7),
            ),
            child: Text(
              label,
              style: TextStyle(fontSize: 13, fontWeight: FontWeight.w700, color: active ? Colors.white : t.fg),
            ),
          ),
        ),
      );

  Widget _card(ThemePalette p, Widget child) => Container(
        decoration: BoxDecoration(
          color: p.surfaceSolid.withValues(alpha: 0.94),
          borderRadius: BorderRadius.circular(22),
          border: Border.all(color: Colors.white.withValues(alpha: 0.08)),
        ),
        child: child,
      );

  Widget _rowTile(ThemePalette p, IconData icon, String title, String? sub, VoidCallback onTap, {Widget? trailing}) =>
      ListTile(
        leading: Icon(icon, color: p.accent, size: 22),
        title: Text(title, style: TextStyle(fontSize: 14.5, fontWeight: FontWeight.w700, color: p.onBg)),
        subtitle: sub != null ? Text(sub, style: TextStyle(fontSize: 12, color: p.muted)) : null,
        trailing: trailing ?? Icon(Icons.chevron_right_rounded, color: p.muted),
        onTap: onTap,
      );

  Widget _popularTile(ThemePalette p, String label, bool active, IconData icon, String miniText, VoidCallback onTap) =>
      InkWell(
        borderRadius: BorderRadius.circular(18),
        onTap: onTap,
        child: AnimatedContainer(
          duration: const Duration(milliseconds: 180),
          padding: const EdgeInsets.all(12),
          decoration: BoxDecoration(
            color: p.surfaceSolid.withValues(alpha: 0.94),
            borderRadius: BorderRadius.circular(18),
            border: Border.all(
              color: active ? const Color(0xFF3B82F6) : Colors.white.withValues(alpha: 0.09),
              width: active ? 1.5 : 1,
            ),
          ),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Row(
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: [
                  Container(
                    padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 5),
                    decoration: BoxDecoration(
                      color: Colors.white.withValues(alpha: 0.07),
                      borderRadius: BorderRadius.circular(8),
                    ),
                    child: Text(
                      miniText,
                      style: TextStyle(fontSize: 11, fontWeight: FontWeight.w700, color: p.onBg),
                    ),
                  ),
                  Icon(
                    active ? Icons.check_circle_rounded : Icons.circle_outlined,
                    color: active ? const Color(0xFF3B82F6) : p.muted,
                    size: 20,
                  ),
                ],
              ),
              const Spacer(),
              Row(
                children: [
                  Icon(icon, size: 15, color: active ? const Color(0xFF3B82F6) : p.muted),
                  const SizedBox(width: 6),
                  Expanded(
                    child: Text(
                      label,
                      maxLines: 2,
                      overflow: TextOverflow.ellipsis,
                      style: TextStyle(fontSize: 12, fontWeight: FontWeight.w700, color: p.onBg, height: 1.2),
                    ),
                  ),
                ],
              ),
            ],
          ),
        ),
      );

  Widget _promoTile(ThemePalette p, String title, IconData icon, Color tint) => Container(
        width: 128,
        padding: const EdgeInsets.all(11),
        decoration: BoxDecoration(
          color: tint.withValues(alpha: 0.16),
          borderRadius: BorderRadius.circular(18),
          border: Border.all(color: tint.withValues(alpha: 0.35)),
        ),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Icon(icon, color: tint, size: 22),
            const Spacer(),
            Text(
              title,
              maxLines: 2,
              overflow: TextOverflow.ellipsis,
              style: TextStyle(fontSize: 11.5, fontWeight: FontWeight.w800, color: p.onBg, height: 1.15),
            ),
            const SizedBox(height: 4),
            Text(
              'БЕТА • ОТКЛЮЧЕНО',
              style: TextStyle(fontSize: 8.5, fontWeight: FontWeight.w800, color: tint),
            ),
          ],
        ),
      );

  Future<void> _pickCustomPhoto(StateSetter setLocal) async {
    try {
      final picker = ImagePicker();
      final x = await picker.pickImage(source: ImageSource.gallery, imageQuality: 92);
      if (x == null) return;
      _update(() {
        _customPhotoPath = x.path;
        _themeId = 'custom_photo';
      });
      setLocal(() {});
    } catch (_) {}
  }

  Future<void> _editWordListDialog(String title, List<String> list, ValueChanged<List<String>> onChanged) async {
    final ctrl = TextEditingController();
    final working = List<String>.from(list);
    await showDialog<void>(
      context: context,
      builder: (ctx) => StatefulBuilder(
        builder: (ctx, setDlg) => AlertDialog(
          title: Text(title),
          content: SizedBox(
            width: double.maxFinite,
            height: 280,
            child: Column(
              children: [
                Row(
                  children: [
                    Expanded(
                      child: TextField(
                        controller: ctrl,
                        decoration: const InputDecoration(hintText: 'Новое слово...'),
                      ),
                    ),
                    const SizedBox(width: 8),
                    IconButton(
                      onPressed: () {
                        final w = ctrl.text.trim();
                        if (w.isNotEmpty && !working.contains(w)) {
                          setDlg(() {
                            working.add(w);
                            ctrl.clear();
                          });
                        }
                      },
                      icon: const Icon(Icons.add_circle_rounded),
                    ),
                  ],
                ),
                const SizedBox(height: 8),
                Expanded(
                  child: working.isEmpty
                      ? const Center(child: Text('Список пуст'))
                      : ListView.builder(
                          itemCount: working.length,
                          itemBuilder: (_, i) => ListTile(
                            dense: true,
                            title: Text(working[i]),
                            trailing: IconButton(
                              icon: const Icon(Icons.delete_outline_rounded, size: 18),
                              onPressed: () => setDlg(() => working.removeAt(i)),
                            ),
                          ),
                        ),
                ),
              ],
            ),
          ),
          actions: [
            TextButton(onPressed: () => Navigator.pop(ctx), child: const Text('Отмена')),
            FilledButton(
              onPressed: () {
                onChanged(working);
                Navigator.pop(ctx);
              },
              child: const Text('Сохранить'),
            ),
          ],
        ),
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    final p = activePalette(widget.settings, platformBrightness: MediaQuery.platformBrightnessOf(context));

    final langsLabel = [
      if (_langRu) 'Русский',
      if (_langEn) 'Латиница',
    ].join(', ');

    final body = ListView(
      padding: const EdgeInsets.fromLTRB(16, 4, 16, 96),
      children: [
        // Enable / Select status card
        if (!_kbEnabled || !_kbSelected)
          Padding(
            padding: const EdgeInsets.only(bottom: 14),
            child: _card(
              p,
              Padding(
                padding: const EdgeInsets.all(14),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      !_kbEnabled ? 'Шаг 1: Включи клавиатуру в Android' : 'Шаг 2: Выбери ClassFlow основной',
                      style: TextStyle(fontSize: 13.5, fontWeight: FontWeight.w800, color: p.onBg),
                    ),
                    const SizedBox(height: 8),
                    Row(
                      children: [
                        Expanded(
                          child: FilledButton.icon(
                            onPressed: () async {
                              try {
                                await _channel.invokeMethod<void>(
                                  !_kbEnabled ? 'openKeyboardEnableSettings' : 'openKeyboardPicker',
                                );
                                await Future<void>.delayed(const Duration(milliseconds: 600));
                                _loadAll();
                              } catch (_) {}
                            },
                            icon: const Icon(Icons.keyboard_rounded, size: 18),
                            label: Text(!_kbEnabled ? 'Открыть настройки' : 'Выбрать клавиатуру'),
                          ),
                        ),
                        const SizedBox(width: 8),
                        IconButton(
                          onPressed: _loadAll,
                          tooltip: 'Обновить статус',
                          icon: Icon(Icons.refresh_rounded, color: p.accent),
                        ),
                      ],
                    ),
                  ],
                ),
              ),
            ),
          ),

        // Top promo strip (AI & beta features clearly separated)
        SizedBox(
          height: 102,
          child: ListView(
            scrollDirection: Axis.horizontal,
            children: [
              _promoTile(p, 'Нейросеть исправит ошибки', Icons.auto_fix_high_rounded, const Color(0xFFA855F7)),
              const SizedBox(width: 10),
              _promoTile(p, 'Новое в переводе', Icons.translate_rounded, const Color(0xFF22C55E)),
              const SizedBox(width: 10),
              _promoTile(p, 'Обучение быстрому вводу', Icons.bolt_rounded, const Color(0xFFF59E0B)),
            ],
          ),
        ),
        const SizedBox(height: 16),

        // Popular 2x2 visual cards
        Text(
          'Популярные настройки',
          style: TextStyle(fontSize: 13.5, fontWeight: FontWeight.w800, color: p.muted),
        ),
        const SizedBox(height: 10),
        GridView.count(
          shrinkWrap: true,
          physics: const NeverScrollableScrollPhysics(),
          crossAxisCount: 2,
          mainAxisSpacing: 10,
          crossAxisSpacing: 10,
          childAspectRatio: 1.48,
          children: [
            _popularTile(p, 'Дополнительный ряд с цифрами', _numberRow, Icons.looks_one_rounded, '1 2 3 4',
                () => _update(() => _numberRow = !_numberRow)),
            _popularTile(p, 'Панель редактора', _editorToolbar, Icons.open_with_rounded, '← ↑ ↓ →',
                () => _update(() => _editorToolbar = !_editorToolbar)),
            _popularTile(p, 'Доп. символы — @, #, *', _extraSymbols, Icons.alternate_email_rounded, 'a @ # *',
                () => _update(() => _extraSymbols = !_extraSymbols)),
            _popularTile(p, 'Превью символов', _keyPreview, Icons.text_fields_rounded, '[ В ]',
                () => _update(() => _keyPreview = !_keyPreview)),
          ],
        ),
        const SizedBox(height: 16),

        // Main menu list
        _card(
          p,
          Column(
            children: [
              _rowTile(
                p,
                Icons.auto_awesome_rounded,
                'ИИ-функции',
                'Исправление, перевод, генерация фона',
                () => _openSubPage('ИИ-функции', (p, _) => _card(
                      p,
                      Column(
                        children: [
                          for (final item in [
                            ('Нейросеть исправит ошибки', 'Проверка орфографии и стиля текста'),
                            ('Встроенный переводчик', 'Перевод прямо над клавиатурой'),
                            ('Генератор фона темы', 'Создание картинок по описанию'),
                            ('Быстрые ответы ИИ', 'Короткие подсказки для сообщений'),
                          ])
                            ListTile(
                              title: Text(item.$1, style: TextStyle(fontWeight: FontWeight.w700, color: p.onBg, fontSize: 14)),
                              subtitle: Text(item.$2, style: TextStyle(color: p.muted, fontSize: 12)),
                              trailing: _betaBadge(p),
                            ),
                        ],
                      ),
                    )),
                trailing: _betaBadge(p),
              ),
              const Divider(height: 1),
              _rowTile(
                p,
                Icons.language_rounded,
                'Язык',
                langsLabel.isEmpty ? 'Не выбран' : langsLabel,
                () => _openSubPage('Языки', (p, setLocal) => _card(
                      p,
                      Column(
                        children: [
                          SwitchListTile(
                            title: Text('Русский', style: TextStyle(color: p.onBg, fontWeight: FontWeight.w700)),
                            subtitle: Text('Стандартная (ЙЦУКЕН)', style: TextStyle(color: p.muted, fontSize: 12)),
                            value: _langRu,
                            onChanged: (v) {
                              if (!v && !_langEn) return;
                              _update(() {
                                _langRu = v;
                                if (!v) _activeLang = 'en';
                              });
                              setLocal(() {});
                            },
                          ),
                          const Divider(height: 1),
                          SwitchListTile(
                            title: Text('Латиница', style: TextStyle(color: p.onBg, fontWeight: FontWeight.w700)),
                            subtitle: Text('QWERTY', style: TextStyle(color: p.muted, fontSize: 12)),
                            value: _langEn,
                            onChanged: (v) {
                              if (!v && !_langRu) return;
                              _update(() {
                                _langEn = v;
                                if (!v) _activeLang = 'ru';
                              });
                              setLocal(() {});
                            },
                          ),
                        ],
                      ),
                    )),
              ),
              const Divider(height: 1),
              _rowTile(
                p,
                Icons.palette_rounded,
                'Темы',
                '${_currentTheme.label} · анимации: снег, листья, дождь',
                () => _openSubPage('Темы клавиатуры', (p, setLocal) => Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Row(
                          children: [
                            Expanded(
                              child: OutlinedButton.icon(
                                onPressed: () => _pickCustomPhoto(setLocal),
                                icon: const Icon(Icons.photo_library_rounded, size: 18),
                                label: const Text('Фото на фон'),
                              ),
                            ),
                          ],
                        ),
                        const SizedBox(height: 10),
                        _card(
                          p,
                          ListTile(
                            leading: Icon(Icons.auto_awesome_rounded, color: p.accent),
                            title: Text('Сгенерировать свой фон', style: TextStyle(fontSize: 13.5, fontWeight: FontWeight.w700, color: p.onBg)),
                            trailing: _betaBadge(p),
                          ),
                        ),
                        const SizedBox(height: 16),
                        Text('Анимация на фоне', style: TextStyle(fontSize: 13, fontWeight: FontWeight.w800, color: p.muted)),
                        const SizedBox(height: 8),
                        Wrap(
                          spacing: 8,
                          runSpacing: 8,
                          children: [
                            for (final (id, lbl) in [
                              ('none', 'Без анимации'),
                              ('snow', '❄️ Снег'),
                              ('leaves', '🍂 Листья'),
                              ('rain', '🌧️ Дождь'),
                            ])
                              ChoiceChip(
                                label: Text(lbl),
                                selected: _animEffect == id,
                                onSelected: (_) {
                                  _update(() => _animEffect = id);
                                  setLocal(() {});
                                },
                              ),
                          ],
                        ),
                        const SizedBox(height: 16),
                        Text('Стартовые темы', style: TextStyle(fontSize: 13, fontWeight: FontWeight.w800, color: p.muted)),
                        const SizedBox(height: 8),
                        GridView.builder(
                          shrinkWrap: true,
                          physics: const NeverScrollableScrollPhysics(),
                          itemCount: _kStarterThemes.length,
                          gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
                            crossAxisCount: 2,
                            mainAxisSpacing: 10,
                            crossAxisSpacing: 10,
                            childAspectRatio: 1.55,
                          ),
                          itemBuilder: (_, idx) {
                            final t = _kStarterThemes[idx];
                            final active = _themeId == t.id;
                            return InkWell(
                              borderRadius: BorderRadius.circular(16),
                              onTap: () {
                                _update(() => _themeId = t.id);
                                setLocal(() {});
                              },
                              child: Container(
                                decoration: BoxDecoration(
                                  color: t.bg,
                                  borderRadius: BorderRadius.circular(16),
                                  border: Border.all(
                                    color: active ? const Color(0xFF3B82F6) : Colors.white24,
                                    width: active ? 2.4 : 1,
                                  ),
                                  image: t.asset != null
                                      ? DecorationImage(image: AssetImage(t.asset!), fit: BoxFit.cover)
                                      : null,
                                ),
                                alignment: Alignment.bottomCenter,
                                child: Container(
                                  width: double.infinity,
                                  padding: const EdgeInsets.symmetric(vertical: 5, horizontal: 8),
                                  decoration: BoxDecoration(
                                    color: Colors.black.withValues(alpha: 0.58),
                                    borderRadius: const BorderRadius.vertical(bottom: Radius.circular(14)),
                                  ),
                                  child: Text(
                                    t.label,
                                    textAlign: TextAlign.center,
                                    style: const TextStyle(fontSize: 11.5, fontWeight: FontWeight.w800, color: Colors.white),
                                  ),
                                ),
                              ),
                            );
                          },
                        ),
                      ],
                    )),
              ),
              const Divider(height: 1),
              _rowTile(
                p,
                Icons.aspect_ratio_rounded,
                'Внешний вид',
                'Высота $_heightDp dp · отступ $_bottomPaddingDp dp',
                () => _openSubPage('Внешний вид', (p, setLocal) => _card(
                      p,
                      Padding(
                        padding: const EdgeInsets.all(16),
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            Text('Высота клавиатуры: $_heightDp dp', style: TextStyle(color: p.onBg, fontWeight: FontWeight.w700)),
                            Slider(
                              value: _heightDp.toDouble(),
                              min: 210,
                              max: 340,
                              onChanged: (v) {
                                setLocal(() => _heightDp = v.round());
                                setState(() => _heightDp = v.round());
                              },
                              onChangeEnd: (_) => _save(),
                            ),
                            Text('Нижний отступ: $_bottomPaddingDp dp', style: TextStyle(color: p.onBg, fontWeight: FontWeight.w700)),
                            Slider(
                              value: _bottomPaddingDp.toDouble(),
                              min: 0,
                              max: 36,
                              onChanged: (v) {
                                setLocal(() => _bottomPaddingDp = v.round());
                                setState(() => _bottomPaddingDp = v.round());
                              },
                              onChangeEnd: (_) => _save(),
                            ),
                            Text('Непрозрачность клавиш: $_keyAlphaPercent%', style: TextStyle(color: p.onBg, fontWeight: FontWeight.w700)),
                            Slider(
                              value: _keyAlphaPercent.toDouble(),
                              min: 35,
                              max: 100,
                              onChanged: (v) {
                                setLocal(() => _keyAlphaPercent = v.round());
                                setState(() => _keyAlphaPercent = v.round());
                              },
                              onChangeEnd: (_) => _save(),
                            ),
                          ],
                        ),
                      ),
                    )),
              ),
              const Divider(height: 1),
              _rowTile(
                p,
                Icons.volume_up_rounded,
                'Звук и вибрация',
                'Виброотклик: ${_haptic ? "вкл" : "выкл"} · звук: ${_sound ? "вкл" : "выкл"}',
                () => _openSubPage('Звук и вибрация', (p, setLocal) => _card(
                      p,
                      Column(
                        children: [
                          SwitchListTile(
                            title: Text('Виброотклик клавиш', style: TextStyle(color: p.onBg, fontWeight: FontWeight.w700)),
                            value: _haptic,
                            onChanged: (v) {
                              _update(() => _haptic = v);
                              setLocal(() {});
                            },
                          ),
                          const Divider(height: 1),
                          SwitchListTile(
                            title: Text('Звук клавиш', style: TextStyle(color: p.onBg, fontWeight: FontWeight.w700)),
                            value: _sound,
                            onChanged: (v) {
                              _update(() => _sound = v);
                              setLocal(() {});
                            },
                          ),
                        ],
                      ),
                    )),
              ),
              const Divider(height: 1),
              _rowTile(
                p,
                Icons.keyboard_alt_rounded,
                'Клавиши',
                'Ряд с цифрами, запятая, глобус, доп. символы',
                () => _openSubPage('Клавиши', (p, setLocal) => _card(
                      p,
                      Column(
                        children: [
                          SwitchListTile(
                            title: Text('Управление курсором', style: TextStyle(color: p.onBg, fontWeight: FontWeight.w700)),
                            subtitle: Text('Свайп по пробелу для перемещения курсора', style: TextStyle(color: p.muted, fontSize: 12)),
                            value: _cursorSwipe,
                            onChanged: (v) { _update(() => _cursorSwipe = v); setLocal(() {}); },
                          ),
                          SwitchListTile(
                            title: Text('Кнопка смены языка (глобус)', style: TextStyle(color: p.onBg, fontWeight: FontWeight.w700)),
                            value: _showGlobe,
                            onChanged: (v) { _update(() => _showGlobe = v); setLocal(() {}); },
                          ),
                          SwitchListTile(
                            title: Text('Глобус слева', style: TextStyle(color: p.onBg, fontWeight: FontWeight.w700)),
                            value: _globeLeft,
                            onChanged: (v) { _update(() => _globeLeft = v); setLocal(() {}); },
                          ),
                          SwitchListTile(
                            title: Text('Запятая на отдельной клавише', style: TextStyle(color: p.onBg, fontWeight: FontWeight.w700)),
                            value: _separateComma,
                            onChanged: (v) { _update(() => _separateComma = v); setLocal(() {}); },
                          ),
                          SwitchListTile(
                            title: Text('Запятая справа от глобуса', style: TextStyle(color: p.onBg, fontWeight: FontWeight.w700)),
                            value: _commaRightOfGlobe,
                            onChanged: (v) { _update(() => _commaRightOfGlobe = v); setLocal(() {}); },
                          ),
                          SwitchListTile(
                            title: Text('Дополнительный ряд с цифрами', style: TextStyle(color: p.onBg, fontWeight: FontWeight.w700)),
                            value: _numberRow,
                            onChanged: (v) { _update(() => _numberRow = v); setLocal(() {}); },
                          ),
                          SwitchListTile(
                            title: Text('Превью символов', style: TextStyle(color: p.onBg, fontWeight: FontWeight.w700)),
                            value: _keyPreview,
                            onChanged: (v) { _update(() => _keyPreview = v); setLocal(() {}); },
                          ),
                          SwitchListTile(
                            title: Text('Дополнительные символы (@, #, *)', style: TextStyle(color: p.onBg, fontWeight: FontWeight.w700)),
                            value: _extraSymbols,
                            onChanged: (v) { _update(() => _extraSymbols = v); setLocal(() {}); },
                          ),
                          SwitchListTile(
                            title: Text('Панель редактора', style: TextStyle(color: p.onBg, fontWeight: FontWeight.w700)),
                            value: _editorToolbar,
                            onChanged: (v) { _update(() => _editorToolbar = v); setLocal(() {}); },
                          ),
                        ],
                      ),
                    )),
              ),
              const Divider(height: 1),
              _rowTile(
                p,
                Icons.spellcheck_rounded,
                'Ввод текста',
                'Автоисправление',
                () => _openSubPage('Ввод текста', (p, _) => _card(
                      p,
                      ListTile(
                        title: Text('Автоисправление', style: TextStyle(color: p.onBg, fontWeight: FontWeight.w700)),
                        subtitle: Text('Умное исправление опечаток при вводе', style: TextStyle(color: p.muted, fontSize: 12)),
                        trailing: _betaBadge(p),
                      ),
                    )),
                trailing: _betaBadge(p),
              ),
              const Divider(height: 1),
              _rowTile(
                p,
                Icons.touch_app_rounded,
                'Жесты и голос',
                'Свайп по пробелу, удаление слов, голос',
                () => _openSubPage('Жесты и голос', (p, setLocal) => _card(
                      p,
                      Column(
                        children: [
                          SwitchListTile(
                            title: Text('Переключение языков по пробелу', style: TextStyle(color: p.onBg, fontWeight: FontWeight.w700)),
                            value: _spaceLangSwipe,
                            onChanged: (v) { _update(() => _spaceLangSwipe = v); setLocal(() {}); },
                          ),
                          SwitchListTile(
                            title: Text('Удаление жестами', style: TextStyle(color: p.onBg, fontWeight: FontWeight.w700)),
                            subtitle: Text('Удалять целые слова свайпом от Backspace', style: TextStyle(color: p.muted, fontSize: 12)),
                            value: _backspaceWordSwipe,
                            onChanged: (v) { _update(() => _backspaceWordSwipe = v); setLocal(() {}); },
                          ),
                          const Divider(height: 1),
                          ListTile(
                            title: Text('Голосовой ввод', style: TextStyle(color: p.onBg, fontWeight: FontWeight.w700)),
                            trailing: _betaBadge(p),
                          ),
                          ListTile(
                            title: Text('Знаки препинания при диктовке', style: TextStyle(color: p.onBg, fontWeight: FontWeight.w700)),
                            trailing: _betaBadge(p),
                          ),
                          ListTile(
                            title: Text('Включить swipe-ввод', style: TextStyle(color: p.onBg, fontWeight: FontWeight.w700)),
                            trailing: _betaBadge(p),
                          ),
                        ],
                      ),
                    )),
              ),
              const Divider(height: 1),
              _rowTile(
                p,
                Icons.view_agenda_rounded,
                'Верхняя панель',
                'Буфер обмена, подсказки, дополнительные функции',
                () => _openSubPage('Верхняя панель', (p, setLocal) => _card(
                      p,
                      Column(
                        children: [
                          SwitchListTile(
                            title: Text('Показывать верхнюю панель', style: TextStyle(color: p.onBg, fontWeight: FontWeight.w700)),
                            value: _suggestionBar,
                            onChanged: (v) { _update(() => _suggestionBar = v); setLocal(() {}); },
                          ),
                          SwitchListTile(
                            title: Text('Буфер обмена', style: TextStyle(color: p.onBg, fontWeight: FontWeight.w700)),
                            value: _clipboardEnabled,
                            onChanged: (v) { _update(() => _clipboardEnabled = v); setLocal(() {}); },
                          ),
                          ListTile(
                            title: Text('Очистить историю буфера обмена', style: TextStyle(color: p.onBg, fontSize: 14)),
                            trailing: const Icon(Icons.delete_outline_rounded),
                            onTap: () async {
                              try {
                                await _channel.invokeMethod<void>('clearKeyboardClipboard');
                                if (!mounted) return;
                                ScaffoldMessenger.of(context).showSnackBar(
                                  const SnackBar(content: Text('Буфер обмена клавиатуры очищен')),
                                );
                              } catch (_) {}
                            },
                          ),
                          const Divider(height: 1),
                          for (final lbl in [
                            'Подсказки слов',
                            'Подсказки эмодзи',
                            'Подсказывать email-адреса',
                            'Подсказывать контакты',
                            'Переводчик и поиск в панели',
                          ])
                            ListTile(
                              title: Text(lbl, style: TextStyle(color: p.onBg, fontSize: 13.5, fontWeight: FontWeight.w600)),
                              trailing: _betaBadge(p),
                            ),
                        ],
                      ),
                    )),
              ),
              const Divider(height: 1),
              _rowTile(
                p,
                Icons.person_outline_rounded,
                'Персонализация',
                'Словарь, блокировка слов',
                () => _openSubPage('Персонализация', (p, setLocal) => _card(
                      p,
                      Column(
                        children: [
                          SwitchListTile(
                            title: Text('Запоминание ввода', style: TextStyle(color: p.onBg, fontWeight: FontWeight.w700)),
                            subtitle: Text('Пароли никогда не сохраняются', style: TextStyle(color: p.muted, fontSize: 12)),
                            value: _learnWords,
                            onChanged: (v) { _update(() => _learnWords = v); setLocal(() {}); },
                          ),
                          SwitchListTile(
                            title: Text('Блокировка нецензурных слов', style: TextStyle(color: p.onBg, fontWeight: FontWeight.w700)),
                            value: _blockProfanity,
                            onChanged: (v) { _update(() => _blockProfanity = v); setLocal(() {}); },
                          ),
                          const Divider(height: 1),
                          ListTile(
                            title: Text('Редактировать чёрный список (${_blacklist.length})', style: TextStyle(color: p.onBg, fontSize: 14)),
                            trailing: Icon(Icons.chevron_right_rounded, color: p.muted),
                            onTap: () => _editWordListDialog('Чёрный список', _blacklist, (next) {
                              _update(() => _blacklist = next);
                              setLocal(() {});
                            }),
                          ),
                          ListTile(
                            title: Text('Персональный словарь (${_customWords.length})', style: TextStyle(color: p.onBg, fontSize: 14)),
                            trailing: Icon(Icons.chevron_right_rounded, color: p.muted),
                            onTap: () => _editWordListDialog('Персональный словарь', _customWords, (next) {
                              _update(() => _customWords = next);
                              setLocal(() {});
                            }),
                          ),
                          ListTile(
                            title: const Text('Очистить персональный словарь', style: TextStyle(color: Color(0xFFEF4444), fontSize: 14)),
                            onTap: () async {
                              try {
                                await _channel.invokeMethod<void>('clearKeyboardDictionary');
                                _update(() => _customWords = []);
                                setLocal(() {});
                              } catch (_) {}
                            },
                          ),
                        ],
                      ),
                    )),
              ),
              const Divider(height: 1),
              _rowTile(
                p,
                Icons.info_outline_rounded,
                'О приложении',
                'ClassFlow Клавиатура · v2.8.0 (v4.8)',
                () => _openSubPage('О клавиатуре', (p, _) => _card(
                      p,
                      Padding(
                        padding: const EdgeInsets.all(24),
                        child: Column(
                          children: [
                            Container(
                              width: 72,
                              height: 72,
                              decoration: BoxDecoration(
                                color: const Color(0xFF3B82F6).withValues(alpha: 0.2),
                                borderRadius: BorderRadius.circular(20),
                              ),
                              child: const Icon(Icons.keyboard_rounded, size: 38, color: Color(0xFF3B82F6)),
                            ),
                            const SizedBox(height: 14),
                            Text('ClassFlow Клавиатура', style: TextStyle(fontSize: 18, fontWeight: FontWeight.w800, color: p.onBg)),
                            const SizedBox(height: 4),
                            Text('Версия 2.8.0 (v4.8) · Нативный Kotlin', style: TextStyle(fontSize: 12.5, color: p.muted)),
                          ],
                        ),
                      ),
                    )),
              ),
            ],
          ),
        ),
      ],
    );

    return _wrapWithFab(p, body, 'Клавиатура');
  }
}

class _PreviewParticles extends StatefulWidget {
  final String effect;
  const _PreviewParticles({required this.effect});

  @override
  State<_PreviewParticles> createState() => _PreviewParticlesState();
}

class _PreviewParticlesState extends State<_PreviewParticles> with SingleTickerProviderStateMixin {
  late final AnimationController _ctrl;

  @override
  void initState() {
    super.initState();
    _ctrl = AnimationController(vsync: this, duration: const Duration(seconds: 6))..repeat();
  }

  @override
  void dispose() {
    _ctrl.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return AnimatedBuilder(
      animation: _ctrl,
      builder: (_, __) => CustomPaint(
        painter: _PreviewParticlesPainter(widget.effect, _ctrl.value),
      ),
    );
  }
}

class _PreviewParticlesPainter extends CustomPainter {
  final String effect;
  final double t;
  _PreviewParticlesPainter(this.effect, this.t);

  @override
  void paint(Canvas canvas, Size size) {
    final rng = math.Random(17 + effect.hashCode);
    final count = effect == 'rain' ? 24 : (effect == 'leaves' ? 10 : 18);
    final paint = Paint()..isAntiAlias = true;
    const leaves = [Color(0xFFF472B6), Color(0xFFFB923C), Color(0xFFFACC15), Color(0xFFF87171)];

    for (int i = 0; i < count; i++) {
      final baseX = rng.nextDouble() * size.width;
      final baseY = rng.nextDouble() * size.height;
      final speed = 0.6 + rng.nextDouble() * 0.8;
      final y = (baseY + t * size.height * speed * (effect == 'rain' ? 2.2 : 1.0)) % size.height;
      final sway = math.sin(t * 2 * math.pi + i) * (effect == 'rain' ? 2 : 10);
      final x = (baseX + sway) % size.width;

      if (effect == 'rain') {
        paint.color = const Color(0xFFBAE6FD).withValues(alpha: 0.45);
        paint.strokeWidth = 1.4;
        canvas.drawLine(Offset(x, y), Offset(x - 3, y + 12), paint);
      } else if (effect == 'leaves') {
        paint.color = leaves[i % leaves.length].withValues(alpha: 0.72);
        canvas.save();
        canvas.translate(x, y);
        canvas.rotate(t * 2 * math.pi + i);
        canvas.drawOval(Rect.fromCenter(center: Offset.zero, width: 10, height: 6), paint);
        canvas.restore();
      } else {
        paint.color = Colors.white.withValues(alpha: 0.62);
        canvas.drawCircle(Offset(x, y), 1.8 + (i % 3) * 0.8, paint);
      }
    }
  }

  @override
  bool shouldRepaint(covariant _PreviewParticlesPainter old) => old.t != t || old.effect != effect;
}
