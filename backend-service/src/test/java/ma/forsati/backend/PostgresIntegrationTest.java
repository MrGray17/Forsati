package ma.forsati.backend;

import static org.junit.jupiter.api.Assertions.*;

import java.net.*;
import java.net.http.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import ma.forsati.contracts.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.*;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@EnabledIfEnvironmentVariable(named = "TEST_DATABASE_URL", matches = ".+")
class PostgresIntegrationTest {
  @DynamicPropertySource
  static void properties(DynamicPropertyRegistry p) {
    p.add("spring.datasource.url", () -> System.getenv("TEST_DATABASE_URL"));
    p.add("spring.datasource.username", () -> "forsati");
    p.add("spring.datasource.password", () -> System.getenv("TEST_DATABASE_PASSWORD"));
    p.add("forsati.internal-key", () -> "test-only-internal-key-32-characters-long");
    p.add("forsati.worker-enabled", () -> false);
    p.add("forsati.refresh-worker-enabled", () -> false);
  }

  @Autowired JdbcTemplate db;
  @Autowired JobRepository jobs;
  @Autowired WorkQueue queue;
  @Autowired AccountService accounts;
  @Autowired CandidateService candidates;
  @Autowired CvService cvs;

  @Value("${local.server.port}")
  int port;

  @Autowired org.springframework.transaction.PlatformTransactionManager refreshTransactions;

  @BeforeEach
  void reset() {
    db.execute("TRUNCATE jobs,accounts,ingestion_runs,quarantine,collection_refresh CASCADE");
    db.update("UPDATE sources SET enabled=false WHERE id IN ('cih','credit-maroc','jawb')");
    db.update(
        "INSERT INTO"
            + " sources(id,name,url,enabled,authorization_status,evidence,verified_on,expires_on)"
            + " VALUES('fixture','SYNTHETIC TEST"
            + " ONLY','https://example.com',true,'AUTHORIZED','Synthetic local integration test"
            + " fixture permission',current_date,current_date+1) ON CONFLICT(id) DO NOTHING");
  }

  private Prediction prediction() {
    return new Prediction(
        "UNVALIDATED",
        null,
        null,
        "none-unvalidated",
        List.of(new Prediction.Skill("Java", "UNSPECIFIED")));
  }

  private void refreshSource(String id) {
    db.update(
        "UPDATE sources SET enabled=true,authorization_status='AUTHORIZED',evidence='SYNTHETIC"
            + " LOCAL REFRESH TEST"
            + " ONLY',verified_on=current_date,expires_on=current_date+1,integration_status='READY'"
            + " WHERE id=?",
        id);
  }

  private CollectionRefreshService refreshWith(SourceCollectionClient client) {
    return new CollectionRefreshService(db, client, refreshTransactions, false);
  }

  @Test
  void manualRefreshRequiresLoginCoalescesConcurrentRequestsAndUsesCooldown() throws Exception {
    assertEquals(200, http("GET", "/api/v1/refresh", null, null, false).statusCode());
    assertTrue(
        Set.of(401, 403).contains(http("POST", "/api/v1/refresh", null, null, false).statusCode()));
    var account =
        accounts.register(
            new AccountService.Credentials("refresh@example.test", "a secure test password"));
    String token = account.get("token").toString();
    assertEquals(409, http("POST", "/api/v1/refresh", null, token, false).statusCode());
    refreshSource("cih");
    refreshSource("credit-maroc");
    db.update("UPDATE sources SET expires_on=current_date-1 WHERE id='credit-maroc'");
    var accepted = http("POST", "/api/v1/refresh", null, token, false);
    assertEquals(202, accepted.statusCode());
    UUID id =
        UUID.fromString(Json.MAPPER.readTree(accepted.body()).path("refresh").path("id").asText());
    var calls = new java.util.concurrent.atomic.AtomicInteger();
    var service =
        refreshWith(
            new SourceCollectionClient("http://unused.invalid", "synthetic-unused-test-key") {
              @Override
              public Map<String, Object> collect(String source) {
                assertFalse(
                    org.springframework.transaction.support.TransactionSynchronizationManager
                        .isActualTransactionActive());
                calls.incrementAndGet();
                return Map.of("valid", 2, "invalid", 0, "outboxPending", 0);
              }
            });
    assertEquals(List.of("cih"), service.get(id).sources());
    var pool = Executors.newFixedThreadPool(8);
    try {
      var tasks =
          java.util.stream.IntStream.range(0, 8)
              .<Callable<CollectionRefreshService.Ticket>>mapToObj(i -> service::request)
              .toList();
      for (var result : pool.invokeAll(tasks)) {
        assertEquals(id, result.get().refresh().id());
        assertFalse(result.get().started());
      }
    } finally {
      pool.shutdownNow();
    }
    assertEquals(
        0, calls.get()); // POST only enqueues; it never calls external sources synchronously.
    service.workOne();
    assertEquals(1, calls.get());
    assertEquals("FINISHED", service.get(id).state());
    assertFalse(service.request().started());
    assertEquals(1, calls.get());
    db.update(
        "UPDATE collection_refresh SET created_at=now()-interval '7"
            + " minutes',finished_at=now()-interval '6 minutes' WHERE id=?",
        id);
    assertTrue(service.request().started());
  }

  @Test
  void refreshContinuesAfterSourceFailureAndNeverPersistsPrivateExceptionText() {
    refreshSource("cih");
    refreshSource("credit-maroc");
    refreshSource("jawb");
    var service =
        refreshWith(
            new SourceCollectionClient("http://unused.invalid", "synthetic-unused-test-key") {
              @Override
              public Map<String, Object> collect(String source) throws Exception {
                if (source.equals("cih"))
                  throw new java.io.IOException("PRIVATE_TEST_SENTINEL_MUST_NOT_BE_LOGGED");
                if (source.equals("jawb"))
                  return Map.of("valid", 1); // Incomplete reports cannot claim success.
                return Map.of("valid", 5, "invalid", 0, "outboxPending", 0);
              }
            });
    var id = service.request().refresh().id();
    service.workOne();
    var view = service.get(id);
    assertEquals("PARTIAL", view.state());
    assertEquals(3, view.results().size());
    assertEquals("FAILED", view.results().getFirst().state());
    assertEquals("FINISHED", view.results().get(1).state());
    assertEquals("FAILED", view.results().getLast().state());
    assertFalse(Json.write(view).contains("PRIVATE_TEST_SENTINEL"));
  }

  @Test
  void refreshRecoveryFencesStaleCompletionAndStopsAfterThreeClaims() {
    refreshSource("cih");
    var service =
        refreshWith(
            new SourceCollectionClient("http://unused.invalid", "synthetic-unused-test-key"));
    UUID id = service.request().refresh().id();
    var first = service.claim().orElseThrow();
    db.update("UPDATE collection_refresh SET lease_until=now()-interval '1 second' WHERE id=?", id);
    service.recoverExpired();
    var second = service.claim().orElseThrow();
    assertNotEquals(first.token(), second.token());
    assertFalse(service.record(first, List.of()));
    assertTrue(service.record(second, List.of()));
    db.update("UPDATE collection_refresh SET lease_until=now()-interval '1 second' WHERE id=?", id);
    service.recoverExpired();
    service.claim().orElseThrow();
    db.update("UPDATE collection_refresh SET lease_until=now()-interval '1 second' WHERE id=?", id);
    service.recoverExpired();
    assertEquals("FAILED", service.get(id).state());
    assertEquals("RECOVERY_EXHAUSTED", service.get(id).failureCode());
    assertTrue(service.claim().isEmpty());
  }

  @Test
  void recoveredRefreshResumesWithoutRepeatingCompletedSources() {
    refreshSource("cih");
    refreshSource("credit-maroc");
    var seen = new ArrayList<String>();
    var service =
        refreshWith(
            new SourceCollectionClient("http://unused.invalid", "synthetic-unused-test-key") {
              @Override
              public Map<String, Object> collect(String source) {
                seen.add(source);
                return Map.of("valid", 1, "invalid", 0, "outboxPending", 0);
              }
            });
    UUID id = service.request().refresh().id();
    var first = service.claim().orElseThrow();
    assertTrue(
        service.record(
            first,
            List.of(
                new CollectionRefreshService.SourceResult(
                    "cih", "FINISHED", 1, 0, 0, null, Instant.now()))));
    db.update("UPDATE collection_refresh SET lease_until=now()-interval '1 second' WHERE id=?", id);
    service.recoverExpired();
    service.execute(service.claim().orElseThrow());
    assertEquals(List.of("credit-maroc"), seen);
    assertEquals("FINISHED", service.get(id).state());
    assertEquals(2, service.get(id).results().size());
  }

  @Test
  void ingestIsIdempotentAndRevisionAware() {
    var a = jobs.ingest(BusinessTest.input("Java"));
    var b = jobs.ingest(BusinessTest.input("Java"));
    assertEquals(a.id(), b.id());
    assertEquals(1, b.revision());
    assertEquals(1, db.queryForObject("SELECT count(*) FROM classification_work", Integer.class));
    var c = jobs.ingest(BusinessTest.input("Java SQL"));
    assertEquals(2, c.revision());
    assertEquals(2, db.queryForObject("SELECT count(*) FROM classification_work", Integer.class));
  }

  @Test
  void disabledSourceCannotWrite() {
    db.update("UPDATE sources SET enabled=false WHERE id='fixture'");
    assertThrows(IllegalArgumentException.class, () -> jobs.ingest(BusinessTest.input("Java")));
    assertEquals(0, db.queryForObject("SELECT count(*) FROM jobs", Integer.class));
    db.update("UPDATE sources SET enabled=true WHERE id='fixture'");
  }

  @Test
  void concurrentDuplicatesProduceOneJob() throws Exception {
    try (var pool = Executors.newFixedThreadPool(6)) {
      List<Callable<UUID>> calls = new ArrayList<>();
      for (int i = 0; i < 12; i++) calls.add(() -> jobs.ingest(BusinessTest.input("Java")).id());
      var results = pool.invokeAll(calls);
      Set<UUID> ids = new HashSet<>();
      for (var result : results) ids.add(result.get());
      assertEquals(1, ids.size());
      assertEquals(1, db.queryForObject("SELECT count(*) FROM classification_work", Integer.class));
    }
  }

  @Test
  void workAndJobRollbackTogether() {
    db.execute(
        "ALTER TABLE classification_work ADD CONSTRAINT forced_test_failure CHECK(revision<0) NOT"
            + " VALID");
    try {
      assertThrows(Exception.class, () -> jobs.ingest(BusinessTest.input("Java")));
      assertEquals(0, db.queryForObject("SELECT count(*) FROM jobs", Integer.class));
    } finally {
      db.execute("ALTER TABLE classification_work DROP CONSTRAINT forced_test_failure");
    }
  }

  @Test
  void leaseIsExclusiveAndExpiredOwnershipIsFenced() {
    jobs.ingest(BusinessTest.input("Java"));
    var first = queue.claim().orElseThrow();
    assertTrue(queue.claim().isEmpty());
    db.update(
        "UPDATE classification_work SET lease_until=now()-interval '1 second' WHERE id=?",
        first.id());
    var second = queue.claim().orElseThrow();
    assertNotEquals(first.token(), second.token());
    assertFalse(queue.complete(first, prediction()));
    assertTrue(queue.complete(second, prediction()));
  }

  @Test
  void newRevisionRejectsStaleResult() {
    var job = jobs.ingest(BusinessTest.input("Java"));
    var lease = queue.claim().orElseThrow();
    jobs.ingest(BusinessTest.input("Java SQL"));
    assertFalse(queue.complete(lease, prediction()));
    assertEquals("PENDING", jobs.get(job.id()).classificationStatus());
  }

  @Test
  void predictionValidationLeavesLeaseRecoverable() {
    jobs.ingest(BusinessTest.input("Java"));
    var lease = queue.claim().orElseThrow();
    assertThrows(
        IllegalArgumentException.class,
        () ->
            queue.complete(
                lease, new Prediction("CLASSIFIED", "Software", Double.NaN, "test", List.of())));
    assertEquals("LEASED", queue.monitor().getFirst().get("state"));
  }

  @Test
  void failuresAreRetriedAndExhaustedThenRecoverable() {
    var job = jobs.ingest(BusinessTest.input("Java"));
    for (int i = 0; i < 5; i++) {
      var lease = queue.claim().orElseThrow();
      queue.fail(lease, "TEST_ML_OUTAGE");
      db.update("UPDATE classification_work SET available_at=now()-interval '1 second'");
    }
    assertEquals("FAILED", jobs.get(job.id()).classificationStatus());
    assertTrue(queue.claim().isEmpty());
    queue.retry(job.id());
    assertTrue(queue.claim().isPresent());
  }

  @Test
  void crashedFinalAttemptIsMarkedFailed() {
    var job = jobs.ingest(BusinessTest.input("Java"));
    db.update(
        "UPDATE classification_work SET state='LEASED',attempts=5,lease_until=now()-interval '1"
            + " second'");
    assertTrue(queue.claim().isEmpty());
    assertEquals("FAILED", jobs.get(job.id()).classificationStatus());
  }

  @Test
  void realHttpMlOutagePreservesJobAndPendingWork() {
    var job = jobs.ingest(BusinessTest.input("Java"));
    new ClassificationWorker(queue, jobs, "http://127.0.0.1:9", "test-secret", true).tick();
    assertEquals("PENDING", jobs.get(job.id()).classificationStatus());
    assertEquals("PENDING", queue.monitor().getFirst().get("state"));
    assertEquals(1, ((Number) queue.monitor().getFirst().get("attempts")).intValue());
  }

  @Test
  void expiredSourceApprovalCannotWrite() {
    db.update("UPDATE sources SET expires_on=current_date-1 WHERE id='fixture'");
    try {
      assertThrows(IllegalArgumentException.class, () -> jobs.ingest(BusinessTest.input("Java")));
    } finally {
      db.update("UPDATE sources SET expires_on=current_date+1 WHERE id='fixture'");
    }
  }

  @Test
  void alertCannotReadOrDeleteAnotherUsersRule() {
    UUID a = register("a@example.test"), b = register("b@example.test");
    candidates.addAlert(a, "Java", null);
    UUID id = (UUID) candidates.alerts(a).getFirst().get("id");
    assertThrows(NoSuchElementException.class, () -> candidates.alertMatches(b, id));
    candidates.removeAlert(b, id);
    assertEquals(1, candidates.alerts(a).size());
    candidates.removeAlert(a, id);
    assertTrue(candidates.alerts(a).isEmpty());
  }

  @Test
  void searchPerformanceOnExplicitSyntheticLoadFixture() throws Exception {
    String facts =
        Json.write(JobNormalizer.normalize(BusinessTest.input("SYNTHETIC LOAD FIXTURE ONLY")));
    db.update(
        "INSERT INTO jobs(id,source_id,source_record_id,title,company,city,facts,content_hash)"
            + " SELECT md5(g::text)::uuid,'fixture','load-'||g,'Synthetic Java engineer"
            + " '||g,'Synthetic load company','Casablanca',?::jsonb ||"
            + " jsonb_build_object('sourceRecordId','load-'||g,'title','Synthetic Java engineer"
            + " '||g),repeat('a',64) FROM generate_series(1,10000) g",
        facts);
    db.execute("ANALYZE jobs");
    for (int i = 0; i < 5; i++) jobs.search("Java", "Casablanca", "", 0, 20);
    var ms = new ArrayList<Double>();
    for (int i = 0; i < 30; i++) {
      long start = System.nanoTime();
      assertEquals(10000, jobs.search("Java", "Casablanca", "", i % 10, 20).total());
      ms.add((System.nanoTime() - start) / 1_000_000.0);
    }
    Collections.sort(ms);
    Map<String, Object> report = new LinkedHashMap<>();
    report.put("fixture", "SYNTHETIC_LOAD_ONLY_NOT_COLLECTED_DATA");
    report.put("records", 10000);
    report.put("warmupQueries", 5);
    report.put("measuredQueries", 30);
    report.put("searchMedianMs", ms.get(15));
    report.put("searchP95Ms", ms.get(28));
    report.put("searchMaxMs", ms.getLast());
    report.put("java", System.getProperty("java.version"));
    report.put("os", System.getProperty("os.name"));
    report.put("logicalProcessors", Runtime.getRuntime().availableProcessors());
    report.put("postgres", db.queryForObject("SELECT version()", String.class));
    java.nio.file.Path path = java.nio.file.Path.of("../docs/evidence/search-performance.json");
    java.nio.file.Files.createDirectories(path.getParent());
    java.nio.file.Files.writeString(path, Json.write(report));
    assertTrue(ms.getLast() < 2000, "Search exceeded the two-second target");
  }

  @Test
  void parameterizedSearchDoesNotInterpretSql() {
    jobs.ingest(BusinessTest.input("Java"));
    assertEquals(0, jobs.search("' OR 1=1 --", "", "", 0, 20).total());
    assertEquals(1, jobs.search("Java", "Casablanca", "", 0, 20).total());
    assertEquals(0, jobs.search("Java", "Rabat", "", 0, 20).total());
    assertThrows(IllegalArgumentException.class, () -> jobs.search("", "", "", 0, 101));
  }

  private UUID register(String email) {
    return (UUID)
        accounts
            .register(new AccountService.Credentials(email, "a secure test password"))
            .get("id");
  }

  @Test
  void profileOptimisticVersionAndUserIsolation() {
    UUID a = register("a@example.test"), b = register("b@example.test");
    var profile =
        new ProfileData(List.of("Java"), List.of(), List.of(), List.of(), null, null, null, null);
    assertEquals(1, candidates.save(a, 0, profile).version());
    assertThrows(
        org.springframework.dao.OptimisticLockingFailureException.class,
        () -> candidates.save(a, 0, profile));
    assertTrue(candidates.profile(b).data().skills().isEmpty());
  }

  @Test
  void deletionCascadesPersonalDataAndTokens() {
    UUID id = register("a@example.test");
    var job = jobs.ingest(BusinessTest.input("Java"));
    candidates.favorite(id, job.id(), true);
    candidates.addAlert(id, "Java", null);
    accounts.delete(id);
    for (String table : List.of("sessions", "profiles", "favorites", "alerts"))
      assertEquals(0, db.queryForObject("SELECT count(*) FROM " + table, Integer.class));
    assertEquals(1, db.queryForObject("SELECT count(*) FROM jobs", Integer.class));
  }

  @Test
  void favoriteOwnershipIsEnforced() {
    UUID a = register("a@example.test"), b = register("b@example.test");
    var job = jobs.ingest(BusinessTest.input("Java"));
    candidates.favorite(a, job.id(), true);
    candidates.favorite(a, job.id(), true);
    assertEquals(1, candidates.favorites(a).size());
    assertEquals(0, candidates.favorites(b).size());
    candidates.favorite(b, job.id(), false);
    assertEquals(1, candidates.favorites(a).size());
  }

  @Test
  void cvRequiresConsentAndActualPdf() {
    var fake =
        new org.springframework.mock.web.MockMultipartFile(
            "file", "cv.pdf", "application/pdf", "not a PDF".getBytes());
    assertThrows(IllegalArgumentException.class, () -> cvs.review(fake, false));
    assertThrows(IllegalArgumentException.class, () -> cvs.review(fake, true));
  }

  @Test
  void scannedPdfReturnsManualInputWithoutSavingProfile() throws Exception {
    try (var doc = new org.apache.pdfbox.pdmodel.PDDocument();
        var out = new java.io.ByteArrayOutputStream()) {
      doc.addPage(new org.apache.pdfbox.pdmodel.PDPage());
      doc.save(out);
      var file =
          new org.springframework.mock.web.MockMultipartFile(
              "file", "cv.pdf", "application/pdf", out.toByteArray());
      assertEquals(true, cvs.review(file, true).get("requiresManualInput"));
    }
  }

  @Test
  void validPdfProducesReviewProposalWithoutUpdatingProfile() throws Exception {
    UUID user = register("cv@example.test");
    var server =
        com.sun.net.httpserver.HttpServer.create(new java.net.InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext(
        "/internal/v1/skills",
        exchange -> {
          assertEquals("cv-test-key", exchange.getRequestHeaders().getFirst("X-Internal-Key"));
          String request =
              new String(
                  exchange.getRequestBody().readAllBytes(),
                  java.nio.charset.StandardCharsets.UTF_8);
          assertTrue(request.contains("Java SQL"));
          byte[] response =
              "{\"skills\":[{\"name\":\"Java\",\"requirement\":\"UNSPECIFIED\"}]}".getBytes();
          exchange.sendResponseHeaders(200, response.length);
          exchange.getResponseBody().write(response);
          exchange.close();
        });
    server.start();
    try (var pdf = new org.apache.pdfbox.pdmodel.PDDocument();
        var bytes = new java.io.ByteArrayOutputStream()) {
      var page = new org.apache.pdfbox.pdmodel.PDPage();
      pdf.addPage(page);
      try (var content = new org.apache.pdfbox.pdmodel.PDPageContentStream(pdf, page)) {
        content.beginText();
        content.setFont(
            new org.apache.pdfbox.pdmodel.font.PDType1Font(
                org.apache.pdfbox.pdmodel.font.Standard14Fonts.FontName.HELVETICA),
            12);
        content.newLineAtOffset(50, 700);
        content.showText("Synthetic CV fixture: Java SQL");
        content.endText();
      }
      pdf.save(bytes);
      var service =
          new CvService("http://127.0.0.1:" + server.getAddress().getPort(), "cv-test-key");
      var result =
          service.review(
              new org.springframework.mock.web.MockMultipartFile(
                  "file", "fixture.pdf", "application/pdf", bytes.toByteArray()),
              true);
      assertEquals(false, result.get("requiresManualInput"));
      assertEquals(1, ((List<?>) result.get("skills")).size());
      assertEquals(0, candidates.profile(user).version());
      assertTrue(candidates.profile(user).data().skills().isEmpty());
    } finally {
      server.stop(0);
    }
  }

  private HttpResponse<String> http(
      String method, String path, Object body, String token, boolean internal) throws Exception {
    var request =
        HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
            .header("Content-Type", "application/json");
    if (token != null) request.header("Authorization", "Bearer " + token);
    if (internal) request.header("X-Internal-Key", "test-only-internal-key-32-characters-long");
    return HttpClient.newHttpClient()
        .send(
            request
                .method(
                    method,
                    body == null
                        ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(Json.write(body)))
                .build(),
            HttpResponse.BodyHandlers.ofString());
  }

  @Test
  void discoveryFiltersMatchExtractedSkillsDomainAndContractWithoutChangingLegacySearch() {
    var job = jobs.ingest(BusinessTest.input("Synthetic filter fixture"));
    var lease = queue.claim().orElseThrow();
    queue.complete(
        lease,
        new Prediction(
            "CLASSIFIED",
            "Software Engineering",
            .8,
            "synthetic-test-model",
            List.of(new Prediction.Skill("Docker", "REQUIRED"))));
    db.update("UPDATE jobs SET contract_type='CDI' WHERE id=?", job.id());
    assertEquals(1, jobs.search("Docker", "", "", "Software Engineering", "cdi", 0, 20).total());
    assertEquals(0, jobs.search("Docker", "", "", "Finance and Accounting", "cdi", 0, 20).total());
    assertEquals(0, jobs.search("Docker", "", "", "Software Engineering", "CDD", 0, 20).total());
    assertEquals(1, jobs.search("Java", "Casablanca", "", 0, 20).total());
    assertEquals(0, jobs.search("Docker' OR 1=1 --", "", "", "", "", 0, 20).total());
    UUID user = register("skill-alert@example.test");
    candidates.addAlert(user, "Docker", null);
    db.update("UPDATE alerts SET last_read_at=now()-interval '1 day' WHERE user_id=?", user);
    var alert = candidates.alerts(user).getFirst();
    assertEquals(1, ((Number) alert.get("unread")).intValue());
    assertEquals(job.id(), candidates.alertMatches(user, (UUID) alert.get("id")).getFirst().id());
  }

  @Test
  void alertUnreadCountUsesSameCompanyAndSearchSemanticsAsMatches() {
    UUID user = register("alerts@example.test");
    candidates.addAlert(user, "Test company", null);
    var job = jobs.ingest(BusinessTest.input("Java"));
    var alert = candidates.alerts(user).getFirst();
    assertEquals(1, ((Number) alert.get("unread")).intValue());
    assertEquals(job.id(), candidates.alertMatches(user, (UUID) alert.get("id")).getFirst().id());
  }

  @Test
  void administrativePolicyAndRunContractsAndQuarantine() throws Exception {
    var session =
        accounts.register(
            new AccountService.Credentials("admin@example.test", "a secure test password"));
    String token = session.get("token").toString();
    db.update("UPDATE accounts SET role='ADMIN' WHERE id=?", session.get("id"));
    assertEquals(200, http("GET", "/api/v1/admin/quality", null, token, false).statusCode());
    assertEquals(200, http("GET", "/api/v1/admin/work", null, token, false).statusCode());
    assertEquals(200, http("GET", "/api/v1/admin/runs", null, token, false).statusCode());
    assertEquals(200, http("GET", "/internal/v1/sources/fixture", null, null, true).statusCode());
    assertEquals(
        400,
        http("PUT", "/api/v1/admin/sources/fixture", Map.of("enabled", true), token, false)
            .statusCode());
    assertEquals(
        200,
        http(
                "PUT",
                "/api/v1/admin/sources/fixture",
                Map.of(
                    "enabled",
                    true,
                    "evidence",
                    "SYNTHETIC TEST permission record only",
                    "verifiedOn",
                    LocalDate.now().toString(),
                    "expiresOn",
                    LocalDate.now().plusDays(1).toString(),
                    "collectionAllowed",
                    true,
                    "storageAllowed",
                    true,
                    "intendedUseAllowed",
                    true),
                token,
                false)
            .statusCode());
    assertEquals(
        400,
        http("POST", "/api/v1/admin/sources/fixture/collect", null, token, false).statusCode());
    var policyResponse = http("GET", "/internal/v1/sources/fixture", null, null, true);
    var policy = Json.MAPPER.readTree(policyResponse.body());
    assertEquals(LocalDate.now().toString(), policy.path("verified_on").asText());
    assertEquals(LocalDate.now().plusDays(1).toString(), policy.path("expires_on").asText());
    UUID run = UUID.randomUUID();
    assertEquals(
        200,
        http(
                "POST",
                "/internal/v1/runs",
                Map.of(
                    "id",
                    run.toString(),
                    "sourceId",
                    "fixture",
                    "status",
                    "FINISHED",
                    "report",
                    Map.of("synthetic", true)),
                null,
                true)
            .statusCode());
    assertEquals(1, db.queryForObject("SELECT count(*) FROM ingestion_runs", Integer.class));
    assertEquals(400, http("POST", "/internal/v1/jobs", Map.of(), null, true).statusCode());
    assertEquals(1, db.queryForObject("SELECT count(*) FROM quarantine", Integer.class));
    assertEquals(200, http("GET", "/openapi.json", null, null, false).statusCode());
  }

  @Test
  void candidateHttpLifecycleUsesOwnedResourcesAndVersionConflicts() throws Exception {
    var session =
        accounts.register(
            new AccountService.Credentials("candidate@example.test", "a secure test password"));
    String token = session.get("token").toString();
    var job = jobs.ingest(BusinessTest.input("Java"));
    assertEquals(200, http("GET", "/api/v1/jobs/" + job.id(), null, null, false).statusCode());
    assertEquals(200, http("GET", "/api/v1/analytics", null, null, false).statusCode());
    assertEquals(200, http("GET", "/api/v1/sources", null, null, false).statusCode());
    assertEquals(
        200, http("PUT", "/api/v1/me/favorites/" + job.id(), null, token, false).statusCode());
    assertTrue(
        http("GET", "/api/v1/me/favorites", null, token, false)
            .body()
            .contains(job.id().toString()));
    assertEquals(200, http("GET", "/api/v1/me/recommendations", null, token, false).statusCode());
    assertEquals(200, http("GET", "/api/v1/me/skill-gaps", null, token, false).statusCode());
    assertEquals(
        200, http("DELETE", "/api/v1/me/favorites/" + job.id(), null, token, false).statusCode());
    Map<String, Object> update =
        Map.of("version", 0, "data", Map.of("skills", List.of("Java")), "confirmed", true);
    assertEquals(200, http("PUT", "/api/v1/me/profile", update, token, false).statusCode());
    assertEquals(409, http("PUT", "/api/v1/me/profile", update, token, false).statusCode());
    assertEquals(200, http("DELETE", "/api/v1/me", null, token, false).statusCode());
    assertEquals(401, http("GET", "/api/v1/me/profile", null, token, false).statusCode());
  }

  @Test
  void actualHttpSecurityBoundariesAndContracts() throws Exception {
    var client = HttpClient.newHttpClient();
    String base = "http://localhost:" + port;
    assertEquals(
        200,
        client
            .send(
                HttpRequest.newBuilder(URI.create(base + "/api/v1/jobs")).GET().build(),
                HttpResponse.BodyHandlers.ofString())
            .statusCode());
    assertEquals(
        401,
        client
            .send(
                HttpRequest.newBuilder(URI.create(base + "/api/v1/me/profile")).GET().build(),
                HttpResponse.BodyHandlers.ofString())
            .statusCode());
    assertEquals(
        401,
        client
            .send(
                HttpRequest.newBuilder(URI.create(base + "/internal/v1/jobs"))
                    .POST(HttpRequest.BodyPublishers.ofString("{}"))
                    .header("Content-Type", "application/json")
                    .build(),
                HttpResponse.BodyHandlers.ofString())
            .statusCode());
    var user =
        accounts.register(
            new AccountService.Credentials("http@example.test", "a secure test password"));
    assertEquals(
        403,
        client
            .send(
                HttpRequest.newBuilder(URI.create(base + "/api/v1/admin/work"))
                    .header("Authorization", "Bearer " + user.get("token"))
                    .GET()
                    .build(),
                HttpResponse.BodyHandlers.ofString())
            .statusCode());
    assertEquals(
        200,
        client
            .send(
                HttpRequest.newBuilder(URI.create(base + "/api/v1/me/profile"))
                    .header("Authorization", "Bearer " + user.get("token"))
                    .GET()
                    .build(),
                HttpResponse.BodyHandlers.ofString())
            .statusCode());
  }
}
