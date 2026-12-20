const groups = require('../versions.json')

const targets = Object.entries(groups).flatMap(([group, releases]) =>
  releases.map(version => ({ group, version })))
const versions = targets.map(target => target.version)

if (new Set(versions).size !== targets.length) {
  throw new Error('Each Minecraft version must belong to exactly one Stonecutter group')
}

function groupFor (version) {
  const target = targets.find(target => target.version === version)
  if (!target) throw new Error(`Unsupported Minecraft version: ${version}`)
  return target.group
}

module.exports = { versions, groupFor }

if (require.main === module) {
  console.log(JSON.stringify(targets))
}
