# Firebase readiness

Status: LOCAL_ONLY. Working live Firebase functions: zero. The repository contains no google-services.json, Firebase SDK/Auth/Firestore setup, verified EN.MATH project ID, deployed security rules or connected Firebase tool. No other company's project was used and no new cloud project was created.

The optional integration seam defines verified Auth UID/project/session identity, an explicit local-owner binding, typed document versions, immutable learning events, conflict detection, retry outcomes and an outbox interface. The document has no writable Gems balance. Local fake tests cover absent configuration, wrong project/UID, local account switch, logout during a request, offline retry, duplicate commands and changed-payload conflicts.

These are contract tests, not Firebase network/security-rule tests. No production Firebase adapter, durable production outbox, remote profile-link flow or rules deployment was claimed. All current accounts remain local. The UI exposes no cloud login or Connected badge.

Activation needs an explicitly authorized independent EN.MATH project matching com.ahmadmol.enmath, approved Auth providers, UID-owned schema, verified deployment rules, account-link consent/reconciliation, a durable isolated queue and staging tests for two accounts/offline/reconnect/conflicts/logout. Gems would require trusted reward-event verification; the local ledger must not become a client-writable cloud balance.

Official references consulted: https://firebase.google.com/docs/firestore/security/rules-conditions and https://firebase.google.com/docs/firestore/manage-data/enable-offline . No untested production rules were published.
