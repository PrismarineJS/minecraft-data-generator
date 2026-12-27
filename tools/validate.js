const assert = require('node:assert/strict')
const fs = require('node:fs')
const path = require('node:path')
const versions = require('../versions.json')
const testLegacyCollisionShapes = require('./testLegacyCollisionShapes')

const legacy = ['1.7', '1.8.9', '1.9.4', '1.10.2', '1.11.2', '1.12.2']
const beforeLootTables = [...legacy, '1.13']
const beforeMaterials = [...beforeLootTables, '1.14', '1.15', '1.16']
const withoutRecipes = ['1.7', '1.8.9', '1.9.4', '1.13', '1.14', '1.15', '1.16', '1.17']

function readData (version, directory) {
  const files = ['blocks', 'items', 'entities', 'blockCollisionShapes', 'biomes', 'effects', 'enchantments', 'foods', 'instruments', 'language', 'tints']
  if (version !== '22w19a') files.push('attributes')
  if (version !== '1.7') files.push('particles')
  if (!['1.7', '1.8.9', '1.20.4', '1.20.5'].includes(version)) files.push('sounds')
  if (!beforeMaterials.includes(version)) files.push('materials')
  if (!withoutRecipes.includes(version)) files.push('recipes')

  const data = {}
  for (const name of files) {
    const file = path.join(directory, name + '.json')
    data[name] = JSON.parse(fs.readFileSync(file, 'utf8'))
    assert.ok(Object.keys(data[name]).length, `${file} is empty`)
  }
  return data
}

function index (records, kind) {
  const ids = new Set()
  const byName = new Map()
  for (const record of records) {
    const { id, name } = record
    assert.ok(Number.isInteger(id) && id >= 0 && !ids.has(id), `Invalid or duplicate ${kind} ID ${id}`)
    assert.ok(typeof name === 'string' && name, `Missing ${kind} name at ID ${id}`)
    const key = name.replace(/^minecraft:/, '')
    assert.ok(!byName.has(key), `Duplicate ${kind} name ${name}`)
    ids.add(id)
    byName.set(key, record)
  }
  return { ids, byName }
}

function validateRecipes (recipes, items) {
  for (const [id, variants] of Object.entries(recipes)) {
    assert.ok(id !== '0' && items.ids.has(Number(id)), `Unknown recipe output or air: ${id}`)
    assert.ok(Array.isArray(variants) && variants.length, `No recipes for ${id}`)
    for (const { result, inShape, ingredients } of variants) {
      assert.equal(String(result.id), id, `Wrong recipe group for ${id}`)
      assert.ok(Number.isInteger(result.count) && result.count > 0, `Invalid result count for ${id}`)
      assert.ok(Array.isArray(inShape) !== Array.isArray(ingredients), `Expected one input format for ${id}`)
      if (inShape) {
        assert.ok(inShape.length > 0 && inShape.length <= 3 && inShape.every(row =>
          Array.isArray(row) && row.length === inShape[0].length && row.length > 0 && row.length <= 3
        ), `Invalid recipe rectangle for ${id}`)
      }
      const inputs = inShape ? inShape.flat().filter(value => value !== null) : ingredients
      assert.ok(inputs.length > 0 && inputs.length <= 9, `Invalid ingredient count for ${id}`)
      for (const input of inputs) {
        const item = input?.id ?? input
        assert.ok(item > 0 && items.ids.has(item), `Unknown ingredient ${item} for ${id}`)
      }
    }
  }

  for (const [name, width, count] of [['crafting_table', 2, 1], ['stick', 1, 4]]) {
    const variants = recipes[items.byName.get(name).id]
    assert.ok(variants?.some(({ result, inShape }) =>
      result.count === count && inShape?.length === 2 && inShape.every(row => row.length === width && row.every(Boolean))
    ), `Missing ${width}x2 recipe for ${name}`)
  }
}

function validateShapes ({ blocks, blockCollisionShapes: { shapes, blocks: references } }) {
  assert.equal(Object.keys(references).length, blocks.length, 'Mismatch between block and shape registries')
  for (const block of blocks) {
    const reference = references[block.name]
    const ids = Array.isArray(reference) ? reference : [reference]
    assert.ok(ids.length, `Empty shape list for ${block.name}`)
    if (block.minStateId !== undefined) {
      assert.ok(block.minStateId <= block.defaultState && block.defaultState <= block.maxStateId, `Invalid state range for ${block.name}`)
      if (Array.isArray(reference)) assert.equal(ids.length, block.maxStateId - block.minStateId + 1, `Missing variants for ${block.name}`)
    }
    for (const id of ids) {
      assert.ok(Number.isInteger(id) && Object.hasOwn(shapes, id), `Missing shape ${id} for ${block.name}`)
    }
  }
  for (const [id, boxes] of Object.entries(shapes)) {
    assert.ok(Array.isArray(boxes), `Invalid shape ${id}`)
    for (const box of boxes) {
      assert.ok(box.length === 6 && box.every(Number.isFinite) &&
        box[0] <= box[3] && box[1] <= box[4] && box[2] <= box[5], `Invalid bounds in shape ${id}`)
    }
  }
}

function validate (version, data) {
  const blocks = index(data.blocks, 'block')
  const items = index(data.items, 'item')
  const pickaxe = items.byName.get('diamond_pickaxe')
  assert.equal(pickaxe?.displayName, 'Diamond Pickaxe')
  assert.equal(pickaxe.stackSize, 1)
  assert.equal(pickaxe.maxDurability, 1561)
  assert.equal(items.byName.get('apple')?.displayName, 'Apple')
  assert.equal(blocks.byName.get('dirt')?.displayName, 'Dirt')
  for (const item of data.items) {
    for (const name of item.repairWith ?? []) assert.ok(items.byName.has(name), `Unknown repair item ${name} for ${item.name}`)
    // Metadata is positional. Dirt 0 and 1 both use the name "default" in 1.7.
    item.variations?.forEach((variation, metadata) => {
      assert.equal(variation.id, metadata, `Wrong variation ID for ${item.name} at ${metadata}`)
    })
    if (item.enchantCategories) assert.equal(new Set(item.enchantCategories).size, item.enchantCategories.length, `Duplicate enchantment category for ${item.name}`)
  }
  const enchantments = index(data.enchantments, 'enchantment')
  for (const enchantment of data.enchantments) {
    for (const name of enchantment.supportedItems ?? []) assert.ok(items.byName.has(name), `Unknown supported item ${name} for ${enchantment.name}`)
    for (const name of enchantment.exclude ?? []) assert.ok(enchantments.byName.has(name), `Unknown exclusion ${name} for ${enchantment.name}`)
  }
  for (const food of data.foods) assert.ok(items.ids.has(food.id), `Unknown food ${food.id}`)
  for (const block of data.blocks) {
    for (const id of block.drops ?? []) assert.ok(items.ids.has(id), `Unknown drop ${id} for ${block.name}`)
    for (const id of [...Object.keys(block.harvestTools ?? {}), ...Object.keys(block.effectiveTools ?? {})]) {
      assert.ok(items.ids.has(Number(id)), `Unknown tool ${id} for ${block.name}`)
    }
    if (data.materials) {
      assert.ok(Object.hasOwn(data.materials, block.material), `Missing material for ${block.name}`)
      // Some registries expose compatibility tags with no mining speed. A block cannot use one as its material.
      assert.doesNotMatch(block.material, /incorrect_for_/, `Invalid mining material for ${block.name}`)
    }
  }
  if (!beforeLootTables.includes(version)) {
    assert.deepEqual(blocks.byName.get('stone')?.drops, [items.byName.get('cobblestone').id])
    assert.deepEqual(blocks.byName.get('diamond_ore')?.drops, [items.byName.get('diamond').id])
    const gravel = blocks.byName.get('gravel')?.drops
    for (const name of ['gravel', 'flint']) {
      assert.ok(gravel?.includes(items.byName.get(name).id), `Missing ${name} drop from gravel`)
    }
  }
  if (data.materials) {
    for (const [key, tools] of Object.entries(data.materials)) {
      for (const [id, speed] of Object.entries(tools)) {
        assert.ok(items.ids.has(Number(id)) && Number.isFinite(speed) && speed > 0, `Invalid tool ${id} for ${key}`)
      }
    }
    for (const [block, tool] of [['stone', 'diamond_pickaxe'], ['oak_log', 'diamond_axe'], ['dirt', 'diamond_shovel']]) {
      const tools = data.materials[blocks.byName.get(block).material]
      assert.ok(tools[items.byName.get(tool).id] > 1, `Missing ${tool} speed for ${block}`)
    }
  }
  if (data.recipes) validateRecipes(data.recipes, items)
  validateShapes(data)
  if (legacy.includes(version)) testLegacyCollisionShapes(version, data.blockCollisionShapes)
}

function compare (directory, previous) {
  const files = dir => fs.readdirSync(dir, { recursive: true }).filter(name => name.endsWith('.json')).sort()
  assert.deepEqual(files(directory), files(previous), 'Generated file list changed')
  for (const file of files(directory)) {
    const read = dir => fs.readFileSync(path.join(dir, file))
    assert.ok(read(directory).equals(read(previous)), `${file} changed between runs`)
  }
}

module.exports = { readData, validate, compare }
if (require.main === module) {
  const [version, previous] = process.argv.slice(2)
  assert.ok(versions.includes(version), 'Usage: node tools/validate.js <target from versions.json> [previous output directory]')
  const directory = path.join(__dirname, '../mc', version, 'run/server/minecraft-data', version === '1.13' ? '1.13.2' : version)
  const data = readData(version, directory)
  validate(version, data)
  if (previous) compare(directory, previous)
  console.log(`${version} passed with ${data.blocks.length} blocks and ${data.items.length} items${previous ? ' and identical output' : ''}.`)
}
