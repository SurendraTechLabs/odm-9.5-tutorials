# Video 23: Deploy, RuleApps and versions

Video: https://youtu.be/Z24MsjsTXQk

- `loan-lab-23-start.zip`: the start project. The rules are those of video 21, the limit for car loans is 80,000. New: the Java classes have an empty constructor and a setter for every field, because the server needs them to read a request in JSON.

## Before you start

This lab uses a fresh copy of `loan-service`, because the Java model has changed. A deleted service is gone with its branches, tests, simulations and history. So look first at what you would lose.

1. Library, small arrow beside `loan-service`, Delete.
2. Library, icon "Import Decision Service", choose `loan-lab-23-start.zip`, Import. You do not need Eclipse.

## In the video

1. `loan-service`, main, tab Deployments, open `loan dep`, pencil.
   - Targets: tick "Decision Service Execution".
   - Ruleset Properties: "Increment minor ruleset version numbers".
   - General: Nonproduction. Save, Create New Version.
2. Deploy icon at the top right, Deploy, OK. Then open the report. The first version is 1.0.
3. Console of the Rule Execution Server (`http://localhost:9060/res`), Explorer, `loan_app`, `check_loan`, "Test ruleset". Choose JSON, replace the example by this request, and click "Execute Request":

```json
{"theLoan": {"type": "Car", "amount": 85000, "borrower": {"name": "Paul", "annualIncome": 50000, "country": "DE"}}}
```

4. Rule `1-3 type limits`: change the car limit from 80,000 to 90,000, save, and deploy again. The new version is 1.1.
5. Ask both versions, and then without numbers. For that, take the two numbers out of the address of the test page, so that the path is `/loan_app/check_loan`.
6. Go back: open version 1.1 in the console, Edit, status Disabled, Save. Ask again without numbers.

| Ruleset path | 1.0 and 1.1 enabled | 1.1 disabled |
|---|---|---|
| `/loan_app/1.0/check_loan/1.0` | rejected | rejected |
| `/loan_app/1.0/check_loan/1.1` | approved, rate 5.5, fee 120 | error 404 |
| `/loan_app/check_loan` | approved (from 1.1) | rejected (from 1.0) |

Be careful with "Use the base version numbers": after a rollback, the next deployment does not become 1.2. It replaces 1.1 and switches it on again.

## Your turn

Raise the limit for education loans to 50,000, and deploy it. Which version number do you get? Test an education loan of 48,000 with the old version and with the new one. Then go back to the old version, without deleting anything, and prove that the newest one is not used anymore.

<details>
<summary>Show the answer</summary>

- After the steps of the video, the new version is 1.2.
- Request: `{"theLoan": {"type": "Education", "amount": 48000, "borrower": {"name": "Paul", "annualIncome": 50000, "country": "DE"}}}`
- Versions 1.0 and 1.1 reject it (limit 45,000). Version 1.2 approves it, rate 2.5, fee 0.
- To go back: set the status of 1.2 to Disabled. Then `/loan_app/check_loan` rejects the loan again. Version 1.1 is still disabled, so 1.0 answers.

</details>
