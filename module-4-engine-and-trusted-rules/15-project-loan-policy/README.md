# Video 15: From a policy document to a decision service

Video: https://youtu.be/KevS2470rhU

- `loan-policy.pdf`: the policy (two pages) and the amendment for "Your turn" (last page). The bank is invented.
- `loan-lab-15-start.zip`: import this to follow along. It has the model, the vocabulary and 33 run configurations, but no rules.
- `loan-lab-15-finished.zip`: the complete project of the video, with the repaired debt rule.
- `loan-lab-15-amendment.zip`: a solution for "Your turn".
- `test-cases.txt`: the 33 cases with the right answers from the policy. `test-cases-amendment.txt`: the same for the amendment.

Every case is a run configuration (Run > Run Configurations > Decision Operation). In the start project they work after you have built the rules and the ruleflow.

## The rules

| Policy | In the project |
|---|---|
| 1. Who can get a loan | seven action rules in package `check` |
| 2. Interest rate | decision table in package `rate` |
| 3. Fee | decision table with empty cells in package `rate` |
| 4. Review by a person | one action rule in package `review` |
| 5. Answer to the customer | one action rule in package `result` |

Ruleflow: check, then (if the loan is approved) rate and review, then result. A rejected loan goes directly from check to result.

## The big number

The first version of rule "1-4 total debt" is: the total unpaid debt of 'borrower' * 100 is more than the yearly income of 'borrower' * 40. It approves case 33 (unpaid debt 22,000,000), because the product is larger than the largest `int` in Java. The repaired condition is: the total unpaid debt of 'borrower' is more than the yearly income of 'borrower' * 0.4.

## Your turn: answers

<details>
<summary>Show the answers</summary>

Two of the 33 cases have a new right answer:

- Case 08 (car, 60,001): approved, 5.7 %, fee 180.
- Case 32 (two reasons): still rejected, but now only for point 1.2.

Five new cases:

| Case | Right answer |
|---|---|
| 34 car 80,000 | approved |
| 35 car 80,001 | rejected, 1.3 |
| 36 India 100,000 | approved, no review |
| 37 India 100,001 | approved, with a review |
| 38 India 800,000 | approved, with a review (printed only once) |

Changes in the rules: the car limit in "1-3 type limits" is 80,000, and "4 review" has a third condition for India. If you write a separate rule for India, case 38 prints the review line twice.

</details>
