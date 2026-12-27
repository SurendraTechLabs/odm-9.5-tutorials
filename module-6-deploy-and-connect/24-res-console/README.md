# Video 24: Inside the Rule Execution Server

Video: https://youtu.be/nwuU6Be3HMM

No new project. This lab uses the server as it is at the end of [video 23](../23-deploy-ruleapps): the RuleApp `loan_app` with the ruleset `check_loan` 1.0 (enabled) and 1.1 (disabled).

Console: `http://localhost:9060/res`, sign in as an administrator.

## In the video

1. Explorer: RuleApps, Resources (the Java models), Libraries. Open `loan_app`, then `check_loan` 1.0. Look at the status, the parameter `theLoan`, and the properties (who deployed it, with which configuration, from which snapshot).
2. "Test ruleset", JSON, and the good question:

```json
{"theLoan": {"type": "Car", "amount": 60000, "borrower": {"name": "Bruno", "annualIncome": 90000, "country": "FR"}}}
```

   Answer: approved, rate 5.5, fee 180.

3. The wrong question: only the name of the parameter changes.

```json
{"loan": {"type": "Car", "amount": 60000, "borrower": {"name": "Bruno", "annualIncome": 90000, "country": "FR"}}}
```

   Answer: status 400. Click "Details": `"this.engineData.theLoan" is null`.

4. Tab Statistics, open the line `localhost xuHTDS`, and read the count. Send the good question, click Refresh, and open the line again (Refresh closes it): one more. Send the wrong question: the count stays the same.
5. Server Info, unit `xuHTDS`, last page of the messages: "The interaction engineExecute has failed."
6. Diagnostics: green means that it works. Three gray lines are normal in this Docker container.

## What you see for which mistake

| Mistake | Answer to the caller | Statistics | Messages of xuHTDS |
|---|---|---|---|
| none | 200 | count + 1 | no error |
| wrong name of the parameter (`loan`) | 400, `theLoan` is null | nothing | engineExecute has failed |
| wrong name of a field (`income`) | 500, Unrecognized field "income" | nothing | nothing |
| disabled version or wrong path | 404 | nothing | loadUptodateRuleset has failed |

## The four questions

1. Is the server healthy? Diagnostics.
2. Is the right version switched on? Explorer.
3. Is the answer right when I ask by hand? Test ruleset.
4. Do the requests arrive, and do they work? Statistics, messages in Server Info, and the log of the application.

## Your turn

Ask a friend to break something, or do it yourself: switch off the newest version, or send a request with a wrong parameter name. Find the reason with the four questions, and write down what you see in each place.

<details>
<summary>Show an example</summary>

"Yesterday, a car loan of 85,000 was approved. Today, it is rejected."

1. Diagnostics: green and gray, as always.
2. Explorer: version 1.1 (car limit 90,000) shows "Status disabled". Version 1.0 (car limit 80,000) is enabled. Here is the reason.
3. Test ruleset, with the path `/loan_app/check_loan`: rejected, "1.3: the amount is above the limit for this type of loan". The server and the rules work, but the older version answers.
4. The count of version 1.0 moves. So the requests arrive, and they go to version 1.0.

Repair: talk to the person who switched it off. If it was a mistake, open version 1.1, Edit, status Enabled, Save.

</details>
