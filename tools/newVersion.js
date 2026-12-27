const fs = require('node:fs')
const { join } = require('node:path')
const manifest = require('../versions.json')

function bump (newVersion) {
  if (!/^[0-9][a-zA-Z0-9._-]*$/.test(newVersion)) {
    throw new Error('Expected a Minecraft version such as 26.4 or 22w19a')
  }
  const oldVersion = manifest.at(-1)
  const oldDir = join(__dirname, '../mc', oldVersion)
  const newDir = join(__dirname, '../mc', newVersion)
  if (fs.existsSync(newDir)) {
    console.warn(`New version directory already exists: ${newDir}`)
    return false
  }

  const gradle = fs.readFileSync(join(oldDir, 'build.gradle'), 'utf8')
  const declaration = `version "${oldVersion}"`
  if (!gradle.includes(declaration)) throw new Error(`Missing ${declaration} in ${oldDir}/build.gradle`)

  // A local run can leave a whole world, generated data and Gradle caches in the previous module.
  fs.mkdirSync(newDir)
  fs.cpSync(join(oldDir, 'src'), join(newDir, 'src'), { recursive: true })
  fs.writeFileSync(join(newDir, 'build.gradle'), gradle.replace(declaration, `version "${newVersion}"`))
  manifest.push(newVersion)
  fs.writeFileSync(join(__dirname, '../versions.json'), JSON.stringify(manifest, null, 2))
  return true
}

module.exports = bump
if (require.main === module) {
  const [newVersion] = process.argv.slice(2)
  if (!newVersion) {
    console.error('Usage: node newVersion.js <newVersion>')
    process.exit(1)
  }
  bump(newVersion)
}
