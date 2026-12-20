const fs = require('node:fs')
const { join } = require('node:path')
const manifest = require('../versions.json')

function bump (newVersion) {
  if (Object.values(manifest).some(versions => versions.includes(newVersion))) {
    console.warn(`Version ${newVersion} already exists.`)
    return false
  }
  if (!/^\d+\.\d+(?:\.\d+)?(?:-[a-zA-Z0-9.-]+)?$/.test(newVersion)) {
    throw new Error('Expected a Minecraft release version, for example 26.4')
  }

  // New releases inherit the Mojmap implementation. Keep the active version
  // unchanged until the new target builds and its output has been checked.
  manifest.mojmap.push(newVersion)
  fs.writeFileSync(join(__dirname, '../versions.json'), JSON.stringify(manifest, null, 2) + '\n')
  return true
}

module.exports = bump
if (require.main === module) {
  bump(process.argv[2])
}
