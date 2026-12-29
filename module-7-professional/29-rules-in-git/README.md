# Video 29: Rules in Git, builds without Eclipse

Video: https://youtu.be/TY53MgBJsNc

Put a rule project into Git, see who changed a limit, build the RuleApp with one command, build an old state again, and solve a conflict.

| File | What it is |
|---|---|
| `loan-lab-29-start.zip` | the rule project (version 1.0, car limit 80,000) with `.gitignore`, `.gitattributes`, `build.properties` and `build.cmd` |
| `Ask.java` | asks a RuleApp file about Dora, without a server; for the folder of [video 26](../../module-6-deploy-and-connect/26-java-sessions) |
| `solution/` | the repaired rule of "Your turn" |

## What you need

- Git (tested with 2.52 for Windows), Java 21, Windows PowerShell 5.1.
- The running container `odm-lab` from [video 3](../../module-1-foundations/03-lab-setup), only to get the Build Command.
- For `Ask.java`: the folder `C:\odm-lab\java-client` from video 26, with its `lib` and `classes`.

## 1. The first commit

Unpack the zip into `C:\odm-lab\loan-git`.

```powershell
cd C:\odm-lab\loan-git
git init -b main
git config user.name "Your Name"
git config user.email "you@example.com"
git add .
git status --short
git commit -m "Loan policy 1.0"
```

`git status` shows 34 files. If you see lines like "LF will be replaced by CRLF", you can ignore them: Git handles the different line ends of Windows and Linux.

Not in Git: `build/`, `bin/`, `output/`, `*.class`, and `loan-service/resources/xom-libraries/` (a compiled copy of the Java model). Do not put the whole Eclipse workspace into Git, only the projects.

## 2. Change a rule, and look at the difference

You can change the rule in Rule Designer. With PowerShell:

```powershell
$rule = "loan-service/rules/check/1-3 type limits.brl"
(Get-Content $rule) -replace '80,000', '90,000' | Set-Content $rule
git diff
git commit -a -m "Car limit 80,000 to 90,000"

(Get-Content $rule) -replace '90,000', '100,000' | Set-Content $rule
git commit -a -m "Car limit 90,000 to 100,000"

git log --oneline -- $rule
git blame --date=short $rule
```

## 3. Get the Build Command

It comes from your own Decision Center. It belongs to IBM: do not put it into Git or share it.

```powershell
cd C:\odm-lab
mkdir build-tool
Invoke-WebRequest -UseBasicParsing "http://localhost:9060/decisioncenter/assets/buildcommand.zip" -OutFile build-tool/buildcommand.zip
Expand-Archive build-tool/buildcommand.zip build-tool
java -jar build-tool/rules-compiler/rules-compiler.jar -version
```

Use the same version as your server, with the same fixes.

## 4. Build

```powershell
cd C:\odm-lab\loan-git
.\build.cmd
$LASTEXITCODE
```

The result is `build/loan_app.jar`. The number at the end is 0 for a good build, and not 0 for a bad one. `build.cmd` first deletes the folder `build`, then it compiles the Java model, packs it, and runs the Build Command with the settings in `build.properties`. If the tool is in another place, set the variable `BUILD_TOOL` to the path of `rules-compiler.jar`.

Lines with `INFO: http://...could not be...` are only information.

## 5. Ask Dora

Copy `Ask.java` into `C:\odm-lab\java-client`:

```powershell
cd C:\odm-lab\java-client
javac -cp "lib/*;classes" -d classes Ask.java
java -cp "lib/*;classes" Ask ../loan-git/build/loan_app.jar
```

`Dora: approved true, rate 5.5, []`

## 6. A mistake

```powershell
cd C:\odm-lab\loan-git
(Get-Content $rule) -replace 'requested amount', 'requested amont' | Set-Content $rule
.\build.cmd
git restore $rule
```

`The word 'amount' is expected in place of 'amont'. (check.1-3 type limits)`

The Build Command finds wrong words. It does not find everything: in our tests, a decision table with an overlap and a technical rule without its import were built without a message. You still need tests.

## 7. Build an old state again

```powershell
git worktree add ../loan-git-old "HEAD~2"
cd ../loan-git-old
.\build.cmd
cd ../java-client
java -cp "lib/*;classes" Ask ../loan-git-old/build/loan_app.jar
```

Dora is rejected again, with reason 1.3. To remove the second folder later: `git worktree remove --force ../loan-git-old` (in `loan-git`).

## Your turn

Two people change the same rule:

```powershell
cd C:\odm-lab\loan-git
git switch -c anna
(Get-Content $rule) -replace '45,000', '50,000' | Set-Content $rule
git commit -a -m "Education limit 45,000 to 50,000"
git switch main
(Get-Content $rule) -replace '100,000', '110,000' | Set-Content $rule
git commit -a -m "Car limit 100,000 to 110,000"
git merge anna
```

Git reports a conflict, because the two limits stand in lines next to each other. Repair the rule: car 110,000 and education 50,000. Build it, and commit. How do you know that it is correct?

<details>
<summary>Show the solution</summary>

Open the rule in a text editor. Keep the line of the car from the top part, and the line of the education loan from the lower part. Remove the other two lines, and the lines with `<<<<<<<`, `=======` and `>>>>>>>`. The finished file is in `solution/`.

```powershell
.\build.cmd
git commit -a -m "Merge anna: car 110,000, education 50,000"
```

A good build only says that the words are correct. To know that the rule is correct, ask at the limits. Change the amount and the type in `Ask.java`:

| Amount | Type | Answer |
|---|---|---|
| 110,000 | Car | approved |
| 110,001 | Car | rejected, 1.3 |
| 50,000 | Education | approved |
| 50,001 | Education | rejected, 1.3 |

</details>
