# Video 25: Call your decisions with REST

Video: https://youtu.be/q2g2bvZY_Bw

No new project. This lab uses the server as it is at the end of [video 23](../23-deploy-ruleapps): the RuleApp `loan_app` with the ruleset `check_loan` 1.0 (enabled, car limit 80,000) and 1.1 (disabled).

You need Windows PowerShell. All commands were run with version 5.1.

## The address

```
http://localhost:9060/DecisionService/rest/v1/loan_app/check_loan
```

| Address ends with | You get |
|---|---|
| `loan_app/check_loan` | the newest version that is switched on |
| `loan_app/1.0/check_loan/1.0` | always this version |
| `loan_app/check_loan/openapi?format=JSON` | the description of the service (open it in the browser) |

## 1. Bruno

```powershell
$url = "http://localhost:9060/DecisionService/rest/v1/loan_app/check_loan"
$question = '{"theLoan": {"type": "Car", "amount": 60000, "borrower": {"name": "Bruno", "annualIncome": 90000, "country": "FR"}}}'
$answer = Invoke-RestMethod -Uri $url -Method Post -ContentType "application/json" -Body $question
$answer.theLoan
$answer.__DecisionID__
```

Answer: approved True, rate 5.5, fee 180, no reasons. The decision ID is a new one for every call.

## 2. Carla

```powershell
$question = '{"theLoan": {"type": "Car", "amount": 80001, "borrower": {"name": "Carla", "annualIncome": 15000, "country": "FR"}}}'
$answer = Invoke-RestMethod -Uri $url -Method Post -ContentType "application/json" -Body $question
$answer.theLoan.reasons
```

Answer:

```
1.2: the yearly income is below 20,000
1.3: the amount is above the limit for this type of loan
```

## 3. Three mistakes

A wrong address:

```powershell
$wrong = "http://localhost:9060/DecisionService/rest/v1/loan_app/check_lone"
$answer = Invoke-RestMethod -Uri $wrong -Method Post -ContentType "application/json" -Body $question
```

A spelling mistake in a field (`amuont`):

```powershell
$question = '{"theLoan": {"type": "Car", "amuont": 60000, "borrower": {"name": "Bruno", "annualIncome": 90000, "country": "FR"}}}'
$answer = Invoke-RestMethod -Uri $url -Method Post -ContentType "application/json" -Body $question
```

A type that the policy does not know:

```powershell
$question = '{"theLoan": {"type": "Boat", "amount": 60000, "borrower": {"name": "Bruno", "annualIncome": 90000, "country": "FR"}}}'
$answer = Invoke-RestMethod -Uri $url -Method Post -ContentType "application/json" -Body $question
$answer.theLoan
```

| Mistake | Status | What the details say |
|---|---|---|
| wrong address, or the version is switched off | 404 | GBRXH0501E, Cannot get the information about the ruleset |
| wrong name of a field | 500 | GBRXH0504E, Unrecognized field "amuont" |
| wrong name of the parameter (see [video 24](../24-res-console)) | 400 | GBRXH0529E, `theLoan` is null |
| unknown type of loan | 200 | nothing: approved True, rate 0.0, fee 0 |

## Not decided is not rejected

A program needs three ways out: yes, no, and "I do not know yet". No answer from the server is not a rejection.

## Security

This lab server answers without a user and without encryption. Use it only on your own computer. A real server needs HTTPS and one user for each application, with only the right to ask. Never write a password into the code.

## Your turn

Peter wants 800,000 for a house. He earns 150,000, lives in the United States, and has one unpaid debt of 51,000. Write down the rate and the fee from the [loan policy (PDF)](../../module-4-engine-and-trusted-rules/15-project-loan-policy/loan-policy.pdf), then send the question. What is missing in the answer?

<details>
<summary>Show the solution</summary>

```powershell
$question = '{"theLoan": {"type": "Home", "amount": 800000, "borrower": {"name": "Peter", "annualIncome": 150000, "country": "US", "debts": [{"amount": 51000, "settled": false}]}}}'
$answer = Invoke-RestMethod -Uri $url -Method Post -ContentType "application/json" -Body $question
$answer.theLoan
```

Answer: approved True, rate 3.1, fee 1200, no reasons.

The review by a person is missing. Our rule only prints a sentence on the server, and the loan has no field for it. So the caller never sees it. If an application needs to know it, the answer needs a field for it.

</details>
