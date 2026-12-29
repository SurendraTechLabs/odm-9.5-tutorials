# Video 28: Why was it rejected? The decision trace

Video: https://youtu.be/pNIcmni3Kzk

A decision explains itself: which version of the rules answered, which steps the engine took, and which rules fired. In JSON, in XML and in Java, and a small archive that finds a decision again.

| Folder | What is in it |
|---|---|
| `trace/` | the questions as files: JSON and one XML |
| `java-client/` | `TraceClient.java`, for the folder of [video 26](../26-java-sessions) |
| `website/` | the website of [video 27](../27-connect-application), now with an archive, and `Find.java` |
| `solution/` | the solution of "Your turn" |

## What you need

- The running container `odm-lab`, and the server as it is at the end of [video 27](../27-connect-application): `check_loan` 1.0 (enabled, car limit 80,000), 1.1 (disabled), 1.2 (enabled, car limit 100,000).
- Windows PowerShell (tested with 5.1). For the website and the Java client: Java 21.

Put the files of `trace/` into `C:\odm-lab\trace`.

## 1. Which rules fired?

```powershell
cd C:\odm-lab\trace
$url = "http://localhost:9060/DecisionService/rest/v1/loan_app/check_loan"
$a = Invoke-RestMethod -Uri $url -Method Post -ContentType "application/json" -Body (Get-Content bruno.json -Raw)
$a.__decisionTrace__
$a.__decisionTrace__.rulesFired.ruleInformation.businessName
```

`executedRulesetPath` is `/loan_app/1.0/check_loan/1.2`: this version really answered. Fired: `rate.2 interest rate 5` (row 5 of the table), `rate.3 fee 3`, `result.5 answer`.

This list has no order. Try `peter.json`: the review stands after the answer, although it ran before it.

## 2. Which way did the engine take?

```powershell
$a = Invoke-WebRequest -UseBasicParsing -Uri $url -Method Post -ContentType "application/json" -Body (Get-Content peter-way.json -Raw)
[regex]::Matches($a.Content, '"businessName":"(.*?)"') | % { $_.Groups[1].Value }
```

```
loan flow
loan flow>check
loan flow>rate
rate.2 interest rate 3
rate.3 fee 2
loan flow>review
review.4 review
loan flow>result
result.5 answer
```

## 3. Carla, on Tuesday and today

Send `carla-way.json` to version 1.0, and then to `$url`:

```powershell
$old = "http://localhost:9060/DecisionService/rest/v1/loan_app/1.0/check_loan/1.0"
```

| Address | Version | Rules in the check |
|---|---|---|
| `$old` | 1.0 | `check.1-2 income`, `check.1-3 type limits` |
| `$url` | 1.2 | `check.1-2 income` |

A version that is switched off (1.1) answers with 404. So keep the answer when you get it.

The snapshot behind a version:

```powershell
$a = Invoke-RestMethod -Uri $old -Method Post -ContentType "application/json" -Body (Get-Content version.json -Raw)
$a.__decisionTrace__.rulesetProperties.property | ? name -like '*branch.name' | Format-List
```

## 4. The options

| JSON (`__TraceFilter__`) | XML (`decisionTraceFilter`) | You get |
|---|---|---|
| `infoRulesFired` | `rulesFired` | the rules, without the order |
| `infoExecutionEvents` | `executionEvents` | steps and rules, in order |
| `infoOutputString` | | what the rules printed |
| `infoRulesNotFired` | | the rules that did nothing |
| `infoRulesetProperties` | `rulesetProperties` | properties, for example the snapshot |
| `infoAllFilters` | `all` | everything: not for production |

A wrong name in JSON (`mistake.json`) gives error 500 with a list of all correct names. A wrong name in XML gives status 200 and a decision, but the way is missing. Test once that the trace is really there:

```powershell
$x = Invoke-WebRequest -UseBasicParsing -Uri $old -Method Post -ContentType "application/xml" -Body (Get-Content carla-way.xml -Raw)
([xml]$x.Content).SelectNodes("//*[local-name()='businessName']").InnerText
```

Take care of the form of the XML too. In one of our tests, `theLoan` had one level too many. The server gave no error: it decided about an empty loan.

## 5. In Java

Copy `TraceClient.java` into the folder of video 26 (`C:\odm-lab\java-client`):

```powershell
javac -cp "lib/*;classes" -d classes TraceClient.java
java -cp "lib/*;classes" TraceClient
```

Without `setTraceEnabled(true)` there is no trace: `getRulesetExecutionTrace()` is then `null`.

## 6. The archive

Stop the website of video 27 first (Ctrl+C), because both use port 8085. Put the files of `website/` into `C:\odm-lab\loan-website-28`. "Tuesday" means: ask version 1.0.

```powershell
cd C:\odm-lab\loan-website-28
$env:ODM_URL = "http://localhost:9060/DecisionService/rest/v1/loan_app/1.0/check_loan/1.0"
java LoanApp.java
```

Open `http://localhost:8085` and ask for Carla: Car, 80,001, income 15,000, France. The page shows her number. In a second PowerShell window:

```powershell
cd C:\odm-lab\loan-website-28
java Find.java L-1228-142605-377
```

Use the number from your page. Every decision is one line in `decisions.jsonl`. The time in it is universal time (UTC). If the line cannot be written, the customer gets no answer. To go back to the newest rules: stop the website, `Remove-Item Env:ODM_URL`, start again.

The number has a random part, so the same number twice is very unlikely, but not impossible. In a real application, let the database make it. ODM does not check it.

## What does it cost?

Bruno, 25 rules, on our laptop. Your numbers will be different.

| Option | Size of the answer | Time |
|---|---|---|
| no trace | 222 characters | |
| rules fired | 2,036 | under 1 ms more |
| the way | 3,513 | 1 to 2 ms more |
| everything | 33,179 | a little more than 3 ms more |

One line in our archive has about 600 characters. It holds personal data: decide who may read it and when it is deleted.

## Decision Warehouse

IBM has marked it as deprecated since version 9.0.0. Do not build anything new on it.

## Your turn

Anna wants 200,000 for a house. She earns 90,000, lives in Germany (DE), and has no debts. Write down the way that you expect. Then ask, and compare. Ask for the printed text too.

<details>
<summary>Show the solution</summary>

Send `solution/anna.json` to `$url` as in part 2.

```
loan flow
loan flow>check
loan flow>rate
rate.2 interest rate 2
rate.3 fee 1
loan flow>review
loan flow>result
result.5 answer
```

Nothing fires in the check and in the review. The rules printed: `Approved at 3.3 %, fee 650`.

</details>
