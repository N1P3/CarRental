import { readFile, writeFile } from 'node:fs/promises'
import openapiTS, { astToString } from 'openapi-typescript'

const contract = new URL('../docs/openapi-v1.yaml', import.meta.url)
const output = new URL('./src/shared/api/schema.d.ts', import.meta.url)
const declarations = astToString(await openapiTS(contract), { formatOptions: { removeComments: true } })

if (process.argv.includes('--check')) {
  const existing = (await readFile(output, 'utf8')).replace(/\r\n/g, '\n')
  if (existing !== declarations) {
    console.error('API types are stale. Run pnpm api:types.')
    process.exitCode = 1
  }
} else {
  await writeFile(output, declarations)
}
