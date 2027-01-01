# Video 39: ODM and its neighbors, which tool for which job

Video: https://youtu.be/DbU6phiuNto

DMN, ADS, BAW and ODM: what is what? This folder has the car tariff of [video 36](../36-insurance-1) as a DMN model, and a very small engine that runs it, without ODM. The company is invented.

| File | What it is |
|---|---|
| `car-tariff.dmn` | the tariff as a DMN model (DMN 1.3) |
| `ask.mjs` | asks the model the 29 questions of video 36 (`test-cases.txt`) |
| `compare.mjs` | compares the model with ODM: 2,000 customers, the answers of ODM are in `odm-answers.txt` |
| `engine.mjs` | the small engine: 34 lines. Only for learning, not for production |

## Look at the model

You need only a browser: open <https://demo.bpmn.io/dmn>, and drop `car-tariff.dmn` on the page. Click the blue corner of a box to open its table or formula.

| ODM | DMN |
|---|---|
| decision table | decision table, with a hit policy |
| rule in a sentence (BAL) | FEEL, a short formula language |
| ruleflow: what comes first | decision requirements diagram: what needs what |
| Decision Center, Rule Execution Server | not in DMN. The product that runs the model has to bring it |

## Run it (optional)

You need [Node.js](https://nodejs.org). It was tested with version 22. `npm install` downloads two open source packages: [dmn-moddle](https://www.npmjs.com/package/dmn-moddle) reads the file, [feelin](https://www.npmjs.com/package/feelin) understands FEEL.

```
npm install
node ask.mjs
node compare.mjs
node ask.mjs "both discounts"
```

```
DMN: 29 green, 0 red
ODM and DMN: 2000 the same answer, 0 other
```

`compare.mjs` looks at the price and at the points 1.x and 3.x of the tariff. My first version had 24 red questions. In FEEL, the sum of an empty list is not 0, it is nothing (`null`). That is why the formula of "Percent" has `append(..., 0)`.

## Which tool for which job

| Question | Then |
|---|---|
| Only a few rules, and they almost never change? | normal code |
| Does it wait for people, or take days? | a workflow, for example IBM Business Automation Workflow (BAW) |
| Do several companies or tools need one common picture? | DMN |
| Many rules, strict approvals, a Java model, or ODM already in your house? | ODM |
| A new project with decision pictures, machine learning and containers? | look at IBM Decision Intelligence too (the old name of the client managed software is ADS) |

Often the answer is two tools: a workflow for the journey, and a decision service for the answer.

## Your turn

Code, workflow, DMN, ODM or Decision Intelligence?

1. A bank has 900 rules for loans. They change every week, and the auditor asks who approved them.
2. After an accident, an expert visits the car, and the customer gets a letter two weeks later.
3. Three insurance companies want to describe one common tariff, and each one has different software.
4. A small app has two rules, and they are the same for ten years.
5. A new team wants to find fraud, with a prediction from machine learning and some rules, everything in containers.
6. An employee asks for a holiday. The boss must agree, and more than 30 days are not possible.

<details>
<summary>My answers</summary>

1. ODM: many rules, many changes, and the history of approvals.
2. A workflow: it waits for people and for days.
3. DMN: a common language for different tools.
4. Code.
5. Look at Decision Intelligence first. ODM can use a prediction too.
6. A workflow. The 30 days are one small rule inside of it.

There is not always only one right answer.

</details>

## To read more (checked on January 1, 2027)

- DMN, the standard: <https://www.omg.org/spec/DMN/>
- The new name of ADS: <https://community.ibm.com/community/user/blogs/prasoon-swaroop/2026/06/26/announcing-ibm-dicms>
- IBM's decision products: <https://www.ibm.com/solutions/decision-intelligence>
- ODM and ADS compared, IBM slides of April 2021 (old, and the plans in it are no promise): <https://responsiv.co.uk/wp-content/uploads/2021/10/Choosing-Between-ODM-and-ADS-April-2021.pdf>
- BAW calls ODM: <https://www.ibm.com/docs/en/baw/25.0.x?topic=flow-using-odm-business-rules>
