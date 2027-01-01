# Video 38: Best practices, a project that nobody wants to touch

Video: https://youtu.be/jjWHfn2sYo8

An old project with the car tariff of video 36. All prices are right, but the names are bad, the order is hidden in priorities, and some numbers are hidden in Java. You clean it up in seven steps, and no customer notices it.

| File | What it is |
|---|---|
| `tidy-lab-38-start.zip` | the old project, with the safety net |
| `tidy-lab-38-steps.zip` | the whole project after every step, and the first try of step 4 that is red |
| `tidy-lab-38-solution.zip` | "Your turn" |

## What you need

- Rule Designer from [video 3](../../module-1-foundations/03-lab-setup).
- Java 21, the Build Command in `C:\odm-lab\build-tool` ([video 29](../../module-7-professional/29-rules-in-git), step 3) and the Java libraries in `C:\odm-lab\java-client\lib` ([video 26](../../module-6-deploy-and-connect/26-java-sessions)). No server is needed.

Unpack the start zip into `C:\odm-lab\tidy`. In Rule Designer, import the two projects `insurance-model` and `insurance-service` from there (File, Import, Existing Projects into Workspace). Do not copy them into the workspace, so that `check.cmd` sees your changes. Save all files in Rule Designer before every check.

## Habit 1: the safety net

```powershell
cd C:\odm-lab\tidy
.\check.cmd
```

```
Tests: 29 green, 0 red
Customers: 2000 answers written to before.txt
Rules that nobody needed: all.k2b copy
```

- 29 questions come from the tariff: is the price right?
- 2,000 customers are made by chance, the same ones every time. Their answers are in `before.txt`. From now on, every answer must be the same.
- The third line names the rules that none of these questions needed.

**The rhythm:** one small step, `.\check.cmd`, next step. If you find a mistake in the tariff, write it down, and repair it later.

## The steps

| Habit | What you do | Folder in the steps zip |
|---|---|---|
| 2 Names | rename all rules: the number of the tariff and two or three words (`k5` becomes `3-5 electric car`) | `1-names` |
| 3 Delete | read the rule that nobody needed. Can it ever fire? Then delete it | `2-dead-rule` |
| 4 Steps | packages `check`, `price` and `limit`, one task each (Fastpath). Remove the priorities and the line "the offer is possible". The condition belongs on the arrow from check to price | `3-steps-first-try` (red), `3-steps` |
| 5 Tables | the four base prices become one table, and the three accident rules too | `4-tables` |
| 6 Out of Java | delete `finish()` in `Offer.java`, and update the BOM (video 7). Two new rules for 4.1 and 4.3, each in its own package and step | `5-out-of-java` |
| 7 One place | a new field `largestDiscount` in `Offer.java`. One rule sets it, one rule uses it | `6-one-place` |

`7-letter` is the clean project with the letter of video 37: 2 numbers in 2 rules. `check.cmd` shows 516 other answers there, and that is the change. All of these customers have an electric car.

`.\check.cmd "both discounts"` shows the whole answer for one question.

Names of rules cannot have a dot. That is why it is `3-5`, and not `3.5`.

## Your turn: the smallest price

In `4-3 smallest price`, the number 250 is there three times. Start with the folder `7-letter`.

1. Delete `before.txt`, and run `.\check.cmd` once. This is your new "before".
2. Clean up: one number, one place. The check must say: 2000 the same answer.
3. The next letter: the smallest price is 280. Change the number, and the tests that it touches. Now 42 customers must be different.

<details>
<summary>My solution</summary>

`Offer.java` already has a field `smallestPrice`: `raiseTo` fills it, and `getPrice` uses it at once. If a rule sets this field at the beginning, the price is never below it. So the rule 4.3 never fires, and the reason is missing in the answer. My new field has another name: `lowestPrice`.

Package `price`, rule `4-3 smallest price`:

```
then
    set the lowest price of 'the offer' to 250 ;
```

Package `minimum`, rule `4-3 stop at the smallest price`:

```
if
    the price of 'the offer' is less than the lowest price of 'the offer'
then
    raise the price of 'the offer' to the lowest price of 'the offer' because "4.3 the smallest price is " + the lowest price of 'the offer' ;
```

For 280, two lines of the tests change: `smallest price` is 280, and `price of exactly 255` is 280 now, with the point 4.3.

</details>
