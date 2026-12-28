# Video 27: Connect a real application

Video: https://youtu.be/9YV8qFLicys

A small website for loans. The page shows a form, the application asks ODM, and ODM decides. There is no rule of the bank in the application.

| File | What it does |
|---|---|
| `LoanApp.java` | the application: takes the form, asks ODM, gives the answer back |
| `loan.html` | the page: a form and an answer |
| `solution/` | the solution of "Your turn": three debts |

## What you need

- Java 21 (tested with Temurin 21.0.9 in Windows PowerShell). Nothing to install, nothing to build.
- The running container `odm-lab` from [video 3](../../module-1-foundations/03-lab-setup).
- The server as it is at the end of [video 23](../23-deploy-ruleapps): RuleApp `loan_app` with `check_loan` 1.0 (enabled, car limit 80,000) and 1.1 (disabled).

## 1. Start

Put `LoanApp.java` and `loan.html` into `C:\odm-lab\loan-website`:

```powershell
cd C:\odm-lab\loan-website
java LoanApp.java
```

Open `http://localhost:8085`. To stop the application, press Ctrl+C in the PowerShell window.

Settings come from the environment: `ODM_URL` (another address), and for a server that asks for a sign-in `ODM_USER` and `ODM_PASSWORD`. Never write a password into the file.

## 2. Ask

| Name | What for | Amount | Income | Country | Answer |
|---|---|---|---|---|---|
| Bruno | Car | 60,000 | 90,000 | France | approved, 5.5 %, fee 180 |
| Carla | Car | 80,001 | 15,000 | France | rejected, 1.2 and 1.3 |
| Dora | Car | 95,000 | 90,000 | France | rejected, 1.3 |

The application prints the number of every decision in its window. The customer sees the same number on the page. You need it in video 28.

## 3. Change the policy

Leave the website running. In Decision Center, `loan-service`, branch `main`, folder `check`: open the rule `1-3 type limits`, change the car limit from 90,000 to 100,000, and save. Deploy with `loan dep`: latest 1.1, new 1.2.

Ask for Dora again: approved, 5.5 %, fee 180. Nobody touched the website.

## 4. ODM is away

```powershell
docker stop odm-lab
```

Click Ask: "No decision yet". Then:

```powershell
docker start odm-lab
```

ODM needs some time. On our computer, the website worked again after 39 seconds in one test, and after 86 seconds in another. Rules and versions are still there.

The application waits 3 seconds for the connection and 10 seconds for the answer. With 5 seconds, the first question after a long pause got no answer.

## Your turn

The form knows only one unpaid debt. Extend it, so that the customer can enter three. Then ask for a home loan of 100,000 in Germany with an income of 90,000, first with two unpaid debts of 100, then with three. And check: did you write any number of the policy into the application?

<details>
<summary>Show the solution</summary>

The two files in `solution/`: three fields `debt1`, `debt2`, `debt3` in the page, and a loop in the method `json`. Stop the first application before you start this one, because both use port 8085.

| Unpaid debts | Answer |
|---|---|
| two of 100 | approved, 3.6 %, fee 650 |
| three of 100 | rejected, 1.5: more than 2 unpaid debts |

The application only sends the debts. That more than two are too many stands only in the rules.

</details>
