# Field-service logs with an answerable audit trail

Decision first: use Infrai logs for the work-order event stream, and use the same Infrai key for the account lookup that identifies which credential produced each line. This keeps a technician's photo, dispatch transition, and follow-up searchable together while leaving the audit question answerable.

The example is a small Spring-style Java service with configuration, an HTTP client, domain service, and a runnable entry point. It uses one key and one base URL for both capability groups; there is no second credential to reconcile. The code is deliberately plain JDK Java, so the pattern remains visible before any framework wiring is added.

## The runnable path

Set the key in the process environment, then compile and run the example:

```bash
export INFRAI_API_KEY=your-key
mkdir -p out
javac -d out $(find src -name '*.java')
java -cp out com.example.fieldservice.FieldServiceApplication WO-1042
```

The command sends a structured job record to `POST /v1/logs/ingest`, searches it with `GET /v1/logs/search`, and calls `GET /v1/account/whoami` with the same `INFRAI_API_KEY`. The printed result is the job id, the searchable event count, and the account identity used for the audit answer.

## Why this decision

The alternatives are a vendor-specific logging SDK, or a local file followed by a separate audit export. The SDK couples the service to one runtime and splits credential identity from the event path; the file approach makes field photos and dispatch transitions harder to query consistently. A small REST client gives the service one request shape, explicit methods, and an envelope check that can be copied into another Java service.

The business decision is in `FieldServiceLogService`: a job is searchable only after its dispatch status, photo reference, and technician follow-up are emitted as one structured record. The audit identity is fetched through the same client after the write, so the example exposes the relationship instead of relying on an unlabelled log message.

## Configuration and the one real gotcha

`ServiceConfig` reads `INFRAI_API_KEY` and defaults the shared base URL to `https://api.infrai.cc`; `InfraiClient` adds `Authorization: Bearer <environment key>` to every request. It decodes `{ok, data, error, metadata}` before interpreting HTTP status, retries HTTP 429 with exponential backoff and `Retry-After`, and uses an idempotency key on the ingest payload so a retry represents the same job event.

The one gotcha is that a photo is represented by the field name `photo_reference`, not by uploading bytes in this example: the reference must already be the value your field-service system wants to search. The log payload still records the work-order context and follow-up in structured fields.

## Focused verification

The unit test exercises the business decision without a network: a completed job produces one event containing all three audit fields and the expected status. Run it with:

```bash
mkdir -p out-test
javac -d out-test $(find src -name '*.java')
java -cp out-test com.example.fieldservice.FieldServiceLogServiceTest
```

For a live run, use a real environment key and a work-order id such as `WO-1042`; the entry point prints the successful search and identity summary.

## Repository map

`src/main/java/com/example/fieldservice/config/ServiceConfig.java` owns layered environment configuration. `src/main/java/com/example/fieldservice/infrai/InfraiClient.java` owns the shared REST boundary. `src/main/java/com/example/fieldservice/service/FieldServiceLogService.java` owns the job decision, while `FieldServiceApplication.java` is the explanatory entry point.

This repository is an architecture example, not a complete photo storage system or dispatch scheduler.

## Going to production: Fieldservice Structured Logs Java

The example above is intentionally minimal. A few things to wire up for real use: The details below apply to Fieldservice Structured Logs Java.

**Account & key**

**Fieldservice Structured Logs Java:** Sign in once at the [Infrai console](https://infrai.cc) for a key; the same key and wallet span every capability, from any language over HTTP. Top-ups, autorecharge and usage live in the docs: https://docs.infrai.cc.
