import 'package:classflow/services/ai_service.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  group('AiService.assertSecureBaseUrl', () {
    test('allows valid external HTTPS URLs', () {
      expect(
        () => AiService.assertSecureBaseUrl('https://openrouter.ai/api/v1'),
        returnsNormally,
      );
      expect(
        () => AiService.assertSecureBaseUrl('HTTPS://api.groq.com/openai/v1'),
        returnsNormally,
      );
    });

    test('allows loopback and Android emulator HTTP URLs only', () {
      expect(() => AiService.assertSecureBaseUrl('http://localhost:11434/v1'), returnsNormally);
      expect(() => AiService.assertSecureBaseUrl('http://127.0.0.1:8000/v1'), returnsNormally);
      expect(() => AiService.assertSecureBaseUrl('http://10.0.2.2:11434/v1'), returnsNormally);
    });

    test('rejects external HTTP, spoofed localhost, userinfo, and invalid schemes', () {
      expect(() => AiService.assertSecureBaseUrl('http://example.com/api/v1'), throwsA(isA<AiException>()));
      expect(() => AiService.assertSecureBaseUrl('HTTP://example.com/api/v1'), throwsA(isA<AiException>()));
      expect(() => AiService.assertSecureBaseUrl('http://localhost.evil.com/v1'), throwsA(isA<AiException>()));
      expect(() => AiService.assertSecureBaseUrl('http://127.0.0.1.nip.io/v1'), throwsA(isA<AiException>()));
      expect(() => AiService.assertSecureBaseUrl('https://user:pass@openrouter.ai/api'), throwsA(isA<AiException>()));
      expect(() => AiService.assertSecureBaseUrl('ftp://openrouter.ai/api'), throwsA(isA<AiException>()));
      expect(() => AiService.assertSecureBaseUrl(''), throwsA(isA<AiException>()));
      expect(() => AiService.assertSecureBaseUrl('not-a-url'), throwsA(isA<AiException>()));
    });
  });
}
