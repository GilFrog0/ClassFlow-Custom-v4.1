import 'package:flutter/material.dart';
import '../models/classflow_models.dart';
import '../theme/palettes.dart';
import '../utils/theme_helper.dart';
import '../widgets/mascot_badge.dart';

class HubHomeScreen extends StatefulWidget {
  const HubHomeScreen({
    super.key,
    required this.settings,
    required this.onOpenSchool,
    required this.onOpenWidgets,
    required this.onOpenGames,
    required this.onOpenMods,
    required this.onOpenThemes,
    required this.onOpenSettings,
    required this.onOpenFluidEasterEgg,
    required this.onEditTitle,
  });

  final AppSettings settings;
  final VoidCallback onOpenSchool;
  final VoidCallback onOpenWidgets;
  final VoidCallback onOpenGames;
  final VoidCallback onOpenMods;
  final VoidCallback onOpenThemes;
  final VoidCallback onOpenSettings;
  final VoidCallback onOpenFluidEasterEgg;
  final VoidCallback onEditTitle;

  @override
  State<HubHomeScreen> createState() => _HubHomeScreenState();
}

class _HubHomeScreenState extends State<HubHomeScreen> {
  int _secretTaps = 0;
  DateTime _lastTap = DateTime.fromMillisecondsSinceEpoch(0);

  void _handleMascotTap() {
    final now = DateTime.now();
    if (now.difference(_lastTap).inMilliseconds > 1800) {
      _secretTaps = 0;
    }
    _lastTap = now;
    _secretTaps++;
    if (_secretTaps >= 7) {
      _secretTaps = 0;
      _showSecretSheet();
      return;
    }
    if (_secretTaps == 1) {
      widget.onOpenThemes();
    }
  }

  void _showSecretSheet() {
    final p = activePalette(widget.settings,
        platformBrightness: MediaQuery.platformBrightnessOf(context));
    showModalBottomSheet<void>(
      context: context,
      backgroundColor: p.surfaceSolid,
      shape: const RoundedRectangleBorder(
        borderRadius: BorderRadius.vertical(top: Radius.circular(24)),
      ),
      builder: (ctx) => SafeArea(
        child: Padding(
          padding: const EdgeInsets.fromLTRB(20, 18, 20, 22),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              Container(
                width: double.infinity,
                padding: const EdgeInsets.all(18),
                decoration: BoxDecoration(
                  color: const Color(0xFF0A0F0D),
                  borderRadius: BorderRadius.circular(22),
                  border: Border.all(
                    color: const Color(0xFF22C55E).withValues(alpha: 0.45),
                  ),
                ),
                child: const Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      'SECRET · 7 CLICKS UNLOCKED',
                      style: TextStyle(
                        fontFamily: 'ClassFlowMono',
                        fontSize: 11,
                        fontWeight: FontWeight.w700,
                        color: Color(0xFF4ADE80),
                        letterSpacing: 1.2,
                      ),
                    ),
                    SizedBox(height: 8),
                    Text(
                      'cat_widgets',
                      style: TextStyle(
                        color: Colors.white,
                        fontSize: 18,
                        fontWeight: FontWeight.w800,
                      ),
                    ),
                    SizedBox(height: 4),
                    Text(
                      'Зажми плитку «ТЕМЫ» на главной — откроется интерактивная жидкость.',
                      style: TextStyle(color: Color(0xFF94A3B8), fontSize: 12.5, height: 1.4),
                    ),
                  ],
                ),
              ),
              const SizedBox(height: 14),
              FilledButton.icon(
                onPressed: () {
                  Navigator.of(ctx).pop();
                  widget.onOpenFluidEasterEgg();
                },
                icon: const Icon(Icons.water_drop_rounded),
                label: const Text('Открыть интерактивную жидкость'),
              ),
            ],
          ),
        ),
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    final p = activePalette(widget.settings,
        platformBrightness: MediaQuery.platformBrightnessOf(context));
    final ts = widget.settings.themeSettings;
    final title = (widget.settings.appTitle.isEmpty || widget.settings.appTitle == 'ClassFlow')
        ? 'ГЛАВНАЯ'
        : widget.settings.appTitle.toUpperCase();

    final tiles = [
      _HubTile(
        label: 'ШКОЛА',
        icon: Icons.school_rounded,
        accent: const Color(0xFF3B82F6),
        onTap: widget.onOpenSchool,
      ),
      _HubTile(
        label: 'ВИДЖЕТЫ',
        icon: Icons.widgets_rounded,
        accent: const Color(0xFF8B5CF6),
        onTap: widget.onOpenWidgets,
      ),
      _HubTile(
        label: 'ИГРЫ',
        icon: Icons.sports_esports_rounded,
        accent: const Color(0xFF10B981),
        onTap: widget.onOpenGames,
      ),
      _HubTile(
        label: 'МОДЫ',
        icon: Icons.extension_rounded,
        accent: const Color(0xFFF59E0B),
        onTap: widget.onOpenMods,
      ),
      _HubTile(
        label: 'ТЕМЫ',
        icon: Icons.palette_rounded,
        accent: const Color(0xFFEC4899),
        onTap: widget.onOpenThemes,
        onLongPress: widget.onOpenFluidEasterEgg,
      ),
      _HubTile(
        label: 'НАСТРОЙКИ',
        icon: Icons.settings_rounded,
        accent: const Color(0xFF94A3B8),
        onTap: widget.onOpenSettings,
      ),
    ];

    return SafeArea(
      child: Padding(
        padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 10),
        child: Column(
          children: [
            SizedBox(
              height: 48,
              child: Stack(
                alignment: Alignment.center,
                children: [
                  Align(
                    alignment: Alignment.centerLeft,
                    child: MascotBadge(
                      palette: p,
                      size: 38,
                      onTap: _handleMascotTap,
                    ),
                  ),
                  GestureDetector(
                    onTap: widget.onEditTitle,
                    onLongPress: _showSecretSheet,
                    child: Text(
                      title,
                      maxLines: 1,
                      overflow: TextOverflow.ellipsis,
                      style: TextStyle(
                        fontSize: 18,
                        fontWeight: FontWeight.w800,
                        letterSpacing: 1.6,
                        color: p.onBg,
                      ),
                    ),
                  ),
                ],
              ),
            ),
            const SizedBox(height: 18),
            Expanded(
              child: GridView.builder(
                physics: const BouncingScrollPhysics(),
                itemCount: tiles.length,
                gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
                  crossAxisCount: 2,
                  mainAxisSpacing: 14,
                  crossAxisSpacing: 14,
                  childAspectRatio: 1.18,
                ),
                itemBuilder: (context, idx) {
                  final tile = tiles[idx];
                  return _HubCard(
                    tile: tile,
                    palette: p,
                    cardAlpha: ts.cardAlpha,
                    radius: ts.radiusValue(20).clamp(6.0, 28.0),
                  );
                },
              ),
            ),
          ],
        ),
      ),
    );
  }
}

class _HubTile {
  const _HubTile({
    required this.label,
    required this.icon,
    required this.accent,
    required this.onTap,
    this.onLongPress,
  });

  final String label;
  final IconData icon;
  final Color accent;
  final VoidCallback onTap;
  final VoidCallback? onLongPress;
}

class _HubCard extends StatelessWidget {
  const _HubCard({
    required this.tile,
    required this.palette,
    required this.cardAlpha,
    required this.radius,
  });

  final _HubTile tile;
  final ThemePalette palette;
  final double cardAlpha;
  final double radius;

  @override
  Widget build(BuildContext context) {
    return Material(
      color: Colors.transparent,
      child: InkWell(
        onTap: tile.onTap,
        onLongPress: tile.onLongPress,
        borderRadius: BorderRadius.circular(radius),
        child: Ink(
          decoration: BoxDecoration(
            color: palette.surfaceSolid.withValues(alpha: cardAlpha),
            borderRadius: BorderRadius.circular(radius),
            border: Border.all(color: palette.borderSubtle, width: 1),
          ),
          child: ClipRRect(
            borderRadius: BorderRadius.circular(radius),
            child: Stack(
              children: [
                Positioned(
                  right: -18,
                  top: -18,
                  child: Container(
                    width: 104,
                    height: 104,
                    decoration: BoxDecoration(
                      shape: BoxShape.circle,
                      color: tile.accent.withValues(alpha: 0.14),
                    ),
                    child: Center(
                      child: Container(
                        width: 54,
                        height: 54,
                        margin: const EdgeInsets.only(right: 14, top: 14),
                        decoration: BoxDecoration(
                          color: tile.accent.withValues(alpha: 0.22),
                          borderRadius: BorderRadius.circular(16),
                        ),
                        child: Icon(
                          tile.icon,
                          size: 28,
                          color: tile.accent,
                        ),
                      ),
                    ),
                  ),
                ),
                Positioned(
                  left: 16,
                  right: 16,
                  bottom: 18,
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      Container(
                        width: 34,
                        height: 4,
                        decoration: BoxDecoration(
                          color: tile.accent,
                          borderRadius: BorderRadius.circular(4),
                        ),
                      ),
                      const SizedBox(height: 10),
                      Text(
                        tile.label,
                        maxLines: 1,
                        overflow: TextOverflow.ellipsis,
                        style: TextStyle(
                          fontSize: 15,
                          fontWeight: FontWeight.w800,
                          letterSpacing: 0.7,
                          color: palette.onBg,
                        ),
                      ),
                    ],
                  ),
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }
}
