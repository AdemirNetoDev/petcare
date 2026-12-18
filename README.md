# PetCare

Sistema desktop para clínica veterinária: cadastro de **tutores** e dos seus **pets**, com busca, edição, exclusão e um resumo de pets por espécie.

> Projeto acadêmico de Programação Orientada a Objetos II.

## Funcionalidades

- CRUD de tutores (nome, telefone e CPF único com 11 dígitos)
- CRUD de pets (nome, espécie, peso e tutor responsável)
- Busca de pets por nome
- Contagem de pets por espécie
- Validação de campos e confirmação antes de excluir

## Tecnologias

- Java 21
- JavaFX 21 (interface em FXML + CSS)
- JPA / Hibernate 6
- MySQL
- Maven
- Padrão MVC + DAO

## Estrutura

```
src/main/java/br/com/ademir/petcare/
├── app/          # Main (inicialização do JavaFX)
├── controller/   # Controllers das telas
├── dao/          # Acesso ao banco (TutorDAO, PetDAO)
├── model/        # Entidades JPA (Tutor, Pet)
└── util/         # JPAUtil, Alertas, Navegacao
src/main/resources/
├── view/         # Telas .fxml
├── css/          # Estilos
└── META-INF/     # persistence.xml
```

Relacionamento: **um tutor tem vários pets** (`@ManyToOne` em `Pet`).

## Como executar

### Pré-requisitos
- JDK 21
- MySQL rodando em `localhost:3306`
- Maven (ou uma IDE com suporte, como o Eclipse)

### Passos

1. Clone o repositório:
   ```bash
   git clone https://github.com/SEU_USUARIO/petcare.git
   cd petcare
   ```
2. Defina a senha do MySQL (o usuário padrão é `root`):
   ```bash
   # Linux/macOS
   export DB_PASSWORD=sua_senha
   # Windows (PowerShell)
   $env:DB_PASSWORD="sua_senha"
   ```
   No Eclipse: *Run Configurations → Environment → New* → `DB_PASSWORD`.
3. Execute a classe `br.com.ademir.petcare.app.Main`.

O banco `db_petcare` e as tabelas são criados automaticamente na primeira execução.

>  A senha não fica no código. Sem a variável `DB_PASSWORD`, a conexão falha.

## Autor

**Ademir Neto**
[GitHub](https://github.com/AdemirNetoDev)
