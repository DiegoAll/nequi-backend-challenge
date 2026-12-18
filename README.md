# nequi-backend-challenge

Construido con **Security by Design**:

![Secure Coding](https://img.shields.io/badge/Secure_Coding-1f6feb?style=flat-square)
![AuthN / AuthZ](https://img.shields.io/badge/AuthN_%2F_AuthZ-1f6feb?style=flat-square)
![Container Security](https://img.shields.io/badge/Container_Security-1f6feb?style=flat-square)
![Cloud Security Architecture](https://img.shields.io/badge/Cloud_Security_Architecture-1f6feb?style=flat-square)
![Network Isolation](https://img.shields.io/badge/Network_Isolation-1f6feb?style=flat-square)
![Secrets Management](https://img.shields.io/badge/Secrets_Management-1f6feb?style=flat-square)
![Data Encryption](https://img.shields.io/badge/Data_Encryption-1f6feb?style=flat-square)
![Least Privilege](https://img.shields.io/badge/Least_Privilege-1f6feb?style=flat-square)
![IaC Security](https://img.shields.io/badge/IaC_Security-1f6feb?style=flat-square)
![Supply Chain Security](https://img.shields.io/badge/Supply_Chain_Security-1f6feb?style=flat-square)
![Zero Trust](https://img.shields.io/badge/Zero_Trust-1f6feb?style=flat-square)
![Defense in Depth](https://img.shields.io/badge/Defense_in_Depth-1f6feb?style=flat-square)

![Java](https://img.shields.io/badge/Backend-Java_21-0d1117?style=flat&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Framework-Spring_Boot_4-0d1117?style=flat&logo=springboot&logoColor=6DB33F)
![Spring Security](https://img.shields.io/badge/AuthN%2FAuthZ-Spring_Security_JWT-0d1117?style=flat&logo=springsecurity&logoColor=6DB33F)
![Clean Architecture](https://img.shields.io/badge/Arquitectura-Clean_Architecture-0d1117?style=flat&logo=gradle&logoColor=white)
![DynamoDB](https://img.shields.io/badge/Datos-DynamoDB-0d1117?style=flat&logo=data%3Aimage%2Fsvg%2Bxml%3Bbase64%2CPHN2ZyBmaWxsPSIjNDA1M0Q2IiByb2xlPSJpbWciIHZpZXdCb3g9IjAgMCAyNCAyNCIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48dGl0bGU%2BQW1hem9uIER5bmFtb0RCPC90aXRsZT48cGF0aCBkPSJNMTYuNjA2IDIwLjcwNXYtMi4zNzFjLTEuMjYzIDEuMDgyLTMuODg0IDEuNzk1LTcuMDY2IDEuNzk1LTMuMTg0IDAtNS44MDUtLjcxNC03LjA2OC0xLjc5N3YyLjM2OWMwIDEuMTY4IDIuOTAzIDIuNDcgNy4wNjggMi40NyA0LjE2IDAgNy4wNi0xLjMgNy4wNjYtMi40NjZ6bS4wMDEtNi43NjVsLjgxNy0uMDA1di4wMDVjMCAuNTE3LS4yNTguOTk4LS43NSAxLjQ0MS42MDEuNTQuNzUgMS4wNzEuNzUgMS40NDlhMTY2MS43IDE2NjEuNyAwIDAgMCAwIDMuODdjMCAxLjg4MS0zLjM4OSAzLjMtNy44ODQgMy4zLTQuNDcxIDAtNy44NDYtMS40MDQtNy44OC0zLjI3YTU4My4xMTkgNTgzLjExOSAwIDAgMS0uMDAzLTMuOTA5Yy4wMDEtLjM3NS4xNS0uOS43NDUtMS40MzctLjU5Mi0uNTM4LS43NDMtMS4wNjItLjc0Ni0xLjQzNXYtMy44OTJjLjAwMi0uMzc3LjE1My0uOTAzLjc0Ny0xLjQzOC0uNTkzLS41NC0uNzQ0LTEuMDYyLS43NDctMS40MzUgMC0xLjM1Ny0uMDAyLTIuNzM1LjAwMi0zLjg5N0MxLjY3NCAxLjQxMiA1LjA1NiAwIDkuNTQgMGMyLjE1OSAwIDQuMjMzLjM1NiA1LjY4OS45NzRsLS4zMTUuNzY2Yy0xLjM2LS41OC0zLjMxOS0uOTEtNS4zNzQtLjkxLTQuMTY1IDAtNy4wNjcgMS4zLTcuMDY3IDIuNDcgMCAxLjE2OCAyLjkwMiAyLjQ3IDcuMDY3IDIuNDcuMTE1IDAgLjIyMiAwIC4zMzQtLjAwNWwuMDMzLjgyOGMtLjEyMi4wMDYtLjI0NS4wMDYtLjM2Ny4wMDYtMy4xODQgMC01LjgwNS0uNzE0LTcuMDY4LTEuNzk4djIuMzhjLjAwNS40NS40NS44NDMuODIxIDEuMDkzIDEuMTE2LjczNiAzLjExNCAxLjIzOSA1LjM0IDEuMzQybC0uMDM3LjgyOWMtMi4yNTQtLjEwNS00LjIzLS41OS01LjUtMS4zMzItLjMxOC4yNDUtLjYyMy41NzMtLjYyMy45NTIgMCAxLjE2OCAyLjkwMiAyLjQ3IDcuMDY3IDIuNDcuNDExIDAgLjgxMi0uMDE0IDEuMjAzLS4wNDJsLjA2LjgyNmMtLjQxLjAzLS44MzMuMDQ1LTEuMjYzLjA0NS0zLjE4NCAwLTUuODA1LS43MTMtNy4wNjgtMS43OTd2Mi4zNjhjLjAwNS40NjIuNDQ5Ljg1NS44MjEgMS4xMDQgMS4yNzUuODQyIDMuNjcgMS4zNjYgNi4yNDcgMS4zNjZoLjE4MnYuODNIOS41NGMtMi42MiAwLTQuOTktLjUwNy02LjQ0NC0xLjM1OS0uMzE3LjI0NS0uNjIzLjU3NC0uNjIzLjk1NCAwIDEuMTY4IDIuOTAyIDIuNDcgNy4wNjcgMi40NyA0LjE1OSAwIDcuMDU4LTEuMjk4IDcuMDY2LTIuNDY1di0uMDA3YzAtLjM3Ny0uMzAzLS43MDUtLjYyLS45NDhhNS43MzIgNS43MzIgMCAwIDEtLjY2Mi4zMzZsLS4zMTYtLjc2NGMuMy0uMTI4LjU2LS4yNjYuNzc2LS40MTIuMzc2LS4yNTQuODIzLS42NTEuODIzLTEuMXptNC4zNzctNi45MTVoLTIuNzE3YS40MDYuNDA2IDAgMCAxLS4zMzItLjE3My40Mi40MiAwIDAgMS0uMDU1LS4zNzVsMS4yMDQtMy41OTdoLTUuNDAzbC0yLjU4MyA0Ljk3NGgyLjYyM2MuMTI4IDAgLjI0OC4wNi4zMjUuMTY0YS40MTguNDE4IDAgMCAxIC4wNjkuMzZsLTIuMjQ5IDguMzY1em0xLjI0OS0uMTI4bC0xMC44OSAxMS42MDhhLjQwOC40MDggMCAwIDEtLjQ5OC4wNzUuNDE4LjQxOCAwIDAgMS0uMTkyLS40NzFsMi41MzQtOS40MjZoLTIuNzY2YS40MDcuNDA3IDAgMCAxLS4zNDktLjIuNDE4LjQxOCAwIDAgMS0uMDEyLS40MDdsMy4wMTQtNS44MDRhLjQwOC40MDggMCAwIDEgLjM2LS4yMjJoNi4yMmMuMTMyIDAgLjI1Ni4wNjUuMzMyLjE3NGEuNDIyLjQyMiAwIDAgMSAuMDU1LjM3NGwtMS4yMDQgMy41OThoMy4xYy4xNjQgMCAuMzEuMDk5LjM3NS4yNTFhLjQyMi40MjIgMCAwIDEtLjA4LjQ1ek0zLjA4NSAyMC43MjNhOC4xMDcgOC4xMDcgMCAwIDAgMS43Mi43MmwuMjMzLS43OTRhNy4zMiA3LjMyIDAgMCAxLTEuNTQ2LS42NDV6bTEuNzItNS45ODRsLjIzMy0uNzk1YTcuMjYyIDcuMjYyIDAgMCAxLTEuNTQ2LS42NDZsLS40MDcuNzJhOC4wNTEgOC4wNTEgMCAwIDAgMS43Mi43MnptLTEuNzItNy40MjdsLjQwNy0uNzE5Yy40MTguMjQ0LjkzOS40NjIgMS41NDYuNjQ2bC0uMjMyLjc5NGE4LjA0NiA4LjA0NiAwIDAgMS0xLjcyLS43MloiLz48L3N2Zz4%3D)
![ECS Fargate](https://img.shields.io/badge/C%C3%B3mputo-ECS_Fargate-0d1117?style=flat&logo=data%3Aimage%2Fsvg%2Bxml%3Bbase64%2CPHN2ZyBmaWxsPSIjRkY5OTAwIiByb2xlPSJpbWciIHZpZXdCb3g9IjAgMCAyNCAyNCIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48dGl0bGU%2BQVdTIEZhcmdhdGU8L3RpdGxlPjxwYXRoIGQ9Ik0xNy42NDcgMTkuNTR2LTIuMjhsMS40MTItLjU2NXYyLjI4Wm0tMi4zNTMtMi44NDUgMS40MTIuNTY1djIuMjhsLTEuNDEyLS41NjRabS0yLjgyMyA2LjE0di0yLjI4MWwxLjQxMS0uNTY1djIuMjhabS0yLjM1My0yLjg0NiAxLjQxMS41NjV2Mi4yOGwtMS40MTEtLjU2NFptLTIuODI0LS40NDl2LTIuMjhsMS40MTItLjU2NXYyLjI4Wm0tMi4zNTMtMi44NDUgMS40MTIuNTY1djIuMjhsLTEuNDEyLS41NjRabTEuODgzLTEuMTNMNy45MSAxNmwtMS4wODYuNDM0TDUuNzM3IDE2Wk0xMiAxOC44NmwxLjA4Ni40MzQtMS4wODYuNDM0LTEuMDg2LS40MzRabTUuMTc2LTMuMjk0IDEuMDg3LjQzNC0xLjA4Ny40MzRMMTYuMDkgMTZabTIuNTI4LS4wMDMtMi4zNTMtLjk0MWEuNDc2LjQ3NiAwIDAgMC0uMzUgMGwtMi4zNTIuOTRhLjQ3MS40NzEgMCAwIDAtLjI5Ni40Mzh2Mi43ODdsLTIuMTc4LS44NzFhLjQ3Ni40NzYgMCAwIDAtLjM1IDBsLTIuMTc4Ljg3MVYxNmEuNDcxLjQ3MSAwIDAgMC0uMjk2LS40MzdsLTIuMzUzLS45NDFhLjQ3Ni40NzYgMCAwIDAtLjM1IDBsLTIuMzUyLjk0QS40NzEuNDcxIDAgMCAwIDQgMTZ2My4yOTRhLjQ3LjQ3IDAgMCAwIC4yOTYuNDM3bDIuMzUzLjk0MWEuNDc2LjQ3NiAwIDAgMCAuMzUgMGwyLjE3Ny0uODcxdjIuNzg3YzAgLjE5My4xMTguMzY1LjI5Ni40MzdsMi4zNTMuOTQyYS40NzYuNDc2IDAgMCAwIC4zNSAwbDIuMzUzLS45NDJhLjQ3MS40NzEgMCAwIDAgLjI5Ni0uNDM3di0yLjc4N2wyLjE3OC44NzFhLjQ3Ni40NzYgMCAwIDAgLjM1IDBsMi4zNTItLjk0YS40NzEuNDcxIDAgMCAwIC4yOTYtLjQzOFYxNmEuNDcxLjQ3MSAwIDAgMC0uMjk2LS40MzdabTQuMDYtNS43MWMwIDIuNzUtNi4wNiA0LjIzNS0xMS43NjQgNC4yMzUtNS43MDMgMC0xMS43NjUtMS40ODQtMTEuNzY1LTQuMjM1IDAtMS4zMTMgMS40NTctMi40NyA0LjEwMS0zLjI1NmwuMjY5LjkwMkMyLjQ5IDguMTI4IDEuMTc2IDkuMDMgMS4xNzYgOS44NTNjMCAxLjU1OCA0LjQ0NSAzLjI5NCAxMC44MjQgMy4yOTRzMTAuODI0LTEuNzM2IDEwLjgyNC0zLjI5NGMwLS44MjMtMS4zMTQtMS43MjUtMy40MjktMi4zNTRsLjI2OS0uOTAyYzIuNjQ0Ljc4NyA0LjEgMS45NDMgNC4xIDMuMjU2Wk0xMiAuOTc1bDQuODA3IDEuODQ5TDEyIDQuNjcyIDcuMTkzIDIuODI0Wm00Ljk3OSA5LjMwNGMtLjg4OC4zOTctMi4zNzguODYtNC41MDguOTIxVjUuNWw1LjE3Ni0xLjk5djUuNzM2YzAgLjQ0OC0uMjYyLjg1My0uNjY4IDEuMDMzWk02LjM1MyA5LjI0NlYzLjUxbDUuMTc2IDEuOTl2NS43Yy0yLjEzLS4wNjItMy42Mi0uNTI0LTQuNTEtLjkyMmExLjEyNiAxLjEyNiAwIDAgMS0uNjY2LTEuMDMyWm0uMjg0IDEuODkxYzEuMDM2LjQ2NCAyLjgwNyAxLjAxNyA1LjM2MyAxLjAxNyAyLjU1NiAwIDQuMzI3LS41NTMgNS4zNjEtMS4wMTZhMi4wNjggMi4wNjggMCAwIDAgMS4yMjctMS44OTJWMi44MjRjMC0uMTk1LS4xMi0uMzctLjMwMS0uNDRMMTIuMTY5LjAzMWEuNDc1LjQ3NSAwIDAgMC0uMzM4IDBMNS43MTMgMi4zODRhLjQ3MS40NzEgMCAwIDAtLjMwMS40NHY2LjQyMmMwIC44Mi40ODEgMS41NjIgMS4yMjUgMS44OTFaIi8%2BPC9zdmc%2B)
![API Gateway](https://img.shields.io/badge/Per%C3%ADmetro-API_Gateway-0d1117?style=flat&logo=data%3Aimage%2Fsvg%2Bxml%3Bbase64%2CPHN2ZyBmaWxsPSIjRkY0RjhCIiByb2xlPSJpbWciIHZpZXdCb3g9IjAgMCAyNCAyNCIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48dGl0bGU%2BQW1hem9uIEFQSSBHYXRld2F5PC90aXRsZT48cGF0aCBkPSJNOS40NTYgMTguN2gxLjI1OHYtLjg2NUg5LjQ1NlptMi4xMTUgMGgxLjI4NnYtLjg2NWgtMS4yODZaTTYuNDMgMS4xMjcuODU3IDMuODkydjE3LjE5bDUuNTcyIDEuODg1Wm0uODU3IDUuNDd2MTEuMjM4SDguNTd2Ljg2NUg3LjI4NnY0Ljg2OGEuNDM0LjQzNCAwIDAgMS0uNDI5LjQzMi40MjUuNDI1IDAgMCAxLS4xMzYtLjAyMkwuMjkyIDIxLjgwNGEuNDMyLjQzMiAwIDAgMS0uMjkyLS40MVYzLjYyM2MwLS4xNjQuMDkzLS4zMTUuMjQtLjM4OEw2LjY2OC4wNDVhLjQyNC40MjQgMCAwIDEgLjQxNS4wMi40MzMuNDMzIDAgMCAxIC4yMDMuMzY3djUuM0g4LjU3di44NjVaTTEzLjcxNCAxOC43SDE1di0uODY1aC0xLjI4NlptLjAyOC0xMi4xMDNIMTV2LS44NjRoLTEuMjU4Wm0tMi4xNDMgMGgxLjI1OHYtLjg2NEgxMS42Wm0tMi4xNDMgMGgxLjI1OHYtLjg2NEg5LjQ1NlptMTMuNjg3LTIuNzA1TDE3LjU3IDEuMTI3djIxLjg0bDUuNTcyLTEuODg0Wk0yNCAyMS4zOTRjMCAuMTg2LS4xMTcuMzUtLjI5Mi40MWwtNi40MjkgMi4xNzRhLjQyNS40MjUgMCAwIDEtLjM4Ni0uMDYuNDM0LjQzNCAwIDAgMS0uMTc5LS4zNVYxOC43aC0uODI5di0uODY1aC44M1Y2LjU5N2gtLjgzdi0uODY0aC44M3YtNS4zYzAtLjE1LjA3Ni0uMjg5LjIwMi0uMzY4YS40MjQuNDI0IDAgMCAxIC40MTUtLjAybDYuNDI4IDMuMTljLjE0Ny4wNzMuMjQuMjI0LjI0LjM4OFpNMTMuMjU3IDkuMzQ2bC0uOC0uMzEtMi4xNDMgNS42MTguOC4zMVptMi45MDMgMi43NDRhLjQzNC40MzQgMCAwIDAgMC0uNjEyTDE0LjQ0NiA5Ljc1bC0uNjA2LjYxMiAxLjQxMSAxLjQyMy0xLjQxMSAxLjQyMy42MDYuNjExWm0tNi42MDYgMS43MjhMNy44NCAxMi4wOWEuNDM0LjQzNCAwIDAgMSAwLS42MTJMOS41NTQgOS43NWwuNjA2LjYxMi0xLjQxMSAxLjQyMyAxLjQxMSAxLjQyM1oiLz48L3N2Zz4%3D)
![AWS](https://img.shields.io/badge/Cloud-AWS-0d1117?style=flat&logo=data%3Aimage%2Fsvg%2Bxml%3Bbase64%2CPHN2ZyBmaWxsPSIjRkY5OTAwIiByb2xlPSJpbWciIHZpZXdCb3g9IjAgMCAyNCAyNCIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48dGl0bGU%2BQW1hem9uIEFXUzwvdGl0bGU%2BPHBhdGggZD0iTTYuNzYzIDEwLjAzNmMwIC4yOTYuMDMyLjUzNS4wODguNzEuMDY0LjE3Ni4xNDQuMzY4LjI1Ni41NzYuMDQuMDYzLjA1Ni4xMjcuMDU2LjE4MyAwIC4wOC0uMDQ4LjE2LS4xNTIuMjRsLS41MDMuMzM1YS4zODMuMzgzIDAgMCAxLS4yMDguMDcyYy0uMDggMC0uMTYtLjA0LS4yMzktLjExMmEyLjQ3IDIuNDcgMCAwIDEtLjI4Ny0uMzc1IDYuMTggNi4xOCAwIDAgMS0uMjQ4LS40NzFjLS42MjIuNzM0LTEuNDA1IDEuMTAxLTIuMzQ3IDEuMTAxLS42NyAwLTEuMjA1LS4xOTEtMS41OTYtLjU3NC0uMzkxLS4zODQtLjU5LS44OTQtLjU5LTEuNTMzIDAtLjY3OC4yMzktMS4yMy43MjYtMS42NDQuNDg3LS40MTUgMS4xMzMtLjYyMyAxLjk1NS0uNjIzLjI3MiAwIC41NTEuMDI0Ljg0Ni4wNjQuMjk2LjA0LjYuMTA0LjkxOC4xNzZ2LS41ODNjMC0uNjA3LS4xMjctMS4wMy0uMzc1LTEuMjc3LS4yNTUtLjI0OC0uNjg2LS4zNjctMS4zLS4zNjctLjI4IDAtLjU2OC4wMzEtLjg2My4xMDMtLjI5NS4wNzItLjU4My4xNi0uODYyLjI3MmEyLjI4NyAyLjI4NyAwIDAgMS0uMjguMTA0LjQ4OC40ODggMCAwIDEtLjEyNy4wMjNjLS4xMTIgMC0uMTY4LS4wOC0uMTY4LS4yNDd2LS4zOTFjMC0uMTI4LjAxNi0uMjI0LjA1Ni0uMjhhLjU5Ny41OTcgMCAwIDEgLjIyNC0uMTY3Yy4yNzktLjE0NC42MTQtLjI2NCAxLjAwNS0uMzZhNC44NCA0Ljg0IDAgMCAxIDEuMjQ2LS4xNTFjLjk1IDAgMS42NDQuMjE2IDIuMDkxLjY0Ny40MzkuNDMuNjYyIDEuMDg1LjY2MiAxLjk2M3YyLjU4NnptLTMuMjQgMS4yMTRjLjI2MyAwIC41MzQtLjA0OC44MjItLjE0NC4yODctLjA5Ni41NDMtLjI3MS43NTgtLjUxLjEyOC0uMTUyLjIyNC0uMzIuMjcyLS41MTIuMDQ3LS4xOTEuMDgtLjQyMy4wOC0uNjk0di0uMzM1YTYuNjYgNi42NiAwIDAgMC0uNzM1LS4xMzYgNi4wMiA2LjAyIDAgMCAwLS43NS0uMDQ4Yy0uNTM1IDAtLjkyNi4xMDQtMS4xOS4zMi0uMjYzLjIxNS0uMzkuNTE4LS4zOS45MTcgMCAuMzc1LjA5NS42NTUuMjk1Ljg0Ni4xOTEuMi40Ny4yOTYuODM4LjI5NnptNi40MS44NjJjLS4xNDQgMC0uMjQtLjAyNC0uMzA0LS4wOC0uMDY0LS4wNDgtLjEyLS4xNi0uMTY4LS4zMTFMNy41ODYgNS41NWExLjM5OCAxLjM5OCAwIDAgMS0uMDcyLS4zMmMwLS4xMjguMDY0LS4yLjE5MS0uMmguNzgzYy4xNTEgMCAuMjU1LjAyNS4zMS4wOC4wNjUuMDQ4LjExMy4xNi4xNi4zMTJsMS4zNDIgNS4yODQgMS4yNDUtNS4yODRjLjA0LS4xNi4wODgtLjI2NC4xNTEtLjMxMmEuNTQ5LjU0OSAwIDAgMSAuMzItLjA4aC42MzhjLjE1MiAwIC4yNTYuMDI1LjMyLjA4LjA2My4wNDguMTIuMTYuMTUxLjMxMmwxLjI2MSA1LjM0OCAxLjM4MS01LjM0OGMuMDQ4LS4xNi4xMDQtLjI2NC4xNi0uMzEyYS41Mi41MiAwIDAgMSAuMzExLS4wOGguNzQzYy4xMjcgMCAuMi4wNjUuMi4yIDAgLjA0LS4wMDkuMDgtLjAxNy4xMjhhMS4xMzcgMS4xMzcgMCAwIDEtLjA1Ni4ybC0xLjkyMyA2LjE3Yy0uMDQ4LjE2LS4xMDQuMjYzLS4xNjguMzExYS41MS41MSAwIDAgMS0uMzAzLjA4aC0uNjg3Yy0uMTUxIDAtLjI1NS0uMDI0LS4zMi0uMDgtLjA2My0uMDU2LS4xMTktLjE2LS4xNS0uMzJsLTEuMjM4LTUuMTQ4LTEuMjMgNS4xNGMtLjA0LjE2LS4wODcuMjY0LS4xNS4zMi0uMDY1LjA1Ni0uMTc3LjA4LS4zMi4wOHptMTAuMjU2LjIxNWMtLjQxNSAwLS44My0uMDQ4LTEuMjI5LS4xNDMtLjM5OS0uMDk2LS43MS0uMi0uOTE4LS4zMi0uMTI4LS4wNzEtLjIxNS0uMTUxLS4yNDctLjIyM2EuNTYzLjU2MyAwIDAgMS0uMDQ4LS4yMjR2LS40MDdjMC0uMTY3LjA2NC0uMjQ3LjE4My0uMjQ3LjA0OCAwIC4wOTYuMDA4LjE0NC4wMjQuMDQ4LjAxNi4xMi4wNDguMi4wOC4yNzEuMTIuNTY2LjIxNS44NzguMjc5LjMxOS4wNjQuNjMuMDk2Ljk1LjA5Ni41MDIgMCAuODk0LS4wODggMS4xNjUtLjI2NGEuODYuODYgMCAwIDAgLjQxNS0uNzU4Ljc3Ny43NzcgMCAwIDAtLjIxNS0uNTU5Yy0uMTQ0LS4xNTEtLjQxNi0uMjg3LS44MDctLjQxNWwtMS4xNTctLjM2Yy0uNTgzLS4xODMtMS4wMTQtLjQ1NC0xLjI3Ny0uODEzYTEuOTAyIDEuOTAyIDAgMCAxLS40LTEuMTU4YzAtLjMzNS4wNzMtLjYzLjIxNi0uODg2LjE0NC0uMjU1LjMzNS0uNDc5LjU3NS0uNjU0LjI0LS4xODQuNTEtLjMyLjgzLS40MTUuMzItLjA5Ni42NTUtLjEzNiAxLjAwNi0uMTM2LjE3NSAwIC4zNTkuMDA4LjUzNS4wMzIuMTgzLjAyNC4zNS4wNTYuNTE4LjA4OC4xNi4wNC4zMTIuMDguNDU1LjEyNy4xNDQuMDQ4LjI1Ni4wOTYuMzM2LjE0NGEuNjkuNjkgMCAwIDEgLjI0LjIuNDMuNDMgMCAwIDEgLjA3MS4yNjN2LjM3NWMwIC4xNjgtLjA2NC4yNTYtLjE4NC4yNTZhLjgzLjgzIDAgMCAxLS4zMDMtLjA5NiAzLjY1MiAzLjY1MiAwIDAgMC0xLjUzMi0uMzExYy0uNDU1IDAtLjgxNS4wNzEtMS4wNjIuMjIzLS4yNDguMTUyLS4zNzUuMzgzLS4zNzUuNzEgMCAuMjI0LjA4LjQxNi4yNC41NjcuMTU5LjE1Mi40NTQuMzA0Ljg3Ny40NGwxLjEzNC4zNThjLjU3NC4xODQuOTkuNDQgMS4yMzcuNzY3LjI0Ny4zMjcuMzY3LjcwMi4zNjcgMS4xMTcgMCAuMzQzLS4wNzIuNjU1LS4yMDcuOTI2LS4xNDQuMjcyLS4zMzYuNTExLS41ODMuNzAzLS4yNDguMi0uNTQzLjM0My0uODg2LjQ0Ny0uMzYuMTExLS43MzQuMTY3LTEuMTQyLjE2N3pNMjEuNjk4IDE2LjIwN2MtMi42MjYgMS45NC02LjQ0MiAyLjk2OS05LjcyMiAyLjk2OS00LjU5OCAwLTguNzQtMS43LTExLjg3LTQuNTI2LS4yNDctLjIyMy0uMDI0LS41MjcuMjcyLS4zNTEgMy4zODQgMS45NjMgNy41NTkgMy4xNTMgMTEuODc3IDMuMTUzIDIuOTE0IDAgNi4xMTQtLjYwNyA5LjA2LTEuODUyLjQzOS0uMi44MTQuMjg3LjM4My42MDd6TTIyLjc5MiAxNC45NjFjLS4zMzYtLjQzLTIuMjItLjIwNy0zLjA3NC0uMTAzLS4yNTUuMDMyLS4yOTUtLjE5Mi0uMDYzLS4zNiAxLjUtMS4wNTMgMy45NjctLjc1IDQuMjU0LS4zOTkuMjg3LjM2LS4wOCAyLjgyNi0xLjQ4NSA0LjAwNy0uMjE1LjE4NC0uNDIzLjA4OC0uMzI3LS4xNTEuMzItLjc5IDEuMDMtMi41Ny42OTUtMi45OTR6Ii8%2BPC9zdmc%2B)
![Terraform](https://img.shields.io/badge/IaC-Terraform-0d1117?style=flat&logo=terraform&logoColor=844FBA)
![Docker](https://img.shields.io/badge/Imagen-Docker_Hardened_Image-0d1117?style=flat&logo=docker&logoColor=2496ED)
![GitHub Actions](https://img.shields.io/badge/CI%2FCD-GitHub_Actions-0d1117?style=flat&logo=githubactions&logoColor=2088FF)

API REST para gestionar franquicias, sus sucursales y los productos que ofrece cada sucursal. Construida con Spring Boot, persistida en DynamoDB y desplegada en AWS con Terraform.

Además de los criterios del reto, la solución se diseñó con controles de seguridad en cada capa, desde el código hasta la nube:

- **Clean Architecture:** scaffold de Bancolombia, con las reglas de dependencia entre capas validadas por ArchUnit en cada build.
- **Autenticación y autorización con Spring Security:** tokens JWT emitidos por la propia API (client credentials) y permisos por operación (scopes): consultar, escribir y administrar inventario.
- **Defensa en el perímetro:** API Gateway REST con API key, límites de tráfico y validación de cada petición contra el contrato OpenAPI.
- **Red privada:** los contenedores corren en ECS Fargate sin IP pública, sin Internet Gateway y sin NAT; los servicios de AWS se alcanzan por endpoints de VPC.
- **Datos y secretos protegidos:** DynamoDB cifrada con una llave KMS propia y accesible solo desde la VPC; los secretos viven en Parameter Store y nunca en el código ni en el estado de Terraform.
- **Contenedor endurecido:** Docker Hardened Image fijada por digest, usuario sin privilegios, sistema de archivos de solo lectura y sin capabilities.
- **Pipeline DevSecOps con GitHub Actions:** SAST, secretos, IaC, Dockerfile, SBOM, escaneo de la imagen y DAST con ZAP en cada cambio; firma con cosign y despliegue sin llaves de AWS (OIDC) en cada versión.

## Inicio rápido

### Con Docker Compose

Requisitos: Docker con Docker Compose y el puerto 8080 libre. La imagen base es una Docker Hardened Image, por lo que se necesita iniciar sesión en `dhi.io` con una cuenta de Docker Hub.

```bash
git clone https://github.com/DiegoAll/nequi-backend-challenge.git
cd nequi-backend-challenge
docker login dhi.io
docker compose -f deploy/localstack/docker-compose.yml up --build -d --wait
```

Compose levanta DynamoDB Local, crea la tabla y arranca la API con las mismas restricciones que en ECS (usuario sin privilegios, sistema de archivos de solo lectura y sin capabilities). Para apagarlo:

```bash
docker compose -f deploy/localstack/docker-compose.yml down -v
```

### Con curl o Postman

Toda operación necesita un token. En local hay dos clientes con credenciales solo de desarrollo, definidas en el docker compose:

| Cliente | Secreto local | Scopes |
|---|---|---|
| `reader` | `reader-local` | `franchises:read` |
| `admin` | `admin-local` | `franchises:read` `franchises:write` `inventory:admin` |

```bash
export API=http://localhost:8080
export TOKEN=$(curl -s -X POST $API/api/v1/auth/token -H "Content-Type: application/json" -d '{"clientId":"admin","clientSecret":"admin-local"}' | jq -r .access_token)

curl -s -X POST $API/api/v1/franchises -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" -d '{"name":"Acme Coffee"}'
curl -s -X POST $API/api/v1/franchises/{franchiseId}/branches -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" -d '{"name":"Centro"}'
curl -s -X POST $API/api/v1/franchises/{franchiseId}/branches/{branchId}/products -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" -d '{"name":"Espresso","stock":40}'
curl -s -H "Authorization: Bearer $TOKEN" $API/api/v1/franchises/{franchiseId}/top-stock-products
```

**Postman:** importar [franchises-api.postman_collection.json](docs/postman/franchises-api.postman_collection.json) y ejecutar **Run collection**. La colección pide los tokens, crea una franquicia completa, recorre todos los endpoints y comprueba los controles de seguridad (sin token, secreto incorrecto y scope insuficiente) con pruebas automáticas. Para probar contra AWS basta con cambiar las variables `baseUrl`, `apiKey` y las credenciales de los clientes; esos valores se entregan por un canal aparte, nunca en el repositorio.

| Método | Ruta | Scope |
|---|---|---|
| POST | `/api/v1/auth/token` | público (solo API key en AWS) |
| POST | `/api/v1/franchises` | `franchises:write` |
| PATCH | `/api/v1/franchises/{franchiseId}` | `franchises:write` |
| POST | `/api/v1/franchises/{franchiseId}/branches` | `franchises:write` |
| PATCH | `/api/v1/franchises/{franchiseId}/branches/{branchId}` | `franchises:write` |
| POST | `/api/v1/franchises/{franchiseId}/branches/{branchId}/products` | `franchises:write` |
| PATCH | `/api/v1/franchises/{franchiseId}/branches/{branchId}/products/{productId}` | `franchises:write` |
| PATCH | `/api/v1/franchises/{franchiseId}/branches/{branchId}/products/{productId}/stock` | `inventory:admin` |
| DELETE | `/api/v1/franchises/{franchiseId}/branches/{branchId}/products/{productId}` | `inventory:admin` |
| GET | `/api/v1/franchises/{franchiseId}/top-stock-products` | `franchises:read` |

El contrato completo está en [openapi.yaml](docs/openapi.yaml) y se puede abrir en [Swagger Editor](https://editor.swagger.io).

### En AWS

La API está desplegada en `us-east-1` detrás del API Gateway:

**URL de prueba:** <https://kxidb0vgq3.execute-api.us-east-1.amazonaws.com/dev>

La API key y los secretos de los clientes `reader` y `admin` se enviaron en el correo de entrega al equipo de Talento Humano de Nequi; no se publican en el repositorio y se revocan al terminar la evaluación. Con esos valores funcionan los mismos comandos de curl agregando el header de la API key, o la colección de Postman cambiando `baseUrl`, `apiKey` y los secretos:

```bash
export API=https://kxidb0vgq3.execute-api.us-east-1.amazonaws.com/dev
export API_KEY=<API key>
export TOKEN=$(curl -s -X POST $API/api/v1/auth/token -H "x-api-key: $API_KEY" -H "Content-Type: application/json" -d '{"clientId":"reader","clientSecret":"<secreto>"}' | jq -r .access_token)
curl -s -i -H "x-api-key: $API_KEY" -H "Authorization: Bearer $TOKEN" $API/api/v1/franchises/{franchiseId}/top-stock-products
```

Los headers `x-amzn-RequestId` y `x-amz-apigw-id` de la respuesta confirman que la petición pasó por el API Gateway. Cada versión queda además registrada en la pestaña [Actions](https://github.com/DiegoAll/nequi-backend-challenge/actions): el run del tag muestra el push a ECR, la firma con cosign, su verificación y la actualización del servicio en ECS.

<br>

<details><summary><code> Cumplimiento del reto </code></summary>

##
**Criterios de aceptación**

1. ✅ Proyecto en Spring Boot (4.2, Java 21)
2. ✅ Endpoint para agregar una franquicia
3. ✅ Endpoint para agregar una sucursal a una franquicia
4. ✅ Endpoint para agregar un producto a una sucursal
5. ✅ Endpoint para eliminar un producto de una sucursal
6. ✅ Endpoint para modificar el stock de un producto
7. ✅ Endpoint con el producto de más stock por sucursal de una franquicia, indicando a qué sucursal pertenece
8. ✅ Persistencia en la nube: DynamoDB en AWS

**Puntos extra**

- ✅ Aplicación empaquetada con Docker (imagen endurecida)
- ➖ Programación reactiva

> **Nota:** se eligió programación imperativa (Spring MVC) por agilidad y por el tiempo de entrega del reto. Por esa razón se decidió generar valor con seguridad por diseño en cada capa del SDLC ([ADR-002](docs/DECISIONS.md#adr-002-spring-mvc-imperativo-en-lugar-de-webflux-reactivo)).
- ✅ Endpoint para actualizar el nombre de una franquicia
- ✅ Endpoint para actualizar el nombre de una sucursal
- ✅ Endpoint para actualizar el nombre de un producto
- ✅ Persistencia aprovisionada con infraestructura como código (Terraform)
- ✅ Toda la solución desplegada en la nube (API Gateway, ECS Fargate y DynamoDB)

**Notas importantes**

- ✅ Flujo de trabajo con Git: una rama por funcionalidad y commits atómicos con Conventional Commits, en un repositorio público
- ✅ Documentación para desplegar desde un entorno local (este README)

**Valor agregado**

- Autenticación y autorización con Spring Security: JWT con client credentials y scopes por operación
- Errores en formato RFC 9457 (Problem Details), sin exponer detalles internos
- Red privada sin salida a Internet, con endpoints de VPC y grupos de seguridad encadenados
- Secretos en Parameter Store cifrados con KMS, inyectados por ECS al arrancar la tarea
- Pipeline DevSecOps con SAST, SCA, IaC, DAST, SBOM, firma de la imagen y despliegue sin llaves (OIDC)
- Pruebas de arquitectura (ArchUnit), cobertura (JaCoCo) y mutation testing (PIT)
- Análisis de OWASP API Security Top 10 (2023) en [SECURITY.md](docs/SECURITY.md)

</details>

-----------------------------------------------------------
<details><summary><code> Arquitectura de software </code></summary>

##
**Clean Architecture** con el scaffold de Bancolombia ([repositorio](https://github.com/bancolombia/scaffold-clean-architecture) y [documentación](https://bancolombia.github.io/scaffold-clean-architecture/docs/intro/)): el dominio no conoce frameworks ni bases de datos, y las dependencias siempre apuntan hacia adentro.

- **Dominio:** `model` tiene las entidades (franquicia, sucursal y producto), sus reglas y los puertos (gateways); `usecase` orquesta cada operación sobre esos puertos.
- **Infraestructura:** el entry point `api-rest` expone los controllers y la capa de seguridad; el driven adapter `dynamo-db` implementa los puertos sobre una tabla única de DynamoDB.
- **Aplicación:** `app-service` arma las piezas y registra los casos de uso como beans.
- **Reglas verificadas:** el plugin valida las dependencias entre módulos y ArchUnit las comprueba en cada build.
- **Stateless:** sin sesiones; cada petición trae su token, por lo que el servicio escala horizontalmente.
- **Contrato primero:** el mismo [openapi.yaml](docs/openapi.yaml) documenta la API y genera el API Gateway en Terraform.

<a href="docs/assets/Software-Architecture.png"><img src="docs/assets/Software-Architecture.png" alt="Arquitectura de software" width="100%"></a>

</details>

-----------------------------------------------------------
<details><summary><code> Arquitectura de despliegue en AWS </code></summary>

##
Toda la infraestructura se crea con Terraform (`deploy/terraform`), y cada capa agrega su propio control:

- **Entrada:** API Gateway REST es el único componente público. Exige la API key, aplica límites de tráfico y valida la petición contra el contrato antes de que llegue a la red privada.
- **Conexión privada:** el VPC Link lleva el tráfico a un NLB interno sin IP pública.
- **Cómputo:** ECS Fargate en subredes privadas, sin Internet Gateway ni NAT. Spring Security valida el token y el scope de cada petición.
- **Servicios de AWS:** se alcanzan por endpoints de VPC (S3, DynamoDB, ECR, CloudWatch Logs y Parameter Store), con políticas que limitan qué se puede hacer a través de ellos.
- **Datos:** DynamoDB con una llave KMS propia y una resource policy que niega el acceso fuera del endpoint de la VPC.
- **Secretos:** Parameter Store (SecureString) con su propia llave KMS; ECS los entrega al contenedor al arrancar y la aplicación no tiene permiso para leerlos.

<a href="docs/assets/Deployment_Architecture.png"><img src="docs/assets/Deployment_Architecture.png" alt="Arquitectura de despliegue en AWS" width="100%"></a>

</details>

-----------------------------------------------------------
<details><summary><code> Despliegue en AWS </code></summary>

##
Requisitos: una cuenta de AWS con un perfil de AWS CLI v2, Terraform 1.10 o superior, Docker y una cuenta de Docker Hub para `dhi.io`. El detalle de cada paso, con su salida esperada, está en [COMMANDS.md](docs/COMMANDS.md).

**1. Estado remoto de Terraform** (una sola vez por cuenta):

```bash
cd deploy/terraform/bootstrap
terraform init && terraform apply
terraform output -raw backend_config > ../environments/dev/backend.hcl
```

**2. Repositorio de imágenes y primera imagen:**

```bash
cd ../environments/dev
cp terraform.tfvars.example terraform.tfvars        # perfil de AWS e image_tag
terraform init -backend-config=backend.hcl
terraform apply -target=module.ecr
REGISTRY="$(aws sts get-caller-identity --query Account --output text).dkr.ecr.us-east-1.amazonaws.com"
aws ecr get-login-password --region us-east-1 | docker login --username AWS --password-stdin "$REGISTRY"
docker build -f ../../../../app/deployment/Dockerfile -t "$REGISTRY/nequi-franchises-dev:<image_tag>" ../../../../app
docker push "$REGISTRY/nequi-franchises-dev:<image_tag>"
```

**3. Resto de la infraestructura:** `terraform apply`. Crea la red, el NLB, ECS, el API Gateway, el rol OIDC del pipeline y los parámetros de los secretos con un valor de relleno.

**4. Secretos en Parameter Store** (Terraform nunca conoce estos valores; los secretos de cliente se guardan como hash BCrypt):

```bash
KEY="$(terraform output -raw secrets_kms_key_alias)"
aws ssm put-parameter --name /nequi-franchises-dev/jwt-signing-key --type SecureString --key-id "$KEY" --overwrite --value "$(openssl rand -base64 48)"
ADMIN_SECRET="$(openssl rand -base64 24)" && echo "$ADMIN_SECRET"   # guardarlo en un gestor de contraseñas
aws ssm put-parameter --name /nequi-franchises-dev/clients/admin-secret --type SecureString --key-id "$KEY" --overwrite \
  --value "{bcrypt}$(docker run --rm httpd:2.4-alpine htpasswd -nbBC 12 '' "$ADMIN_SECRET" | tr -d ':\n')"
```

El secreto del cliente `reader` se guarda igual en `/nequi-franchises-dev/clients/reader-secret`.

**5. Arrancar el servicio y probar:**

```bash
aws ecs update-service --cluster nequi-franchises-dev --service nequi-franchises-dev --force-new-deployment --region us-east-1
terraform output -raw invoke_url
terraform output -raw api_key_value
```

Desde ese momento, cada tag `v*.*.*` publica, firma y despliega una versión nueva por el pipeline, sin llaves de AWS. Al terminar: `terraform destroy`.

</details>

-----------------------------------------------------------
<details><summary><code> Metodología de trabajo </code></summary>

##
**1. Análisis y diseño.** Se partió del enunciado para definir el modelo de datos, el contrato OpenAPI, la arquitectura en AWS y los controles de seguridad ([DECISIONS.md](docs/DECISIONS.md)).

**2. Una rama por funcionalidad.** Scaffold, pipeline, entorno local, franquicias, sucursales, productos, stock, producto con más stock, imagen endurecida, infraestructura y autenticación. Cada rama se integra a `main` con commits atómicos en Conventional Commits; la trazabilidad queda en el historial de Git.

**3. CI/CD con GitHub Actions.**
- **En cada push:** build y pruebas (JaCoCo, PIT y ArchUnit), SAST con CodeQL, secretos con gitleaks, `terraform validate`, Checkov sobre Terraform y el workflow, hadolint sobre el Dockerfile, build de la imagen con SBOM (Syft) y escaneo de vulnerabilidades (Grype), y DAST con OWASP ZAP contra la API levantada con un token válido.
- **En cada versión (tag `v*.*.*`):** push a ECR, firma de la imagen y atestación del SBOM con cosign, verificación de la firma, nueva revisión de la task definition y actualización del servicio en ECS. El pipeline entra a AWS por OIDC, sin llaves.

<a href="docs/assets/GitHubActions-Devsecops-Pipeline.png"><img src="docs/assets/GitHubActions-Devsecops-Pipeline.png" alt="Pipeline DevSecOps" width="100%"></a>

**4. Security by Design.**

| Práctica | Cómo se aplica |
|---|---|
| Secure Coding | Validación de entrada, errores RFC 9457 sin detalles internos, secretos ocultos en `toString` y CodeQL en el pipeline |
| AuthN / AuthZ | Spring Security como resource server: JWT con firma, expiración, issuer y audience validados; scopes por operación y denegación por defecto |
| Container Security | Docker Hardened Image fijada por digest, usuario 65532, sistema de archivos de solo lectura, sin capabilities y escaneo con Grype |
| Cloud Security Architecture | Único punto público en el API Gateway; cómputo y datos en subredes privadas sin salida a Internet |
| Secrets Management | Parameter Store SecureString con KMS; Terraform crea los parámetros sin conocer sus valores |
| Least Privilege | Roles de IAM separados para ECS y para la aplicación, limitados a la tabla, al repositorio y a los parámetros |
| IaC Security | Checkov y `terraform validate` en cada cambio; estado remoto cifrado y versionado |
| Supply Chain | SBOM, firma y atestación con cosign, verificación antes de desplegar, tags inmutables en ECR y OIDC sin llaves |
| Defense in Depth | API key y validación en el perímetro, token y scopes en la aplicación, red privada y cifrado en los datos |

**5. Estrategia de despliegue.** Rolling update en ECS (`minimumHealthyPercent` 100 y `maximumPercent` 200): la tarea nueva solo recibe tráfico cuando pasa el health check del NLB. El circuit breaker revierte automáticamente a la última revisión sana si el despliegue falla.

</details>

-----------------------------------------------------------
<details><summary><code> Controles de seguridad </code></summary>

##
Cada capa tiene su propio control; si una falla, la siguiente sigue protegiendo.

| Capa | Control | Qué evita |
|---|---|---|
| Perímetro | API Gateway con API key, usage plan (10 rps, ráfaga 20, 10 000 al mes) y validación del contrato | Abuso, fuerza bruta y peticiones malformadas antes de llegar a la red privada |
| Aplicación | Spring Security: JWT HS256 de 15 minutos, scopes por ruta y denegación por defecto | Acceso sin token o con permisos insuficientes (401 y 403) |
| Red | Subredes privadas, sin Internet Gateway ni NAT, grupos de seguridad encadenados, NACLs y Flow Logs | Exposición directa del servicio y exfiltración hacia Internet |
| Cómputo | Fargate con usuario sin privilegios, solo lectura, sin capabilities y sin ECS Exec | Escalamiento de privilegios y persistencia dentro del contenedor |
| Datos | DynamoDB cifrada con KMS CMK, PITR y resource policy limitada al endpoint de la VPC | Lectura de datos desde fuera de la VPC aunque se filtren credenciales |
| Secretos | Parameter Store con CMK propia, inyectados por ECS; la llave de firma y los secretos de cliente nunca están en el repositorio | Filtración de secretos por el código, el estado de Terraform o la task definition |
| Identidad | Rol de ejecución y rol de tarea separados, con permisos al recurso exacto | Que una tarea comprometida acceda a otros recursos de la cuenta |
| Pipeline | OIDC sin llaves, firma de la imagen y verificación antes de desplegar | Despliegue de imágenes no autorizadas o manipuladas |

La revisión contra OWASP API Security Top 10 (2023), los riesgos aceptados y lo pendiente están en [SECURITY.md](docs/SECURITY.md).

</details>

-----------------------------------------------------------
<details><summary><code> Documentación </code></summary>

##
| Documento | Contenido |
|---|---|
| [DESIGN.md](docs/DESIGN.md) | Diseño por ramas: qué entrega cada funcionalidad y cómo se representan los datos |
| [DECISIONS.md](docs/DECISIONS.md) | Decisiones de arquitectura (ADR): qué se eligió, por qué y qué se descartó |
| [SECURITY.md](docs/SECURITY.md) | Modelo de amenazas, OWASP API Top 10, controles por capa y riesgos aceptados |
| [COST.md](docs/COST.md) | Arquitectura y costos en AWS: recorrido de una petición, razón y costo de cada componente |
| [openapi.yaml](docs/openapi.yaml) | Contrato OpenAPI 3.0 de la API, el mismo que importa el API Gateway |
| [CHANGELOG.md](CHANGELOG.md) | Cambios por versión |
| [Scaffold de Bancolombia](https://github.com/bancolombia/scaffold-clean-architecture) | Plugin de Gradle con el que se generó la estructura de Clean Architecture ([documentación](https://bancolombia.github.io/scaffold-clean-architecture/docs/intro/)) |

</details>
