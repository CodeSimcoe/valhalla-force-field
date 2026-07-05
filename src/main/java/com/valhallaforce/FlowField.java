package com.valhallaforce;

/// FlowField: converts coordinates into a force vector
value record FlowField(float scale, float strength) {
  private static final PerlinNoise NOISE = new PerlinNoise(1);

  Vector2 forceAt(float x, float y) {
    var angle = NOISE.noise(x * scale, y * scale) * Math.PI * 4;
    return new Vector2((float) Math.cos(angle), (float) Math.sin(angle)).scale(strength);
  }
}
