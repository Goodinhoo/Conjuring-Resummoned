Comandos Gradle executados pelo agente devem usar --no-daemon --console=plain (sem mudar org.gradle.daemon no gradle.properties, para não afetar builds manuais).

O nome do mod agora vai ser "Conjuring Resummoned" e id muda para conjuring_resummoned

É ideal portar o mod com o maximo de paridade possivel, sabemos que existem divergencias que devem ser contornadas e feitas da forma neoforge, mas o mod aidna precisa funcinar nos termos de origem.

O mod original tem 2 dependencias que nunca atualizaram então não vamos usar-las, em vez disso vamos criar nossa proprias ferramentas para preencher essas lacunas.

O mod original esta nas pasta conjuring na raiz.

Na pasta pai do projeto tenho outros mods como o Infinity Nexus Mod e o Multiblock que podem servir de exeplos rapidos para o porte para neoforge.

Primeiro analize o mod e crie um arquivo TODO.md com cada classe em seguida migre cada uma delas para neoforge 26.1.2.

Classes cuja dependencia esteja em falta deve ser marcada como inconclusiva.

Ao terminar todas as classes rode o client e o server para corrigir os erros do console.

Se necessarios testes unitario gerencie uma pasta separada para apagar no final do porte.

Até que o cliente e o server consigam ser executados sem erros não faça perguntas e não pare.

Depois de terminar adicione compatibilidade com Jei jade e se o Rei funcionar adicione para ele tambem principalmente para as receitas das "maquinas".