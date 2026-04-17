# Postgres olmadan yerel test: bellek icinde H2 (profil: dev)
Set-Location $PSScriptRoot
mvn spring-boot:run "-Dmaven.test.skip=true" "-Dspring-boot.run.profiles=dev"
