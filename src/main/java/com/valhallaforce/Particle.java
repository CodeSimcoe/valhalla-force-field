package com.valhallaforce;

//value record Particle(Vector2! position, Vector2! velocity, Vector2! force) {
value record Particle(Vector2 position, Vector2 velocity, Vector2 force) {
  Particle update(Vector2 f, float width, float height) {
    var force = this.force.add(f);
    var acceleration = force.scale(1.0f / WorldPhysics.MASS);
    var velocity = this.velocity.add(acceleration);
    if (velocity.length() > WorldPhysics.MAX_SPEED) {
      velocity = velocity.normalize().scale(WorldPhysics.MAX_SPEED);
    }
    var position = this.position.add(velocity).wrapAround(width, height);
    return new Particle(position, velocity, new Vector2(0, 0));
  }
}
