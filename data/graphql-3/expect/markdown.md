### Diff Summary

**5 files changed**: **-6** deletions, **+155** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `data/graphql/Makefile` | `139B` | -1 | +1 |
| `data/graphql/README.md` | `0.9kB +244B` | -3 | +4 |
| `data/graphql/operations.gql` | `4.6kB +1.4kB` | -2 | +87 |
| `data/graphql/schema.graphql` | `4.9kB +107B` | -0 | +4 |
| `data/graphql/federation.graphql` | `added, +1.7kB` | -0 | +59 |

<details open>
<summary><b>data/graphql/Makefile</b> <code>(139B: -1 +1)</code></summary>

```diff
@@ -1,5 +1,5 @@
-STAGE = 2
+STAGE = 3
 PYTHON ?= python3
 
 .PHONY: verify clean
 
```

</details>

<details open>
<summary><b>data/graphql/README.md</b> <code>(0.9kB +244B: -3 +4)</code></summary>

```diff
@@ -3,11 +3,12 @@
 Progressive GraphQL benchmark exercising SDL schemas, multi-line block-string descriptions, interfaces, unions, repeatable directives, `@oneOf` inputs, `@defer`/`@stream`, Apollo Federation v2 directives, and introspection/batch operations.
 
 ## Files
 
-- `schema.graphql` — Core GraphQL SDL schema, scalars, interfaces, enums, and root types.
-- `operations.gql` — Queries, fragments, variables, and mutations.
+- `schema.graphql` — Core GraphQL SDL schema, scalars, interfaces, unions, directives, and root types.
+- `federation.graphql` — Apollo Federation v2 subgraph directives, entity keys, and `@interfaceObject` extensions.
+- `operations.gql` — Composed fragments, `@defer`/`@stream`, introspection, subscriptions, and batch mutations.
 - `Makefile` — Verification (`make verify`).
 
 ## Current stage
 
-Stage 2 — union telemetry streams, `Calibrated` interface, repeatable `@rateLimit`/`@auth` directives, `@oneOf` lookup input, `@defer`/`@stream`, inline fragments, and `Subscription` root type.
+Stage 3 — Apollo Federation v2 subgraph (`@link`, composite `@key`, `@shareable`, `@tag`, `@override`, `@inaccessible`, `@requires`, `@provides`, `@interfaceObject`, `@composeDirective`), composed fragments, schema introspection, and multi-alias batch mutations.
```

</details>

<details open>
<summary><b>data/graphql/operations.gql</b> <code>(4.6kB +1.4kB: -2 +87)</code></summary>

```diff
@@ -1,16 +1,68 @@
-# Stage 2 operations: unions, inline fragments, @defer/@stream, and subscriptions.
+# Stage 3 operations: composed fragments, federation audit, introspection, and batch mutations.
 
 fragment StationCore on Station {
   id
   code
   displayName
   type
   region
   elevationMeters
+  effectiveAltitudeM
+  siteSummary
   active
 }
 
+fragment CalibratedMetrics on Calibrated {
+  calibrationVersion
+  zeroPointOffset
+}
+
+fragment TelemetryEnvelope on TelemetryEvent {
+  __typename
+  ... on OpticalReading {
+    id
+    observedAt
+    seeingArcsec
+    exposureMs
+    bandpassNm
+    ...CalibratedMetrics
+  }
+  ... on RadioBurst {
+    id
+    observedAt
+    frequencyMhz
+    fluxDensityJy
+    snr
+  }
+  ... on CalibrationDrift {
+    id
+    observedAt
+    axis
+    arcsecDrift
+    severity
+  }
+  ... on DomeAlert {
+    id
+    observedAt
+    code
+    message
+    acknowledged
+    escalated
+  }
+}
+
+fragment FederationEntityAudit on Station {
+  ...StationCore
+  primaryInstrument {
+    id
+    serialNumber
+    model
+    firmwareVersion
+    calibrationDue
+  }
+}
+
 query StationOverview(
   $region: RegionCode!
   $limit: Int = 25
   $after: String

@@ -53,33 +105,9 @@
         }
       }
     }
     events: recentEvents(limit: 10, on: true) @stream(initialCount: 3, label: "recentAlerts") {
-      ... on OpticalReading {
-        id
-        seeingArcsec
-        exposureMs
-        bandpassNm
-        zeroPointOffset
-      }
-      ... on RadioBurst {
-        id
-        frequencyMhz
-        fluxDensityJy
-        snr
-      }
-      ... on CalibrationDrift {
-        id
-        axis
-        arcsecDrift
-        severity
-      }
-      ... on DomeAlert {
-        id
-        code
-        message
-        acknowledged
-      }
+      ...TelemetryEnvelope
     }
   }
 }
 

@@ -155,7 +183,64 @@
       arcsecDrift
     }
   }
   allStations: stations(region: null, activeOnly: true) {
+    ...FederationEntityAudit
+  }
+}
+
+# Full schema introspection query targeting TelemetryEvent and directives.
+query TelemetryIntrospection {
+  __schema {
+    queryType {
+      name
+    }
+    mutationType {
+      name
+    }
+    subscriptionType {
+      name
+    }
+    directives {
+      name
+      locations
+      isRepeatable
+    }
+  }
+  eventType: __type(name: "TelemetryEvent") {
+    kind
+    name
+    possibleTypes {
+      name
+      description
+    }
+  }
+  lookupInput: __type(name: "StationLookupInput") {
+    name
+    inputFields {
+      name
+      type {
+        kind
+        name
+      }
+    }
+  }
+}
+
+# Multi-alias batch mutation recording observations for two domes atomically.
+mutation BatchRecordObservations(
+  $north: RecordObservationInput!
+  $south: RecordObservationInput!
+) {
+  northDome: recordObservation(input: $north) {
     id
+    seeingArcsec
+    skyCondition
+    ...CalibratedMetrics
+  }
+  southDome: recordObservation(input: $south) {
+    id
+    seeingArcsec
+    skyCondition
+    ...CalibratedMetrics
   }
 }
```

</details>

<details open>
<summary><b>data/graphql/schema.graphql</b> <code>(4.9kB +107B: -0 +4)</code></summary>

```diff
@@ -85,8 +85,12 @@
   region: RegionCode!
   coordinates: Coordinates!
   elevationMeters: Int!
   active: Boolean!
+  internalRackId: String
+  effectiveAltitudeM: Int!
+  siteSummary: String!
+  primaryInstrument: Instrument
   legacyAlias: String @deprecated(reason: "Use code instead")
   createdAt: DateTime!
   updatedAt: DateTime!
   observations(
```

</details>

<details open>
<summary><b>data/graphql/federation.graphql</b> <code>(added, +1.7kB: -0 +59)</code></summary>

```diff
@@ -1,0 +1,59 @@
+"""
+**Apollo Federation v2.9** subgraph overlay for the Observatory Federation Graph.
+
+Demonstrates `@link` imports, composite `@key` entities on `Station`,
+`@shareable`/`@override`/`@tag`, `@inaccessible`, `@requires`/`@provides`,
+`@interfaceObject`, and `@composeDirective` per [Federation v2](https://specs.apollo.dev/federation/v2.9).
+
+- Escaped \""" delimiters remain inside the description block.
+"""
+
+extend schema
+  @link(
+    url: "https://specs.apollo.dev/federation/v2.9"
+    import: [
+      "@key"
+      "@shareable"
+      "@tag"
+      "@override"
+      "@inaccessible"
+      "@requires"
+      "@provides"
+      "@interfaceObject"
+      "@composeDirective"
+    ]
+  )
+  @composeDirective(name: "@rateLimit")
+
+extend type Station
+  @key(fields: "id")
+  @key(fields: "code region")
+  @tag(name: "public") {
+  id: ID! @shareable
+  code: String! @shareable
+  region: RegionCode! @shareable
+  internalRackId: String @inaccessible
+  effectiveAltitudeM: Int! @override(from: "legacy-sites")
+  siteSummary: String! @requires(fields: "code elevationMeters region")
+  primaryInstrument: Instrument @provides(fields: "serialNumber model")
+}
+
+extend type Observation @key(fields: "id") {
+  id: ID! @shareable
+  instrument: Instrument
+  airmassIndex: Float @requires(fields: "seeingArcsec cloudCoverPct")
+}
+
+"""Shared interface object owned by the hardware inventory subgraph."""
+type Instrument @key(fields: "id") @interfaceObject {
+  id: ID!
+  serialNumber: String! @shareable
+  model: String! @shareable
+  firmwareVersion: String
+  calibrationDue: DateTime @tag(name: "ops")
+}
+
+extend type DomeAlert @key(fields: "id", resolvable: false) {
+  id: ID!
+  escalated: Boolean! @tag(name: "internal")
+}
```

</details>
