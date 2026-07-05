package com.valhallaforce;

/// Vector2: shared type for position, velocity, and force
value record Vector2(float x, float y) {
  Vector2 add(Vector2 o) { return new Vector2(x + o.x, y + o.y); }
  Vector2 scale(float s) { return new Vector2(x * s, y * s); }
  float length() { return (float) Math.sqrt(x * x + y * y); }
  Vector2 normalize() {
    var len = length();
    return len == 0 ? new Vector2(0, 0) : new Vector2(x / len, y / len);
  }
  Vector2 wrapAround(float width, float height) {
    var x = this.x;
    var y = this.y;
    if (x < 0) x += width;
    if (x > width) x -= width;
    if (y < 0) y += height;
    if (y > height) y -= height;
    return new Vector2(x, y);
  }
}
