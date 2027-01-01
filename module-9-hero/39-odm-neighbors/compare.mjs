// The same 2000 customers, two engines: the answers of ODM are in the file, the DMN model answers now.
import fs from 'node:fs';
import { ask } from './engine.mjs';
let same = 0, other = 0;
for (const line of fs.readFileSync(new URL('odm-answers.txt', import.meta.url), 'utf8').split(/\r?\n/).filter(Boolean)) {
  const [who, price, why] = line.split('|').map(s => s.trim());
  const n = w => Number(who.match(new RegExp(w + ' (\\d+)'))[1]);
  const a = ask(n('car'), who.includes('electric'), n('driver'), n('licence'), n('accidents'));
  const points = [...new Set(a['No offer because'].length ? a['No offer because'] : a.Changes.map(c => c.point))];
  const odm = price === 'no offer' ? 0 : Number(price.replace('price ', ''));
  const odmPoints = why.split(';').map(s => s.trim().split(' ')[0]).filter(p => p && !p.startsWith('4.'));
  const samePoints = odm === 0 || points.sort().join() === odmPoints.sort().join();
  if (a.Price === odm && samePoints) same++; else { other++; if (other < 4) console.log(line, '-> DMN', a.Price, points); }
}
console.log(`ODM and DMN: ${same} the same answer, ${other} other`);
process.exit(other ? 1 : 0);
