import 'dart:convert';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import '../models/classflow_models.dart';
import '../utils/theme_helper.dart';
import '../widgets/holo_card.dart';

/// Offline QR Studio (pure-Dart zero-dependency ISO/IEC 18004 QR generator, Versions 1–4 Byte ECC-L).
class QrStudioScreen extends StatefulWidget {
  const QrStudioScreen({super.key, required this.settings});
  final AppSettings settings;

  @override
  State<QrStudioScreen> createState() => _QrStudioScreenState();
}

class _QrStudioScreenState extends State<QrStudioScreen> {
  final _textCtrl = TextEditingController(text: 'https://github.com/GilFrog0/ClassFlow-Custom-v4.1');
  final _wifiSsidCtrl = TextEditingController();
  final _wifiPassCtrl = TextEditingController();
  int _mode = 0; // 0 = текст/ссылка, 1 = Wi-Fi
  int _colorIdx = 0;
  bool _darkQr = false;

  static const _fgPresets = [
    Color(0xFF0F172A),
    Color(0xFF2563EB),
    Color(0xFF7C3AED),
    Color(0xFF059669),
    Color(0xFFE11D48),
  ];

  String get _payload {
    if (_mode == 1) {
      final ssid = _wifiSsidCtrl.text.trim();
      final pass = _wifiPassCtrl.text;
      if (ssid.isEmpty) return '';
      return 'WIFI:T:WPA;S:$ssid;P:$pass;;';
    }
    return _textCtrl.text.trim();
  }

  @override
  void dispose() {
    _textCtrl.dispose();
    _wifiSsidCtrl.dispose();
    _wifiPassCtrl.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final p = activePalette(widget.settings,
        platformBrightness: MediaQuery.platformBrightnessOf(context));
    final payload = _payload;
    final matrix = payload.isNotEmpty ? _MiniQrEncoder.encode(payload) : null;
    final fg = _darkQr ? Colors.white : _fgPresets[_colorIdx];
    final bg = _darkQr ? const Color(0xFF111827) : Colors.white;

    return Scaffold(
      backgroundColor: p.bg,
      appBar: AppBar(
        backgroundColor: Colors.transparent,
        elevation: 0,
        title: Text(
          'QR-Студия (Оффлайн)',
          style: TextStyle(color: p.onBg, fontWeight: FontWeight.w800),
        ),
        iconTheme: IconThemeData(color: p.onBg),
      ),
      body: SafeArea(
        child: ListView(
          padding: const EdgeInsets.fromLTRB(16, 8, 16, 28),
          children: [
            // Mode selector
            SegmentedButton<int>(
              segments: const [
                ButtonSegment(value: 0, icon: Icon(Icons.link_rounded), label: Text('Текст / ссылка')),
                ButtonSegment(value: 1, icon: Icon(Icons.wifi_rounded), label: Text('Wi-Fi')),
              ],
              selected: {_mode},
              onSelectionChanged: (s) => setState(() => _mode = s.first),
            ),
            const SizedBox(height: 14),
            if (_mode == 0)
              TextField(
                controller: _textCtrl,
                maxLines: 2,
                style: TextStyle(color: p.onBg),
                decoration: InputDecoration(
                  labelText: 'Текст или ссылка (до 78 байт UTF-8)',
                  filled: true,
                  fillColor: p.surfaceSolid,
                  border: OutlineInputBorder(borderRadius: BorderRadius.circular(16)),
                ),
                onChanged: (_) => setState(() {}),
              )
            else ...[
              TextField(
                controller: _wifiSsidCtrl,
                style: TextStyle(color: p.onBg),
                decoration: InputDecoration(
                  labelText: 'Имя сети (SSID)',
                  filled: true,
                  fillColor: p.surfaceSolid,
                  border: OutlineInputBorder(borderRadius: BorderRadius.circular(16)),
                ),
                onChanged: (_) => setState(() {}),
              ),
              const SizedBox(height: 10),
              TextField(
                controller: _wifiPassCtrl,
                style: TextStyle(color: p.onBg),
                decoration: InputDecoration(
                  labelText: 'Пароль Wi-Fi',
                  filled: true,
                  fillColor: p.surfaceSolid,
                  border: OutlineInputBorder(borderRadius: BorderRadius.circular(16)),
                ),
                onChanged: (_) => setState(() {}),
              ),
            ],
            const SizedBox(height: 18),
            // Holographic 3D preview card (Голо-карта)
            Center(
              child: ConstrainedBox(
                constraints: const BoxConstraints(maxWidth: 310),
                child: HoloCard(
                  borderRadius: 26,
                  accent: _fgPresets[_colorIdx],
                  child: Container(
                    padding: const EdgeInsets.all(22),
                    decoration: BoxDecoration(
                      color: bg,
                      borderRadius: BorderRadius.circular(26),
                    ),
                    child: Column(
                      mainAxisSize: MainAxisSize.min,
                      children: [
                        if (matrix != null)
                          SizedBox(
                            width: 220,
                            height: 220,
                            child: CustomPaint(
                              painter: _QrPainter(matrix, fg: fg, bg: bg),
                            ),
                          )
                        else
                          Container(
                            width: 220,
                            height: 220,
                            alignment: Alignment.center,
                            child: Text(
                              payload.isEmpty
                                  ? 'Введи текст или имя сети'
                                  : 'Слишком длинный текст\n(лимит 78 байт UTF-8)',
                              textAlign: TextAlign.center,
                              style: TextStyle(color: fg.withValues(alpha: 0.72), fontSize: 13),
                            ),
                          ),
                        const SizedBox(height: 12),
                        Text(
                          _mode == 1 ? 'Wi-Fi · ${_wifiSsidCtrl.text.trim()}' : 'ClassFlow QR',
                          maxLines: 1,
                          overflow: TextOverflow.ellipsis,
                          style: TextStyle(
                            color: fg,
                            fontWeight: FontWeight.w800,
                            fontSize: 13,
                            letterSpacing: 0.5,
                          ),
                        ),
                      ],
                    ),
                  ),
                ),
              ),
            ),
            const SizedBox(height: 18),
            Row(
              children: [
                for (var i = 0; i < _fgPresets.length; i++) ...[
                  GestureDetector(
                    onTap: () => setState(() => _colorIdx = i),
                    child: Container(
                      width: 32,
                      height: 32,
                      margin: const EdgeInsets.only(right: 10),
                      decoration: BoxDecoration(
                        shape: BoxShape.circle,
                        color: _fgPresets[i],
                        border: Border.all(
                          color: _colorIdx == i ? p.onBg : Colors.transparent,
                          width: 2.5,
                        ),
                      ),
                    ),
                  ),
                ],
                const Spacer(),
                FilterChip(
                  label: const Text('Инверсия'),
                  selected: _darkQr,
                  onSelected: (v) => setState(() => _darkQr = v),
                ),
              ],
            ),
            const SizedBox(height: 14),
            FilledButton.icon(
              onPressed: payload.isEmpty
                  ? null
                  : () {
                      Clipboard.setData(ClipboardData(text: payload));
                      ScaffoldMessenger.of(context).showSnackBar(
                        const SnackBar(content: Text('Содержимое QR скопировано')),
                      );
                    },
              icon: const Icon(Icons.copy_rounded),
              label: const Text('Скопировать текст QR'),
            ),
          ],
        ),
      ),
    );
  }
}

class _QrPainter extends CustomPainter {
  const _QrPainter(this.matrix, {required this.fg, required this.bg});
  final List<List<bool>> matrix;
  final Color fg;
  final Color bg;

  @override
  void paint(Canvas canvas, Size size) {
    canvas.drawRect(Offset.zero & size, Paint()..color = bg);
    final n = matrix.length;
    const quiet = 2;
    final cell = size.width / (n + quiet * 2);
    final paint = Paint()..color = fg;
    for (var r = 0; r < n; r++) {
      for (var c = 0; c < n; c++) {
        if (matrix[r][c]) {
          canvas.drawRect(
            Rect.fromLTWH((c + quiet) * cell, (r + quiet) * cell, cell + 0.35, cell + 0.35),
            paint,
          );
        }
      }
    }
  }

  @override
  bool shouldRepaint(covariant _QrPainter old) =>
      old.matrix != matrix || old.fg != fg || old.bg != bg;
}

/// Compact pure-Dart ISO/IEC 18004 Byte-mode ECC-L QR encoder (Versions 1..4, up to 78 bytes).
class _MiniQrEncoder {
  static const List<int> _dataCodewords = [0, 19, 34, 55, 80];
  static const List<int> _ecCodewords = [0, 7, 10, 15, 20];
  static const List<List<int>> _align = [
    [],
    [],
    [6, 18],
    [6, 22],
    [6, 26],
  ];

  // Format info for ECC-L (01) and Mask 0 (000) -> 0x77C4
  static const int _formatBits = 0x77C4;

  static List<List<bool>>? encode(String text) {
    final bytes = utf8.encode(text);
    int ver = 0;
    for (var v = 1; v <= 4; v++) {
      if (bytes.length + 2 <= _dataCodewords[v]) {
        ver = v;
        break;
      }
    }
    if (ver == 0) return null;

    final dataCap = _dataCodewords[ver];
    final ecCap = _ecCodewords[ver];
    final bits = <int>[];
    void pushBits(int val, int len) {
      for (var i = len - 1; i >= 0; i--) {
        bits.add((val >> i) & 1);
      }
    }

    pushBits(0x4, 4); // Byte mode
    pushBits(bytes.length, 8);
    for (final b in bytes) {
      pushBits(b, 8);
    }
    final remaining = dataCap * 8 - bits.length;
    pushBits(0, remaining < 4 ? remaining : 4);
    while (bits.length % 8 != 0) {
      bits.add(0);
    }

    final cw = <int>[];
    for (var i = 0; i < bits.length; i += 8) {
      var v = 0;
      for (var j = 0; j < 8; j++) {
        v = (v << 1) | bits[i + j];
      }
      cw.add(v);
    }
    var padToggle = true;
    while (cw.length < dataCap) {
      cw.add(padToggle ? 0xEC : 0x11);
      padToggle = !padToggle;
    }

    final ec = _rsCompute(cw, ecCap);
    final all = <int>[...cw, ...ec];

    final size = 17 + ver * 4;
    final mod = List.generate(size, (_) => List<bool>.filled(size, false));
    final used = List.generate(size, (_) => List<bool>.filled(size, false));

    void setFunc(int r, int c, bool v) {
      if (r < 0 || c < 0 || r >= size || c >= size) return;
      mod[r][c] = v;
      used[r][c] = true;
    }

    void drawFinder(int top, int left) {
      for (var dr = -1; dr <= 7; dr++) {
        for (var dc = -1; dc <= 7; dc++) {
          final r = top + dr;
          final c = left + dc;
          if (r < 0 || c < 0 || r >= size || c >= size) continue;
          final inOuter = dr >= 0 && dr <= 6 && dc >= 0 && dc <= 6;
          final black = inOuter &&
              (dr == 0 ||
                  dr == 6 ||
                  dc == 0 ||
                  dc == 6 ||
                  (dr >= 2 && dr <= 4 && dc >= 2 && dc <= 4));
          setFunc(r, c, black);
        }
      }
    }

    drawFinder(0, 0);
    drawFinder(0, size - 7);
    drawFinder(size - 7, 0);

    // Alignment pattern
    final al = _align[ver];
    if (al.length == 2) {
      final cr = al[1];
      final cc = al[1];
      for (var dr = -2; dr <= 2; dr++) {
        for (var dc = -2; dc <= 2; dc++) {
          final black = dr.abs() == 2 || dc.abs() == 2 || (dr == 0 && dc == 0);
          setFunc(cr + dr, cc + dc, black);
        }
      }
    }

    // Timing patterns
    for (var i = 8; i < size - 8; i++) {
      setFunc(6, i, i.isEven);
      setFunc(i, 6, i.isEven);
    }

    // Dark module
    setFunc(size - 8, 8, true);

    // Reserve format areas
    for (var i = 0; i <= 8; i++) {
      if (!used[8][i]) used[8][i] = true;
      if (!used[i][8]) used[i][8] = true;
    }
    for (var i = 0; i < 8; i++) {
      if (!used[8][size - 1 - i]) used[8][size - 1 - i] = true;
      if (!used[size - 1 - i][8]) used[size - 1 - i][8] = true;
    }

    // Place data bits with mask 0: (r + c) % 2 == 0
    final dataBits = <int>[];
    for (final b in all) {
      for (var i = 7; i >= 0; i--) {
        dataBits.add((b >> i) & 1);
      }
    }
    var bitIdx = 0;
    var up = true;
    for (var right = size - 1; right >= 1; right -= 2) {
      if (right == 6) right = 5;
      for (var vert = 0; vert < size; vert++) {
        final r = up ? (size - 1 - vert) : vert;
        for (var j = 0; j < 2; j++) {
          final c = right - j;
          if (used[r][c]) continue;
          var dark = bitIdx < dataBits.length && dataBits[bitIdx] == 1;
          bitIdx++;
          if ((r + c) % 2 == 0) dark = !dark; // Mask 0
          mod[r][c] = dark;
        }
      }
      up = !up;
    }

    // Write format info
    for (var i = 0; i <= 5; i++) {
      mod[8][i] = ((_formatBits >> i) & 1) == 1;
    }
    mod[8][7] = ((_formatBits >> 6) & 1) == 1;
    mod[8][8] = ((_formatBits >> 7) & 1) == 1;
    mod[7][8] = ((_formatBits >> 8) & 1) == 1;
    for (var i = 9; i < 15; i++) {
      mod[14 - i][8] = ((_formatBits >> i) & 1) == 1;
    }
    for (var i = 0; i < 8; i++) {
      mod[size - 1 - i][8] = ((_formatBits >> i) & 1) == 1;
    }
    for (var i = 8; i < 15; i++) {
      mod[8][size - 15 + i] = ((_formatBits >> i) & 1) == 1;
    }

    return mod;
  }

  static int _gfMul(int a, int b) {
    var r = 0;
    var x = a;
    var y = b;
    while (y > 0) {
      if ((y & 1) != 0) r ^= x;
      x <<= 1;
      if ((x & 0x100) != 0) x ^= 0x11D;
      y >>= 1;
    }
    return r;
  }

  static List<int> _rsCompute(List<int> data, int ecLen) {
    var gen = <int>[1];
    var root = 1;
    for (var i = 0; i < ecLen; i++) {
      final next = List<int>.filled(gen.length + 1, 0);
      for (var j = 0; j < gen.length; j++) {
        next[j] ^= gen[j];
        next[j + 1] ^= _gfMul(gen[j], root);
      }
      gen = next;
      root = _gfMul(root, 2);
    }
    final res = List<int>.filled(ecLen, 0);
    for (final b in data) {
      final factor = b ^ res[0];
      res.removeAt(0);
      res.add(0);
      for (var i = 0; i < ecLen; i++) {
        res[i] ^= _gfMul(gen[i + 1], factor);
      }
    }
    return res;
  }
}
