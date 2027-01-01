// A very small DMN engine. No ODM, no IBM software.
// dmn-moddle reads the file, feelin understands FEEL. This program only follows the arrows.
import fs from 'node:fs';
import { DmnModdle } from 'dmn-moddle';
import { evaluate, unaryTest } from 'feelin';

const { rootElement: model } = await new DmnModdle().fromXML(fs.readFileSync(new URL('car-tariff.dmn', import.meta.url), 'utf8'));
const byId = Object.fromEntries(model.drgElement.map(e => [e.id, e]));

const value = r => (r && typeof r === 'object' && 'value' in r) ? r.value : r;
const feel = (text, facts) => value(evaluate(text, facts));
const fits = (text, v, facts) => text.trim() === '-' || value(unaryTest(text, { ...facts, '?': v })) === true;

/** One decision: first everything it needs, then its own table or formula. */
function decide(d, facts) {
  if (d.name in facts) return facts[d.name];
  for (const need of d.informationRequirement ?? [])
    if (need.requiredDecision) decide(byId[need.requiredDecision.href.slice(1)], facts);
  const logic = d.decisionLogic;
  if (logic.$type === 'dmn:LiteralExpression') return facts[d.name] = feel(logic.text, facts);
  const asked = logic.input.map(i => feel(i.inputExpression.text, facts));
  const hits = logic.rule.filter(r => r.inputEntry.every((c, i) => fits(c.text, asked[i], facts)))
    .map(r => r.outputEntry.map(o => feel(o.text, facts)))
    .map(o => o.length === 1 ? o[0] : Object.fromEntries(o.map((v, i) => [logic.output[i].name, v])));
  if (logic.hitPolicy === 'COLLECT') return facts[d.name] = hits;
  if (hits.length !== 1) throw new Error(`${d.name}: ${hits.length} rows fit, exactly one is allowed`);
  return facts[d.name] = hits[0];
}

export function ask(v, electric, age, licence, accidents) {
  const facts = { Car: { value: v, electric }, Driver: { age, licence, accidents } };
  decide(byId.price, facts);
  return facts;
}
