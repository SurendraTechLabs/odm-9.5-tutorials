# Video 35: The AI writes the first draft, we check it

Video: https://youtu.be/j-hKMLT20T0

A bank changes its credit policy. An AI writes the first draft of the rules, and we check it: with tests, with a tool of IBM, and by reading.

| File | What it is |
|---|---|
| `draft.zip` | the policy, the two questions and the real answers of the AI, both drafts as rule files, the tests, the repaired rules, and the solution of "Your turn" |
| `loan-lab-35-start.zip` | the project after [video 34](../34-ai-agents) (40 tests), if you start here |
| `loan-lab-35-finished.zip` | the project at the end of the video (50 tests) |

**For learning only.** The ODM image is IBM's developer edition, and the users and passwords are the lab users of that image. The bank is invented.

## What you need

- The running container `odm-lab` from [video 3](../../module-1-foundations/03-lab-setup).
- Everything from [video 30](../../module-7-professional/30-pipeline): Git, Java 21, the Build Command and the Java libraries.
- The folder `C:\odm-lab\loan-pipeline` after video 34. If you do not have it, unpack `loan-lab-35-start.zip` there and make a Git repository as in video 30, step 1.
- Any AI assistant for the questions. In the video it is the Claude app. You can also do the lab without an AI, with our two drafts.
- Only for step 6: one small program of IBM's ODM AI Toolkit (67 KB, open source, Apache 2.0).

## 1. The policy

Unpack `draft.zip` into `C:\odm-lab\draft`, and read `policy-change.txt`.

```
1.7   The bureau score must be at least 400. Until now, it was 300.
1.10  A borrower with a yearly income below 30,000 gets a car loan of at most 25,000.
2.1   Good customers pay less: with a bureau score of 750 or more, the interest rate is 0.25 points lower.
3.1   Small loans are free of charge: no fee for loans up to 5,000.
4.1   Large loans of new customers must be checked by a person.
```

## 2. First the tests, from a person

The tests have a new column at the end: the bureau score (empty means 650). `PolicyTest.java` and `Deploy.java` can read it. The new `test.cmd` builds and tests, and sends nothing to the server.

```powershell
cd C:\odm-lab\loan-pipeline
git checkout -b policy-february
Copy-Item ../draft/tests/PolicyTest.java tests
Copy-Item ../draft/tests/Deploy.java deploy
Copy-Item ../draft/tests/test.cmd .
Get-Content ../draft/tests/new-tests.txt | Add-Content tests/test-cases.txt
git add .
git commit -m "Tests for the policy of February, before the rules"
.\test.cmd                           # 45 green, 4 red: right, the rules are still the old ones
```

## 3. The short question

Open a new chat, and copy the text of `chat-1-short-question.txt`. The answer that we got is in `chat-1-answer.md`. Yours will be different.

```powershell
git checkout -b draft-1
Copy-Item ../draft/draft-1/* loan-service/rules -Recurse -Force
.\test.cmd                           # BUILD FAILED: invented words
git add .
git commit -m "First draft of the AI: does not build"
git checkout policy-february
```

## 4. The good question

`chat-2-good-question.txt` gives the AI four things. Use it as a template for your own project:

1. **Our words:** the vocabulary, and "use only these words".
2. **Our ruleflow:** the packages, and their order.
3. **Two of our rules**, as an example.
4. **How to work:** tell me when a word is missing, ask me when something is not clear, do not guess.

```powershell
Copy-Item ../draft/draft-2/* loan-service/rules -Recurse -Force
git add .
git commit -m "Second draft of the AI"
.\test.cmd                           # 47 green, 2 red
```

Your own answer? Make the rules in Rule Designer or Decision Center, and copy the text into them. Or copy one of our `.brl` files, and change the name, the `uuid` (every rule needs its own) and the text.

## 5. Two red tests: the rule, or the test?

`smallest amount` and `two reasons` are old tests. The new policy changes them: a loan of 1,000 has no fee any more, and one customer gets the new reason 1.10 too. So here, the tests change. Decide this with the policy, and never only because you want to see green.

```powershell
$t = "tests/test-cases.txt"
(Get-Content $t) -replace '^(smallest amount .*) 60 \| Approved at 9.4 %, fee 60', '$1 0 | Approved at 9.4 %, fee 0' | Set-Content $t
(Get-Content $t) -replace '1.2 1.3$', '1.10 1.2 1.3' | Set-Content $t
Get-Content ../draft/tests/one-more-test.txt | Add-Content $t     # an idea of the AI
git diff
git commit -a -m "Two old tests follow the new policy, one more test"
.\test.cmd                           # 50 green
```

## 6. Green, but only by luck

The new rules and the tables are in the same package, `rate`. Both set the fee, and the last one wins. With our names, the new rules are the last ones. Rename them in Rule Designer to `1 good customer` and `1 no fee for small loans`, or with this command (in its own branch), and the tests are red: 46 green, 4 red.

```powershell
git checkout -b other-names
cd loan-service/rules/rate
foreach ($n in 'good customer','no fee for small loans') { $f = Get-Item "*$n.brl"; (Get-Content $f) -replace '<name>.*</name>', "<name>1 $n</name>" | Set-Content "1 $n.brl"; Remove-Item $f }
cd ../../..
.\test.cmd
git add .
git commit -m "Other names, other order: wrong"
git checkout policy-february
```

IBM's [ODM AI Toolkit](https://github.com/DecisionsDev/ODM-AI-toolkit) has a program that finds this without an AI. Get it from IBM:

```powershell
cd C:\odm-lab
git clone https://github.com/DecisionsDev/ODM-AI-toolkit
Copy-Item ODM-AI-toolkit/skills/odm-builder/scripts/odm.jar draft
cd loan-pipeline
java -jar ../draft/odm.jar deps loan-service
```

```
WARN  task 2: Loan.fee is set by 2 rules (3 fee, 3-1 no fee for small loans); if several fire, the result depends on rule order ...
```

- `deps` only reads your project. It changes nothing.
- The program has a second command, `check`. On our project it reports one error about the vocabulary file, because our file is called `model_en.voc`. The project builds and runs, so this one is a false alarm. A person must read these reports too.
- The toolkit can do much more: as a "skill" for Claude, IBM Bob and other assistants, it writes and builds complete rule projects. See IBM's page.

## 7. The repair, and live

The new rules get their own package, `benefits`, and their own step in the ruleflow, after the tables.

```powershell
git rm 'loan-service/rules/rate/2-1 good customer.brl' 'loan-service/rules/rate/3-1 no fee for small loans.brl'
Copy-Item ../draft/final/* loan-service/rules -Recurse -Force
java -jar ../draft/odm.jar deps loan-service        # no warning
git add .
git commit -m "Credit policy of February: 1.7, 1.10, 2.1, 3.1" -m "Draft by an AI, checked by a person. Open: 4.1, we wait for an answer of the bank."
git checkout main
git merge policy-february

$env:RES_USER = "resDeployer"
$env:RES_PASSWORD = "resDeployer"    # lab user of IBM's developer image, only for localhost
.\pipeline.cmd                       # 50 green, and live
```

With the script of video 34, you can ask the server: a customer with a score of 780 gets 5.25 % now, and not 5.5 %.

```powershell
Copy-Item C:\odm-lab\draft\eva-score-780.json C:\odm-lab\agent
cd C:\odm-lab\agent
.\.venv\Scripts\Activate.ps1
python ask_tool.py eva-score-780.json
```

**The date.** The policy starts on 1 February. Our pipeline switches the new version on at once, which is fine for a lab. On a real server, deploy it switched off, and switch it on when the day comes.

**Your data.** The policy and the vocabulary go to the company that runs the AI. Ask your security team before you do this at work.

## Your turn

The bank has one more point:

```
1.11  An education loan is only possible with at most one unpaid debt.
```

1. Write two tests: one with one unpaid debt, and one with two. See one of them red.
2. Take `chat-2-good-question.txt`, put only the new point under "THE POLICY", and ask your AI.
3. Build it, test it, and read it. Does it count paid debts too? That would be wrong.

<details>
<summary>Show the solution</summary>

The tests (`solution/new-tests.txt`):

```
education with one unpaid debt | Education | 20000 | 90000 | DE | 100u | y | 2.5 | 0 |  | 
education with two unpaid debts | Education | 20000 | 90000 | DE | 100u,100u | n | 0 | 0 | Rejected | 1.11
```

The rule `1-11 education loan and debts`, in the package `check`:

```
definitions
    set 'borrower' to the borrower of 'the loan' ;
if
    the type of 'the loan' is "Education"
    and the number of unpaid debts of 'borrower' is more than 1
then
    reject 'the loan' because "1.11: an education loan is only possible with at most 1 unpaid debt" ;
```

```powershell
cd C:\odm-lab\loan-pipeline
git checkout -b your-turn-35
Get-Content ../draft/solution/new-tests.txt | Add-Content tests/test-cases.txt
.\test.cmd                           # 51 green, 1 red
Copy-Item ../draft/solution/*.brl loan-service/rules/check
git add .
git commit -m "Education loans: at most one unpaid debt"
.\pipeline.cmd                       # 52 green
```

</details>
