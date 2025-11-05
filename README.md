# Simulador de Processamento de Pagamentos

Sistema Spring Boot para processamento de taxas de pagamento com integração ao BigQuery da Google Cloud Platform.

## 🎯 Descrição

Este projeto aplica regras de taxas aos pagamentos do dia, com base nos perfis dos clientes e nas regras cadastradas no BigQuery. O sistema consulta transações aprovadas, aplica as taxas correspondentes e persiste os resultados no BigQuery.

## 📋 Pré-requisitos

- Java 17+
- Maven 3.6+
- Conta Google Cloud Platform com projeto configurado
- BigQuery com as seguintes tabelas já criadas:
  - `transacoes_hoje`
  - `clientes`
  - `regras_taxas`
  - `resultados_taxas`
- Credenciais de serviço (Service Account Key) do GCP

## 🚀 Configuração

### 1. Credenciais da GCP

Você precisa de uma Service Account Key do Google Cloud Platform com permissões para:
- BigQuery Data Viewer
- BigQuery Job User
- BigQuery Data Editor

#### Como obter as credenciais:

1. Acesse o [Console do GCP](https://console.cloud.google.com/)
2. Vá em **IAM & Admin** > **Service Accounts**
3. Crie uma nova Service Account ou use uma existente
4. Faça o download da chave JSON
5. Salve o arquivo em um local seguro (ex: `credentials/service-account-key.json`)

### 2. Configuração do application.yml

Edite o arquivo `src/main/resources/application.yml`:

```yaml
gcp:
  project-id: seu-projeto-gcp  # Substitua pelo ID do seu projeto GCP
  bigquery:
    dataset: processamento_pagamento  # Nome do dataset no BigQuery
    timeout-seconds: 300
    credentials:
      location: /path/to/service-account-key.json  # Caminho para o arquivo de credenciais
```

### 3. Variáveis de Ambiente (Opcional)

Você também pode configurar via variáveis de ambiente:

```bash
export GCP_PROJECT_ID=seu-projeto-gcp
export GCP_BIGQUERY_DATASET=processamento_pagamento
export GCP_BIGQUERY_CREDENTIALS_LOCATION=/path/to/service-account-key.json
```

**Nota:** Se não especificar `credentials.location`, o sistema tentará usar as Application Default Credentials (ADC) do ambiente.

## 🏃 Executando Localmente

### Opção 1: Maven

```bash
# Compilar o projeto
mvn clean package

# Executar
mvn spring-boot:run
```

### Opção 2: JAR

```bash
# Compilar
mvn clean package

# Executar
java -jar target/integracao-0.0.1-SNAPSHOT.jar
```

### Opção 3: Docker

```bash
# Construir a imagem
docker build -t simulador-pagamento .

# Executar o container
docker run -p 8080:8080 \
  -e GCP_PROJECT_ID=seu-projeto-gcp \
  -e GCP_BIGQUERY_DATASET=processamento_pagamento \
  -v /path/to/credentials:/app/credentials:ro \
  simulador-pagamento
```

### Opção 4: Docker Compose

```bash
# Criar arquivo .env (opcional)
echo "GCP_PROJECT_ID=seu-projeto-gcp" > .env
echo "GCP_BIGQUERY_DATASET=processamento_pagamento" >> .env
echo "GCP_CREDENTIALS_PATH=./credentials" >> .env

# Executar
docker-compose up -d
```

## 📡 Endpoints

### POST /api/processar-taxas

Dispara o processamento das taxas do dia.

**Resposta de Sucesso (200):**
```json
{
  "status": "SUCESSO",
  "totalTransacoes": 150,
  "taxaMedia": "2.45",
  "valorTotalTaxas": "367.50"
}
```

**Resposta de Erro (500):**
```json
{
  "status": "ERRO",
  "mensagem": "Descrição do erro"
}
```

### Health Check

- GET `/actuator/health` - Status da aplicação
- GET `/actuator/info` - Informações da aplicação
- GET `/actuator/metrics` - Métricas da aplicação

## 🏗️ Estrutura do Projeto

```
src/main/java/br/com/bigquery/integracao/
├── controller/
│   └── TaxaController.java          # Endpoint REST
├── service/
│   └── TaxaService.java             # Lógica de negócio
├── repository/
│   └── BigQueryRepository.java      # Integração com BigQuery
├── model/
│   ├── Cliente.java
│   ├── Transacao.java
│   ├── RegraTaxa.java
│   └── ResultadoTaxa.java
├── config/
│   └── BigQueryConfig.java          # Configuração do BigQuery
└── IntegracaoApplication.java        # Classe principal
```

## ☁️ Deploy no Cloud Run

### Pré-requisitos

- Google Cloud SDK instalado
- Projeto GCP configurado
- Docker instalado

### Passos

1. **Configure o gcloud:**

```bash
gcloud config set project seu-projeto-gcp
```

2. **Autentique:**

```bash
gcloud auth login
gcloud auth configure-docker
```

3. **Construa e faça push da imagem:**

```bash
# Construa a imagem
docker build -t gcr.io/seu-projeto-gcp/simulador-pagamento .

# Faça push para o Container Registry
docker push gcr.io/seu-projeto-gcp/simulador-pagamento
```

4. **Deploy no Cloud Run:**

```bash
gcloud run deploy simulador-pagamento \
  --image gcr.io/seu-projeto-gcp/simulador-pagamento \
  --platform managed \
  --region us-central1 \
  --allow-unauthenticated \
  --set-env-vars GCP_PROJECT_ID=seu-projeto-gcp,GCP_BIGQUERY_DATASET=processamento_pagamento \
  --service-account sua-service-account@seu-projeto-gcp.iam.gserviceaccount.com \
  --memory 512Mi \
  --cpu 1 \
  --timeout 300
```

**Nota:** No Cloud Run, você pode usar a Service Account do Cloud Run em vez de um arquivo de credenciais. Configure as permissões necessárias na Service Account.

### Alternativa: Build e Deploy Automático

```bash
# Build e deploy em um comando
gcloud run deploy simulador-pagamento \
  --source . \
  --platform managed \
  --region us-central1 \
  --allow-unauthenticated \
  --set-env-vars GCP_PROJECT_ID=seu-projeto-gcp,GCP_BIGQUERY_DATASET=processamento_pagamento \
  --service-account sua-service-account@seu-projeto-gcp.iam.gserviceaccount.com
```

## 📊 Estrutura das Tabelas BigQuery

### transacoes_hoje
- `idTransacao` (STRING)
- `idCliente` (STRING)
- `bandeira` (STRING)
- `valor` (FLOAT)
- `status` (STRING)
- `data` (TIMESTAMP)

### clientes
- `idCliente` (STRING)
- `tipoCliente` (STRING)
- `categoria` (STRING)
- `limite` (FLOAT)

### regras_taxas
- `tipoCliente` (STRING)
- `bandeira` (STRING)
- `taxaPercentual` (FLOAT)

### resultados_taxas
- `idTransacao` (STRING)
- `idCliente` (STRING)
- `bandeira` (STRING)
- `valor` (FLOAT)
- `taxaPercentual` (FLOAT)
- `taxaAplicada` (FLOAT)

## 🔍 Logs

Os logs estruturados são gerados usando SLF4J. Configure o nível de log no `application.yml`:

```yaml
logging:
  level:
    br.com.bigquery.integracao: INFO
    com.google.cloud.bigquery: WARN
```

## 🛠️ Tecnologias Utilizadas

- Java 17
- Spring Boot 3.5.7
- Google Cloud BigQuery Client 2.38.0
- Lombok
- Maven
- Docker

## 📝 Notas Importantes

- As tabelas e datasets devem já existir no BigQuery
- Apenas transações com `status = 'APROVADA'` são processadas
- O cálculo da taxa aplicada: `taxaAplicada = valor * (taxaPercentual / 100)`
- O timeout padrão para queries é de 300 segundos (configurável)

## 🐛 Troubleshooting

### Erro de Credenciais

Se você receber erros de autenticação:

1. Verifique se o caminho do arquivo de credenciais está correto
2. Verifique se as permissões do arquivo estão corretas (leitura)
3. Verifique se a Service Account tem as permissões necessárias no GCP

### Erro de Timeout

Se as queries estiverem dando timeout:

1. Aumente o valor de `gcp.bigquery.timeout-seconds` no `application.yml`
2. Verifique se as tabelas não estão muito grandes
3. Considere adicionar índices no BigQuery

### Erro de Tabela não encontrada

Verifique:
1. Se o `project-id` está correto
2. Se o `dataset` existe no BigQuery
3. Se os nomes das tabelas estão corretos

## 📄 Licença

Este projeto é um exemplo de integração e não possui licença específica.

