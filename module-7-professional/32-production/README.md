# Video 32: Two servers, one database

Video: https://youtu.be/QmKjAS-W-Wc

Start two ODM servers with one PostgreSQL database, see how two servers give two different answers, and repair it.

| File | What it is |
|---|---|
| `production.zip` | the Docker Compose files, the script that asks all servers, and an example for the passwords |
| `compose.yaml` | the same main file, to read it here |
| `loan-lab-32-start.zip` | the project after [video 31](../31-performance) (car limit 120,000), if you start here |
| `solution/` | the files of "Your turn" with a third server |

**For learning only.** The ODM image is IBM's developer edition. It is not for production. Read IBM's license terms before you accept them.

## What you need

- Everything from [video 30](../30-pipeline): Git, Java 21, the Build Command and the Java libraries.
- Docker Desktop with about 5 GB of free memory for two servers (6 GB with three). You can stop the container `odm-lab` for this lab: `docker stop odm-lab`. Later: `docker start odm-lab`.
- The folder `C:\odm-lab\loan-pipeline` after video 31. If you do not have it, unpack `loan-lab-32-start.zip` there and make a Git repository as in video 30, step 1.
- The image `postgres:16-alpine` from Docker Hub (about 110 MB). Docker downloads it at the first start.

## 1. Start

Unpack `production.zip` into `C:\odm-lab\production`.

```powershell
cd C:\odm-lab\production
Copy-Item env.example .env
notepad .env                          # write two passwords of your own, only letters and numbers
docker compose up -d --wait           # about two minutes
docker compose ps --format "table {{.Service}}\t{{.Status}}"
```

| | Server 1 | Server 2 |
|---|---|---|
| Console | http://localhost:9061/res | not used |
| Decision Center | http://localhost:9061/decisioncenter | http://localhost:9062/decisioncenter |
| Decisions | port 9061 | port 9062 |

The users are the same as in our lab (`resAdmin`, `resDeployer`, `rtsAdmin`, ...). All of them have your `USERS_PASSWORD`.

## 2. Deploy, and ask both servers

```powershell
cd C:\odm-lab\loan-pipeline
$env:ODM_SERVER = "http://localhost:9061"
$env:RES_USER = "resDeployer"
$env:RES_PASSWORD = "your USERS_PASSWORD"
.\pipeline.cmd
cd C:\odm-lab\production
.\ask.ps1
```

```
server 1: approved False, rules 1.0
server 2: approved False, rules 1.0
```

If PowerShell does not allow the script: `powershell -ExecutionPolicy Bypass -File ask.ps1`

Stop one server, ask, and start it again:

```powershell
docker compose stop odm1
.\ask.ps1
docker compose up -d --wait odm1
```

## 3. The mistake

```powershell
cd C:\odm-lab\loan-pipeline
$rule = "loan-service/rules/check/1-3 type limits.brl"
(Get-Content $rule) -replace '120,000', '130,000' | Set-Content $rule
(Get-Content tests/test-cases.txt) -replace 'Car \| 120000', 'Car | 130000' | Set-Content tests/test-cases.txt
(Get-Content tests/test-cases.txt) -replace 'Car \| 120001', 'Car | 130001' | Set-Content tests/test-cases.txt
git commit -a -m "Car limit 120,000 to 130,000"
.\pipeline.cmd
cd C:\odm-lab\production
.\ask.ps1
```

```
server 1: approved True, rules 1.1
server 2: approved False, rules 1.0
```

Every server keeps the loaded rules in its memory. With the normal setting (JMX), the console only reaches the rules in its own Java process. Server 2 uses the old version until it starts again. There is no error message.

## 4. The repair

```powershell
docker compose -f compose.yaml -f connect.yaml up -d --wait
.\ask.ps1
docker compose logs odm2 | Select-String "is connected to server" | Select-Object -Last 1 -ExpandProperty Line
```

`connect.sh` changes two settings before the server starts (IBM calls this TCP/IP management):

| Where | Setting |
|---|---|
| Console, `res.war/WEB-INF/web.xml` | `management.protocol`: `jmx` becomes `tcpip` (port 1883) |
| Every server, `ra.xml` | the Management plug-in gets `protocol=tcpip,tcpip.port=1883,tcpip.host=odm1` |

Now a change reaches all servers at once:

```powershell
cd C:\odm-lab\loan-pipeline
java deploy/Deploy.java off 1.1
C:\odm-lab\production\ask.ps1
java deploy/Deploy.java on 1.1
C:\odm-lab\production\ask.ps1
```

- Use exactly **one** console. A deployment over server 2 does not reach anybody.
- After every deployment, ask **every** server directly for its version, not over the load balancer.
- The port 1883 is only for the servers. Do not open it to the outside.

## 5. Security

```powershell
curl.exe -s -o NUL -w "%{http_code}" -u resAdmin:resAdmin http://localhost:9061/res/api/v1/ruleapps    # 401: the old password is gone
curl.exe -sS https://localhost:9461/res/                                                               # the certificate is not trusted
```

In this image, everybody who reaches the server can ask for a decision. In production, protect it with a login or a gateway, use a certificate of your company, and use the users of your company (LDAP, OpenID Connect).

## 6. Backup, and test it

```powershell
cd C:\odm-lab\production
docker compose exec -T db pg_dump -U odm -Fc -f /tmp/backup.dump odmdb
docker compose cp db:/tmp/backup.dump .
docker compose exec -T db createdb -U odm restored
docker compose exec -T db pg_restore -U odm -d restored /tmp/backup.dump
docker compose exec -T db psql -U odm -d restored -c "select count(*) from odm.rulesets"
```

## Your turn

Add a third server, `odm3`, with the port 9063. Which files do you have to change? Start it, and ask all three: `.\ask.ps1 9061, 9062, 9063`. Then switch version 1.1 off, and ask again.

<details>
<summary>Show the solution</summary>

You change two files. Both are in `solution/`.

- `compose.yaml`: a new part `odm3` like `odm2`, with `ports: ["9063:9060", "9463:9453"]`
- `connect.yaml`: the `entrypoint` for `odm3`. Without this line, the third server starts, but it never hears about changes.

```powershell
docker compose -f compose.yaml -f connect.yaml up -d --wait
.\ask.ps1 9061, 9062, 9063
```

The new server knows the rules at once, because they are in the database. After `off 1.1`, all three answer with version 1.0.

</details>

## The end

```powershell
docker compose down        # deletes the servers, keeps the database
docker compose down -v     # deletes the database of this lab too
Remove-Item Env:ODM_SERVER
```
