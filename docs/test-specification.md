# Test specification and execution evidence

Commands and exact outcomes are recorded in evidence/engineering-metrics.json and test-execution.md. Standard tests are deterministic and do not scrape live sources. PostgreSQL tests require an explicit isolated TEST_DATABASE_URL; absence is recorded as skipped. No disabled assertion is used to obtain a passing result.

| Requirement | Test case(s) | Expected behavior |
| --- | --- | --- |
| BF01 collect/normalize | ScraperTest.cihUsesObservedStructureWithSyntheticContent, jsonExcludesOtherCountriesAndPreservesUnknowns | Real inspected schema parsed; non-MA records excluded; unknowns remain null |
| BF01 authorization | authorizationFailsClosed, expiredAuthorizationIsRejected, blocksSsrfBeforeNetwork | Disabled/expired approval rejected before collection; private/non-HTTPS/non-allowlisted destinations rejected |
| BF01 dates/retry | unknownContractNeverBecomesFact, retryAfterSupportsBothFormsAndBounds | Invalid/unknown dates/contracts not invented; Retry-After respected within configured bounds |
| BF01 idempotence | ingestIsIdempotentAndRevisionAware, concurrentDuplicatesProduceOneJob | Twelve concurrent identical submissions create one identity and one current work item; changed content increments revision |
| BF01 atomicity | workAndJobRollbackTogether | Forced enqueue failure leaves no job persisted |
| BF02 recovery | leaseIsExclusiveAndExpiredOwnershipIsFenced, newRevisionRejectsStaleResult | Only current live owner may complete; old revision cannot modify current job |
| BF02 outage/exhaustion | realHttpMlOutagePreservesJobAndPendingWork, failuresAreRetriedAndExhaustedThenRecoverable, crashedFinalAttemptIsMarkedFailed | Real HTTP failure retains job; bounded retry; exhausted/crashed lease fails; controlled recovery |
| BF02 NLP | NlpTest Unicode, punctuation, substring, context and dictionary cases | Java differs from JavaScript; C differs from C++; .NET and multiword/non-technical skills recognized |
| BF02 Weka | trainsSerializesAndLoadsActualWekaModel, fullTrainingWorkflowUsesDisjointPartitions | Four real Weka algorithms train/load; split IDs disjoint; report/artifact creation succeeds on explicit synthetic mechanics fixture |
| BF02 labels | rejectsWeakLabels, rejectsInsufficientGroups, detectsConflictingDuplicates | Unsupported label origins, insufficient groups and conflicting duplicate classes rejected |
| BF03 search | parameterizedSearchDoesNotInterpretSql | SQL syntax treated as input; city/search filters and pagination bounds work |
| BF04 auth/ownership | actualHttpSecurityBoundariesAndContracts, profileOptimisticVersionAndUserIsolation | Public search works; unauthenticated/private and candidate/admin access denied; profile changes isolated and version fenced |
| BF05 CV | cvRequiresConsentAndActualPdf, scannedPdfReturnsManualInputWithoutSavingProfile | Signature/consent checked; image-only PDF prompts manual entry; no implicit profile save |
| BF06 score | unknownAttributesAreNotScored, explainsOverlapAndMissingSkills | Unknowns excluded; compatibility formula and reasons agree with actual skills/preferences |
| BF08/BF12 private state | favoriteOwnershipIsEnforced, alertCannotReadOrDeleteAnotherUsersRule | Favorites idempotent and isolated; another user cannot access/delete an alert |
| BNF03 deletion | deletionCascadesPersonalDataAndTokens | Account, profile, sessions, alerts and favorites deleted; public job retained |
| BNF01 performance | searchPerformanceOnExplicitSyntheticLoadFixture | All 30 warmed searches on 10,000 explicitly synthetic isolated rows under 2 seconds; actual latency/environment written |
| BNF05 browser | frontend/e2e/public.spec.ts | Navigation/filter query, no horizontal overflow, zero-data charts, theme, retry and desktop/mobile screenshots |
| BF04/BF08 browser + real API | frontend/e2e/candidate.spec.ts with E2E_REAL_BACKEND=1 | Actual registration, profile save/reload, alert create/delete, logout/login and account deletion on desktop/mobile |

Unverified test areas include: authorized live collection, real manually annotated extraction/classification quality, a representative deployed model performance test, full malicious-PDF resource isolation, comprehensive accessibility audit with five students, desktop authenticated graphical interaction, cross-process worker stress, all Compose failure/recovery permutations, load under concurrent users, and public deployment security. These are not silently marked passed.
