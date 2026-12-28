# Video 26: Java clients and sessions

Video: https://youtu.be/ejT_fxjvcXo

Small Java programs that take the rules of [video 23](../23-deploy-ruleapps) inside and ask them directly, without REST.

| File | What it shows |
|---|---|
| `Rules.java` | opens the RuleApp file and gives you the factory |
| `StatelessClient.java` | two loans, five steps |
| `StatefulClient.java` | the trap; with the word `reset`, the repair |
| `ForgottenSessions.java` | sessions that nobody closes |
| `SpeedTest.java` | the time of one decision |
| `BatchClient.java` | the solution of "Your turn" |
| `loan/` | the Java model of the bank, the same as in the rules |
| `test-cases.txt` | the 33 test customers of video 15 |

## What you need

- A Java 21 JDK (`javac -version` must work). Tested with Temurin 21.0.9 in Windows PowerShell.
- The running container `odm-lab` from [video 3](../../module-1-foundations/03-lab-setup).
- The RuleApp `loan_app` on your server.

## 1. The rules

Server console `http://localhost:9060/res`: Explorer, `loan_app`, "Download archive". You get `ruleApp_loan_app_1.0.jar` in your Downloads folder.

## 2. The libraries, and compile

Put the files of this folder into `C:\odm-lab\java-client`, open PowerShell there, and run:

```powershell
mkdir lib -Force | Out-Null
$from = "odm-lab:/opt/ibm/wlp/usr/servers/defaultServer/apps/DecisionService.war/WEB-INF/lib"
docker cp "$from/jrules-res-9.5.0.1-execution.jar" lib
docker cp "$from/jrules-engine-9.5.0.1.jar" lib
docker cp "$from/jakarta.resource-api-2.1.0.jar" lib
copy "$HOME\Downloads\ruleApp_loan_app_1.0.jar" .
javac -cp "lib/*" -d classes loan/*.java *.java
```

The first two libraries belong to IBM. Your licence terms apply. Do not put them on the internet, and not into a public repository. If your image has another version, the numbers in the file names are different: look with `docker exec odm-lab ls /opt/ibm/wlp/usr/servers/defaultServer/apps/DecisionService.war/WEB-INF/lib`.

## 3. Run

```powershell
java -cp "lib/*;classes" StatelessClient
java -cp "lib/*;classes" StatefulClient
java -cp "lib/*;classes" StatefulClient reset
java -cp "lib/*;classes" ForgottenSessions
java -cp "lib/*;classes" SpeedTest
```

| Program | Bruno (car 60,000) | Carla (car 80,001, income 15,000) |
|---|---|---|
| StatelessClient | approved, 5.5, 180 | rejected, 1.2 and 1.3 |
| StatefulClient | approved, 5.5, 180, 3 rules fired | **approved, 0.0, 0, 0 rules fired (wrong!)** |
| StatefulClient reset | approved, 5.5, 180, 3 rules fired | rejected, 1.2 and 1.3, 3 rules fired |

ForgottenSessions: `Open sessions: 20`, `Then: The pool is full.`

SpeedTest on one laptop: factory 282 ms, first decision 92 ms, then 0.013 ms for one decision. Your numbers will be different.

## More than 20 at the same time

By default, 20 sessions can work at the same time, and number 21 does not wait: it gets an error. Never a wrong answer, but no answer. Change it in `Rules.java`, before the line with `new IlrJ2SESessionFactory(config)`:

```java
config.getXUConfig().getConnectionPoolConfig().setMaxSize(50);          // 50 at the same time
config.getXUConfig().getConnectionPoolConfig().setWaitTimeout(10000);   // or: wait up to 10 seconds
```

One of the two lines is enough. Tested with 50 threads and 20,000 questions: without a change, many calls failed. With one of these lines, all 20,000 answers were right.

## Your turn

Write a client that reads `test-cases.txt`, asks the rules for each line, and counts. Use a stateless session, and one factory. Then open a new factory for every loan, only as an experiment, and compare the time.

<details>
<summary>Show the solution</summary>

`BatchClient.java`:

```powershell
java -cp "lib/*;classes" BatchClient
java -cp "lib/*;classes" BatchClient loop
```

| Run | Result | Time on one laptop |
|---|---|---|
| one factory | approved 24, rejected 9 | 411 ms |
| a new factory for every loan | approved 24, rejected 9 | 1464 ms |

The file itself says 22 approved and 11 rejected. That was right for the first policy in video 15. Since then, the bank raised its limits for car and education loans, so two more customers are approved: 08 (car, 60,001) and 10 (education, 40,001).

</details>
