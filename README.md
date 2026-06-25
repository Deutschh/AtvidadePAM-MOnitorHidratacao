# Monitor de Hidratação

Aplicativo Android desenvolvido em Kotlin com o objetivo de registrar o consumo diário de água do usuário e calcular a soma acumulada por dia utilizando SQLite e a função SQL `SUM`.

## Tema do projeto

O tema escolhido foi um monitor de hidratação. O aplicativo permite registrar quantidades de água consumidas em mililitros, acompanhar o progresso em relação a uma meta diária e visualizar históricos por data.

## Funcionalidades

* Registro de consumo de água em ml;
* Botões rápidos para adicionar 200 ml, 300 ml e 500 ml;
* Campo para registrar uma quantidade personalizada;
* Cálculo do total consumido no dia selecionado;
* Uso da função SQL `SUM` para soma acumulada diária;
* Seleção de data com botões de dia anterior, hoje e próximo dia;
* Histórico individual do dia selecionado;
* Histórico geral agrupado por dia;
* Resumo geral com total consumido, dias registrados e média diária;
* Botão para excluir o último registro do dia selecionado;
* Interface visual com navbar simples, cards e barra de progresso.

## Tecnologias utilizadas

* Kotlin
* Android Studio
* XML Layout
* SQLite
* SQLiteOpenHelper
* Android SDK

## Estrutura principal do projeto

```text
app/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/example/monitorhidratacao/
│       │       ├── MainActivity.kt
│       │       └── DatabaseHelper.kt
│       └── res/
│           └── layout/
│               └── activity_main.xml
```

## Banco de dados

O aplicativo utiliza um banco SQLite local chamado:

```text
hidratacao.db
```

A tabela principal é:

```text
registros_hidratacao
```

Campos da tabela:

* id
* quantidade_ml
* data_registro
* criado_em

## Uso do SUM

O requisito principal da atividade é a soma acumulada por dia. Essa soma é feita no arquivo `DatabaseHelper.kt`, usando a função SQL `SUM`.

Exemplo da consulta utilizada:

```sql
SELECT SUM(quantidade_ml)
FROM registros_hidratacao
WHERE data_registro = ?
```

Também existe uma consulta para agrupar o histórico por dia:

```sql
SELECT data_registro, SUM(quantidade_ml) AS total_dia
FROM registros_hidratacao
GROUP BY data_registro
ORDER BY data_registro DESC
```

## Como executar o projeto

1. Clonar o repositório:

```bash
git clone LINK_DO_REPOSITORIO
```

2. Abrir o Android Studio.

3. Selecionar a opção:

```text
Open
```

4. Escolher a pasta do projeto clonado.

5. Aguardar o Gradle sincronizar o projeto.

6. Criar ou selecionar um emulador Android.

7. Clicar em Run para executar o aplicativo.

## Requisitos para rodar

* Android Studio instalado;
* Android SDK configurado;
* Emulador Android ou celular físico com depuração USB ativada;
* Gradle sincronizado pelo Android Studio.

## Observação

Este projeto foi desenvolvido para fins educacionais, com o objetivo de demonstrar o uso de Kotlin, layout XML, banco SQLite, registros de dados e soma acumulada por dia utilizando `SUM`.
