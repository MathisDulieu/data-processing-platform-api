# data-processing-platform-api

REST API for the Data Processing Platform. Provides a single entry point for the frontend to upload files, trigger batch processing, monitor imports, inspect processed transactions, manage rejected records and configure automatic batch execution.

## Requirements

- Java 21
- Maven 3.9+
- PostgreSQL via `data-processing-docker-dev-env`
- Running batch service via `data-processing-platform-batch`

## Profiles

| Profile | Usage |
|---|---|
| `dev` | Local development |
| `prod` | Railway deployment |

## Run locally

```bash
mvn spring-boot:run -Pdev
```

The API starts on port `8080`.

## Run tests

```bash
mvn test
```

## Main responsibilities

- Upload CSV and JSON files into PostgreSQL
- Expose uploaded file status to the frontend
- Trigger the batch service manually
- Expose latest batch status
- Configure scheduled batch runs
- List processed transactions
- Expose dashboard summary data
- List rejected transactions
- Allow failed files to be retried

## Endpoints

### Files

| Method | Path | Description |
|---|---|---|
| `POST` | `/files/upload` | Upload a CSV or JSON file |
| `GET` | `/files` | List uploaded files |
| `GET` | `/files/{id}` | Get uploaded file details |
| `DELETE` | `/files/{id}` | Delete a pending or failed file |

### Batch

| Method | Path | Description |
|---|---|---|
| `POST` | `/batch/run` | Trigger batch execution |
| `GET` | `/batch/status` | Get latest batch status |

### Batch schedule

| Method | Path | Description |
|---|---|---|
| `GET` | `/batch/schedule` | Get current schedule configuration |
| `PUT` | `/batch/schedule` | Update schedule configuration |
| `DELETE` | `/batch/schedule` | Disable schedule |
| `POST` | `/batch/schedule/run-now` | Run batch immediately |

### Transactions

| Method | Path | Description |
|---|---|---|
| `GET` | `/transactions` | List processed transactions |
| `GET` | `/transactions/{id}` | Get transaction details |
| `GET` | `/transactions/summary` | Get global transaction summary |

### Rejected transactions

| Method | Path | Description |
|---|---|---|
| `GET` | `/rejected-transactions` | List rejected transactions |
| `GET` | `/rejected-transactions/{id}` | Get rejected transaction details |
| `PUT` | `/rejected-transactions/{id}/retry` | Mark source file as retryable after correction |

## Local configuration

The API connects to the local PostgreSQL database:

```txt
jdbc:postgresql://localhost:5432/dataprocessing
```

The API calls the batch service locally:

```txt
http://localhost:8081
```

Allowed frontend origins in local development:

```txt
http://localhost:5173
```

## Environment variables

| Variable | Description |
|---|---|
| `API_DATASOURCE_URL` | PostgreSQL JDBC URL |
| `API_DATASOURCE_USERNAME` | PostgreSQL username |
| `API_DATASOURCE_PASSWORD` | PostgreSQL password |
| `API_BATCH_BASE_URL` | Batch service base URL |
| `API_CORS_ALLOWED_ORIGINS` | Comma-separated allowed frontend origins |
| `API_MAX_FILE_SIZE_BYTES` | Maximum upload file size |
