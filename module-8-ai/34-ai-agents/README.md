# Video 34: An AI assistant asks ODM instead of guessing

Video: https://youtu.be/awEWmantx1U

An AI assistant talks with the customer, and your ODM rules decide. The connection is IBM's open source MCP server for ODM.

| File | What it is |
|---|---|
| `agent.zip` | a small script that plays the part of an AI, the questions, the settings for the assistant, the new rule, and the solution of "Your turn" |
| `loan-lab-34-start.zip` | the project after [video 33](../../module-7-professional/33-troubleshooting) (38 tests), if you start here |
| `loan-lab-34-finished.zip` | the project at the end of the video (40 tests) |

**For learning only.** The ODM image is IBM's developer edition, and the users and passwords in this lab are the lab users of that image. Use them only on your own computer.

## What you need

- The running container `odm-lab` from [video 3](../../module-1-foundations/03-lab-setup).
- Everything from [video 30](../../module-7-professional/30-pipeline): Git, Java 21, the Build Command and the Java libraries.
- The folder `C:\odm-lab\loan-pipeline` after video 33. If you do not have it, unpack `loan-lab-34-start.zip` there and make a Git repository as in video 30, step 1.
- Python 3.13 or newer, from https://www.python.org/downloads/
- Only for step 5: an AI assistant that can use local MCP servers. In the video it is the Claude desktop app.

## What you download

| What | From | Where it goes | License, size |
|---|---|---|---|
| Python 3.13 or newer (video: 3.13.3) | https://www.python.org/downloads/ | your computer, if you do not have it yet | free, about 65 MB installed |
| IBM's MCP server for ODM (video: 0.9.0) | https://github.com/DecisionsDev/ibm-odm-decision-mcp-server | `C:\odm-lab\agent\.venv` | open source, Apache 2.0 |
| About 35 Python packages that the server needs, for example `mcp` 2.4.1 | https://pypi.org, `pip` gets them by itself | the same folder | open source, about 80 MB together with the server |
| `agent.zip` | this folder | `C:\odm-lab\agent` | the files of this course |

You do not download the MCP server by hand: the command `pip install` in step 1 does it. It needs Git, and an internet connection. Nothing is changed in the ODM container by this.

An MCP server is a small program on your own computer. The AI assistant starts it, and the program sends the questions to ODM. You do not start it yourself.

## 1. Install IBM's MCP server

Unpack `agent.zip` into `C:\odm-lab\agent`.

```powershell
cd C:\odm-lab\agent
py -3.13 -m venv .venv
.\.venv\Scripts\Activate.ps1
pip install git+https://github.com/DecisionsDev/ibm-odm-decision-mcp-server
pip list | Select-String 'decision|^mcp '
python ask_tool.py
```

The lines do this: make a folder `.venv` with its own Python, use this Python in the window, download the server and its packages, show the versions, and ask the server for its tools. In a new window, run the line with `Activate.ps1` again.

```
decision-mcp-server       0.9.0
mcp                       2.4.1
The AI sees 0 tool(s)
```

Zero is right: no AI can see your rules until you allow it.

- You have a newer Python? Write its number, for example `py -3.14`.
- PowerShell does not start `Activate.ps1`? Allow it only for this window: `Set-ExecutionPolicy -Scope Process RemoteSigned`
- You have a newer version, and `ask_tool.py` gives an error? Install the versions of the video: `pip install "mcp==2.4.1" git+https://github.com/DecisionsDev/ibm-odm-decision-mcp-server@ba7ad2d`
- Your folder is not `C:\odm-lab\agent`? Change the two paths in `claude-config.json`.

## 2. Your rules become a tool

Three properties in the deployment configuration (`loan dep.dep`) do this:

| Property | What it is |
|---|---|
| `agent.enabled` | `true`: AI agents can use this ruleset |
| `agent.name` | the name of the tool |
| `agent.description` | the letter to the AI: when to use it, what to send, which words are allowed, what to never guess |

```powershell
cd C:\odm-lab\loan-pipeline
$env:RES_USER = "resDeployer"
$env:RES_PASSWORD = "resDeployer"    # lab user of IBM's developer image, only for localhost
Copy-Item '../agent/rules/loan dep.dep' loan-service/deployment
git diff
git commit -a -m "The loan decision is a tool for AI agents"
.\pipeline.cmd                       # 38 green
cd C:\odm-lab\agent
python ask_tool.py
```

Now the AI sees one tool, `loan_decision`, with the description and every field of the question. (Is it still zero? Look if the pipeline ended with OK, and if the container is running.)

## 3. Test it like an AI

An AI writes the question itself, so it can make mistakes. Test them before you connect a real one.

```powershell
python ask_tool.py eva.json           # approved, 5.5 %, fee 180
python ask_tool.py eva-140000.json    # rejected, 1.3: above the limit
python ask_tool.py small-c.json       # "car" and not "Car": rejected, 1.8
python ask_tool.py invented.json      # a field that does not exist: a long error, with the name of the field
python ask_tool.py france.json        # "France" and not "FR": approved, but the fee is 0!
```

The last one is dangerous: no error, and a wrong fee.

One more trap, not in the video: `answer-filled.json` sends `"approved": false` together with the question. The rules never set it to true again, so the answer is "no", without any reason. That is why the description says: do not send approved, rate, fee or reasons.

## 4. A rule for a country that we do not know

```powershell
cd C:\odm-lab\loan-pipeline
Copy-Item '../agent/rules/1-9 country.brl' loan-service/rules/check
Get-Content ../agent/rules/new-tests.txt | Add-Content tests/test-cases.txt
git add .
git commit -m "Reject a country that we do not know"
.\pipeline.cmd                        # 40 green
cd C:\odm-lab\agent
python ask_tool.py france.json        # rejected, 1.9: we do not know this country
```

The description is a request. The rules are a guarantee.

## 5. Connect a real assistant

Before you start: what you write in the chat goes to the company that runs the AI. **Use only invented customers**, like Eva.

In the Claude desktop app on Windows (December 2026; menus can change):

1. Settings > Desktop app > Extensions, "Manage" > Local MCP servers > "Edit config". This shows the file `claude_desktop_config.json`.
2. Copy the part `"mcpServers"` from `claude-config.json` into it. Are there already other settings in the file? Keep them, and add a comma between the two parts.
   The file then looks like this (if you had no other settings):

   ```json
   {
     "mcpServers": {
       "ibm-odm-loans": {
         "command": "C:\\odm-lab\\agent\\.venv\\Scripts\\ibm-odm-decision-mcp-server.exe",
         "args": [
           "--url", "http://127.0.0.1:9060/res",
           "--runtime-url", "http://127.0.0.1:9060/DecisionService",
           "--username", "resMonitor",
           "--trace-enable", "True",
           "--traces-dir", "C:\\odm-lab\\agent\\traces"
         ],
         "env": { "ODM_PASSWORD": "resMonitor" }
       }
     }
   }
   ```

   | Setting | What it is |
   |---|---|
   | `command` | the program that the assistant starts (the MCP server) |
   | `--url` | the Rule Execution Server console: here the server finds your rules |
   | `--runtime-url` | the decision service: here it asks the questions |
   | `--username`, `ODM_PASSWORD` | the ODM user |
   | `--trace-enable`, `--traces-dir` | write a record of every decision, and where |

3. Save, and close the app **completely**. Closing the window is not enough: use Quit in the icon next to the clock, or end it in the Task Manager. Then start it again.
4. In the settings, `ibm-odm-loans` is now "running".
5. Open a **new** chat, and copy the texts from `chat-questions.txt`, one after the other.

Your answers will have other words than in the video. Compare the decisions: 125,000 approved with 5.5 % and a fee of 180, 140,000 not approved, 130,000 is the highest amount.

Another assistant? The idea is the same: the program, the address of ODM, and a user. IBM describes watsonx Orchestrate, Bob and others in the [repository of the MCP server](https://github.com/DecisionsDev/ibm-odm-decision-mcp-server).

## 6. Keep it safe

**The records.** With `--trace-enable True`, the server writes one file for every decision:

```powershell
Get-ChildItem traces | Select-Object -Last 1 | Get-Content -TotalCount 40
```

What the AI sent, what ODM answered, which version, which rules. These files have customer data, so protect them, and delete them as your policy says.

**The user.** Without `--username`, the server uses the administrator `odmAdmin`. This lab uses `resMonitor`, which can look and ask, but not change:

```powershell
curl.exe -s -o NUL -w "%{http_code}" -u resMonitor:resMonitor -X PUT -H "Content-Type: text/plain" -d disabled http://127.0.0.1:9060/res/api/v1/ruleapps/loan_git/1.0/check_loan/1.5/properties/ruleset.status
```

`403`: not allowed. (Your version can have another number than 1.5.)

**The words are not the decision.** Never start a payment from the text of a chat. Use the answer of ODM, with its decision number.

**The limits.** An AI can ask many times, and so find your limits. If that is a problem, limit the number of questions, or ask for a login first.

Good to know:

- The settings use `127.0.0.1` and not `localhost`. On our Windows computer, `localhost` made every call about two seconds slower.
- The password is in the settings file as normal text. That is fine for this lab user, and never for a real one. For production, see the other sign-in ways in IBM's repository.
- A new version of your rules? The server looks for it by itself, every 5 minutes.

## Your turn

```powershell
python ask_tool.py no-score.json
```

The score is missing, but the answer is "1.7: the bureau score is too low". Write a new rule that finds a missing score and gives its own reason. Change the old rule too, so that you do not get both.

<details>
<summary>Show the solution</summary>

A missing number arrives as 0. The new rule 1.10:

```
definitions
    set 'borrower' to the borrower of 'the loan' ;
if
    the bureau score of 'borrower' is 0
then
    reject 'the loan' because "1.10: the bureau score is missing" ;
```

And rule 1.7 begins at 1 now:

```
if
    the bureau score of 'borrower' is at least 1 and less than 300
```

```powershell
cd C:\odm-lab\loan-pipeline
git checkout -b your-turn
Copy-Item '../agent/solution/*.brl' loan-service/rules/check
git add .
git commit -m "A missing score has its own reason"
.\pipeline.cmd                        # 40 green
cd C:\odm-lab\agent
python ask_tool.py no-score.json      # rejected, 1.10: the bureau score is missing
```

The next videos go on without this change. Back to the version of the video: switch off the newest version (`java deploy/Deploy.java off 1.6` in `loan-pipeline`, with your number), and `git checkout main`.

</details>

## The end

Remove `ibm-odm-loans` from the settings of the assistant when you do not need it any more, and restart the app. To remove the MCP server and all its packages, delete the folder `C:\odm-lab\agent\.venv`.
