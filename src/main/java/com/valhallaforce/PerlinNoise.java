package com.valhallaforce;

import java.util.Random;

/// PerlinNoise: classic 2D Perlin noise
final class PerlinNoise {
  private final int[] perm = new int[512];

  PerlinNoise(long seed) {
    var p = new int[256];
    for (var i = 0; i < 256; i++) {
      p[i] = i;
    }
    var random = new Random(seed);
    for (var i = 255; i > 0; i--) {
      var j = random.nextInt(i + 1);
      var tmp = p[i];
      p[i] = p[j];
      p[j] = tmp;
    }
    for (var i = 0; i < 512; i++) {
      perm[i] = p[i & 255];
    }
  }

  private float fade(float t) {
    return t * t * t * (t * (t * 6 - 15) + 10);
  }

  /// Linear interpolation
  private float lerp(float t, float a, float b) {
    return a + t * (b - a);
  }

  private float grad(int hash, float x, float y) {
    var direction = hash & 7;
    var primaryAxis = direction < 4 ? x : y;
    var secondaryAxis = direction < 4 ? y : x;
    return ((direction & 1) == 0 ? primaryAxis : -primaryAxis)
      + ((direction & 2) == 0 ? secondaryAxis : -secondaryAxis);
  }

  float noise(float x, float y) {
    var cellX = (int) Math.floor(x) & 255;
    var cellY = (int) Math.floor(y) & 255;
    var fracX = x - (float) Math.floor(x);
    var fracY = y - (float) Math.floor(y);
    var u = fade(fracX);
    var v = fade(fracY);
    var hashBottomLeft = perm[perm[cellX] + cellY];
    var hashTopLeft = perm[perm[cellX] + cellY + 1];
    var hashBottomRight = perm[perm[cellX + 1] + cellY];
    var hashTopRight = perm[perm[cellX + 1] + cellY + 1];
    return lerp(
      v,
      lerp(u, grad(hashBottomLeft, fracX, fracY), grad(hashBottomRight, fracX - 1, fracY)),
      lerp(u, grad(hashTopLeft, fracX, fracY - 1), grad(hashTopRight, fracX - 1, fracY - 1))
    );
  }
}
