const assert = require('node:assert/strict')

module.exports = function testLegacyCollisionShapes (version, data) {
  // 1.7 names blocks with the namespace
  const blocks = {}
  for (const [name, value] of Object.entries(data.blocks)) blocks[name.replace(/^minecraft:/, '')] = value

  // Pre-1.13 blocks are looked up by metadata: one shape id, or one per metadata value
  for (const [name, value] of Object.entries(blocks)) {
    if (Array.isArray(value)) assert.strictEqual(value.length, 16, name + ' should have 16 shapes, one per metadata')
    else assert.ok(Number.isInteger(value), name + ' should be a shape id')
  }

  function shape (name, metadata) {
    const value = blocks[name]
    return data.shapes[Array.isArray(value) ? value[metadata] : value]
  }

  const [major, minor] = version.split('.').map(Number)
  const before19 = major === 1 && minor < 9

  // Ladder facing north: 2/16 thick before 1.9, 3/16 after
  assert.deepStrictEqual(shape('ladder', 2), [[0, 0, before19 ? 0.875 : 0.8125, 1, 1, 1]])
  // Piston head facing up: from 1.9 the arm reaches down out of the block
  assert.strictEqual(shape('piston_head', 1)[1][1], before19 ? 0 : -0.25)
  if (version === '1.7') {
    // The next valid state after 6 and 7 is the sticky variant of facing 0.
    for (const facing of [6, 7, 14, 15]) assert.deepStrictEqual(shape('piston_head', facing), [])
    assert.ok(shape('piston_head', 0).length > 0)
    assert.deepStrictEqual(shape('piston_head', 8), shape('piston_head', 0))
    assert.deepStrictEqual(shape('wool', 0), [[0, 0, 0, 1, 1, 1]])
  }
  // A lower door half and its upper half (metadata 8, hinge left) closed with the lower half at metadata 0
  assert.deepStrictEqual(shape('wooden_door', 8), shape('wooden_door', 0))
  // Upper half with the hinge on the right: same shape while the door is closed
  assert.deepStrictEqual(shape('wooden_door', 9), shape('wooden_door', 0))
  // Stairs on their own are straight, not a corner
  assert.deepStrictEqual(shape('oak_stairs', 0), [[0, 0, 0, 1, 0.5, 1], [0.5, 0.5, 0, 1, 1, 1]])
  // End portal frame without and with an eye
  assert.deepStrictEqual(shape('end_portal_frame', 0), [[0, 0, 0, 1, 0.8125, 1]])
  assert.deepStrictEqual(shape('end_portal_frame', 4), [[0, 0, 0, 1, 0.8125, 1], [0.3125, 0.8125, 0.3125, 0.6875, 1, 0.6875]])
  // Snow with seven layers
  assert.deepStrictEqual(shape('snow_layer', 6), [[0, 0, 0, 1, 0.75, 1]])
}
