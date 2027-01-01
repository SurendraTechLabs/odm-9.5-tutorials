# Video 37: Project 2, from our computer to the customer (part 2)

Video: https://youtu.be/GEjX4c_TShQ

The department changes the tariff in the browser, a second person approves it, and a web page shows the new price. A small program helps the owner: it tests every change, and it deploys only a complete release. The company is invented.

| File | What it is |
|---|---|
| [`change-letter.md`](change-letter.md) | the letter of the department |
| `insurance-lab-37-start.zip` | the project: rules, Java model, tests, the helper, the web page |
| `insurance-lab-37-solution.zip` | the tests and the rule texts for every step, and for "Your turn" |

## What you need

- The server of [video 3](../../module-1-foundations/03-lab-setup) (container `odm-lab`), and Java 21.
- The Build Command in `C:\odm-lab\build-tool` ([video 29](../../module-7-professional/29-rules-in-git), step 3) and the Java libraries in `C:\odm-lab\java-client\lib` ([video 26](../../module-6-deploy-and-connect/26-java-sessions)).
- Two browser windows that do not share their sign-in, for example a normal one and a private one. One is for Emma (`rtsUser1`), one is for Tom (`rtsUser2`). These are lab users of IBM's developer image, and their password is their name. Only for localhost.

## Who does what

| Person | User | Work |
|---|---|---|
| Emma, author | `rtsUser1` | changes the rules in Decision Center |
| Tom, approver | `rtsUser2` | says yes or no |
| You, owner | `odmAdmin` | plan, test and deploy with `center/Center.java` |

The helper uses the REST API of Decision Center. It never changes a rule, and it never approves anything. You can read all of it in `center/Center.java`. The description of the API is on your own server: http://localhost:9060/decisioncenter-api

## 1. The first version goes live

Unpack the start zip into `C:\odm-lab\insurance-37`, and open PowerShell there.

```powershell
cd C:\odm-lab\insurance-37
$env:DC_USER = "odmAdmin";    $env:DC_PASSWORD = "odmAdmin"       # lab users, only for localhost
$env:RES_USER = "resDeployer"; $env:RES_PASSWORD = "resDeployer"
java center/Center.java import
java center/Center.java deploy
```

29 green on your computer, and 29 green on the server. From now on, the rules live in Decision Center. The folder `insurance-service` was only needed for the import.

The page for the customer, in a second PowerShell window:

```powershell
cd C:\odm-lab\insurance-37
java website/PriceApp.java
```

Open http://localhost:8086 and click the button: 560. Leave it running.

## 2. The letter, and the plan

Read `change-letter.md`. First write the two new prices into `tests/test-cases.txt`: `electric car` is 383 now, and `young driver and electric car` is 608. Then plan:

```powershell
java center/Center.java plan "February 2027" "electric cars" "Goal: more careful drivers with electric cars. Point 3.5: 15 % instead of 10 %."
java center/Center.java deploy      # STOP: the release is not complete
```

## 3. Emma changes the rule

http://localhost:9060/decisioncenter as `rtsUser1`: Work, `electric cars`, tab Decision Artifacts, package `price`, rule `3-5 electric car`, pencil. Change 10 to 15 (keep the minus), save with a comment. Then, on the right under Authors: Working, Finish working.

```powershell
java center/Center.java check
```

## 4. You are Tom

As `rtsUser2`: Work, `electric cars`. Read the goal and the list of new prices. All tests are green. Do you say yes?

<details>
<summary>My answer</summary>

No. The goal is careful drivers with electric cars, and they are not in the list. `both discounts` is still 560: -15 and -15 is -30, but point 4.1 stops it at -20, as before.

Under Approvers: Not Reviewed, Reject changes. Write the customer, the price and the reason.

</details>

## 5. The second try

The department answers: all discounts together may be 25 % now, and this customer pays 525. Write 525 into the line `both discounts` of the tests.

Emma's page Work is empty now, because she is still "Finished". She goes over Library, `insurance-service`, Releases, `February 2027`, `electric cars`, and chooses Finished, Resume working. Then she changes the rule `4-1 largest discount` in the package `limit`, and she finishes again. The number 20 is in this rule three times.

`java center/Center.java check` stays red as long as the number in the calculation (`- 20`) is old. Our tests do not see an old number in the condition or in the text for the customer. So Tom must read the rule too.

## 6. Yes, and live

```powershell
java center/Center.java status      # who has to do something?
```

1. Tom: Work, `electric cars`, Not Reviewed, Approve changes.
2. You: `java center/Center.java close`
3. Tom: Work, `February 2027`, approve the release.
4. You: `java center/Center.java deploy`

Click the button on the page again: 525.

## Your turn: older than 75

The next letter: **3.6 Driver older than 75: +25 %.**

1. `java center/Center.java plan "March 2027" "older drivers" "Goal: point 3.6, older than 75, +25 %."`
2. Write two tests: a driver of 75, and a driver of 76. Calculate the prices on paper.
3. Emma: package `price`, the plus above the list, New Rule, name `3-6 older driver`.
4. Check, approve, close, approve, deploy.
5. Before Tom says yes: which prices should be in the list, and which ones should not?

<details>
<summary>My solution</summary>

```
driver of 75 | 20000 | n | 75 | 50 | 0 | y | 383 | 3.4
driver of 76 | 20000 | n | 76 | 50 | 0 | y | 495 | 3.4 3.6
```

The rule is in the solution zip. 31 green, and there is exactly one line in the list: `driver of 76: 383 -> 495`. If the driver of 75 is there too, the rule says "at least" and not "more than". I tested this solution with the ODM engine, not by clicking through Decision Center.

</details>

## If something does not work

| You see | Reason |
|---|---|
| `status 401` | wrong DC_USER or DC_PASSWORD, or you opened a new PowerShell window |
| `insurance-service is already in Decision Center.` | the import was done before. To begin again, delete the service in the library and the RuleApp `insurance` in the console |
| `rtsUser1 is still working on ...` | Emma must choose Finish working |
| `There is no open change.` | the change is already with Tom, or it is complete |
| The page says "No price yet" | no version is enabled on the server: run `deploy` |

In your company: give the program its own users with only the rights that it needs, never the administrator. And nobody else gets the password for the deployment.
