# BTL2 - INTERPRETING INTERSTELLAR PROGRAM

## Bước 1: chạy docker

```sh
docker build -t ltnc-btl2 .

docker run -it --name ltnc-btl2 -v ${PWD}:/app -w /app ltnc-btl2

docker exec -it ltnc-btl2 bash

root@1b28bf3af289:/app# ls
 AP_Ass2_Spec.pdf   Dockerfile   README.md   SRC.md   __pycache__   ifp_ast.py  interpreter.py  parser.py   printer.py   testcase.py
```

## Bước 2: Chạy test 

```
root@fb4cd81783ed:/app# pytest testcase.py 
================================================================================== test session starts ===================================================================================
platform linux -- Python 3.12.13, pytest-9.0.3, pluggy-1.6.0
rootdir: /app
collected 35 items                                                                                                                                                                       

testcase.py ...................................                                                                                                                                    [100%]

=================================================================================== 35 passed in 0.03s ===================================================================================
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
