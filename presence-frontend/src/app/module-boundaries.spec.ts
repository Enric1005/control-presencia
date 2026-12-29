import { readFileSync, readdirSync } from 'node:fs';
import { join } from 'node:path';

const root = join(process.cwd(), 'src/app');
const modules = ['punching', 'consultation', 'scheduling'];

function filesOf(folder: string): string[] {
  return readdirSync(root, { recursive: true, encoding: 'utf8' })
    .map((file) => file.replaceAll('\\', '/'))
    .filter((file) => file.startsWith(`${folder}/`) && file.endsWith('.ts'));
}

function importsOf(file: string): string[] {
  const code = readFileSync(join(root, file), 'utf8');
  return [...code.matchAll(/(?:from|import)\s*\(?\s*'([^']+)'/g)].map((found) => found[1]);
}

function importsBetween(folder: string, forbidden: readonly string[]): string[] {
  return filesOf(folder).flatMap((file) =>
    importsOf(file)
      .filter((path) => forbidden.some((module) => path.includes(`../${module}/`)))
      .map((path) => `${file} -> ${path}`),
  );
}

describe('module boundaries', () => {
  it('reads the files it has to check', () => {
    expect(filesOf('punching').length).toBeGreaterThan(5);
    expect(importsOf('app.routes.ts')).toContain('./punching/punching.routes');
  });

  it.each(modules)('%s does not import other modules', (module) => {
    const others = modules.filter((other) => other !== module);

    expect(importsBetween(module, others)).toEqual([]);
  });

  it('the core does not import any module', () => {
    expect(importsBetween('core', modules)).toEqual([]);
  });
});
