# 🐘 Visualizador HyperLogLog

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![JavaFX](https://img.shields.io/badge/JavaFX-21-FF0000?style=for-the-badge&logo=java&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-316192?style=for-the-badge&logo=postgresql&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-3.8%2B-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)

![Último commit](https://img.shields.io/github/last-commit/LincolnNotAbraham/VisualizadorHyperLogLog?style=flat-square&label=último%20commit)
![Estrelas](https://img.shields.io/github/stars/LincolnNotAbraham/VisualizadorHyperLogLog?style=flat-square&label=estrelas)

Aplicação desktop em **Java + JavaFX** que implementa o algoritmo probabilístico **HyperLogLog** para estimar a cardinalidade (quantidade de itens únicos) de grandes volumes de dados usando pouquíssima memória.

![Tela inicial do Visualizador HyperLogLog](img.png)

---

## 📖 Sobre

O **Visualizador HyperLogLog** foi criado para demonstrar, na prática, como uma estrutura de dados probabilística consegue contar milhões de valores distintos com uma margem de erro pequena e consumo de memória constante.

Além do motor matemático, o projeto oferece uma interface gráfica para criar instâncias de HyperLogLog, inserir dados manualmente ou em massa, visualizar a ocupação dos registradores em um *heatmap* e comparar a estimativa com a cardinalidade real.

## 🚀 Filosofia

A contagem tradicional de itens únicos (por exemplo, contar 1 bilhão de IPs diferentes) exige armazenar todos os itens vistos (`HashSet`), o que pode consumir gigabytes de RAM.

O **HyperLogLog** resolve esse problema com matemática probabilística (média harmônica e funções de hash): analisa milhões de registros ocupando cerca de **16 KB** de memória, com margem de erro normalmente inferior a 1%.

## ✨ Funcionalidades

- **Motor analítico HLL:** implementação nativa com média harmônica e transição para *Linear Counting* em baixas cardinalidades.
- **Dashboard reativo:** atualização da estimativa e *heatmap* de distribuição de bits em tempo real.
- **Inserção em massa:** processamento de arquivos `.txt` com um valor por linha.
- **Persistência em PostgreSQL:** instâncias e registradores salvos no banco de dados.
- **Auto-migração:** criação automática das tabelas necessárias na primeira execução.
- **Gestão de usuários e auditoria:** CRUD de usuários e registro de operações no banco.
- **Tema claro/escuro:** alternância de aparência na tela inicial.
- **Arquitetura MVC + DAO:** separação entre interface, regras de negócio e persistência.

## 🧱 Arquitetura e estrutura

O projeto segue o padrão **MVC (Model-View-Controller)** com uma camada **DAO** para acesso ao banco.

```text
.
├── src/main/java/
│   ├── Launcher.java              # Ponto de entrada: inicializa o banco e abre a aplicação
│   ├── Main.java                  # Aplicação JavaFX e carregamento da tela inicial
│   ├── Model/
│   │   └── HyperLogLog.java       # Motor matemático do algoritmo
│   ├── controller/                # Controladores das telas FXML
│   ├── dao/                       # Persistência (InstanciaDAO, UsuarioDAO, LogDAO)
│   └── util/
│       └── Database.java          # Conexão, leitura do .env e auto-migração
├── src/main/resources/
│   ├── *.fxml                     # Layouts das telas
│   ├── dark.css / light.css       # Temas da interface
│   └── fonts/                     # Fonte JetBrains Mono
├── src/test/java/Model/           # Testes unitários do HLL e do DAO
├── .env.example                   # Modelo de configuração do banco
└── pom.xml                        # Dependências e build Maven
```

## ✅ Requisitos

- **JDK 17 ou superior** (o projeto usa JavaFX 21; JDK 21 é recomendado)
- **PostgreSQL 12+** em execução
- **Maven 3.8+** — o projeto inclui o wrapper `mvnw`, então não é obrigatório instalá-lo

## ⚙️ Configuração

1. Crie o arquivo `.env` a partir do modelo:

   ```bash
   cp .env.example .env
   ```

2. Informe a URL de conexão do PostgreSQL:

   ```env
   DATABASE_URL=jdbc:postgresql://localhost:5432/seu_banco
   ```

   Se o banco exigir autenticação, inclua usuário e senha na própria URL JDBC:

   ```env
   DATABASE_URL=jdbc:postgresql://localhost:5432/seu_banco?user=postgres&password=sua_senha
   ```

3. Crie o banco no PostgreSQL, caso ainda não exista:

   ```sql
   CREATE DATABASE seu_banco;
   ```

As tabelas (`instancias`, `usuarios` e `logs_operacao`) são criadas automaticamente na primeira execução.

> ⚠️ O arquivo `.env` contém credenciais e já está listado no `.gitignore`. Nunca o envie para o repositório.

## ▶️ Como executar

```bash
# Clone o repositório
git clone https://github.com/LincolnNotAbraham/VisualizadorHyperLogLog.git
cd VisualizadorHyperLogLog

# Compile o projeto
./mvnw clean compile
```

Depois, execute a classe **`Launcher`** pela IDE (IntelliJ IDEA, Eclipse ou VS Code com extensão Java). Ela inicializa o banco de dados e abre a aplicação JavaFX.

## 🖥️ Uso

1. Abra a aplicação e clique em **Entrar** no dashboard.
2. Crie uma nova instância HLL informando um nome e a precisão em bits.
3. Insira valores manualmente no campo de texto ou importe um arquivo `.txt` com um valor por linha.
4. Acompanhe o **heatmap** dos registradores e clique em **Estimar** para ver a cardinalidade calculada.
5. Use **Zerar** para limpar uma instância ou exclua-a pela lista lateral.

![Dashboard com heatmap dos registradores](img_1.png)
![Detalhes de uma instância HyperLogLog](img_2.png)

## 🧪 Testes

O projeto possui testes unitários para o motor HLL (baixa e alta cardinalidade, além da limpeza dos registradores) e para a camada DAO.

```bash
./mvnw test
```

> Os testes de DAO podem exigir um PostgreSQL acessível conforme o `.env`.

## 🤝 Contribuindo

Contribuições são bem-vindas:

1. Faça um *fork* do projeto.
2. Crie uma branch para sua alteração: `git checkout -b minha-melhoria`.
3. Faça commits com mensagens claras.
4. Abra um *pull request* descrevendo a mudança.

Para correções maiores, abra uma *issue* antes para alinhar a abordagem.

## 📄 Licença

Projeto desenvolvido para fins de estudo e portfólio. Todos os direitos reservados ao autor. Para reutilização ou distribuição, entre em contato pelo GitHub.
