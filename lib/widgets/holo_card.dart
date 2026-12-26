import 'package:flutter/material.dart';

/// Tactile 3D tilting holographic Liquid Glass card (zero live blur, smooth spring return).
class HoloCard extends StatefulWidget {
  const HoloCard({
    super.key,
    required this.child,
    this.borderRadius = 22,
    this.accent = const Color(0xFF38BDF8),
    this.edgeLight = true,
  });

  final Widget child;
  final double borderRadius;
  final Color accent;
  final bool edgeLight;

  @override
  State<HoloCard> createState() => _HoloCardState();
}

class _HoloCardState extends State<HoloCard> with SingleTickerProviderStateMixin {
  double _rx = 0;
  double _ry = 0;
  double _gx = 0.5;
  double _gy = 0.5;

  late final AnimationController _resetCtrl;
  Animation<double>? _rxAnim;
  Animation<double>? _ryAnim;

  @override
  void initState() {
    super.initState();
    _resetCtrl = AnimationController(
      vsync: this,
      duration: const Duration(milliseconds: 360),
    )..addListener(() {
        setState(() {
          _rx = _rxAnim?.value ?? 0;
          _ry = _ryAnim?.value ?? 0;
        });
      });
  }

  @override
  void dispose() {
    _resetCtrl.dispose();
    super.dispose();
  }

  void _updateTilt(Offset local, Size size) {
    if (_resetCtrl.isAnimating) _resetCtrl.stop();
    final nx = (local.dx / size.width).clamp(0.0, 1.0);
    final ny = (local.dy / size.height).clamp(0.0, 1.0);
    setState(() {
      _gx = nx;
      _gy = ny;
      _ry = (nx - 0.5) * 0.24;
      _rx = -(ny - 0.5) * 0.22;
    });
  }

  void _springBack() {
    _rxAnim = Tween<double>(begin: _rx, end: 0).animate(
      CurvedAnimation(parent: _resetCtrl, curve: Curves.easeOutCubic),
    );
    _ryAnim = Tween<double>(begin: _ry, end: 0).animate(
      CurvedAnimation(parent: _resetCtrl, curve: Curves.easeOutCubic),
    );
    _resetCtrl.forward(from: 0);
  }

  @override
  Widget build(BuildContext context) {
    return LayoutBuilder(
      builder: (context, constraints) {
        final matrix = Matrix4.identity()
          ..setEntry(3, 2, 0.0014)
          ..rotateX(_rx)
          ..rotateY(_ry);
        return GestureDetector(
          onPanStart: (d) => _updateTilt(d.localPosition, constraints.biggest),
          onPanUpdate: (d) => _updateTilt(d.localPosition, constraints.biggest),
          onPanEnd: (_) => _springBack(),
          onPanCancel: _springBack,
          child: Transform(
            transform: matrix,
            alignment: FractionalOffset.center,
            child: ClipRRect(
              borderRadius: BorderRadius.circular(widget.borderRadius),
              child: Stack(
                children: [
                  widget.child,
                  // Iridescent holographic diagonal sheen
                  Positioned.fill(
                    child: IgnorePointer(
                      child: DecoratedBox(
                        decoration: BoxDecoration(
                          borderRadius: BorderRadius.circular(widget.borderRadius),
                          gradient: RadialGradient(
                            center: Alignment(_gx * 2 - 1, _gy * 2 - 1),
                            radius: 1.05,
                            colors: [
                              const Color(0xFFFFFFFF).withValues(alpha: 0.22),
                              widget.accent.withValues(alpha: 0.14),
                              const Color(0xFFC084FC).withValues(alpha: 0.10),
                              Colors.transparent,
                            ],
                            stops: const [0.0, 0.35, 0.65, 1.0],
                          ),
                        ),
                      ),
                    ),
                  ),
                  // Liquid Glass double 1px specular rim
                  Positioned.fill(
                    child: IgnorePointer(
                      child: Container(
                        decoration: BoxDecoration(
                          borderRadius: BorderRadius.circular(widget.borderRadius),
                          border: Border.all(
                            color: widget.edgeLight
                                ? widget.accent.withValues(alpha: 0.55)
                                : Colors.white.withValues(alpha: 0.22),
                            width: 1.1,
                          ),
                        ),
                        child: Container(
                          margin: const EdgeInsets.all(1.5),
                          decoration: BoxDecoration(
                            borderRadius: BorderRadius.circular((widget.borderRadius - 2).clamp(2, 40)),
                            border: Border.all(
                              color: Colors.white.withValues(alpha: 0.14),
                              width: 0.85,
                            ),
                          ),
                        ),
                      ),
                    ),
                  ),
                ],
              ),
            ),
          ),
        );
      },
    );
  }
}
