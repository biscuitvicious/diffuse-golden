### Diff Summary

**4 files changed**: **-4** deletions, **+202** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `data/graphql/Makefile` | `139B` | -1 | +1 |
| `data/graphql/README.md` | `0.7kB +38B` | -1 | +1 |
| `data/graphql/operations.gql` | `3.3kB +2.3kB` | -1 | +104 |
| `data/graphql/schema.graphql` | `4.8kB +2.2kB` | -1 | +96 |

<details open>
<summary><b>data/graphql/Makefile</b> <code>(139B: -1 +1)</code></summary>

```diff
@@ -1,5 +1,5 @@
-STAGE = 1
+STAGE = 2
 PYTHON ?= python3
 
 .PHONY: verify clean
 
```

</details>

<details open>
<summary><b>data/graphql/README.md</b> <code>(0.7kB +38B: -1 +1)</code></summary>

```diff
@@ -9,5 +9,5 @@
 - `Makefile` — Verification (`make verify`).
 
 ## Current stage
 
-Stage 1 — core observatory SDL schema, multi-interface types, custom scalars, enums, context-sensitive field names, and baseline query/mutation operations.
+Stage 2 — union telemetry streams, `Calibrated` interface, repeatable `@rateLimit`/`@auth` directives, `@oneOf` lookup input, `@defer`/`@stream`, inline fragments, and `Subscription` root type.
```

</details>

<details open>
<summary><b>data/graphql/operations.gql</b> <code>(3.3kB +2.3kB: -1 +104)</code></summary>

```diff
@@ -1,5 +1,5 @@
-# Stage 1 operations for the Observatory Federation Graph.
+# Stage 2 operations: unions, inline fragments, @defer/@stream, and subscriptions.
 
 fragment StationCore on Station {
   id
   code

@@ -14,33 +14,71 @@
   $region: RegionCode!
   $limit: Int = 25
   $after: String
   $maxSeeing: Float = 1.5
+  $enableDefer: Boolean = true
+  $withNotes: Boolean = false
+  $skipLegacy: Boolean = true
 ) {
+  lookup: findStation(by: { code: "sutherland-01" }) {
+    ...StationCore
+    legacyAlias @skip(if: $skipLegacy)
+  }
   primaryStations: stations(region: $region, activeOnly: true) {
     ...StationCore
     coordinates
-    observations(
-      first: $limit
-      after: $after
-      filter: { skyCondition: CLEAR, maxSeeingArcsec: $maxSeeing }
-      direction: DESC
-    ) {
-      totalCount
-      pageInfo {
-        hasNextPage
-        endCursor
-      }
-      edges {
-        cursor
-        node {
-          id
-          observedAt
-          seeingArcsec
-          cloudCoverPct
-          skyCondition
-          notes
+    ... @defer(label: "spectralBands", if: $enableDefer) {
+      observations(
+        first: $limit
+        after: $after
+        filter: { skyCondition: CLEAR, maxSeeingArcsec: $maxSeeing }
+        direction: DESC
+      ) {
+        totalCount
+        pageInfo {
+          hasNextPage
+          endCursor
         }
+        edges {
+          cursor
+          node {
+            id
+            observedAt
+            seeingArcsec
+            cloudCoverPct
+            skyCondition
+            calibrationVersion
+            zeroPointOffset
+            notes @include(if: $withNotes)
+          }
+        }
+      }
+    }
+    events: recentEvents(limit: 10, on: true) @stream(initialCount: 3, label: "recentAlerts") {
+      ... on OpticalReading {
+        id
+        seeingArcsec
+        exposureMs
+        bandpassNm
+        zeroPointOffset
+      }
+      ... on RadioBurst {
+        id
+        frequencyMhz
+        fluxDensityJy
+        snr
+      }
+      ... on CalibrationDrift {
+        id
+        axis
+        arcsecDrift
+        severity
+      }
+      ... on DomeAlert {
+        id
+        code
+        message
+        acknowledged
       }
     }
   }
 }

@@ -55,4 +93,69 @@
       ...StationCore
     }
   }
 }
+
+mutation RecordCalibrationSnapshot {
+  snapshot: recordObservation(
+    input: {
+      stationId: "st-sutherland-01"
+      observedAt: "2027-01-02T03:14:15Z"
+      seeingArcsec: 0.82
+      cloudCoverPct: 0.0
+      skyCondition: CLEAR
+      notes: """
+      Automated zenith check at latitude -32.3801 with drift tolerance 1.25e-3.
+      # Keep raw azimuth marker in note text; do not parse as comment.
+      """
+    }
+  ) {
+    id
+    seeingArcsec
+    zeroPointOffset
+    notes
+  }
+}
+
+subscription LiveTelemetry($region: RegionCode!, $includeAlerts: Boolean = true) {
+  liveTelemetry(region: $region, includeAlerts: $includeAlerts) {
+    __typename
+    ... on OpticalReading {
+      id
+      observedAt
+      seeingArcsec
+      calibrationVersion
+    }
+    ... on RadioBurst {
+      id
+      frequencyMhz
+      snr
+    }
+    ... on CalibrationDrift {
+      id
+      axis
+      arcsecDrift
+    }
+    ... on DomeAlert {
+      id
+      code
+      acknowledged
+    }
+  }
+}
+
+# Literal smoke query exercising signed/scientific numbers, booleans, and null.
+query CalibrationProbe {
+  probe: findStation(by: { coordinates: [-32.3801, 20.8106] }) {
+    id
+    active
+    legacyAlias
+  }
+  driftEvents: recentEvents(stationId: "st-01", limit: 5, on: false) {
+    ... on CalibrationDrift {
+      arcsecDrift
+    }
+  }
+  allStations: stations(region: null, activeOnly: true) {
+    id
+  }
+}
```

</details>

<details open>
<summary><b>data/graphql/schema.graphql</b> <code>(4.8kB +2.2kB: -1 +96)</code></summary>

```diff
@@ -23,8 +23,27 @@
   createdAt: DateTime!
   updatedAt: DateTime!
 }
 
+"""Entity carrying instrument calibration metadata."""
+interface Calibrated {
+  calibrationVersion: String!
+  zeroPointOffset: Float!
+}
+
+"""Custom rate-limit directive repeatable on objects and fields."""
+directive @rateLimit(
+  maxCalls: Int!
+  windowSeconds: Int! = 60
+  scope: String = "station"
+) repeatable on FIELD_DEFINITION | OBJECT
+
+"""Role-based access guard for sensitive observatory fields."""
+directive @auth(
+  requires: String! = "OBSERVER"
+  allowAnonymous: Boolean = false
+) on FIELD_DEFINITION | INTERFACE | OBJECT
+
 enum RegionCode {
   NORTH
   SOUTH
   EQUATORIAL

@@ -77,21 +96,76 @@
     direction: SortDirection = DESC
   ): ObservationConnection!
 }
 
-type Observation implements Node & Timestamped {
+type Observation implements Node & Timestamped & Calibrated {
   id: ID!
   station: Station!
   observedAt: DateTime!
   seeingArcsec: Float!
   cloudCoverPct: Float!
   skyCondition: SkyCondition!
+  calibrationVersion: String!
+  zeroPointOffset: Float!
   metadata: JsonObject
   notes: String
   createdAt: DateTime!
   updatedAt: DateTime!
 }
 
+type OpticalReading implements Node & Timestamped & Calibrated {
+  id: ID!
+  station: Station!
+  observedAt: DateTime!
+  seeingArcsec: Float!
+  exposureMs: Int!
+  bandpassNm: Float!
+  calibrationVersion: String!
+  zeroPointOffset: Float!
+  createdAt: DateTime!
+  updatedAt: DateTime!
+}
+
+type RadioBurst implements Node & Timestamped {
+  id: ID!
+  station: Station!
+  observedAt: DateTime!
+  frequencyMhz: Float!
+  fluxDensityJy: Float!
+  snr: Float!
+  createdAt: DateTime!
+  updatedAt: DateTime!
+}
+
+type CalibrationDrift implements Node & Timestamped {
+  id: ID!
+  station: Station!
+  observedAt: DateTime!
+  axis: String!
+  arcsecDrift: Float!
+  severity: String!
+  createdAt: DateTime!
+  updatedAt: DateTime!
+}
+
+type DomeAlert implements Node & Timestamped {
+  id: ID!
+  station: Station!
+  observedAt: DateTime!
+  code: String!
+  message: String!
+  acknowledged: Boolean!
+  createdAt: DateTime!
+  updatedAt: DateTime!
+}
+
+"""Polymorphic live telemetry event emitted across all stations."""
+union TelemetryEvent =
+  | OpticalReading
+  | RadioBurst
+  | CalibrationDrift
+  | DomeAlert
+
 type ObservationEdge {
   cursor: String!
   node: Observation!
 }

@@ -117,18 +191,39 @@
   skyCondition: SkyCondition = CLEAR
   notes: String
 }
 
+"""Mutually exclusive lookup key for locating a single station."""
+input StationLookupInput @oneOf {
+  id: ID
+  code: String
+  coordinates: Coordinates
+}
+
 type Query {
   node(id: ID!): Node
   stations(region: RegionCode, activeOnly: Boolean = true): [Station!]!
   station(code: String!): Station
 }
 
+extend type Query @rateLimit(maxCalls: 120, windowSeconds: 60) {
+  findStation(by: StationLookupInput!): Station
+  recentEvents(
+    stationId: ID!
+    limit: Int = 20
+    on: Boolean = true
+  ): [TelemetryEvent!]! @auth(requires: "OPERATOR")
+}
+
 type Mutation {
   recordObservation(input: RecordObservationInput!): Observation!
 }
 
+type Subscription {
+  liveTelemetry(region: RegionCode!, includeAlerts: Boolean = true): TelemetryEvent!
+}
+
 schema {
   query: Query
   mutation: Mutation
+  subscription: Subscription
 }
```

</details>
