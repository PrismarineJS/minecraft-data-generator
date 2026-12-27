const test = require('node:test')
const assert = require('node:assert/strict')
const fs = require('node:fs')
const os = require('node:os')
const path = require('node:path')
const versions = require('../versions.json')
const { compare, readData, validate } = require('./validate')

test('each target has one module and appears once in the build matrix', () => {
  const modules = fs.readdirSync(path.join(__dirname, '../mc'), { withFileTypes: true })
    .filter(entry => entry.isDirectory()).map(entry => entry.name).sort()
  assert.deepEqual([...versions].sort(), modules)
})

function sample () {
  return {
    items: [
      { id: 1, name: 'diamond_pickaxe', displayName: 'Diamond Pickaxe', maxDurability: 1561, stackSize: 1, repairWith: ['diamond'] },
      { id: 2, name: 'apple', displayName: 'Apple' },
      { id: 3, name: 'diamond' },
      { id: 4, name: 'cobblestone' },
      { id: 5, name: 'diamond_shovel' },
      { id: 6, name: 'diamond_axe' },
      { id: 7, name: 'stick' },
      { id: 8, name: 'crafting_table' },
      { id: 9, name: 'oak_planks' },
      { id: 10, name: 'gravel' },
      { id: 11, name: 'flint' }
    ],
    foods: [{ id: 2 }],
    enchantments: [{ id: 0, name: 'fortune', supportedItems: ['diamond_pickaxe'] }],
    blocks: [
      { id: 0, name: 'stone', drops: [4], material: 'mineable/pickaxe', harvestTools: { 1: true } },
      { id: 1, name: 'diamond_ore', drops: [3], material: 'mineable/pickaxe' },
      { id: 2, name: 'dirt', displayName: 'Dirt', material: 'mineable/shovel' },
      { id: 3, name: 'oak_log', material: 'mineable/axe' },
      { id: 4, name: 'gravel', drops: [10, 11], material: 'mineable/shovel' }
    ],
    materials: { 'mineable/pickaxe': { 1: 8 }, 'mineable/shovel': { 5: 8 }, 'mineable/axe': { 6: 8 } },
    blockCollisionShapes: {
      blocks: { stone: 0, diamond_ore: 0, dirt: 0, gravel: 0, oak_log: [0, 0, 0] },
      shapes: { 0: [[0, 0, 0, 1, 1, 1]] }
    },
    recipes: {
      7: [{ inShape: [[9], [9]], result: { id: 7, count: 4 } }],
      8: [{ inShape: [[9, 9], [9, 9]], result: { id: 8, count: 1 } }],
      9: [{ ingredients: [{ id: 9, metadata: 0 }], result: { id: 9, count: 1 } }]
    }
  }
}

test('accepts metadata ingredients and empty slots inside shaped recipes', () => {
  const data = sample()
  data.materials.incorrect_for_wooden_tool = {}
  data.recipes[1] = [{ inShape: [[3, 3, 3], [null, 7, null], [null, 7, null]], result: { id: 1, count: 1 } }]
  validate('1.21.7', data)
})

for (const [description, corrupt, error] of [
  ['duplicate item IDs', data => data.items.push({ id: 2, name: 'bow' }), /duplicate item ID/],
  ['missing repair items', data => { data.items[0].repairWith = ['minecraft:diamond'] }, /Unknown repair/],
  ['missing food items', data => { data.foods[0].id = 100 }, /Unknown food/],
  ['wrong tool durability', data => { data.items[0].maxDurability = 1 }, /1561/],
  ['unknown tools', data => { data.blocks[0].harvestTools = { 12: true } }, /Unknown tool/],
  ['missing material groups', data => { delete data.materials['mineable/axe'] }, /Missing material/],
  ['missing chance drops', data => { data.blocks[4].drops = [10] }, /Missing flint/],
  ['incorrect tool tags on blocks', data => {
    data.materials.incorrect_for_wooden_tool = {}
    data.blocks[1].material = 'incorrect_for_wooden_tool'
  }, /Invalid mining material/],
  ['incomplete mining speeds', data => { data.materials['mineable/axe'] = {} }, /Missing diamond_axe/],
  ['unknown collision variants', data => { data.blockCollisionShapes.blocks.oak_log[1] = 4 }, /Missing shape/],
  ['inverted bounds', data => { data.blockCollisionShapes.shapes[0][0][2] = 2 }, /Invalid bounds/],
  ['empty shapeless inputs', data => { data.recipes[9][0].ingredients = [] }, /ingredient count/],
  ['air outputs', data => { data.recipes[0] = [{ ingredients: [1], result: { id: 0, count: 0 } }] }, /air/],
  ['missing ingredients', data => { data.recipes[7][0].inShape[1][0] = -1 }, /Unknown ingredient/],
  ['collapsed crafting grids', data => { data.recipes[8][0].inShape = [[9, 9, 9], [9, null, null]] }, /2x2 recipe/]
]) {
  test('rejects ' + description, () => {
    const data = sample()
    corrupt(data)
    assert.throws(() => validate('1.21.7', data), error)
  })
}

test('catches missing files and unstable output, including order changes', t => {
  const root = fs.mkdtempSync(path.join(os.tmpdir(), 'mcdata-'))
  t.after(() => fs.rmSync(root, { recursive: true, force: true }))
  const current = path.join(root, 'current')
  fs.mkdirSync(current)
  const previous = path.join(root, 'previous')
  fs.mkdirSync(previous)
  const file = path.join(current, 'blocks.json')
  fs.writeFileSync(file, '[1,2]')
  assert.throws(() => readData('1.21.7', current), /items\.json/)
  assert.throws(() => compare(current, previous), /file list/)
  fs.copyFileSync(file, path.join(previous, 'blocks.json'))
  compare(current, previous)
  fs.writeFileSync(file, '[2,1]')
  assert.throws(() => compare(current, previous), /blocks\.json changed/)
})
