#!/usr/bin/env bash
set -euo pipefail

mvn() {
  command mvn --settings "$PWD/ci/maven-settings.xml" "$@"
}

mkdir -p evidencias
{ java --version; javac --version; mvn --version; } | tee evidencias/03-jdk.txt
export DB_USER=ebac DB_PASSWORD=ebac_ci
pg() {
  docker exec -i "$PG_CONTAINER" psql -X -v ON_ERROR_STOP=1 -U ebac "$@"
}
for db in jdbc29 jdbc30 jpa32 jpa33 vendas35 vendas36 vendas36_secundario jsf38 springmongo36; do
  pg -d ebac -c "CREATE DATABASE $db"
done

for lab in 27-ddl-dml-produto/produto.sql 28-relacionamento-vendas/schema.sql; do
  number="${lab:0:2}"
  pg -a -d ebac < "$lab" | tee "evidencias/$number-sql.txt"
done
grep -Eq '^[[:space:]]*t[[:space:]]*$' evidencias/27-sql.txt
grep -Eq '^[[:space:]]*1[[:space:]]*\| Ana[[:space:]]*\| 119\.90[[:space:]]*$' evidencias/28-sql.txt

for module in 23-junit-streams 24-dao-service-tdd 25-dao-generico 30-jdbc-campos-estoque 35-projeto-4-jpa; do
  mvn -B -ntp -f "$module/pom.xml" test | tee "evidencias/${module:0:2}-maven.txt"
done

DB_URL=jdbc:postgresql://127.0.0.1:5432/jdbc30 \
  mvn -B -ntp -f 30-jdbc-campos-estoque/pom.xml test | tee evidencias/30-postgresql.txt

module=29-jdbc-clientes-produtos
mvn -B -ntp -f "$module/pom.xml" package dependency:copy-dependencies
javac -cp "$module/target/classes" -d "$RUNNER_TEMP" ci/ValidarJdbc.java
DB_URL=jdbc:postgresql://127.0.0.1:5432/jdbc29 \
  java -cp "$RUNNER_TEMP:$module/target/classes:$module/target/dependency/*" \
  ValidarJdbc "$module/src/main/resources/schema.sql" | tee evidencias/29-jdbc.txt

for pair in 32-jpa-produto:jpa32 33-jpa-relacionamentos:jpa33 35-projeto-4-jpa:vendas35 36-projeto-modulo-36:vendas36; do
  module="${pair%:*}"
  db="${pair#*:}"
  DB_URL="jdbc:postgresql://127.0.0.1:5432/$db" \
  DB2_URL=jdbc:postgresql://127.0.0.1:5432/vendas36_secundario \
  MYSQL_URL=jdbc:mysql://127.0.0.1:3306/vendas MYSQL_USER=ebac MYSQL_PASSWORD=ebac_ci \
    mvn -B -ntp -f "$module/pom.xml" test | tee "evidencias/${module:0:2}-postgresql.txt"
done

if [[ -f 36-projeto-modulo-36/postgres-mongo/pom.xml ]]; then
  DB_URL=jdbc:postgresql://127.0.0.1:5432/springmongo36 \
  MONGO_URI=mongodb://127.0.0.1:27017/ebac36 \
    mvn -B -ntp -f 36-projeto-modulo-36/postgres-mongo/pom.xml test | tee evidencias/36-postgres-mongo.txt
fi

mvn -B -ntp -f 37-maven-bibliotecas/pom.xml package dependency:copy-dependencies
java -cp '37-maven-bibliotecas/target/classes:37-maven-bibliotecas/target/dependency/*' DemoBiblioteca | tee evidencias/37-bibliotecas.txt

for module in 38-jsf-jpa-postgresql 39-deploy-tomcat 40-spring-boot 42-microsservicos-cliente-produto/cliente 42-microsservicos-cliente-produto/produto; do
  mvn -B -ntp -f "$module/pom.xml" package | tee "evidencias/${module//\//-}-maven.txt"
done

docker run -d --name ebac-tomcat --network host \
  -e DB_URL=jdbc:postgresql://127.0.0.1:5432/jsf38 -e DB_USER -e DB_PASSWORD \
  -v "$PWD/38-jsf-jpa-postgresql/target/cadastro-jsf.war:/usr/local/tomcat/webapps/cadastro-jsf.war:ro" \
  -v "$PWD/39-deploy-tomcat/target/modulo39.war:/usr/local/tomcat/webapps/modulo39.war:ro" \
  tomcat:10.1-jdk17-temurin
trap 'docker logs ebac-tomcat > evidencias/38-39-tomcat.txt 2>&1 || true; jobs -pr | xargs -r kill' EXIT

npm install --no-audit --no-fund --prefix "$RUNNER_TEMP/ebac-browser" playwright@1.52.0
NODE_PATH="$RUNNER_TEMP/ebac-browser/node_modules" node ci/validar-web.cjs | tee evidencias/38-39-web.txt
pg -d jsf38 -Atqc "SELECT count(*) FROM cliente WHERE email = 'teste@example.test'" | grep -x 1

for app in 40-spring-boot:18440 42-microsservicos-cliente-produto/cliente:18441 42-microsservicos-cliente-produto/produto:18442; do
  module="${app%:*}"
  port="${app#*:}"
  jar="$(find "$module/target" -maxdepth 1 -name '*.jar' -print -quit)"
  java -jar "$jar" --server.address=127.0.0.1 --server.port="$port" > "evidencias/$port-spring.log" 2>&1 &
done
python3 ci/validar_apis.py | tee evidencias/40-42-http.txt
