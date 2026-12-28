import 'package:classflow/models/classflow_models.dart';
import 'package:classflow/services/storage_service.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:shared_preferences/shared_preferences.dart';

void main() {
  group('ChatImageAttachment & StorageService', () {
    test('serializes filePath cleanly without Base64 duplication', () {
      const att = ChatImageAttachment(
        mimeType: 'image/png',
        filePath: '/tmp/sample.png',
      );
      final json = att.toJson();
      expect(json['filePath'], '/tmp/sample.png');
      expect(json.containsKey('data'), isFalse);
      final restored = ChatImageAttachment.fromJson(json);
      expect(restored.filePath, '/tmp/sample.png');
      expect(restored.hasImage, isTrue);
    });

    test('keeps legacy Base64 data readable and handles missing files safely', () {
      final legacy = ChatImageAttachment.fromJson({'mimeType': 'image/jpeg', 'data': 'YWJj'});
      expect(legacy.resolvedBase64(), 'YWJj');
      expect(legacy.hasImage, isTrue);

      const missing = ChatImageAttachment(mimeType: 'image/png', filePath: '/no/such/file.png');
      expect(missing.resolvedBase64(), '');
    });

    test('persists cleared history across StorageService reload when disabled', () async {
      SharedPreferences.setMockInitialValues({});
      final storage = StorageService();
      await storage.init();
      const msg = ChatMessage(id: '1', role: ChatRole.user, text: 'hello', timestamp: 1000);
      await storage.saveChatHistory([msg], enabled: true);
      expect(storage.loadChatHistory().length, 1);

      await storage.saveChatHistory([msg], enabled: false);
      expect(storage.loadChatHistory(), isEmpty);

      final reloaded = StorageService();
      await reloaded.init();
      expect(reloaded.loadChatHistory(), isEmpty);
    });

    test('handles corrupted chat history JSON gracefully', () async {
      SharedPreferences.setMockInitialValues({StorageService.kChatHistoryKey: '{broken json'});
      final storage = StorageService();
      await storage.init();
      expect(storage.loadChatHistory(), isEmpty);
    });
  });
}
