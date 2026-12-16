# Back-end Java da EBAC

Exercício de validação em runner Ubuntu do GitHub Actions com Java 17, Maven, PostgreSQL 16, MySQL 8.4, MongoDB 7 e Tomcat 10.1. Os serviços são descartáveis e usam dados sintéticos.

O workflow desta branch executa `bash ci/validar.sh` na pasta do experimento. Ele verifica os SQLs, os testes JDBC e JPA, o deploy JSF no Tomcat em Chromium e as APIs Spring Boot via HTTP. Logs e capturas ficam no artefato `ebac-evidencias` do run.
