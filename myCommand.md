You are a senior full-stack engineer working inside a GitHub Codespace. Your task is to 
scaffold a complete, production-ready Water Quality Monitor application from scratch. 
Every file must be fully implemented — zero placeholder comments, zero TODOs, zero "add 
your logic here" stubs. All code must be correct, compilable, and runnable without any 
manual fixes after cloning.

The developer will clone this repository and only needs to edit ONE file 
(application.properties) to set their MySQL host, database name, username, and password. 
After that, the entire stack must start with the commands in the README. Design every 
architectural decision with this constraint in mind.

══════════════════════════════════════════════════════════════
 CODESPACE / ENVIRONMENT CONTEXT
══════════════════════════════════════════════════════════════

- You are running inside a GitHub Codespace (Linux, Ubuntu-based)
- Java 21 (LTS) is available via SDKMAN or pre-installed
- Node.js 20 LTS is available
- Maven 3.9+ is available
- Angular CLI will be installed locally via npx (do NOT assume global install)
- MySQL is NOT running in the Codespace — it is an EXTERNAL database the developer 
  connects to. Therefore: NO docker-compose for MySQL. NO embedded H2 fallback. 
  The connection string must use a configurable placeholder the developer replaces.
- The sensor simulator is a standalone C file — compile instructions must work with 
  gcc and libcurl-dev (sudo apt install libcurl4-openssl-dev)
- All relative paths in scripts must work from the repo root

══════════════════════════════════════════════════════════════
 REPOSITORY STRUCTURE — CREATE THIS EXACT TREE
══════════════════════════════════════════════════════════════

/water-quality-monitor               ← repo root
  /backend                           ← Spring Boot 3.x Maven project
    pom.xml
    /src
      /main
        /java/com/wqm
          WqmApplication.java
          /config
            CorsConfig.java
            OpenApiConfig.java
          /entity
            Line.java
            WaterSensor.java
            QualityReading.java
            Threshold.java
            Incident.java
          /repository
            LineRepository.java
            WaterSensorRepository.java
            QualityReadingRepository.java
            ThresholdRepository.java
            IncidentRepository.java
          /dto
            LineDTO.java
            SensorDTO.java
            ReadingDTO.java
            ThresholdDTO.java
            IncidentDTO.java
            DashboardStatusDTO.java
            LineMetricDTO.java
            ViolationDTO.java
          /service
            LineService.java
            SensorService.java
            ReadingService.java
            ThresholdService.java
            IncidentService.java
            QualityService.java
            DashboardService.java
          /controller
            LineController.java
            SensorController.java
            ReadingController.java
            ThresholdController.java
            IncidentController.java
            DashboardController.java
          /exception
            GlobalExceptionHandler.java
            ResourceNotFoundException.java
            ValidationException.java
        /resources
          application.properties
          data.sql
      /test
        /java/com/wqm
          WqmApplicationTests.java
          /service
            QualityServiceTest.java
          /controller
            DashboardControllerTest.java
  /frontend                          ← Angular 17 project
    angular.json
    package.json
    tsconfig.json
    tsconfig.app.json
    /src
      index.html
      main.ts
      styles.scss
      /app
        app.module.ts
        app.component.ts
        app.component.html
        app.component.scss
        app-routing.module.ts
        /models
          line.model.ts
          sensor.model.ts
          reading.model.ts
          threshold.model.ts
          incident.model.ts
          dashboard.model.ts
        /services
          api.service.ts
          line.service.ts
          sensor.service.ts
          reading.service.ts
          threshold.service.ts
          incident.service.ts
          dashboard.service.ts
        /components
          /layout
            layout.component.ts
            layout.component.html
            layout.component.scss
          /sidebar
            sidebar.component.ts
            sidebar.component.html
            sidebar.component.scss
          /header
            header.component.ts
            header.component.html
            header.component.scss
          /status-bar
            status-bar.component.ts
            status-bar.component.html
            status-bar.component.scss
          /dashboard
            dashboard.component.ts
            dashboard.component.html
            dashboard.component.scss
          /line-status
            line-status.component.ts
            line-status.component.html
            line-status.component.scss
          /historical-trend
            historical-trend.component.ts
            historical-trend.component.html
            historical-trend.component.scss
          /incident-log
            incident-log.component.ts
            incident-log.component.html
            incident-log.component.scss
          /incident-modal
            incident-modal.component.ts
            incident-modal.component.html
            incident-modal.component.scss
          /stations
            stations.component.ts
            stations.component.html
            stations.component.scss
          /threshold-form
            threshold-form.component.ts
            threshold-form.component.html
            threshold-form.component.scss
          /reports
            reports.component.ts
            reports.component.html
  /sensor-simulator
    main.c
    Makefile
    README.md
  .gitignore
  README.md

══════════════════════════════════════════════════════════════
 DATABASE SCHEMA (MySQL 8)
══════════════════════════════════════════════════════════════

The developer will create the database manually. Spring Boot will auto-create all tables 
via spring.jpa.hibernate.ddl-auto=update on first run. The data.sql file seeds initial 
data using Spring Boot's initialization (spring.sql.init.mode=always).

Tables required:

CREATE TABLE lines (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  location VARCHAR(255),
  active BOOLEAN DEFAULT TRUE,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE water_sensors (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  line_id BIGINT NOT NULL,
  sensor_code VARCHAR(50) UNIQUE NOT NULL,
  type VARCHAR(50) NOT NULL,
  installed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_ws_line FOREIGN KEY (line_id) REFERENCES lines(id)
);

CREATE TABLE quality_readings (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  line_id BIGINT NOT NULL,
  sensor_id BIGINT NOT NULL,
  ph DECIMAL(5,2),
  turbidity DECIMAL(8,2),
  conductivity DECIMAL(8,2),
  ts TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_qr_line FOREIGN KEY (line_id) REFERENCES lines(id),
  CONSTRAINT fk_qr_sensor FOREIGN KEY (sensor_id) REFERENCES water_sensors(id)
);

CREATE TABLE thresholds (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  line_id BIGINT UNIQUE NOT NULL,
  ph_min DECIMAL(5,2) DEFAULT 6.5,
  ph_max DECIMAL(5,2) DEFAULT 8.5,
  turbidity_max DECIMAL(8,2) DEFAULT 50.0,
  conductivity_min DECIMAL(8,2) DEFAULT 100.0,
  conductivity_max DECIMAL(8,2) DEFAULT 500.0,
  CONSTRAINT fk_thresh_line FOREIGN KEY (line_id) REFERENCES lines(id)
);

CREATE TABLE incidents (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  line_id BIGINT NOT NULL,
  type VARCHAR(100) NOT NULL,
  status VARCHAR(20) DEFAULT 'Active',
  assigned_to VARCHAR(100),
  notes TEXT,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  resolved_at TIMESTAMP NULL,
  CONSTRAINT fk_inc_line FOREIGN KEY (line_id) REFERENCES lines(id)
);

SEED DATA (put in data.sql — use INSERT IGNORE to be idempotent):
- 2 lines: "Main Distribution Line" (location: "Zone A"), "Secondary Supply Line" 
  (location: "Zone B")
- 3 sensors per line (types: pH, Turbidity, Conductivity) with sensor_codes 
  WS-001 through WS-006
- 7 days of hourly quality_readings for both lines (generate realistic values: 
  pH 6.8–8.2, turbidity 10–45, conductivity 150–400)
- 2 threshold rows (one per line, default values)
- 5 incidents: 3 Active, 2 Resolved, mixed types (pH Anomaly, Turbidity Spike, 
  Conductivity Spike, System Error), with assigned_to names like "John Carter", 
  "Sarah Lin", "System"

══════════════════════════════════════════════════════════════
 SPRING BOOT BACKEND — COMPLETE IMPLEMENTATION RULES
══════════════════════════════════════════════════════════════

--- application.properties ---

# ── DATABASE (developer replaces these 4 values) ──────────────────
spring.datasource.url=jdbc:mysql://${DB_HOST:localhost}:${DB_PORT:3306}/${DB_NAME:wqm}?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=${DB_USER:wqm}
spring.datasource.password=${DB_PASS:wqm}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# ── JPA ───────────────────────────────────────────────────────────
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect
spring.jpa.properties.hibernate.format_sql=true
spring.sql.init.mode=always
spring.jpa.defer-datasource-initialization=true

# ── APP ───────────────────────────────────────────────────────────
server.port=8080
spring.application.name=water-quality-monitor
logging.level.com.wqm=INFO

Use environment variable substitution as shown above with defaults. The developer can 
either edit the file directly OR set environment variables DB_HOST, DB_PORT, DB_NAME, 
DB_USER, DB_PASS.

--- pom.xml dependencies (Spring Boot 3.3.x parent) ---

Include ALL of these — no others needed:
- spring-boot-starter-web
- spring-boot-starter-data-jpa
- spring-boot-starter-validation
- mysql:mysql-connector-j (runtime scope)
- org.projectlombok:lombok (provided scope, annotationProcessorPaths)
- org.springdoc:springdoc-openapi-starter-webmvc-ui:2.5.0
- spring-boot-starter-test (test scope)

--- ENTITY RULES ---

Every entity must have:
- @Entity, @Table(name="..."), @Data, @NoArgsConstructor, @AllArgsConstructor, @Builder
- @Id @GeneratedValue(strategy = GenerationType.IDENTITY) on id field
- @CreationTimestamp on created_at/installed_at/ts fields
- Proper @ManyToOne / @JoinColumn for foreign keys
- @JsonIgnoreProperties({"hibernateLazyInitializer","handler"}) on class level
- All DECIMAL fields use BigDecimal in Java

QualityReading entity: fields id, line (@ManyToOne), sensor (@ManyToOne), ph, turbidity, 
conductivity, ts.

Incident entity: fields id, line (@ManyToOne), type, status (default "Active"), 
assignedTo, notes, createdAt, resolvedAt (nullable).

--- REPOSITORY RULES ---

QualityReadingRepository must include:

  // Latest reading per line (ordered by ts DESC, limit 1)
  @Query("SELECT r FROM QualityReading r WHERE r.line.id = :lineId ORDER BY r.ts DESC")
  List<QualityReading> findLatestByLineId(@Param("lineId") Long lineId, Pageable pageable);

  // Historical range
  List<QualityReading> findAllByLineIdAndTsBetweenOrderByTsAsc(
      Long lineId, LocalDateTime from, LocalDateTime to);

  // Daily aggregates for chart (native query)
  @Query(value = """
      SELECT DATE(ts) as day,
             AVG(ph) as avg_ph,
             AVG(turbidity) as avg_turbidity,
             AVG(conductivity) as avg_conductivity
      FROM quality_readings
      WHERE line_id = :lineId AND ts >= :from
      GROUP BY DATE(ts)
      ORDER BY DATE(ts) ASC
      """, nativeQuery = true)
  List<Object[]> findDailyAggregates(
      @Param("lineId") Long lineId, @Param("from") LocalDateTime from);

IncidentRepository must include:
  List<Incident> findByLineIdOrderByCreatedAtDesc(Long lineId);
  List<Incident> findByStatus(String status);
  long countByStatus(String status);

--- DTO RULES ---

DashboardStatusDTO must contain:
  - List<LineMetricDTO> lines
  - long activeIncidentCount
  - long totalSensorCount
  - String systemTime (ISO-8601)

LineMetricDTO must contain:
  - Long lineId, String lineName, String location
  - BigDecimal latestPh, BigDecimal latestTurbidity, BigDecimal latestConductivity
  - boolean phAlert, boolean turbidityAlert, boolean conductivityAlert
  - boolean healthOk  (true if no alerts)
  - LocalDateTime lastReading

ReadingDTO (for POST ingestion):
  - Long sensorId (required, @NotNull)
  - BigDecimal ph, turbidity, conductivity (all @NotNull, @DecimalMin("0.0"))

IncidentDTO (for POST creation):
  - Long lineId (@NotNull)
  - String type (@NotBlank)
  - String assignedTo
  - String notes

ViolationDTO:
  - String parameter (e.g. "pH", "Turbidity", "Conductivity")
  - BigDecimal value
  - String message

--- SERVICE RULES ---

QualityService.checkAndAutoCreateIncidents(Long lineId):
  1. Fetch the most recent QualityReading for lineId (use findLatestByLineId with 
     PageRequest.of(0,1))
  2. Fetch the Threshold for lineId (throw ResourceNotFoundException if not found)
  3. Build a List<ViolationDTO>:
     - pH < ph_min OR pH > ph_max → ViolationDTO("pH", value, "pH out of range: X")
     - turbidity > turbidity_max → ViolationDTO("Turbidity", value, "Turbidity spike: X NTU")
     - conductivity < conductivity_min OR conductivity > conductivity_max → 
       ViolationDTO("Conductivity", value, "Conductivity out of range: X µS/cm")
  4. For each violation, create and save an Incident:
     - type = violation.parameter + " Anomaly" (e.g. "pH Anomaly")
     - status = "Active"
     - assignedTo = "System"
     - notes = violation.message
     - line = the Line entity for lineId
  5. Return List<ViolationDTO> (empty list if all in spec)

DashboardService.getDashboardStatus():
  1. Fetch all lines
  2. For each line, get latest reading and threshold
  3. Build LineMetricDTO with alert flags (compare reading vs threshold)
  4. Count active incidents via IncidentRepository.countByStatus("Active")
  5. Count total sensors via WaterSensorRepository.count()
  6. Return DashboardStatusDTO

ReadingService.ingestReading(Long lineId, ReadingDTO dto):
  1. Validate that the sensor exists and belongs to lineId 
     (throw ResourceNotFoundException if not)
  2. Build and save QualityReading entity
  3. Call qualityService.checkAndAutoCreateIncidents(lineId)
  4. Return the saved QualityReading mapped to a response DTO

HistoricalService (add to ReadingService or separate):
  getDailyHistory(Long lineId, int days):
  1. Calculate from = LocalDateTime.now().minusDays(days)
  2. Call findDailyAggregates(lineId, from)
  3. Map each Object[] row to a HistoricalDayDTO: 
     { String day, BigDecimal avgPh, BigDecimal avgTurbidity, BigDecimal avgConductivity }
  4. Return List<HistoricalDayDTO>

--- CONTROLLER RULES ---

All controllers annotated with @RestController, @RequestMapping("/api/v1"), 
@RequiredArgsConstructor.

LineController:  GET /lines, GET /lines/{id}, POST /lines, PUT /lines/{id}, 
                 DELETE /lines/{id}

SensorController: GET /lines/{lineId}/sensors, POST /lines/{lineId}/sensors, 
                  GET /lines/{lineId}/sensors/{sensorId}, DELETE /lines/{lineId}/sensors/{sensorId}

ReadingController:
  POST /lines/{lineId}/readings
    - Accepts @Valid @RequestBody ReadingDTO
    - Calls readingService.ingestReading(lineId, dto)
    - Returns ResponseEntity with saved reading + list of violations in response body:
      { "reading": {...}, "violations": [...] }
  
  GET /lines/{lineId}/historical?days=7
    - days defaults to 7 if not provided (@RequestParam(defaultValue="7"))
    - Returns List<HistoricalDayDTO>

ThresholdController: GET /lines/{lineId}/thresholds, PUT /lines/{lineId}/thresholds

IncidentController:
  GET /incidents — returns all incidents ordered by createdAt DESC
  GET /incidents?status=Active — filter by status
  POST /incidents — creates incident (calls incidentService.create(dto))
  PUT /incidents/{id} — update (supports status change; if status → Resolved, 
    set resolvedAt = LocalDateTime.now())
  GET /incidents/count/active — returns { "count": N }

DashboardController:
  GET /dashboard/status — returns DashboardStatusDTO
  (No caching — always returns live data)

GlobalExceptionHandler must handle:
  - ResourceNotFoundException → 404 with { "error": message }
  - MethodArgumentNotValidException → 400 with { "errors": [field: message] }
  - Exception → 500 with { "error": "Internal server error" }

CorsConfig must allow:
  - Origins: http://localhost:4200, http://127.0.0.1:4200
  - Methods: GET, POST, PUT, DELETE, OPTIONS
  - Headers: *
  - allowCredentials: false

--- SELF-VERIFICATION CHECKLIST FOR SPRING BOOT ---
Before finishing the backend, mentally verify:
✅ WqmApplication.java has @SpringBootApplication and main() method
✅ All @Entity classes are in the JPA scan path
✅ All @Repository interfaces extend JpaRepository<Entity, Long>
✅ All @Service classes are annotated and injected via constructor (@RequiredArgsConstructor)
✅ No circular dependencies between services
✅ data.sql uses INSERT IGNORE so it does not fail on re-run
✅ No hardcoded DB credentials anywhere except application.properties placeholders
✅ Swagger UI accessible at http://localhost:8080/swagger-ui/index.html
✅ QualityService correctly handles the case where no readings exist yet for a line 
   (return empty violations list instead of throwing)
✅ All LocalDateTime imports are java.time.LocalDateTime (not java.util.Date)
✅ BigDecimal comparisons use .compareTo(), not == or >

══════════════════════════════════════════════════════════════
 ANGULAR FRONTEND — COMPLETE IMPLEMENTATION RULES
══════════════════════════════════════════════════════════════

--- SETUP ---

The frontend is a pre-generated Angular 17 project using standalone components approach 
(NOT NgModules). Use:
  ng new frontend --routing --style=scss --standalone

Install these exact packages (write them into package.json):
  @angular/material@17
  @angular/cdk@17
  @angular/animations@17
  chart.js@4
  ng2-charts@6
  chartjs-plugin-annotation@3

Import 'DM Sans' font from Google Fonts in styles.scss:
@import url('https://fonts.googleapis.com/css2?family=DM+Sans:wght@400;500;600;700&display=swap');

--- GLOBAL SCSS (styles.scss) ---

Define these CSS custom properties and SCSS variables:

:root {
  --dark-green: #1B3A2D;
  --medium-green: #2E5C3E;
  --cream: #F5F0E8;
  --gold: #C8B97A;
  --alert: #E05C3A;
  --teal: #3E7D5B;
  --text-primary: #1B3A2D;
  --text-secondary: #5A7A6A;
  --card-bg: #FFFFFF;
  --border-radius: 12px;
  --shadow: 0 2px 12px rgba(27,58,45,0.10);
}

$dark-green: #1B3A2D;
$medium-green: #2E5C3E;
$cream: #F5F0E8;
$gold: #C8B97A;
$alert: #E05C3A;
$teal: #3E7D5B;

* { box-sizing: border-box; margin: 0; padding: 0; }
body { font-family: 'DM Sans', sans-serif; background: $cream; color: $dark-green; }

--- MODELS (TypeScript interfaces) ---

// line.model.ts
export interface Line { id: number; name: string; location: string; active: boolean; }

// reading.model.ts
export interface ReadingDTO { sensorId: number; ph: number; turbidity: number; conductivity: number; }
export interface HistoricalDay { day: string; avgPh: number; avgTurbidity: number; avgConductivity: number; }

// incident.model.ts
export interface Incident { id: number; lineId: number; type: string; status: 'Active'|'Resolved'; assignedTo: string; notes: string; createdAt: string; resolvedAt?: string; }
export interface IncidentDTO { lineId: number; type: string; assignedTo: string; notes: string; }

// dashboard.model.ts
export interface LineMetric { lineId: number; lineName: string; location: string; latestPh: number; latestTurbidity: number; latestConductivity: number; phAlert: boolean; turbidityAlert: boolean; conductivityAlert: boolean; healthOk: boolean; lastReading: string; }
export interface DashboardStatus { lines: LineMetric[]; activeIncidentCount: number; totalSensorCount: number; systemTime: string; }

// threshold.model.ts
export interface Threshold { id: number; lineId: number; phMin: number; phMax: number; turbidityMax: number; conductivityMin: number; conductivityMax: number; }

--- SERVICES ---

api.service.ts:
  - Base URL: http://localhost:8080/api/v1 (inject via environment variable pattern: 
    use environment.apiUrl from environments/environment.ts)
  - Provides get<T>, post<T>, put<T>, delete<T> methods wrapping HttpClient
  - All methods return Observable<T>

environments/environment.ts:
  export const environment = { production: false, apiUrl: 'http://localhost:8080/api/v1' };

environments/environment.prod.ts:
  export const environment = { production: true, apiUrl: 'http://localhost:8080/api/v1' };

dashboard.service.ts:
  - getStatus(): Observable<DashboardStatus> → GET /dashboard/status

incident.service.ts:
  - getAll(status?: string): Observable<Incident[]> → GET /incidents or /incidents?status=X
  - create(dto: IncidentDTO): Observable<Incident> → POST /incidents
  - update(id: number, data: Partial<Incident>): Observable<Incident> → PUT /incidents/{id}
  - getActiveCount(): Observable<{count: number}> → GET /incidents/count/active

reading.service.ts:
  - getHistory(lineId: number, days: number): Observable<HistoricalDay[]> → GET /lines/{lineId}/historical?days={days}

threshold.service.ts:
  - getByLine(lineId: number): Observable<Threshold> → GET /lines/{lineId}/thresholds
  - update(lineId: number, dto: Threshold): Observable<Threshold> → PUT /lines/{lineId}/thresholds

--- LAYOUT COMPONENT ---

layout.component.html structure:
  <div class="app-shell">
    <app-sidebar></app-sidebar>
    <div class="main-area">
      <app-header></app-header>
      <main class="content-area">
        <router-outlet></router-outlet>
      </main>
      <app-status-bar></app-status-bar>
    </div>
  </div>

layout.component.scss:
  .app-shell: display flex, height 100vh
  .main-area: flex 1, display flex flex-direction column, overflow hidden
  .content-area: flex 1, overflow-y auto, padding 24px, background $cream

--- SIDEBAR COMPONENT ---

sidebar.component.html:
  - Fixed width 240px, full height, background #1B3A2D
  - Top: app logo/icon area with "WQM" text in gold
  - Nav items (routerLink, routerLinkActive="active"):
    Dashboard (icon: dashboard), Reports (icon: bar_chart), Stations (icon: sensors), 
    Users (icon: group), Settings (icon: settings)
  - Each nav item: mat-icon + label text, white color
  - Hover: background #2E5C3E, transition 0.2s
  - Active: background #2E5C3E, left border 3px solid #C8B97A

sidebar.component.scss: full SCSS — no inline styles

--- HEADER COMPONENT ---

header.component.html:
  - Background #1B3A2D, height 60px, display flex align-items-center, padding 0 24px
  - Left: "Water Quality Monitor" title in white, font-weight 600
  - Center: mat-select for date range (options: This Week, Last Month, Last 3 Months, Custom)
  - Right: search input (mat-form-field, appearance outline, dark green variant), 
    settings mat-icon-button

header.component.ts:
  - dateRange = new FormControl('This Week')
  - No API calls — the date range emits an EventEmitter<string> for parent to react to

--- STATUS BAR COMPONENT ---

status-bar.component.ts:
  - Injected: IncidentService
  - ngOnInit: start interval(1000) to update systemTime string
  - ngOnInit: fetch activeIncidentCount
  - Refresh count every 30 seconds via interval(30000) + switchMap

status-bar.component.html:
  <div class="status-bar">
    <span>System Time: {{ systemTime }}</span>
    <span>Data Source: Primary DB</span>
    <span class="alerts" [class.has-alerts]="activeCount > 0">
      ⚠ Active Alerts: {{ activeCount }}
    </span>
  </div>

--- DASHBOARD COMPONENT ---

dashboard.component.ts:
  - changeDetection: ChangeDetectionStrategy.OnPush
  - Injected: DashboardService, ChangeDetectorRef
  - dashboardData$: Observable<DashboardStatus>
  - ngOnInit: poll every 30 seconds:
    this.dashboardData$ = interval(30000).pipe(
      startWith(0),
      switchMap(() => this.dashboardService.getStatus()),
      shareReplay(1)
    );
  - Use async pipe in template (no manual subscriptions)

dashboard.component.html:
  <div class="dashboard-grid" *ngIf="dashboardData$ | async as data">
    <div class="left-panel">
      <app-line-status 
        *ngFor="let line of data.lines" 
        [lineMetric]="line">
      </app-line-status>
    </div>
    <div class="right-panel">
      <app-incident-log></app-incident-log>
    </div>
  </div>

dashboard.component.scss:
  .dashboard-grid: display grid, grid-template-columns 60fr 40fr, gap 24px
  Responsive: at max-width 1024px → single column

--- LINE STATUS COMPONENT ---

line-status.component.ts:
  - changeDetection: OnPush
  - @Input() lineMetric: LineMetric
  - healthToggle: boolean (derived from lineMetric.healthOk)
  - Injected: ReadingService
  - historicalData$: Observable<HistoricalDay[]>
  - ngOnChanges: fetch history when lineMetric.lineId changes

line-status.component.html:
  <mat-card class="station-card">
    <div class="card-header">
      <span class="station-name">{{ lineMetric.lineName }}</span>
      <span class="location">{{ lineMetric.location }}</span>
      <mat-slide-toggle 
        [checked]="lineMetric.healthOk" 
        color="primary">
        {{ lineMetric.healthOk ? 'Online' : 'Alert' }}
      </mat-slide-toggle>
    </div>
    
    <div class="metrics-row">
      <!-- pH tile -->
      <div class="metric-tile" [class.alert]="lineMetric.phAlert">
        <mat-icon>thermostat</mat-icon>
        <div class="metric-value">{{ lineMetric.latestPh | number:'1.1-2' }}</div>
        <div class="metric-label">pH</div>
        <mat-icon *ngIf="lineMetric.phAlert" class="warn-icon">warning</mat-icon>
      </div>
      <!-- Turbidity tile -->
      <div class="metric-tile" [class.alert]="lineMetric.turbidityAlert">
        <mat-icon>cloud</mat-icon>
        <div class="metric-value">{{ lineMetric.latestTurbidity | number:'1.1-2' }}</div>
        <div class="metric-label">Turbidity (NTU)</div>
        <mat-icon *ngIf="lineMetric.turbidityAlert" class="warn-icon">warning</mat-icon>
      </div>
      <!-- Conductivity tile -->
      <div class="metric-tile" [class.alert]="lineMetric.conductivityAlert">
        <mat-icon>bolt</mat-icon>
        <div class="metric-value">{{ lineMetric.latestConductivity | number:'1.1-2' }}</div>
        <div class="metric-label">Conductivity (µS/cm)</div>
        <mat-icon *ngIf="lineMetric.conductivityAlert" class="warn-icon">warning</mat-icon>
      </div>
    </div>
    
    <app-historical-trend 
      [lineId]="lineMetric.lineId" 
      [days]="7">
    </app-historical-trend>
  </mat-card>

--- HISTORICAL TREND COMPONENT ---

historical-trend.component.ts:
  - changeDetection: OnPush
  - @Input() lineId: number
  - @Input() days: number = 7
  - Injected: ReadingService, ChangeDetectorRef
  - chartData: ChartData<'line'>
  - chartOptions: ChartOptions<'line'>
  - ngOnChanges: subscribe to readingService.getHistory(lineId, days), map to 
    chartData and call cdr.markForCheck()
  
  chartOptions must include:
    - responsive: true, maintainAspectRatio: false
    - scales.x: { title: { display: true, text: 'Days' } }
    - scales.y: { min: 0, max: 220, title: { display: true, text: 'Value' } }
    - plugins.legend.display: true
    - plugins.annotation (dashed threshold lines — hardcoded spec bands: 
      pH min 6.5 / max 8.5, turbidity max 50, conductivity min 100 / max 500)
    - tension: 0.4 (smooth curves)
    - pointRadius: 3

  datasets:
    - { label: 'pH', borderColor: '#3E7D5B', backgroundColor: 'rgba(62,125,91,0.1)', 
        data: avgPh values }
    - { label: 'Conductivity', borderColor: '#1B3A2D', backgroundColor: 'rgba(27,58,45,0.1)', 
        data: avgConductivity values }
    - { label: 'Turbidity', borderColor: '#8B6340', backgroundColor: 'rgba(139,99,64,0.1)', 
        data: avgTurbidity values }

historical-trend.component.html:
  <div class="chart-card">
    <div class="chart-header">
      <span class="chart-title">Historical Trend</span>
      <button mat-stroked-button routerLink="/reports">View Full Report</button>
    </div>
    <div class="chart-legend">
      <span class="legend-item ph">● pH</span>
      <span class="legend-item conductivity">● Conductivity</span>
      <span class="legend-item turbidity">● Turbidity</span>
    </div>
    <div class="chart-container" style="height: 220px;">
      <canvas baseChart
        [data]="chartData"
        [options]="chartOptions"
        type="line">
      </canvas>
    </div>
  </div>

--- INCIDENT LOG COMPONENT ---

incident-log.component.ts:
  - changeDetection: OnPush
  - Injected: IncidentService, MatDialog, ChangeDetectorRef
  - incidents$: Observable<Incident[]>
  - activeCount$: Observable<number>
  - ngOnInit: load incidents and active count
  - openNewIncidentModal(): opens IncidentModalComponent via MatDialog, 
    refreshes list on dialog close (afterClosed().pipe(filter(Boolean)))
  - resolveIncident(id): calls incidentService.update(id, {status:'Resolved'})

incident-log.component.html:
  <mat-card class="incident-card">
    <div class="card-header">
      <span class="card-title">Incident Log</span>
      <button mat-raised-button (click)="openNewIncidentModal()" class="new-incident-btn">
        + Log New Incident
      </button>
    </div>
    
    <table mat-table [dataSource]="incidents$ | async" class="incident-table">
      <ng-container matColumnDef="date">
        <th mat-header-cell *matHeaderCellDef>Date</th>
        <td mat-cell *matCellDef="let i">{{ i.createdAt | date:'MMM d, y' }}</td>
      </ng-container>
      <ng-container matColumnDef="type">
        <th mat-header-cell *matHeaderCellDef>Type</th>
        <td mat-cell *matCellDef="let i">{{ i.type }}</td>
      </ng-container>
      <ng-container matColumnDef="status">
        <th mat-header-cell *matHeaderCellDef>Status</th>
        <td mat-cell *matCellDef="let i" 
            [class.status-active]="i.status === 'Active'"
            [class.status-resolved]="i.status === 'Resolved'">
          {{ i.status }}
        </td>
      </ng-container>
      <ng-container matColumnDef="assignedTo">
        <th mat-header-cell *matHeaderCellDef>Assigned To</th>
        <td mat-cell *matCellDef="let i">{{ i.assignedTo }}</td>
      </ng-container>
      <tr mat-header-row *matHeaderRowDef="['date','type','status','assignedTo']"></tr>
      <tr mat-row *matRowDef="let row; columns: ['date','type','status','assignedTo'];"
          class="incident-row"></tr>
    </table>
    
    <div class="card-footer">
      <span>Total Active: {{ activeCount$ | async }}</span>
      <button mat-button routerLink="/incidents">View All</button>
    </div>
  </mat-card>

--- INCIDENT MODAL COMPONENT ---

incident-modal.component.ts:
  - Injected: MatDialogRef, IncidentService
  - form: FormGroup with fields: lineId (required), type (required), assignedTo, notes
  - INCIDENT_TYPES = ['pH Anomaly','Turbidity Spike','Conductivity Spike','System Error']
  - submit(): if form.valid, calls incidentService.create(form.value), 
    closes dialog with result on success, sets loading = true during call
  - cancel(): dialogRef.close(null)

incident-modal.component.html:
  <h2 mat-dialog-title>Log New Incident</h2>
  <mat-dialog-content>
    <form [formGroup]="form">
      <mat-form-field appearance="outline">
        <mat-label>Line</mat-label>
        <!-- mat-select bound to lineId, populate with available lines -->
      </mat-form-field>
      <mat-form-field appearance="outline">
        <mat-label>Incident Type</mat-label>
        <mat-select formControlName="type">
          <mat-option *ngFor="let t of INCIDENT_TYPES" [value]="t">{{ t }}</mat-option>
        </mat-select>
      </mat-form-field>
      <mat-form-field appearance="outline">
        <mat-label>Assigned To</mat-label>
        <input matInput formControlName="assignedTo">
      </mat-form-field>
      <mat-form-field appearance="outline">
        <mat-label>Notes</mat-label>
        <textarea matInput formControlName="notes" rows="4"></textarea>
      </mat-form-field>
    </form>
  </mat-dialog-content>
  <mat-dialog-actions align="end">
    <button mat-button (click)="cancel()">Cancel</button>
    <button mat-raised-button (click)="submit()" [disabled]="form.invalid || loading">
      {{ loading ? 'Saving...' : 'Submit' }}
    </button>
  </mat-dialog-actions>

--- STATIONS COMPONENT ---

stations.component.ts:
  - Injected: LineService, ThresholdService
  - lines$: Observable<Line[]>
  - selectedLine: Line | null
  - ngOnInit: load lines
  - selectLine(line): sets selectedLine, loads threshold for that line

stations.component.html:
  - Left: list of lines (mat-list with click handler)
  - Right: <app-threshold-form> with [line]="selectedLine" *ngIf="selectedLine"

--- THRESHOLD FORM COMPONENT ---

threshold-form.component.ts:
  - @Input() line: Line
  - Injected: ThresholdService
  - form: FormGroup with Validators.required, Validators.min(0) on all fields
  - ngOnChanges: when line changes, load threshold and patch form
  - save(): calls thresholdService.update(line.id, form.value), shows success snackbar

threshold-form.component.html:
  - Reactive form with mat-form-field for: pH Min, pH Max, Turbidity Max, 
    Conductivity Min, Conductivity Max
  - All fields type="number", step="0.01"
  - Save button: "Update Thresholds"
  - Validation messages below each field

--- ROUTING ---

app-routing.module.ts (or app.routes.ts for standalone):
  { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
  { path: 'dashboard', component: DashboardComponent },
  { path: 'stations', component: StationsComponent },
  { path: 'incidents', component: IncidentsComponent (full table, same as IncidentLog 
    but with resolve button per row) },
  { path: 'reports', component: ReportsComponent (placeholder with "Coming Soon") },
  { path: '**', redirectTo: 'dashboard' }

All routes wrapped in LayoutComponent.

--- ANGULAR SELF-VERIFICATION CHECKLIST ---
Before finishing the frontend, verify:
✅ All components are declared/imported in app.module.ts or are standalone with proper imports
✅ All Material modules imported: MatCardModule, MatIconModule, MatButtonModule, 
   MatTableModule, MatSelectModule, MatInputModule, MatFormFieldModule, 
   MatSlideToggleModule, MatDialogModule, MatSnackBarModule, MatListModule
✅ BrowserAnimationsModule imported in app.module.ts
✅ HttpClientModule imported in app.module.ts
✅ ReactiveFormsModule imported in app.module.ts
✅ NgChartsModule (from ng2-charts) imported in app.module.ts
✅ environment.ts and environment.prod.ts exist
✅ No component imports a module that's not installed in package.json
✅ Async pipe used in all OnPush components (no manual subscribe/unsubscribe in OnPush)
✅ All @Input() properties have proper types (not any)
✅ routerLink directives only used in components that import RouterModule
✅ No template references to undefined variables
✅ chart.js and ng2-charts versions are compatible (chart.js@4 with ng2-charts@6)
✅ Angular Material theme included in styles.scss:
   @include mat.core();
   @include mat.all-component-themes($theme);

══════════════════════════════════════════════════════════════
 EMBEDDED C SENSOR SIMULATOR
══════════════════════════════════════════════════════════════

/sensor-simulator/main.c — complete implementation:

Headers: stdio.h, stdlib.h, string.h, time.h, math.h, unistd.h, curl/curl.h

#define API_BASE "http://localhost:8080/api/v1"
#define NUM_LINES 2
#define SENSORS_PER_LINE 3
#define INTERVAL_SECONDS 10

Sensor config array:
  typedef struct { int lineId; int sensorId; char type[20]; } SensorConfig;
  SensorConfig sensors[6] = {
    {1, 1, "pH"}, {1, 2, "Turbidity"}, {1, 3, "Conductivity"},
    {2, 4, "pH"}, {2, 5, "Turbidity"}, {2, 6, "Conductivity"}
  };

gaussian_noise(double mean, double stddev) function:
  - Uses Box-Muller transform: two rand() calls → Gaussian distributed noise
  - Returns mean + stddev * gaussian

generate_reading(SensorConfig* sensor, double* ph, double* turbidity, 
                 double* conductivity):
  - Base values with Gaussian noise:
    pH base=7.4, stddev=0.4 — every 20th reading: add spike of +/- 2.0 to force alert
    Turbidity base=25.0, stddev=10.0 — every 15th reading: spike +35.0
    Conductivity base=220.0, stddev=60.0 — every 25th reading: spike +350.0
  - Clamp pH to [4.0, 10.0], turbidity to [0.0, 200.0], conductivity to [0.0, 1000.0]
  - Use static int counter to track reading number

post_reading(int lineId, int sensorId, double ph, double turbidity, 
             double conductivity):
  - Build JSON string with snprintf
  - Use libcurl: curl_easy_setopt for URL, CURLOPT_POST, CURLOPT_POSTFIELDS,
    Content-Type: application/json header
  - Capture HTTP response code via CURLINFO_RESPONSE_CODE
  - Print: [timestamp] Line lineId | Sensor sensorId | pH=X | Turb=X | Cond=X | 
    HTTP=XXX
  - Return CURLcode

main():
  - srand(time(NULL))
  - curl_global_init(CURL_GLOBAL_ALL)
  - Infinite loop:
    - For each sensor in sensors[]:
      - Call generate_reading()
      - Call post_reading()
    - sleep(INTERVAL_SECONDS)
  - (unreachable) curl_global_cleanup()

Makefile:
  CC=gcc
  CFLAGS=-Wall -Wextra -O2
  LIBS=-lcurl -lm
  TARGET=simulator
  build: $(TARGET)
  $(TARGET): main.c
  	$(CC) $(CFLAGS) main.c -o $(TARGET) $(LIBS)
  run: $(TARGET)
  	./$(TARGET)
  clean:
  	rm -f $(TARGET)

sensor-simulator/README.md:
  ## Prerequisites
  sudo apt-get install libcurl4-openssl-dev
  
  ## Build & Run
  make build
  make run
  
  ## Output
  Prints timestamped readings every 10 seconds to stdout.
  Out-of-range values are generated periodically to test incident auto-creation.

══════════════════════════════════════════════════════════════
 CONFIGURATION & SETUP FILES
══════════════════════════════════════════════════════════════

--- .gitignore ---
  # Java
  backend/target/
  backend/.mvn/
  *.class
  *.jar
  *.war
  
  # Angular
  frontend/node_modules/
  frontend/dist/
  frontend/.angular/
  
  # Environment
  .env
  *.env.local
  
  # OS
  .DS_Store
  Thumbs.db
  
  # IDE
  .idea/
  .vscode/settings.json
  *.iml

--- root README.md ---

# Water Quality Monitor

## Prerequisites
- Java 21
- Node.js 20 + npm
- MySQL 8 (external — any hosted instance works)
- gcc + libcurl-dev (for sensor simulator)

## Quick Start

### 1. Configure Database
Edit `backend/src/main/resources/application.properties`:
  spring.datasource.url=jdbc:mysql://YOUR_HOST:3306/YOUR_DB_NAME?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
  spring.datasource.username=YOUR_USERNAME
  spring.datasource.password=YOUR_PASSWORD

Or set environment variables:
  export DB_HOST=your-host
  export DB_PORT=3306
  export DB_NAME=wqm
  export DB_USER=your-user
  export DB_PASS=your-password

### 2. Start Backend
  cd backend
  ./mvnw spring-boot:run

Backend starts at http://localhost:8080
Swagger UI: http://localhost:8080/swagger-ui/index.html

### 3. Start Frontend
  cd frontend
  npm install
  npx ng serve

Frontend starts at http://localhost:4200

### 4. Run Sensor Simulator (optional)
  cd sensor-simulator
  sudo apt-get install libcurl4-openssl-dev
  make build
  make run

### 5. Open App
  http://localhost:4200

## Database Setup
The schema is auto-created by Spring Boot (JPA DDL auto=update).
Seed data is loaded from data.sql on first run.
No manual SQL required beyond creating the database:
  CREATE DATABASE wqm;

══════════════════════════════════════════════════════════════
 FINAL GENERATION INSTRUCTIONS FOR COPILOT
══════════════════════════════════════════════════════════════

Generate EVERY file listed in the project structure above. Do not skip any file. 
For every file:

1. Write the complete, working content — no "// TODO", no "// implement here", 
   no placeholder imports
2. All imports must be real, resolvable imports (no invented packages)
3. Every class/interface/component must be fully implemented as described
4. Java code must use Java 21 syntax features where appropriate (records, text blocks)
5. TypeScript must be strict-mode compatible (no implicit any)
6. SCSS must be complete — every component has its own scoped styles

After generating all files, output a VERIFICATION SUMMARY listing:
- Total files generated
- Any assumptions made
- The exact command to start the backend
- The exact command to start the frontend
- The one section of application.properties the developer must edit
- Confirm that no TODOs or placeholders remain in any file

If the output is truncated by token limits, stop at a clean file boundary and state 
exactly which file you stopped at and which files remain. The developer will prompt 
"Continue from [filename]" to resume.
