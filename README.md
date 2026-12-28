# cat_widgets (v5.6 · `3.6.0+27`)

Flutter + нативный Kotlin Android-проект с набором кастомизируемых виджетов рабочего стола (включая единый движок стилей, Speedtest, кольца батареи с Bluetooth, адаптивную Яндекс Музыку 4×1 и модульный Стек-виджет).

> **Безопасность:** приватный ключ подписи (`.jks`, `key.txt`, `key.properties`) **не** включён в этот проект. Для локальной release-сборки создайте собственный keystore.

---

## Структура проекта

```text
ClassFlow-main/
├── pubspec.yaml                       # Версия 3.6.0+27 и зависимости Flutter
├── lib/
│   ├── main.dart                      # Точка входа приложения
│   └── screens/
│       ├── widgets_hub_screen.dart    # Центр управления виджетами (Стек, Speedtest, Батарея, Музыка, Школа, др.)
│       ├── mods_screen.dart           # Локальные JSON-моды и обновлённый kClassFlowModAiPrompt
│       └── ...                        # Прочие экраны приложения
└── android/
    ├── app/
    │   ├── build.gradle.kts         # Конфигурация Gradle-модуля app
    │   └── src/main/
    │       ├── AndroidManifest.xml    # Разрешения и все AppWidgetProvider-ресиверы
    │       ├── kotlin/com/classflow/classflow/
    │       │   ├── MainActivity.kt    # MethodChannel "com.classflow.app/widgets" + runtime-запросы разрешений
    │       │   └── widget/
    │       │       ├── ExtraWidgets.kt        # ExtraWidgetPrefs (общие и per-widget overrides) + Темп/Система/Часы/Календарь/Маскот
    │       │       ├── WidgetStyleGallery.kt  # Единый рендерер фонов (25 стилей), Liquid Glass, скруглений (<= 26 dp) и фото
    │       │       ├── WidgetViews.kt         # Школьные виджеты (2×2, 4×2, 4×4, Lock), переведённые на ExtraWidgetPrefs
    │       │       ├── SpeedtestWidget.kt     # SpeedtestPrefs + WidgetSpeedtest4x2 / 2x2 / 4x1
    │       │       ├── UtilityWidgets.kt      # WidgetBatteryRings4x1 (Bluetooth + фикс HyperOS 4), Прогресс, Солнце/Луна, Погода и др.
    │       │       ├── MusicListenerService.kt# Перехват трека и рендер Яндекс Музыки 4×1 (включая showCornerBadge)
    │       │       ├── StackCardRegistry.kt   # Контракт StackCardRenderer и реестр карточек стека
    │       │       ├── StackWidgetPrefs.kt    # Настройки стека и сохранение индекса карточки для каждого appWidgetId
    │       │       └── StackWidgetProvider.kt # WidgetStack4x2 / 4x1 / 2x2 (навигация, ViewFlipper, восстановление после ребута)
    │       └── res/
    │           ├── anim/              # cf_stack_in_slide_fade.xml, cf_stack_out_slide_fade.xml
    │           ├── layout/            # XML-разметка всех виджетов (вкл. widget_stack_*, widget_speedtest_*, widget_music_4x1)
    │           └── xml/               # appwidget-provider метаданные
    └── ...                            # Корневые Gradle-файлы
```

---

## Ключевые модули

### `ExtraWidgetPrefs` (`ExtraWidgets.kt`)
Единое хранилище настроек оформления (глобальные параметры и индивидуальные переопределения `ov_<widgetKey>_*`):
- `bgColor`, `alphaPercent`, `borderAlphaPercent`, `cornerDp` (ограничивается до `<= 26 dp` в рендерере),
- `accentColor`, `textColor`, `bgStyle` (25 пресетов или `"none"`),
- `frostedGlass`, `customPhotoPath`, `edgeLight`, `solidPanels`, `textScalePercent` (`75–140%`).

### `WidgetStyleGallery` (`WidgetStyleGallery.kt`)
Отрисовывает фон виджетов (включая школьные, Speedtest, Батарею и Стек) с учётом градиентных/предустановленных текстур, пользовательского фото, матового стекла, подсветки краёв и безопасного скругления углов.

### `StackCardRegistry` (`StackCardRegistry.kt`)
Модульная архитектура Стек-виджета. Чтобы добавить новую карточку, **не нужно** менять `StackWidgetProvider.kt`:
1. Реализуйте интерфейс `StackCardRenderer` (`meta: StackCardMeta`, `render(context, rv, sizeKey, cfg)`).
2. Зарегистрируйте его в `StackCardRegistry.init` через `register(MyCardRenderer)`.

Встроенные карточки: `clock`, `speedtest`, `battery`, `temp`, `system`, `school`, `calendar`, `progress`, `music`.

### `StackWidgetPrefs` & `StackWidgetProvider`
Хранят порядок и набор карточек, режим переключения (`arrows` | `dots` | `edge`), `hideControls` (минималистичный режим), `looping`, переход (`slide_fade` по умолчанию, `fade`, `slide`, `instant`) и активный индекс отдельно для каждого `appWidgetId` (восстанавливается после `BOOT_COMPLETED`).

---

## Разрешения Android (`AndroidManifest.xml`)
- `INTERNET`, `ACCESS_NETWORK_STATE` — Speedtest (Cloudflare), погода и AQI (Open-Meteo), а также пользовательские запросы к AI-провайдерам в `lib/services/ai_service.dart` (OpenAI, Anthropic, Gemini, OpenRouter, Groq).
- `BLUETOOTH_CONNECT` (Android 12+) и `BLUETOOTH` (`maxSdkVersion="30"`) — чтение заряда подключённого Bluetooth-устройства в `WidgetBatteryRings4x1` (запрашивается явно кнопкой в **Виджеты → Настройки → Батарея**, приоритет у реально подключённых устройств через `isConnected()`).
- `RECEIVE_BOOT_COMPLETED` — восстановление состояния виджетов (включая активную карточку стека) после перезагрузки.
- `SCHEDULE_EXACT_ALARM`, `USE_EXACT_ALARM` — точные границы уроков для школьных виджетов.
- `BIND_NOTIFICATION_LISTENER_SERVICE` — системный сервис `MusicListenerService` для управления Яндекс Музыкой 4×1 (требует ручного включения пользователем в настройках доступа к уведомлениям).

---

## Зависимости
Основные зависимости описаны в `pubspec.yaml`: Flutter SDK и пакеты `http`, `shared_preferences`, `flutter_secure_storage`, `image_picker`, `flutter_markdown`. В `android/app/build.gradle.kts` блок `dependencies {}` оставлен минимальным (всё необходимое подключают Flutter Gradle Plugin и плагины).

---

## Сборка через Android Studio и Gradle

1. **Установить зависимости Flutter:**
   ```bash
   flutter pub get
   ```
2. **Открыть в Android Studio:**
   - Выберите *File → Open* и укажите папку проекта (либо папку `android/` для работы только с Kotlin/XML-частью).
   - Дождитесь синхронизации Gradle.
3. **Собрать APK через CLI:**
   ```bash
   # Debug APK
   flutter build apk --debug

   # Release APK (с вашим собственным keystore / debug-подписью)
   flutter build apk --release
   ```
   Либо напрямую через системный Gradle / Android Studio из папки `android/` (локальный `gradlew` исключён через `.gitignore` — Android Studio сгенерирует или использует свой Gradle Wrapper).
4. **Проверка каждого модуля отдельно:**
   - `StackCardRegistry` / `StackWidgetPrefs` / `StackWidgetProvider` — независимы от школьных и музыкальных сервисов.
   - `SpeedtestWidget` — можно тестировать отдельно через кнопку **«Тест сейчас»** в разделе **Speedtest**.
   - `WidgetBatteryRings4x1` — проверка runtime-разрешения `BLUETOOTH_CONNECT` и отрисовки колец в разделе **Батарея**.


## Обновления cat_widgets v5.6 (`3.6.0+27`)
- **CustomWidgetEngine** (`CustomWidgetPrefs.kt`, `CustomWidgetProvider.kt`, `CustomWidgetConfigActivity.kt`): универсальные простые виджеты `2×2`, `4×1`, `4×2`, создаваемые из JSON-модов (`targetWidget: "custom"`) без пересборки APK.
- **Раздельные стеки** (`StackWidgetPrefs.kt`, `StackConfigActivity.kt`, `StackWidgetProvider.kt`): независимый конфиг на каждый `appWidgetId`, Drag-and-Drop + кнопки `▲`/`▼`, строгая обработка режимов навигации (`MODE_ARROWS`, `MODE_DOTS`, `MODE_EDGES`), отображение названия стека.
- **Галерея однотонных фонов** (`WidgetStyleGallery.kt`, `lib/data/widget_bg_styles.dart`): 12 готовых однотонных цветов с прозрачностью и авто-контрастом текста для светлых пресетов.
- **Безопасность и хранение:** единая HTTPS-проверка `AiService.assertSecureBaseUrl()` для `fetchModels()` и `sendMessage()`, соблюдение флага `chatSaveHistory`, хранение изображений чата файлами (`filePath`) с обратной совместимостью для Base64.
- **Автотесты (`test/`):** `ai_service_test.dart`, `widget_styles_test.dart`, `models_and_storage_test.dart`.
- **Gradle Wrapper:** добавлены `android/gradlew` и `android/gradlew.bat`; бинарный `gradle-wrapper.jar` формируется через Android Studio / Gradle (`gradle wrapper`).

### Целевые устройства тестирования (v5.6)
- **Основное устройство:** Redmi Note 14 4G (`Android 17` + `HyperOS 4`, `8 ГБ` ОЗУ).
- **Дополнительные для совместимости:**
  - Redmi Note 13 (`Android 15` + `HyperOS 2`).
  - Samsung Galaxy A16.
  - Samsung Galaxy A05s (`Android 15` + `One UI 7`).

> Примечание: совместимость виджетов рабочего стола, фоновых обновлений и сохранение состояния после перезагрузки на указанных устройствах подтверждаются только после реального ручного тестирования на самих смартфонах.
