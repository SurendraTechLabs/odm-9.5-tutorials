// Asks the DMN model the 29 questions of video 36. With a name: shows one answer.
import fs from 'node:fs';
import { ask } from './engine.mjs';
const showName = process.argv[2];
{
  let good = 0, bad = 0;
  for (const line of fs.readFileSync(new URL('test-cases.txt', import.meta.url), 'utf8').split(/\r?\n/)) {
    if (!line.trim() || line.startsWith('#')) continue;
    const f = line.split('|').map(s => s.trim());
    if (showName && f[0] !== showName) continue;
    const a = ask(+f[1], f[2] === 'y', +f[3], +f[4], +f[5]);
    if (showName) { console.log(JSON.stringify(a, null, 2)); process.exit(); }
    const right = a.Price === +f[7] && (a['No offer because'].length === 0) === (f[6] === 'y');
    if (right) good++; else { bad++; console.log(`RED  ${f[0]}: expected ${f[7]}, answer ${a.Price}`); }
  }
  console.log(`DMN: ${good} green, ${bad} red`);
  process.exit(bad ? 1 : 0);
}
