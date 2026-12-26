import 'dart:math' as math;
import 'package:flutter/material.dart';
import 'package:flutter/scheduler.dart';

/// Secret 60 FPS interactive liquid/smoke visual toy unlocked by long-pressing «Темы».
class FluidEasterEggScreen extends StatefulWidget {
  const FluidEasterEggScreen({super.key});

  @override
  State<FluidEasterEggScreen> createState() => _FluidEasterEggScreenState();
}

class _FluidParticle {
  _FluidParticle({
    required this.x,
    required this.y,
    required this.vx,
    required this.vy,
    required this.radius,
    required this.color,
    required this.life,
    required this.maxLife,
  });

  double x;
  double y;
  double vx;
  double vy;
  double radius;
  Color color;
  double life;
  final double maxLife;
}

class _FluidEasterEggScreenState extends State<FluidEasterEggScreen>
    with SingleTickerProviderStateMixin, WidgetsBindingObserver {
  static const int _maxParticles = 260;
  static const List<List<Color>> _palettes = [
    [Color(0xFF22D3EE), Color(0xFF6366F1), Color(0xFFA855F7), Color(0xFFF472B6)],
    [Color(0xFF34D399), Color(0xFF06B6D4), Color(0xFF3B82F6), Color(0xFF818CF8)],
    [Color(0xFFFB923C), Color(0xFFF43F5E), Color(0xFFFBBF24), Color(0xFFC084FC)],
  ];

  late final Ticker _ticker;
  final List<_FluidParticle> _particles = [];
  final Map<int, Offset> _lastTouch = {};
  final math.Random _rng = math.Random();
  Duration _lastTick = Duration.zero;
  double _time = 0;
  int _paletteIdx = 0;
  bool _paused = false;

  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addObserver(this);
    _ticker = createTicker(_onTick)..start();
  }

  @override
  void didChangeAppLifecycleState(AppLifecycleState state) {
    if (state == AppLifecycleState.paused || state == AppLifecycleState.inactive) {
      if (_ticker.isActive) _ticker.stop();
    } else if (state == AppLifecycleState.resumed && !_paused) {
      _lastTick = Duration.zero;
      if (!_ticker.isActive) _ticker.start();
    }
  }

  @override
  void dispose() {
    WidgetsBinding.instance.removeObserver(this);
    _ticker.dispose();
    super.dispose();
  }

  void _onTick(Duration elapsed) {
    if (_paused) return;
    // Cap to ~60 FPS for Adreno 610 / Snapdragon 680 thermals
    final delta = elapsed - _lastTick;
    if (_lastTick != Duration.zero && delta.inMicroseconds < 15000) return;
    final dt = _lastTick == Duration.zero
        ? 0.016
        : (delta.inMicroseconds / 1000000.0).clamp(0.008, 0.033);
    _lastTick = elapsed;
    _time += dt;

    for (var i = _particles.length - 1; i >= 0; i--) {
      final p = _particles[i];
      p.life -= dt;
      if (p.life <= 0) {
        _particles.removeAt(i);
        continue;
      }
      // Subtle swirling curl field so smoke ribbons twist organically
      final angle = math.sin(p.x * 0.008 + _time * 1.4) +
          math.cos(p.y * 0.008 - _time * 1.1);
      p.vx += math.cos(angle) * 24.0 * dt;
      p.vy += math.sin(angle) * 24.0 * dt;
      p.vx *= 0.965;
      p.vy *= 0.965;
      p.x += p.vx * dt;
      p.y += p.vy * dt;
      p.radius += 18.0 * dt;
    }

    // Gentle ambient idle emitter so screen feels alive immediately
    if (_particles.length < 36) {
      final sz = context.size ?? const Size(360, 760);
      final px = sz.width * 0.5 + math.cos(_time * 1.3) * sz.width * 0.24;
      final py = sz.height * 0.5 + math.sin(_time * 0.95) * sz.height * 0.16;
      _spawnBurst(Offset(px, py), Offset(math.sin(_time) * 40, math.cos(_time) * 40), count: 2);
    }

    if (mounted) setState(() {});
  }

  void _spawnBurst(Offset pos, Offset vel, {int count = 4}) {
    final colors = _palettes[_paletteIdx];
    for (var i = 0; i < count; i++) {
      if (_particles.length >= _maxParticles) {
        _particles.removeAt(0);
      }
      final col = colors[(_rng.nextInt(colors.length))];
      final life = 0.9 + _rng.nextDouble() * 1.4;
      _particles.add(
        _FluidParticle(
          x: pos.dx + (_rng.nextDouble() - 0.5) * 14,
          y: pos.dy + (_rng.nextDouble() - 0.5) * 14,
          vx: vel.dx * (0.45 + _rng.nextDouble() * 0.85) + (_rng.nextDouble() - 0.5) * 65,
          vy: vel.dy * (0.45 + _rng.nextDouble() * 0.85) + (_rng.nextDouble() - 0.5) * 65,
          radius: 18 + _rng.nextDouble() * 24,
          color: col,
          life: life,
          maxLife: life,
        ),
      );
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: const Color(0xFF07080D),
      body: Stack(
        children: [
          Positioned.fill(
            child: Listener(
              onPointerDown: (e) {
                _lastTouch[e.pointer] = e.localPosition;
                _spawnBurst(e.localPosition, Offset.zero, count: 6);
              },
              onPointerMove: (e) {
                final prev = _lastTouch[e.pointer] ?? e.localPosition;
                final vel = (e.localPosition - prev) * 18.0;
                _lastTouch[e.pointer] = e.localPosition;
                _spawnBurst(e.localPosition, vel, count: 3);
              },
              onPointerUp: (e) => _lastTouch.remove(e.pointer),
              onPointerCancel: (e) => _lastTouch.remove(e.pointer),
              child: CustomPaint(
                painter: _FluidPainter(_particles),
                size: Size.infinite,
              ),
            ),
          ),
          SafeArea(
            child: Padding(
              padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 10),
              child: Row(
                children: [
                  _GlassIconButton(
                    icon: Icons.arrow_back_rounded,
                    onTap: () => Navigator.of(context).pop(),
                  ),
                  const SizedBox(width: 12),
                  const Expanded(
                    child: Column(
                      mainAxisSize: MainAxisSize.min,
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text(
                          'Интерактивная жидкость',
                          style: TextStyle(
                            color: Colors.white,
                            fontSize: 16,
                            fontWeight: FontWeight.w800,
                          ),
                        ),
                        Text(
                          'Пасхалка · 60 FPS · води пальцем',
                          style: TextStyle(color: Color(0xFF94A3B8), fontSize: 11.5),
                        ),
                      ],
                    ),
                  ),
                  _GlassIconButton(
                    icon: Icons.palette_outlined,
                    onTap: () => setState(() => _paletteIdx = (_paletteIdx + 1) % _palettes.length),
                  ),
                  const SizedBox(width: 8),
                  _GlassIconButton(
                    icon: _paused ? Icons.play_arrow_rounded : Icons.pause_rounded,
                    onTap: () {
                      setState(() {
                        _paused = !_paused;
                        if (_paused) {
                          _ticker.stop();
                        } else {
                          _lastTick = Duration.zero;
                          _ticker.start();
                        }
                      });
                    },
                  ),
                  const SizedBox(width: 8),
                  _GlassIconButton(
                    icon: Icons.cleaning_services_outlined,
                    onTap: () => setState(() => _particles.clear()),
                  ),
                ],
              ),
            ),
          ),
        ],
      ),
    );
  }
}

class _FluidPainter extends CustomPainter {
  const _FluidPainter(this.particles);
  final List<_FluidParticle> particles;

  @override
  void paint(Canvas canvas, Size size) {
    canvas.drawRect(Offset.zero & size, Paint()..color = const Color(0xFF07080D));
    for (final p in particles) {
      final t = (p.life / p.maxLife).clamp(0.0, 1.0);
      final alpha = (t * 0.42).clamp(0.0, 1.0);
      final rect = Rect.fromCircle(center: Offset(p.x, p.y), radius: p.radius);
      final paint = Paint()
        ..blendMode = BlendMode.plus
        ..shader = RadialGradient(
          colors: [
            p.color.withValues(alpha: alpha),
            p.color.withValues(alpha: alpha * 0.25),
            Colors.transparent,
          ],
          stops: const [0.0, 0.55, 1.0],
        ).createShader(rect);
      canvas.drawCircle(Offset(p.x, p.y), p.radius, paint);
    }
  }

  @override
  bool shouldRepaint(covariant _FluidPainter oldDelegate) => true;
}

class _GlassIconButton extends StatelessWidget {
  const _GlassIconButton({required this.icon, required this.onTap});
  final IconData icon;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    return Material(
      color: Colors.white.withValues(alpha: 0.09),
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.circular(14),
        side: BorderSide(color: Colors.white.withValues(alpha: 0.16), width: 1),
      ),
      child: InkWell(
        onTap: onTap,
        borderRadius: BorderRadius.circular(14),
        child: Padding(
          padding: const EdgeInsets.all(9),
          child: Icon(icon, color: Colors.white, size: 20),
        ),
      ),
    );
  }
}
