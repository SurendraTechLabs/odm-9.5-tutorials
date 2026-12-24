# Video 03: Lab setup

Video: https://youtu.be/HqJ-jQ7MNFg

Commands (Windows PowerShell):

```powershell
mkdir C:\odm-lab\data

docker run -d --name odm-lab -e LICENSE=accept -p 9060:9060 -p 9453:9453 -v C:\odm-lab\data:/config/dbdata -e SAMPLE=true icr.io/cpopen/odm-k8s/odm:9.5

docker logs odm-lab | Select-String "CWWKF0011I"

```

Daily use: docker stop odm-lab / docker start odm-lab
New container on the same data: docker stop odm-lab, docker rm odm-lab, then the run command with SAMPLE=false

Lab address: http://localhost:9060
LICENSE=accept means that you accept IBM's licence terms. Read them first (LICENSE=view). For development use, not production.

Rule Designer 9.5 update site (paste it into Eclipse, it does not open in a browser): https://raw.githubusercontent.com/DecisionsDev/ruledesigner/9.5.0/p2
Eclipse 2024-12: https://www.eclipse.org/downloads/packages/release/2024-12/r (Eclipse IDE for Java Developers)
