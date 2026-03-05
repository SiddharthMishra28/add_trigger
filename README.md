# adf-runner

Java 17 Maven CLI that triggers Azure Data Factory (ADF), polls completion, reads an ADLS Gen2 file from a UUID path, and writes HTML reports.

## Features
- OAuth2 client credentials and managed identity token providers.
- ADF REST `createRun` + `pipelineruns/{runId}` polling with exponential backoff and jitter.
- ADLS Gen2 client abstraction with Azure SDK and local filesystem fallback.
- JSON to beautiful HTML report generation (FreeMarker) and HTML passthrough copy.
- Structured final summary JSON to stdout for GitLab CI parsing.

## Build
```bash
mvn -B -DskipTests package
```

Executable jar:
```bash
java -jar target/adf-runner-1.0.0-uber.jar --adf.pipelineName=myPipeline --adf.pipelineParametersFile=pipelines/params.json
```

## Pipeline parameters file (`pipelines/params.json`)
Yes — this is the input file used to ingest JSON parameters for ADF pipeline `createRun`.

Accepted JSON shapes:
- Flat map (recommended):
```json
{"inputDate":"2026-03-05","datasetPath":"incoming/data/file.json"}
```
- Wrapped map (also accepted):
```json
{"parameters":{"inputDate":"2026-03-05","datasetPath":"incoming/data/file.json"}}
```

The runner normalizes both forms and sends ADF the required payload shape:
```json
{"parameters":{...}}
```

## Configuration priority
1. `application.yml`
2. Environment variables
3. CLI `--key=value` overrides

## Required environment variables
- `AZURE_TENANT_ID`
- `AZURE_CLIENT_ID`
- `AZURE_CLIENT_SECRET` (do not log/store in repo)
- `AZURE_SUBSCRIPTION_ID`
- `AZURE_RESOURCE_GROUP`
- `ADF_FACTORY_NAME`
- `AZURE_STORAGE_ACCOUNT`
- `ADLS_CONTAINER`

Set `AZURE_USE_MANAGED_IDENTITY=true` to prefer MSI/DefaultAzureCredential.

## Local run
Use local mode (`LOCAL_MODE=true`) to read/write under `target/local-adls`.
Place source file under:
`target/local-adls/<container>/<srcPathPrefix>/<yyyy>/<MM>/<dd>/<uuid>/input.json`

## GitLab CI secrets
Store all Azure secrets as masked and protected GitLab CI variables in project/group settings. Never commit secrets.

## Testing
```bash
mvn -B test
```

Optional integration tests can be gated by `AZURE_INTEGRATION_TESTS=true`.

## Exit codes
- `0` success
- `2` ADF pipeline terminal status = Failed
- `3` polling timeout
- `4` ADLS read/write or runtime execution failure
- `5` configuration/validation failure
