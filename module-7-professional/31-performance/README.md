# Video 31: ODM is slow. Is it the rules?

Video: https://youtu.be/DK1JAOyT7ds

Measure your decisions, add a harmless-looking rule that calls a slow system, fill the pool of the server, make the pool bigger, and find the real repair.

| File | What it is |
|---|---|
| `LoadTest.java` | many users ask the same question for some seconds; it is also in `speed.zip` |
| `speed.zip` | the load test, the questions, and the two changes: `1-slow-rule` and `2-score-first` |
| `loan-lab-31-start.zip` | the project after [video 30](../30-pipeline) (car limit 120,000), if you start here |

## What you need

- Everything from [video 30](../30-pipeline): Git, Java 21, the container `odm-lab`, the Build Command and the Java libraries.
- The folder `C:\odm-lab\loan-pipeline` from video 30, with the car limit 120,000. If you do not have it, unpack `loan-lab-31-start.zip` there, make a Git repository as in video 30, step 1, and run the pipeline once.
- Unpack `speed.zip` into `C:\odm-lab\speed`.

Your numbers will be different from ours. Compare your own numbers, before and after.

## 1. Measure

`java LoadTest.java RULESET QUESTION USERS SECONDS`

```powershell
cd C:\odm-lab\speed
java LoadTest.java loan_git/check_loan question.json 20 15    # warm up, throw this result away
java LoadTest.java loan_git/check_loan question.json 1 10
java LoadTest.java loan_git/check_loan question.json 20 10
```

"The middle one" is the median: half of the answers were faster, half were slower. It is better than the average.

## 2. The new rule

```powershell
cd C:\odm-lab\loan-pipeline
$env:RES_USER = "resDeployer"
$env:RES_PASSWORD = "resDeployer"    # lab user of IBM's developer image, only for localhost
Copy-Item ../speed/1-slow-rule/* . -Recurse -Force
git add .
git commit -m "New rule 1.7: bureau score"
.\pipeline.cmd
```

Rule 1.7 reads "the bureau score of 'borrower'". Behind these words, there is the Java method `askCreditBureau()`. In this lab, it is a pause of 200 ms.

```powershell
cd C:\odm-lab\speed
java LoadTest.java loan_git/check_loan question.json 1 10
java LoadTest.java loan_git/check_loan question.json 20 10
java LoadTest.java loan_git/check_loan question.json 100 10
```

| Our numbers | Per second | The middle one | Errors |
|---|---|---|---|
| Before the rule, 20 users | 2,319 | 7 ms | 0 |
| Slow rule, 1 user | 5 | 208 ms | 0 |
| Slow rule, 20 users | 92 | 207 ms | 0 |
| Slow rule, 100 users | 96 | 1,009 ms | 0 |

**Your limit = places in the pool ÷ time of one decision.** 20 ÷ 0.2 s = 100 per second.

## 3. A bad day

In `question-bad-day.json`, the bureau needs 2 seconds (`bureauPause`: 2000).

```powershell
java LoadTest.java loan_git/check_loan question-bad-day.json 20 10
java LoadTest.java loan_git/check_loan question-bad-day.json 100 10
docker logs --since 1m odm-lab 2>&1 | Select-String "pool is full" | Select-Object -First 1 -ExpandProperty Line
```

100 users: 9 per second, the middle one 6.2 s, 44 errors with status 500. In the server log: `The default connection manager pool is full.`

## 4. A bigger pool

```powershell
$ra = '/config/apps/DecisionService.war/WEB-INF/classes/ra.xml'
docker exec odm-lab grep "pool.maxSize=" $ra
docker exec odm-lab sed -i "s/pool.maxSize=20/pool.maxSize=40/" $ra
docker restart odm-lab
```

Wait about one minute, and measure again. Ours with 100 users: normal day 183 per second, bad day 18 per second and still 2 errors.

Set it back:

```powershell
docker exec odm-lab sed -i "s/pool.maxSize=40/pool.maxSize=20/" $ra
docker restart odm-lab
```

- `pool.maxSize`: how many decisions can run at the same time. `pool.waitTimeout`: how many milliseconds a request waits for a free place (3000 in this image).
- This image also reads the size from the variable `CONNECTION_POOL_SIZE`, but only when a new container starts for the first time.
- This is the pool of the decision service in our container. If your execution unit (XU) is installed as a connector in an application server, the pool belongs to the application server, and you change it there. In Kubernetes, the XU has its own configuration file. Ask your administrator before you change anything on a real system.

## 5. The repair

The application asks the bureau first, and sends the score with the question.

```powershell
cd C:\odm-lab\loan-pipeline
Copy-Item ../speed/2-score-first/* . -Recurse -Force
git commit -a -m "The bureau score comes with the question"
.\pipeline.cmd
cd C:\odm-lab\speed
java LoadTest.java loan_git/check_loan question-score.json 20 15    # warm up
java LoadTest.java loan_git/check_loan question-score.json 100 10
```

The text of the rule did not change. Ours with 100 users: 1,478 per second, the middle one 59 ms, 0 errors, with the small pool of 20.

From now on, use `question-score.json`: without a score, the loan is rejected by rule 1.7.

## 6. The first question

After a restart, the first question took about 400 ms, the next ones about 10 ms: the server loads the rules first. Ask one question after every start. The ruleset property `ruleset.maxIdleTime` says how long unused rules stay in memory (in seconds; 0 = always, so use it only for rules that you really need).

## Your turn

The bureau needs half a second, 40 users ask, and the pool has 20 places. How many answers per second? Calculate first. Then switch version 1.3 off, so that version 1.2 with the slow rule answers again, and measure:

```powershell
cd C:\odm-lab\loan-pipeline
java deploy/Deploy.java off 1.3      # your numbers can be different: the version with the repair
cd C:\odm-lab\speed
java LoadTest.java loan_git/check_loan question-half-second.json 40 10
```

<details>
<summary>Show the solution</summary>

20 ÷ 0.5 s = 40 per second. We measured 39 per second. The middle one needed 1.0 second: half a second of waiting for a place, and half a second for the bureau.

Switch the repaired version on again:

```powershell
cd C:\odm-lab\loan-pipeline
java deploy/Deploy.java on 1.3
```

</details>
