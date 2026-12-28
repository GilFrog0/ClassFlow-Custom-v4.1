import 'package:classflow/data/widget_bg_styles.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  group('WidgetBgStyles', () {
    test('contains 25 textured styles and 12 solid colors with unique keys', () {
      expect(kWidgetBgStyles.length, 25);
      expect(kWidgetSolidBgStyles.length, 12);
      expect(kAllWidgetBgStyles.length, 37);
      final keys = kAllWidgetBgStyles.map((s) => s.key).toSet();
      expect(keys.length, 37);
    });

    test('resolves solid, textured, empty, and unknown keys safely', () {
      expect(findWidgetBgStyle('liquid_glass')?.isSolid, isFalse);
      expect(findWidgetBgStyle('solid_black')?.isSolid, isTrue);
      expect(findWidgetBgStyle('solid_white')?.solidColorHex, 0xFFF1F2F4);
      expect(findWidgetBgStyle('none'), isNull);
      expect(findWidgetBgStyle(''), isNull);
      expect(findWidgetBgStyle('non_existent_style'), isNull);
    });
  });
}
