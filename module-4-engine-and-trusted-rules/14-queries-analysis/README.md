# Video 14: Queries and rule analysis

Video: https://youtu.be/WA6gKuSlMvY

- `loan-lab-14-start.zip`: import this to follow along. It has four planted mistakes, and the `queries` folder is empty.
- `loan-lab-14-finished.zip`: the three queries of the video plus "uses the type", and all four mistakes are repaired.

## The queries

| Query | Condition | Matches in the start project |
|---|---|---|
| rate rules | each business rule is in package "rate" | 5 |
| uses the amount | each business rule uses the value of the requested amount of 'the loan' | 15 (7 rules, and the interest rate table with 8 rows) |
| modifies the fee | each business rule modifies the value of the fee of 'the loan' | 4 |

A query for business rules does not show the technical rule "minimum amount", or the condition on the ruleflow arrow.

## Results (Run > Run Configurations > Decision Operation)

| Customer | Start | Finished |
|---|---|---|
| Cora (car, 40,000) | fee 150 | fee 300 |
| Victor (2,500,000) | rejected, the same reason 3 times | rejected, one reason |

The rule analysis finds 5 problems in the start project (4 mistakes; the redundant rule has 2 lines), and no problems in the finished project.

## Your turn: answers

<details>
<summary>Show the answers</summary>

1. The query is: each business rule uses the value of the type of 'the loan'. It has 6 matches: big car fee, car fee, home fee, personal fee, type limits, and the interest rate table. The limit for car loans is in "type limits", so that is the rule to change.
2. The new rule for France (fee 400) is in conflict with both car rules. The analysis shows two lines:
   - with "big car fee": for example a car loan of 30,001 in France, 300 or 400
   - with "car fee": for example a car loan in France up to 30,000, 150 or 400

   The tool cannot know which fee is right. Ask the bank first, and then say in each rule exactly which loans it is for.

</details>
