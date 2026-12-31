# Video 33: The troubleshooting clinic

Video: https://youtu.be/vxMc1xLNxZo

Seven broken ODM systems. Every one gives you a message, or a wrong answer, and you find the reason.

| File | What it is |
|---|---|
| `clinic.zip` | the clinic: Docker Compose file, the programs that make the patient sick, and the programs that help you to look |
| `loan-lab-33-start.zip` | the project after [video 32](../32-production) (car limit 130,000), if you start here |
| `loan-lab-33-finished.zip` | the project with the new rule 1.8 and its two tests |

**For learning only.** The ODM image is IBM's developer edition. It is not for production. Read IBM's license terms before you accept them.

## What you need

- Everything from [video 30](../30-pipeline): Git, Java 21, the Build Command and the Java libraries.
- Docker Desktop with about 3 GB of free memory. You can stop the container `odm-lab` for this lab: `docker stop odm-lab`. Later: `docker start odm-lab`.
- The folder `C:\odm-lab\loan-pipeline` after video 32. If you do not have it, unpack `loan-lab-33-start.zip` there and make a Git repository as in video 30, step 1.
- The image `postgres:16-alpine` from Docker Hub (about 110 MB), if you did not do the lab of video 32.

## 1. The healthy patient

Unpack `clinic.zip` into `C:\odm-lab\clinic`. The folder `loan-pipeline` must be next to it.

```powershell
cd C:\odm-lab\clinic
Copy-Item env.example .env
notepad .env                          # write a password of your own, only letters and numbers
docker compose up -d --wait           # about one minute

$env:ODM_SERVER = "http://localhost:9065"
$env:RES_USER = "resDeployer"         # the lab user of IBM's image
$env:RES_PASSWORD = "resDeployer"
cd C:\odm-lab\loan-pipeline
.\pipeline.cmd                        # 36 green, and the rules are on the clinic server
cd C:\odm-lab\clinic
java Ask.java question.json
```

```
status    200
approved  true
rate      6.2 %
fee       180
```

## 2. The plan

1. Read the **status**: 200 = an answer, 404 = not found, 500 = something broke.
2. Read the **details**, down to the last line.
3. Ask: **who can repair it?** The person with the server, the developer, or the person who asked the question?
4. Change **one** thing, and ask again.

## 3. The six patients

`java Clinic.java 1` makes the patient sick. Then ask the question that it names. Try to find the reason before you open the answer. Do not read `Clinic.java` or the folder `solution` first.

<details>
<summary>Case 1: healthy, but no answer</summary>

`docker compose ps` says healthy, but the question gives 500. The last line: `password authentication failed for user "odm"`. The password in `.env` is new, but the database still has the old one. It takes the password from this file only once, when it is created.

```powershell
docker compose exec db sh /lab/new-password.sh      # gives the database the password from .env
java Ask.java question.json
docker compose restart odm                          # so that the console starts with a good connection
docker compose up -d --wait
```

The health check only opens the pages. In production, let your monitoring ask one real question.

</details>

<details>
<summary>Case 2: the same code, another problem</summary>

404, with the same code `GBRXH0501E` as in case 1. Three possible reasons: never deployed, a typing error in the address (small and capital letters are different), or switched off.

```powershell
java Clinic.java list          # check_loan 1.0  disabled
java Clinic.java on 1.0        # with more versions: switch on the newest one
```

</details>

<details>
<summary>Case 3: the wrong Java</summary>

`bad major version 67.0 ... the maximum supported major version is 65.0`. The number in the class minus 44 is the version of Java: 65 = Java 21, 67 = Java 23.

```powershell
javap -v -cp patients/a.jar loan.Loan | Select-String "major"
docker compose exec odm java -version
java Clinic.java well          # deploys the model that was built with Java 21
```

With a newer Java, build the model with `javac --release 21`.

</details>

<details>
<summary>Case 4: the question is sick</summary>

`Unrecognized field "amuont"`. The server is fine, the question has a typing error. With ODM, this is a 500, not a 400.

```powershell
(Get-Content question-4.json) -replace 'amuont', 'amount' | Set-Content question-4.json
java Ask.java question-4.json
```

</details>

<details>
<summary>Case 5: the wrong yes</summary>

A car for 900,000 is approved with 0 %. Ask which rules have worked, and compare with a healthy question:

```powershell
java Ask.java question-5.json rules
java Ask.java question.json rules
```

The type is `car`, but the rules know `Car`. No limit, no rate, no fee, and no rule said no. The repair is a rule for the unknown case, and two tests:

```powershell
cd C:\odm-lab\loan-pipeline
Copy-Item '../clinic/solution/1-8 type of the loan.brl' loan-service/rules/check
Get-Content ../clinic/solution/new-tests.txt | Add-Content tests/test-cases.txt
git add .
git commit -m "Reject a type of loan that we do not know"
.\pipeline.cmd                 # 38 green
cd C:\odm-lab\clinic
java Ask.java question-5.json  # rejected, 1.8
```

</details>

<details>
<summary>Case 6: slower every day</summary>

Look at the memory, let 20 users ask for 10 seconds, and look again. Repeat it until the errors begin (2 to 5 times, it depends on your computer).

```powershell
java Memory.java 9110
java LoadTest.java loan_git/check_loan question-6.json 20 10
java Memory.java 9110
```

The memory in Java grows, but `docker stats` shows almost no change. When the memory is full, Java writes heap dumps. Copy one of them **before** you restart:

```powershell
docker compose exec odm sh -c "ls /opt/ibm/wlp/output/defaultServer/*.phd"
$dump = docker compose exec odm sh -c "ls /opt/ibm/wlp/output/defaultServer/*.phd | head -1"
docker compose cp "odm:$dump" dump.phd
java HeapDump.java dump.phd            # the biggest classes
java HeapDump.java dump.phd byte[]     # who holds the big texts?
```

```
17,534 x byte[]
  held by 17,438 x java.lang.String
  held by 17,412 x loan.Loan
  held by 1 x java.lang.Object[]
  held by 1 x java.util.ArrayList
  held by 1 x static field of loan.History
```

You do not have to wait for the end. This writes a heap dump at any time: `java Memory.java 9110 /tmp/now.phd`, and then `docker compose cp odm:/tmp/now.phd .`

The Java model has a static list that remembers every loan (`solution/History.java`, called in `setRate` of `solution/Loan.java`). The repair is a model without it. Restart first, because the server has no memory left:

```powershell
docker compose restart odm
docker compose up -d --wait
java Clinic.java model solution/b-repaired.jar
java LoadTest.java loan_git/check_loan question-6.json 20 10
java Memory.java 9110                  # the number stays the same, test after test
```

</details>

## Your turn: patient seven

```powershell
java Clinic.java 7
java Ask.java question.json
```

Read the last line. What is missing, and how do you repair it?

<details>
<summary>Show the solution</summary>

The last line is only `loan.Loan`. That is the name of a class. The rules are on the server, but the Java model is not connected with them (in the server log you see `ClassNotFoundException: loan.Loan`). This happens when somebody deploys only the RuleApp from the Build Command, and forgets the model and the property `ruleset.managedxom.uris` (see [video 30](../30-pipeline)).

```powershell
java Clinic.java well          # deploys the rules together with the model
java Ask.java question.json
```

</details>

## The programs

| Program | What it does |
|---|---|
| `Clinic.java` | makes the patient sick; `list`, `on`, `off`, `model FILE`, `well` |
| `Ask.java` | asks one question, shows the answer or the whole message; with `rules` also the rules that have worked |
| `LoadTest.java` | many users at the same time (from [video 31](../31-performance)) |
| `Memory.java` | the memory in use inside of Java, and a heap dump when you want one |
| `HeapDump.java` | reads heap dumps of IBM Java (Semeru, OpenJ9; files `*.phd`): the biggest classes, two dumps compared, and who holds the objects |

- `Memory.java` needs the open port 9110 (JMX, see `jvm.options`). In this lab it is open only for your own computer, and without a password. **Never do this on a real server.**
- The `.phd` files have only the names, the sizes and the connections of the objects, not their values. But the text files `javacore*.txt`, which Java writes at the same time, can have settings of your server. Be careful where you send them.

## The end

```powershell
docker compose down -v         # deletes the clinic and its database
Remove-Item Env:ODM_SERVER, Env:RES_USER, Env:RES_PASSWORD
```
