import 'dart:ui';
import 'package:flutter/material.dart';
import '../models/theme_settings.dart';
import '../theme/palettes.dart';

class FloatingNavItem {
  const FloatingNavItem({
    required this.icon,
    required this.label,
    this.activeIcon,
    this.activeColor,
  });

  final IconData icon;
  final IconData? activeIcon;
  final String label;
  final Color? activeColor;
}

class FloatingNavBar extends StatelessWidget {
  const FloatingNavBar({
    super.key,
    required this.items,
    required this.selectedIndex,
    required this.onSelected,
    required this.palette,
    required this.style,
    this.scrollable = false,
    this.blurSigma = 14.0,
    this.opacity = 0.56,
    this.rimOpacity = 0.22,
    this.showLabels = true,
  });

  final List<FloatingNavItem> items;
  final int selectedIndex;
  final ValueChanged<int> onSelected;
  final ThemePalette palette;
  final NavBarStyle style;
  final bool scrollable;
  final double blurSigma;
  final double opacity;
  final double rimOpacity;
  final bool showLabels;

  @override
  Widget build(BuildContext context) {
    final isLiquid = style == NavBarStyle.liquidGlass || style == NavBarStyle.glass;
    final radius = switch (style) {
      NavBarStyle.liquidGlass => 40.0,
      NavBarStyle.capsule => 34.0,
      NavBarStyle.glass => 28.0,
      NavBarStyle.soft => 18.0,
      NavBarStyle.square => 8.0,
    };

    final bgAlpha = style == NavBarStyle.liquidGlass
        ? opacity.clamp(0.2, 0.96)
        : style == NavBarStyle.glass
            ? 0.62
            : 0.96;

    final rowChildren = List<Widget>.generate(items.length, (i) {
      final item = items[i];
      final active = i == selectedIndex;
      final accent = item.activeColor ?? palette.accent;

      final activeDecoration = style == NavBarStyle.liquidGlass
          ? BoxDecoration(
              gradient: LinearGradient(
                begin: Alignment.topCenter,
                end: Alignment.bottomCenter,
                colors: [
                  Colors.white.withValues(alpha: active ? 0.22 : 0.0),
                  Colors.white.withValues(alpha: active ? 0.08 : 0.0),
                ],
              ),
              borderRadius: BorderRadius.circular(radius - 6),
              border: active
                  ? Border.all(
                      color: Colors.white.withValues(alpha: (rimOpacity + 0.14).clamp(0.0, 0.7)),
                      width: 0.9,
                    )
                  : null,
              boxShadow: active
                  ? [
                      BoxShadow(
                        color: Colors.black.withValues(alpha: 0.26),
                        blurRadius: 10,
                        offset: const Offset(0, 3),
                      ),
                    ]
                  : null,
            )
          : BoxDecoration(
              color: active ? accent.withValues(alpha: 0.18) : Colors.transparent,
              borderRadius: BorderRadius.circular(radius - 6),
            );

      final inactiveColor = style == NavBarStyle.liquidGlass
          ? Colors.white.withValues(alpha: 0.92)
          : palette.muted;

      final pill = AnimatedContainer(
        duration: const Duration(milliseconds: 220),
        curve: Curves.easeOutCubic,
        padding: EdgeInsets.symmetric(
          horizontal: scrollable ? 16 : 8,
          vertical: showLabels ? 9 : 12,
        ),
        decoration: activeDecoration,
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            Icon(
              active ? (item.activeIcon ?? item.icon) : item.icon,
              size: style == NavBarStyle.liquidGlass ? 22 : 20,
              color: active ? accent : inactiveColor,
            ),
            if (showLabels) ...[
              const SizedBox(height: 3),
              Text(
                item.label,
                maxLines: 1,
                overflow: TextOverflow.ellipsis,
                style: TextStyle(
                  fontSize: 10.5,
                  fontWeight: active ? FontWeight.w700 : FontWeight.w500,
                  color: active ? accent : inactiveColor,
                ),
              ),
            ],
          ],
        ),
      );

      final btn = GestureDetector(
        behavior: HitTestBehavior.opaque,
        onTap: () => onSelected(i),
        child: pill,
      );

      return scrollable
          ? Padding(
              padding: const EdgeInsets.symmetric(horizontal: 2),
              child: btn,
            )
          : Expanded(child: btn);
    });

    final innerContent = Container(
      padding: const EdgeInsets.symmetric(horizontal: 6, vertical: 6),
      decoration: BoxDecoration(
        gradient: style == NavBarStyle.liquidGlass
            ? LinearGradient(
                begin: Alignment.topLeft,
                end: Alignment.bottomRight,
                colors: [
                  const Color(0xFF282A30).withValues(alpha: bgAlpha),
                  const Color(0xFF14161B).withValues(alpha: (bgAlpha + 0.14).clamp(0.0, 0.96)),
                ],
              )
            : null,
        color: style == NavBarStyle.liquidGlass
            ? null
            : palette.surfaceSolid.withValues(alpha: bgAlpha),
        borderRadius: BorderRadius.circular(radius),
        border: Border.all(
          color: isLiquid
              ? Colors.white.withValues(alpha: rimOpacity.clamp(0.0, 0.6))
              : palette.borderSubtle,
          width: style == NavBarStyle.liquidGlass ? 1.1 : 1.0,
        ),
      ),
      child: scrollable
          ? SingleChildScrollView(
              scrollDirection: Axis.horizontal,
              child: Row(
                mainAxisSize: MainAxisSize.min,
                children: rowChildren,
              ),
            )
          : Row(children: rowChildren),
    );

    final bar = isLiquid
        ? ClipRRect(
            borderRadius: BorderRadius.circular(radius),
            child: BackdropFilter(
              filter: ImageFilter.blur(
                sigmaX: style == NavBarStyle.liquidGlass ? blurSigma : 10,
                sigmaY: style == NavBarStyle.liquidGlass ? blurSigma : 10,
              ),
              child: innerContent,
            ),
          )
        : innerContent;

    return SafeArea(
      top: false,
      child: Padding(
        padding: const EdgeInsets.fromLTRB(14, 4, 14, 12),
        child: DecoratedBox(
          decoration: BoxDecoration(
            borderRadius: BorderRadius.circular(radius),
            boxShadow: [
              BoxShadow(
                color: Colors.black.withValues(alpha: 0.36),
                blurRadius: 20,
                offset: const Offset(0, 8),
              ),
            ],
          ),
          child: bar,
        ),
      ),
    );
  }
}
