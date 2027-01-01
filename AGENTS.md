Comandos Gradle executados pelo agente devem usar --no-daemon --console=plain (sem mudar org.gradle.daemon no gradle.properties, para não afetar builds manuais).

Sempre que o mod for atualizado deve pedir ao usuario se é uma versão nova e se precisa atualizar a changelog.

Geralmente o usuario vai querer atualizar todas as versões contidas no projeto ao mesmo tempo.

Para versões novas, atualizar o gradlew.properties para a o numero da versão nova ex: 1.0.9 > 1.1.0 .

Se necessarios testes unitario gerencie uma pasta separada para apagar no final do porte.