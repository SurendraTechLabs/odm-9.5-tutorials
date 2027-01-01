# Video 40: what is new in ODM 9.6, and your next steps

Video: https://youtu.be/6eADtJtFAi4

The car insurance of [video 37](../37-insurance-2) on a second server with ODM 9.6, and a small program that writes a rule into Decision Center. The company is invented.

| File | What it is |
|---|---|
| `Compare.java` | asks a server 2,000 questions, and compares it with the answers of ODM 9.5 |
| `odm-answers.txt` | the 2,000 questions with these answers |
| `Rule.java` | writes one rule into the open change: new, change, move (only ODM 9.6) |
| `older-driver.txt` | the text of the new rule, with the mistake of the video |

## What you need

- Everything from [video 37](../37-insurance-2): Java 21, the Build Command in `C:\odm-lab\build-tool` and the Java libraries in `C:\odm-lab\java-client\lib`.
- About 2 GB of memory for the second server, and a download of about 1 GB for the image.

## 1. The second server

```powershell
docker run -d --name odm96-lab -e LICENSE=accept -p 127.0.0.1:9070:9060 -p 127.0.0.1:9473:9453 icr.io/cpopen/odm-k8s/odm:9.6
```

With `LICENSE=accept` you accept IBM's license for developers. Your old server `odm-lab` is not touched. The new one is ready when http://127.0.0.1:9070/res shows the sign-in page.

Use `127.0.0.1` and not `localhost`. The port is open only on this address, and with `localhost`, a program on Windows can lose about two seconds for every new connection.

## 2. The same rules on the new server

Unpack `insurance-lab-37-start.zip` from [video 37](../37-insurance-2) into a new folder `C:\odm-lab\insurance-40`. Copy `Rule.java` into `center`, `Compare.java` and `odm-answers.txt` into `tests`, and `older-driver.txt` into the main folder.

```powershell
cd C:\odm-lab\insurance-40
$env:ODM_SERVER = "http://127.0.0.1:9070"
$env:DC_USER = "odmAdmin";    $env:DC_PASSWORD = "odmAdmin"       # lab users, only for this computer
$env:RES_USER = "resDeployer"; $env:RES_PASSWORD = "resDeployer"
.\build.cmd
java deploy/Deploy.java build/insurance.jar "built with 9.5"
java tests/Compare.java
```

```
  Questions to the server: 29 green, 0 red
Customers: 2000 the same answer, 0 other
```

Now with the tool of 9.6. It comes from your new server:

```powershell
mkdir ..\build-tool-96
Invoke-WebRequest -UseBasicParsing "http://127.0.0.1:9070/decisioncenter/assets/buildcommand.zip" -OutFile ..\build-tool-96\buildcommand.zip
Expand-Archive ..\build-tool-96\buildcommand.zip ..\build-tool-96
$env:BUILD_TOOL = "..\build-tool-96\rules-compiler\rules-compiler.jar"
.\build.cmd
java deploy/Deploy.java build/insurance.jar "built with 9.6"
java tests/Compare.java
```

## 3. The new REST calls

The description is on your server: http://127.0.0.1:9070/decisioncenter-api/swagger-ui/index.html, group "Model (Experimental)". Experimental means: IBM can still change these calls. ODM 9.5 does not have them.

## 4. A program writes a rule

Point 3.6: a driver older than 75 pays 25 % more. First the tests. Add these two lines to `tests/test-cases.txt`:

```
driver of 75 | 20000 | n | 75 | 50 | 0 | y | 383 | 3.4
driver of 76 | 20000 | n | 76 | 50 | 0 | y | 495 | 3.4 3.6
```

The plan, as the owner:

```powershell
java center/Center.java import
java center/Center.java plan "January 2027" "older drivers" "Point 3.6: a driver older than 75 pays 25 % more."
```

`Rule.java` works as Emma, the author. So open a second PowerShell window for her:

```powershell
cd C:\odm-lab\insurance-40
$env:ODM_SERVER = "http://127.0.0.1:9070"
$env:DC_USER = "rtsUser1"; $env:DC_PASSWORD = "rtsUser1"
java center/Rule.java new "3-6 older driver" older-driver.txt
```

Then check in the first window: `java center/Center.java check`

| Step | Emma's window | The check says |
|---|---|---|
| 1 | `new` with the text as it is | `BUILD FAILED`: Variable 'older' is not declared |
| 2 | repair the text (is **more** than 75), then `java center/Rule.java change "3-6 older driver" older-driver.txt` | 30 green, 1 red: the rule never works |
| 3 | `java center/Rule.java move "3-6 older driver" price` | 31 green, ready for approval |

<details>
<summary>Why does the rule never work in step 2?</summary>

`Rule.java new` does not say where the rule belongs, so it is in no folder. The tasks of the ruleflow look only into the folders `check`, `price`, `limit` and `minimum`. There is no error and no warning. Only the test of the 76 year old driver finds it.

</details>

Tom (`rtsUser2`) approves the change in the browser, at http://127.0.0.1:9070/decisioncenter. Then `java center/Center.java close`, Tom approves the release, and:

```powershell
java center/Center.java deploy
java tests/Compare.java
```

`Customers: 1769 the same answer, 231 other`. These 231 are the customers who are older than 75 and get an offer.

## Your turn

Invent a new discount for the tariff, for example "3.7 more than 30 years with a licence: -10 %". First the test, then the rule, with the small program.

1. After `new`, the rule is in no folder. Does your test find it?
2. Move it into `minimum` instead of `price`. Which customers get a wrong price now?

<details>
<summary>Show the answer to question 2</summary>

Customers who already have more than 10 % discount. The folder `minimum` comes after `limit`. So the new discount comes too late for the rule 4.1, and all discounts together can be more than 20 %. A cheap car can even cost less than the smallest price of 250. These two tests find both mistakes:

```
long licence              | 20000 | n | 60 | 31 | 1 | y | 495 | 3.2 3.7
electric and long licence | 40000 | y | 60 | 31 | 0 | y | 560 | 3.4 3.5 3.7 4.1
```

In `price`, both are green. In no folder, both are red: the rule never works. In `minimum`, the second one is red: 490 and not 560.

</details>

## Clean up

`docker stop odm96-lab` stops the new server, `docker start odm96-lab` starts it again. `docker rm -f odm96-lab` deletes it, with everything that you did there.

## Upgrade, the short plan

1. A new server beside the old one.
2. Your rules as they are, without a new build. IBM's table of [engine versions](https://www.ibm.com/docs/en/odm/9.6.0?topic=reference-decision-engine-versions) says which old versions run.
3. Ask both servers the same questions.
4. Switch the applications, and keep the old server for some days.
5. Then the tools: Rule Designer, the build, Decision Center. For the databases, IBM has a migration guide. Make a backup first, and try it with a copy.

## To read more (checked on January 1, 2027)

- [What is new in ODM 9.6](https://www.ibm.com/docs/en/odm/9.6.0?topic=notes-whats-new)
- [IBM's announcement of 9.6](https://community.ibm.com/community/user/blogs/antony-viaud1/2026/06/25/ibm-odm-96)
- [IBM's MCP server for the management side](https://github.com/DecisionsDev/ibm-odm-management-mcp-server), for AI assistants
- [Examples and tutorials from IBM](https://github.com/DecisionsDev)
