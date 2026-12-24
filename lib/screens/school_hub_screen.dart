import 'package:flutter/material.dart';
import '../models/classflow_models.dart';
import '../services/storage_service.dart';
import '../utils/theme_helper.dart';
import '../widgets/floating_nav_bar.dart';
import '../widgets/themed_background.dart';
import 'chat_screen.dart';
import 'home_screen.dart';
import 'schedule_screen.dart';
import 'settings_screen.dart';

class SchoolHubScreen extends StatefulWidget {
  const SchoolHubScreen({
    super.key,
    required this.settings,
    required this.storage,
    required this.now,
    required this.schedule,
    required this.bells,
    required this.onUpdateSchedule,
    required this.onUpdateBells,
    required this.onUpdateSettings,
    required this.onToggleHomework,
  });

  final AppSettings settings;
  final StorageService storage;
  final DateTime now;
  final WeeklySchedule schedule;
  final List<BellSlot> bells;
  final ValueChanged<WeeklySchedule> onUpdateSchedule;
  final ValueChanged<List<BellSlot>> onUpdateBells;
  final ValueChanged<AppSettings> onUpdateSettings;
  final void Function(WeekdayKey day, String lessonId) onToggleHomework;

  @override
  State<SchoolHubScreen> createState() => _SchoolHubScreenState();
}

class _SchoolHubScreenState extends State<SchoolHubScreen> {
  int _tab = 0;
  List<ChatMessage> _messages = [];
  String _initialPrompt = '';

  @override
  void initState() {
    super.initState();
    _messages = widget.storage.loadChatHistory();
  }

  void _updateMessages(List<ChatMessage> next) {
    setState(() => _messages = next);
    widget.storage.saveChatHistory(next);
  }

  @override
  Widget build(BuildContext context) {
    final p = activePalette(widget.settings,
        platformBrightness: MediaQuery.platformBrightnessOf(context));
    final ts = widget.settings.themeSettings;

    final title = switch (_tab) {
      0 => 'ШКОЛА',
      1 => 'УРОКИ',
      2 => 'ИИ ПОМОЩНИК',
      _ => 'НАСТРОЙКИ',
    };

    final body = switch (_tab) {
      0 => HomeScreen(
          settings: widget.settings,
          now: widget.now,
          schedule: widget.schedule,
          bells: widget.bells,
          onNavigateTab: (t) {
            if (t == TabId.schedule) {
              setState(() => _tab = 1);
            } else if (t == TabId.chat) {
              setState(() => _tab = 2);
            }
          },
          onToggleHomework: widget.onToggleHomework,
        ),
      1 => ScheduleScreen(
          settings: widget.settings,
          storage: widget.storage,
          now: widget.now,
          schedule: widget.schedule,
          bells: widget.bells,
          onUpdateSchedule: widget.onUpdateSchedule,
          onUpdateBells: widget.onUpdateBells,
          onUpdateSettings: widget.onUpdateSettings,
        ),
      2 => ChatScreen(
          settings: widget.settings,
          storage: widget.storage,
          messages: _messages,
          onUpdateMessages: _updateMessages,
          onUpdateSettings: widget.onUpdateSettings,
          initialPrompt: _initialPrompt,
          onClearInitialPrompt: () {
            if (_initialPrompt.isNotEmpty) {
              setState(() => _initialPrompt = '');
            }
          },
          onOpenSettings: () => setState(() => _tab = 3),
        ),
      _ => SettingsScreen(
          settings: widget.settings,
          storage: widget.storage,
          schedule: widget.schedule,
          onUpdateSettings: widget.onUpdateSettings,
          onImportSchedule: widget.onUpdateSchedule,
          onApplyBells: widget.onUpdateBells,
          onOpenThemes: () => Navigator.of(context).pop(),
          onOpenWidgets: () => Navigator.of(context).pop(),
          onResetAll: () => Navigator.of(context).pop(),
        ),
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
            title,
            style: TextStyle(
              fontSize: 16,
              fontWeight: FontWeight.w800,
              letterSpacing: 1.4,
              color: p.onBg,
            ),
          ),
        ),
        body: body,
        bottomNavigationBar: FloatingNavBar(
          palette: p,
          style: ts.navStyle,
          blurSigma: ts.navBlur,
          opacity: ts.navOpacity,
          rimOpacity: ts.navRimOpacity,
          showLabels: ts.navShowLabels,
          selectedIndex: _tab,
          onSelected: (i) => setState(() => _tab = i),
          items: const [
            FloatingNavItem(
              icon: Icons.home_outlined,
              activeIcon: Icons.home_rounded,
              label: 'Главная',
            ),
            FloatingNavItem(
              icon: Icons.calendar_today_outlined,
              activeIcon: Icons.calendar_today_rounded,
              label: 'Уроки',
            ),
            FloatingNavItem(
              icon: Icons.auto_awesome_outlined,
              activeIcon: Icons.auto_awesome_rounded,
              label: 'ИИ',
            ),
            FloatingNavItem(
              icon: Icons.settings_outlined,
              activeIcon: Icons.settings_rounded,
              label: 'Настройки',
            ),
          ],
        ),
      ),
    );
  }
}
