# Video 30: One command builds, tests and deploys

Video: https://youtu.be/ZcO50de2-PA

One command file checks Git, builds the RuleApp, asks 36 test questions, deploys, and asks the server the same questions again. It stops at the first problem.

| File | What it is |
|---|---|
| `loan-lab-30-start.zip` | the rule project (car limit 110,000) with `pipeline.cmd`, `build.cmd`, `tests/` and `deploy/` |
| `eva.json` | the question of Eva: a car for 115,000 |
| `solution/` | the test file and the rule of "Your turn" |

## What you need

- Git, Java 21, Windows PowerShell 5.1.
- The running container `odm-lab` from [video 3](../../module-1-foundations/03-lab-setup).
- The Build Command in `C:\odm-lab\build-tool` from [video 29](../29-rules-in-git), step 3.
- The library folder `C:\odm-lab\java-client\lib` from [video 26](../../module-6-deploy-and-connect/26-java-sessions).

Something is in another place? Set the variables `BUILD_TOOL` (path of `rules-compiler.jar`), `ODM_LIB` (the library folder) or `ODM_SERVER` (default `http://localhost:9060`).

The pipeline uses its own RuleApp, `loan_git`. The RuleApp `loan_app` from Decision Center is not changed.

## 1. The first run

Unpack the zip into `C:\odm-lab\loan-pipeline`, and put `eva.json` into `C:\odm-lab\trace` (make the folder if you do not have it).

```powershell
cd C:\odm-lab\loan-pipeline
git init -b main
git config user.name "Your Name"
git config user.email "you@example.com"
git add .
git commit -m "Loan policy, car limit 110,000"

$env:RES_USER = "resDeployer"
$env:RES_PASSWORD = "resDeployer"    # lab user of IBM's developer image, only for localhost
.\pipeline.cmd
$LASTEXITCODE
```

```
[1] Is everything committed?
  Commit 3419719
[2] Build
  build\loan_git.jar
[3] Test, without a server
Tests: 36 green, 0 red
[4] Deploy, and ask the server
  Java model  resuri://loan_git_model.jar/1.0
  Rules       check_loan 1.0, switched off
  check_loan 1.0 is now enabled
  Questions to the server: 36 green, 0 red
PIPELINE OK: commit 3419719 is live
```

Your commit has another number. The number at the end is 0, or 1 if the pipeline stopped. If the build fails, look into `build.log`.

## 2. Ask as a customer

```powershell
$url = "http://localhost:9060/DecisionService/rest/v1/loan_git/check_loan"
$a = Invoke-RestMethod -Uri $url -Method Post -ContentType "application/json" -Body (Get-Content ../trace/eva.json -Raw)
$a.theLoan.approved
$a.__decisionTrace__.executedRulesetPath
```

`False`, by version 1.0: Eva is above the limit.

## 3. Friday, four o'clock

```powershell
$rule = "loan-service/rules/check/1-3 type limits.brl"
(Get-Content $rule) -replace '110,000', '12,000' | Set-Content $rule
.\pipeline.cmd
```

It stops at step 1: the change is not committed. Commit it, and run again:

```powershell
git commit -a -m "Car limit 110,000 to 120,000"
.\pipeline.cmd
```

The build is good, 3 tests are red, and nothing new is live. Ask for Eva again: version 1.0 still answers.

## 4. A new policy needs a new test

```powershell
(Get-Content $rule) -replace '12,000', '120,000' | Set-Content $rule
git commit -a -m "Repair the car limit: 120,000"
.\pipeline.cmd
```

One test is still red, because it still asks for the old limit. Change it:

```powershell
(Get-Content tests/test-cases.txt) -replace 'Car \| 110000', 'Car | 120000' | Set-Content tests/test-cases.txt
(Get-Content tests/test-cases.txt) -replace 'Car \| 110001', 'Car | 120001' | Set-Content tests/test-cases.txt
git commit -a -m "Policy test: car limit 120,000"
.\pipeline.cmd
```

Version 1.1 is live, and Eva gets her car.

## 5. Which commit is live?

```powershell
$a = Invoke-RestMethod -Uri $url -Method Post -ContentType "application/json" -Body (Get-Content ../trace/eva.json -Raw)
$a.__decisionTrace__.rulesetProperties.property | ? name -eq 'git.commit' | Format-List
git log --oneline
```

## 6. Back in one second

```powershell
java deploy/Deploy.java off 1.1
java deploy/Deploy.java on 1.1
```

## What the deployment does

1. It sends the Java model (`/res/api/v1/xoms/...`). The Build Command does not put it into the RuleApp. Without it, the deployment "succeeds", but every question gets an error 500.
2. It sends the RuleApp. The version arrives switched off, because `loan dep.dep` has `ruleset.status` = `disabled`.
3. It connects rules and model (`ruleset.managedxom.uris`), and writes the commit into the property `git.commit`.
4. It switches the version on, asks 36 questions over REST, and switches it off again if one answer is wrong.

Good to know:

- A refused file can come back with status 202 and `"succeeded": false`. Read the answer, not only the status.
- Every build makes a new jar file, so the Java model gets a new version at every deployment.
- Between "switched on" and the last question, there is a short time where the new version already answers customers. So deploy to a test server first, and take the same RuleApp file to production.
- Passwords do not belong in the file. A build server has a secret store for them.

## Your turn

The bank lowers the smallest yearly income from 20,000 to 18,000. First change the test, and see it red. Then change the rule, and do not forget the sentence for the customer. Run the pipeline, and find your commit in the answer of the server.

<details>
<summary>Show the solution</summary>

In `tests/test-cases.txt`, two lines change:

| Test | Old income | New income |
|---|---|---|
| income one below | 19999 | 17999 |
| lowest income car in Germany | 20000 | 18000 |

Commit and run: 1 test is red ("lowest income car in Germany"). Then change `1-2 income.brl` in two places, the condition and the sentence:

```
if
    the yearly income of 'borrower' is less than 18,000
then
    reject 'the loan' because "1.2: the yearly income is below 18,000" ;
```

Commit and run: 36 green, and the new version is live. The finished files are in `solution/` (with the car limit 120,000).

</details>
