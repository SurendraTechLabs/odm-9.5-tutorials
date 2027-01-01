# Video 36: Project 2, a car insurance from an empty folder (part 1)

Video: https://youtu.be/-kXvN9Rmvxs

One page with a tariff, and an empty folder. You build the whole decision service: model, words, rules, tables and ruleflow. The company is invented.

| File | What it is |
|---|---|
| [`car-tariff.md`](car-tariff.md) | the specification, one page |
| `insurance-lab-36-start.zip` | the start folder: the tariff, 29 tests, and the files to build and test. No model, no rules |
| `insurance-lab-36-finished.zip` | the finished project |
| `insurance-lab-36-steps.zip` | the first version with both mistakes of the video, and the solution of "Your turn" |

## What you need

- Rule Designer from [video 3](../../module-1-foundations/03-lab-setup).
- To build and test without Eclipse: Java 21, the Build Command in `C:\odm-lab\build-tool` ([video 29](../../module-7-professional/29-rules-in-git), step 3) and the Java libraries in `C:\odm-lab\java-client\lib` ([video 26](../../module-6-deploy-and-connect/26-java-sessions)). No server is needed.

Unpack the start zip into `C:\odm-lab\insurance`, and read `car-tariff.md` with a pen.

## Stop 1: the model

Which classes, and which fields? Write them down before you open the answer.

<details>
<summary>My answer</summary>

| Class | Fields | |
|---|---|---|
| `Request` | `car`, `driver` | the question, only goes in |
| `Car` | `value`, `electric` | |
| `Driver` | `age`, `licenceYears`, `accidents` | |
| `Offer` | `possible`, `basePrice`, `percent`, `discount`, `price`, `reasons` | the answer, only comes out |

- The question and the answer are two objects. So nobody can send an answer together with the question.
- Numbers that the department changes (50 %, 25 years, the limit of 20 %) are in the rules. Adding, rounding and the list of reasons are in Java: see `change`, `getPrice` and `refuse` in `Offer.java`.

</details>

## Stop 2: the right tool

An action rule or a decision table, for every point of the page? And how many steps does the ruleflow need?

<details>
<summary>My answer</summary>

| Point | In the project | Package |
|---|---|---|
| 1.1, 1.2, 1.3 | three action rules | `check` |
| 2 | decision table `2 base price` | `price` |
| 3.1, 3.3, 3.4, 3.5 | four action rules | `price` |
| 3.2 | decision table `3-2 accidents` | `price` |
| 4.1 | action rule | `limit` |
| 4.2 | rounding, in `Offer.getPrice` | Java |
| 4.3 | action rule | `minimum` |

Ruleflow: check, then (if the offer is possible) price, limit, minimum.

</details>

## Build it in Rule Designer

You know every step from the loan project. The steps in the right order:

1. Java project `insurance-model` with the package `insurance` and the four classes ([video 4](../../module-1-foundations/04-first-rule-project)). Every class needs an empty constructor.
2. Main rule project `insurance-service`. In the Decision Service Map: Import XOM (`insurance-model`), then Create BOM with all classes.
3. The words ([video 5](../../module-2-model-and-words/05-rule-model)). Start with the sentence that you want to read:

   | Member | Phrase |
   |---|---|
   | `Offer.refuse(String)` | `refuse {this} because {0}` |
   | `Offer.change(int, String)` | `change the price of {this} by {0} percent because {1}` |
   | `Offer.raiseTo(int, String)` | `raise the price of {this} to {0} because {1}` |
   | `Offer.discount` | `{total discount} of {this}` |
   | `Driver.licenceYears` | `{years with a licence} of {this}` |
   | `Car.electric` | `{this} is electric` |

4. Variable set `insurance variables`: `request` (type `insurance.Request`, "the request") and `offer` (type `insurance.Offer`, "the offer", initial value `new insurance.Offer()`).
5. Decision operation `car price`: input `request`, output `offer`, ruleset name `car_price`.
6. Packages, rules and tables ([video 8](../../module-3-writing-rules/08-action-rules), [video 9](../../module-3-writing-rules/09-decision-tables)). Rule names start with the number of the page, with a dash: `3-1 young driver`.
7. Ruleflow `price flow` ([video 10](../../module-3-writing-rules/10-ruleflows)), all tasks in Fastpath. Then choose it in the decision operation.
8. Deployment configuration `insurance dep`, RuleApp name `insurance`, with the operation `car price` ([video 23](../../module-6-deploy-and-connect/23-deploy-ruleapps)).

With the same names, `build.cmd` and `test.cmd` find your project. Put both projects into `C:\odm-lab\insurance` (when you create a project, switch off "Use default location").

You only want to look? Import both projects of the finished zip: File > Import > Existing Projects into Workspace.

## Test it

```powershell
cd C:\odm-lab\insurance
.\test.cmd                       # builds, and asks all 29 questions
.\test.cmd "both discounts"      # one customer, with every line of the price
```

```
Tests: 29 green, 0 red

possible    true
base price  700
percent     -20
price       560
  3.4 no accidents, and 10 years with a licence: -15 %
  3.5 electric car: -10 %
  4.1 the discounts are at most 20 %: +5 %
```

The right prices in `tests/test-cases.txt` come from the page, and not from the rules.

## The two mistakes

To see them, unpack the finished zip into another folder, for example `C:\odm-lab\insurance-first`, and replace its whole folder `insurance-service` by `1-first-version\insurance-service` from the steps zip. Then run `.\test.cmd` there.

1. `GBRED0040E: The ruleset variable 'offer' is read but never written`. Nobody sends an offer, so there is no object. Repair: the initial value `new insurance.Offer()` in the variable set.
2. 27 green, 2 red: "both discounts" costs 525, and not 560.

## Stop 3: why?

The rule 4.1 is right. Why does it not work?

<details>
<summary>The answer</summary>

It is in the same package as the discounts. In one task, Fastpath looks at all conditions first, and then runs the actions. At this moment, the total discount is still 0, so "more than 20" is false. The rule asks too early.

When a rule needs the result of other rules, it needs its own step after them. Move `4-1 largest discount` into the package `limit`, and add a task for it after `price`.

</details>

## Your turn

The tariff gets a new point:

```
3.6  Driver older than 75: +25 %
```

Write two tests first (75 and 76 years), and calculate the prices on paper. Then write the rule.

<details>
<summary>Show the solution</summary>

A driver of 75 or 76 often has a licence for more than 10 years. With a car of 20,000 and no accident, the discount 3.4 comes too:

```
driver of 75 | 20000 | n | 75 | 50 | 0 | y | 383 | 3.4
driver of 76 | 20000 | n | 76 | 50 | 0 | y | 495 | 3.4 3.6
```

450 - 15 % = 382.50, rounded 383. And 450 + 10 % = 495.

The rule `3-6 older driver`, in the package `price`:

```
definitions
    set 'driver' to the driver of 'the request' ;
if
    the age of 'driver' is more than 75
then
    change the price of 'the offer' by 25 percent because "3.6 driver older than 75" ;
```

31 green. The ruleflow does not change, because the rule does not need the result of another rule.

</details>

Part 2 (video 37) goes on with the project **without** point 3.6.
