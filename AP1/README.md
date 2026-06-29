# Part E	Visitor Pattern (TaxReportVisitor)
## Chạy dự án

### Bước 1: chạy openjdk trên docker

```sh
PS C:\Code\LTNC> docker run -it --name ltnc-btl1 -v ${PWD}:/app  -w /app eclipse-temurin:21 bash
root@be1737d039e4:/app# java -version
openjdk version "21.0.10" 2026-01-20 LTS
OpenJDK Runtime Environment Temurin-21.0.10+7 (build 21.0.10+7-LTS)
OpenJDK 64-Bit Server VM Temurin-21.0.10+7 (build 21.0.10+7-LTS, mixed mode, sharing)

Chạy lại docker
docker exec -it ltnc-btl1 bash
```

### Bước 2: Chạy test 

```
// build bin/
root@be1737d039e4:/app# javac -d bin -cp .:junit-platform-console-standalone-1.10.0.jar tests/*.java src/*.java

// Run Test
root@be1737d039e4:/app# java -jar junit-platform-console-standalone-1.10.0.jar -cp bin -c Part_A -c Part_B -c Part_C -c Part_D -c Part_E


```

---

<p align="center">
  <a href="https://www.facebook.com/Shiba.Vo.Tien">
    <img src="https://img.shields.io/badge/Facebook-1877F2?style=for-the-badge&logo=facebook&logoColor=white" alt="Facebook"/>
  </a>
  <a href="https://www.tiktok.com/@votien_shiba">
    <img src="https://img.shields.io/badge/TikTok-000000?style=for-the-badge&logo=tiktok&logoColor=white" alt="TikTok"/>
  </a>
  <a href="https://www.facebook.com/groups/khmt.ktmt.cse.bku?locale=vi_VN">
    <img src="https://img.shields.io/badge/Facebook%20Group-4267B2?style=for-the-badge&logo=facebook&logoColor=white" alt="Facebook Group"/>
  </a>
  <a href="https://www.facebook.com/CODE.MT.BK">
    <img src="https://img.shields.io/badge/Page%20CODE.MT.BK-0057FF?style=for-the-badge&logo=facebook&logoColor=white" alt="Facebook Page"/>
  </a>
  <a href="https://github.com/VoTienBKU">
    <img src="https://img.shields.io/badge/GitHub-181717?style=for-the-badge&logo=github&logoColor=white" alt="GitHub"/>
  </a>
</p>
