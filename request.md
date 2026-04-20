Here’s your single, copy-paste-ready Copilot prompt:

Build a full-stack Water Quality Monitor (Lite) application with the following stack:
- Backend: Spring Boot (Java)
- Frontend: Angular with Angular Material + custom styling
- Database: MySQL
- Sensor Simulation: Embedded C (standalone simulation module that POSTs readings to REST API)

═══════════════════════════════════════════════
 UI DESIGN REFERENCE
═══════════════════════════════════════════════
Match this exact visual design language:
- Dark forest green sidebar (#1B3A2D) with white icon + label nav items: Dashboard, Reports, Stations, Users, Settings
- Cream/off-white main content area (#F5F0E8) with rounded cards
- Top header bar in dark green with app title "Water Quality Monitor", global date-range dropdown ("This Week"), search bar, and settings/window controls
- Station current status card: three metric tiles (pH, Turbidity in NTU, Conductivity in µS/cm) each with icon, value in large bold dark green font, and a warning icon when out of threshold
- Right panel: "Incident Log" with a dark green "+ Log New Incident" button, and a scrollable table (Date | Type | Status | Assigned To) where Active status is shown in orange-red bold, Resolved in dark gray
- Bottom of incident panel: "Total Active: 3" with a "View All" button
- Historical Trend chart: multi-line chart (Ph = teal, Conductivity = dark green, Turbidity = brown/orange) with X-axis as days (0d–7d), Y-axis as values (0–220), dashed horizontal spec-band lines
- Status bar at very bottom: "System Time | Data Source: Primary DB | ⚠ Active Alerts: 3"
- Color palette: #1B3A2D (dark green), #2E5C3E (medium green), #F5F0E8 (cream), #C8B97A (gold accent), #E05C3A (alert red/orange), #3E7D5B (chart teal)
- Typography: Clean, slightly rounded sans-serif (use 'DM Sans' from Google Fonts)
- Health Status toggle switch in top-right of station card (green when on)
- Smooth hover effects on table rows and nav items

═══════════════════════════════════════════════
 DATABASE SCHEMA (MySQL)
═══════════════════════════════════════════════
Create the following tables:

-- Lines table
CREATE TABLE lines (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  location VARCHAR(255),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- WaterSensors table
CREATE TABLE water_sensors (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  line_id BIGINT,
  sensor_code VARCHAR(50) UNIQUE NOT NULL,
  type VARCHAR(50), -- pH, Turbidity, Conductivity
  installed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_water_sensors_line FOREIGN KEY (line_id) REFERENCES lines(id)
);

-- QualityReadings table
CREATE TABLE quality_readings (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  line_id BIGINT,
  sensor_id BIGINT,
  ph DECIMAL(5,2),
  turbidity DECIMAL(8,2),
  conductivity DECIMAL(8,2),
  ts TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_quality_readings_line FOREIGN KEY (line_id) REFERENCES lines(id),
  CONSTRAINT fk_quality_readings_sensor FOREIGN KEY (sensor_id) REFERENCES water_sensors(id)
);

-- Thresholds table
CREATE TABLE thresholds (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  line_id BIGINT,
  ph_min DECIMAL(5,2) DEFAULT 6.5,
  ph_max DECIMAL(5,2) DEFAULT 8.5,
  turbidity_max DECIMAL(8,2) DEFAULT 50.0,
  conductivity_min DECIMAL(8,2) DEFAULT 100.0,
  conductivity_max DECIMAL(8,2) DEFAULT 500.0,
  CONSTRAINT fk_thresholds_line FOREIGN KEY (line_id) REFERENCES lines(id)
);

-- Incidents table
CREATE TABLE incidents (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  line_id BIGINT,
  type VARCHAR(100), -- e.g. "pH Anomaly", "Turbidity Spike", "Conductivity Spike", "System Error"
  status VARCHAR(20) DEFAULT 'Active', -- Active | Resolved
  assigned_to VARCHAR(100),
  notes TEXT,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  resolved_at TIMESTAMP NULL,
  CONSTRAINT fk_incidents_line FOREIGN KEY (line_id) REFERENCES lines(id)
);

Seed with at least 2 lines, 3 sensors per line, 7 days of historical readings, 2 thresholds rows, and 5 sample incidents matching the UI screenshot.

═══════════════════════════════════════════════
 SPRING BOOT BACKEND
═══════════════════════════════════════════════
Project setup:
- Spring Boot 3.x, Maven
- Dependencies: Spring Web, Spring Data JPA, MySQL Driver, Spring Validation, Lombok, SpringDoc OpenAPI (Swagger UI)
- application.properties: configure datasource for MySQL (JDBC URL, username, password), JPA DDL auto=update, CORS allow all origins for dev

Create the following packages and classes:

ENTITIES: Line, WaterSensor, QualityReading, Threshold, Incident
(Use Lombok @Data, @Entity, @Table, proper JPA relationships)

REPOSITORIES: LineRepository, WaterSensorRepository, QualityReadingRepository, ThresholdRepository, IncidentRepository
(All extend JpaRepository; add custom query methods as needed)

DTOS: LineDTO, SensorDTO, ReadingDTO, ThresholdDTO, IncidentDTO, DashboardStatusDTO

SERVICE LAYER:
- QualityService with method: CheckAndAutoCreateIncidents(Long lineId)
  - Fetches latest reading for a line
  - Compares pH, turbidity, conductivity against threshold
  - If out of spec: auto-creates an Incident with type derived from violation, status=Active, assigned_to="System"
  - Returns list of violations found
- LineService, SensorService, ReadingService, ThresholdService, IncidentService (standard CRUD + business logic)

SPECIAL QUERIES in ReadingRepository:
- findLatestByLineId(lineId): get most recent reading per line
- findAllByLineIdAndTsBetween(lineId, from, to): for historical chart data
- findLinesOutOfSpec(thresholds): native query joining readings + thresholds, returns lineIds where latest reading violates any threshold
- findSensorDriftVsBaseline(sensorId, days): calculate avg of last N days vs overall avg to detect drift

CONTROLLERS (REST, prefix /api/v1):
- GET/POST/PUT/DELETE /lines
- GET/POST /lines/{lineId}/sensors
- GET/POST /lines/{lineId}/readings — POST ingests a new reading and triggers QualityService.CheckAndAutoCreateIncidents()
- GET/PUT /lines/{lineId}/thresholds
- GET/POST/PUT /incidents — PUT supports updating status to Resolved
- GET /dashboard/status — returns: all lines with latest pH/turbidity/conductivity, health=ok/warning, active incident count, total sensor count
- GET /lines/{lineId}/historical?days=7 — returns time-series data grouped by day for chart

Add @ControllerAdvice global exception handler. Expose Swagger UI at /swagger-ui.html.

═══════════════════════════════════════════════
 ANGULAR FRONTEND
═══════════════════════════════════════════════
Generate with: ng new water-quality-monitor --routing --style=scss
Install: @angular/material, chart.js, ng2-charts, @angular/animations

Import Google Font 'DM Sans' in styles.scss.

Global SCSS variables matching the UI:
$dark-green: #1B3A2D;
$medium-green: #2E5C3E;
$cream: #F5F0E8;
$gold: #C8B97A;
$alert: #E05C3A;
$teal: #3E7D5B;

SERVICES (in /services):
- ApiService: base HTTP service wrapping HttpClient, pointing to http://localhost:8080/api/v1
- LineService, SensorService, ReadingService, ThresholdService, IncidentService, DashboardService — all inject ApiService

COMPONENTS (in /components):

1. AppShell / Layout:
   - Sidebar (dark green, icon+label nav): Dashboard, Reports, Stations, Users, Settings
   - Top header: App title, global date-range dropdown (This Week / Last Month / Custom), search input, settings icon
   - Status bar at bottom: System Time (live clock), Data Source label, active alerts count with warning icon
   - Router outlet for main content

2. DashboardComponent:
   - Fetches /dashboard/status on load
   - Contains LineStatusComponent and IncidentLogComponent side by side (roughly 60/40 split)

3. LineStatusComponent:
   - Shows Station name + Health Status toggle
   - Three metric tiles: pH (with thermometer icon), Turbidity (cloud icon, NTU unit), Conductivity (lightning icon, µS/cm unit)
   - Each tile shows warning icon (⚠) if value is out of threshold range
   - Below tiles: HistoricalTrendComponent (the line chart)

4. HistoricalTrendComponent:
   - Uses Chart.js multi-line chart
   - Three datasets: Ph (teal #3E7D5B), Conductivity (dark green #1B3A2D), Turbidity (brown #8B6340)
   - X-axis: 0d through 7d labels
   - Y-axis: 0–220 range
   - Dashed horizontal reference lines for threshold min/max (spec bands) using Chart.js annotation plugin
   - "View Full Report" button top-right of card
   - Legend: Ph ● Conductivity ● Turbidity ●

5. IncidentLogComponent:
   - "+ Log New Incident" button (dark green, opens IncidentModalComponent)
   - Table columns: Date | Type | Status | Assigned To
   - Status="Active" styled in #E05C3A bold; Status="Resolved" in gray
   - Alternating row background (cream shades)
   - Hover effect on rows
   - "Total Active: N" footer with "View All" button

6. IncidentModalComponent (Angular Material Dialog):
   - Form fields: Type (dropdown: pH Anomaly, Turbidity Spike, Conductivity Spike, System Error), Assigned To (text), Notes (textarea)
   - Submit calls POST /incidents
   - Cancel closes modal

7. ThresholdFormComponent (in Stations view):
   - Reactive form with fields: pH Min, pH Max, Turbidity Max, Conductivity Min, Conductivity Max
   - Submit calls PUT /lines/{lineId}/thresholds
   - Shows current thresholds on load

ROUTING:
- / → Dashboard
- /stations → Stations list with ThresholdForm per station
- /incidents → Full incident table (View All destination)
- /reports → Placeholder

Add HttpClientModule, ReactiveFormsModule, MatDialogModule, MatSelectModule, MatInputModule, MatSlideToggleModule, MatButtonModule, MatTableModule, MatIconModule, NgChartsModule to AppModule.

POLLING: DashboardComponent polls /dashboard/status every 30 seconds using RxJS interval + switchMap to keep readings live.

═══════════════════════════════════════════════
 EMBEDDED C SENSOR SIMULATOR
═══════════════════════════════════════════════
Create a standalone C program in /sensor-simulator/main.c

Requirements:
- Uses libcurl for HTTP POST requests
- Simulates 2 lines × 3 sensors (IDs hardcoded as line_id 1 and 2)
- Every 10 seconds, generates random readings with realistic noise:
  - pH: base 7.4 ± 0.5 (occasionally spike outside 6.5–8.5 to trigger incident)
  - Turbidity: base 25 NTU ± 15 (occasionally spike above 50)
  - Conductivity: base 220 µS/cm ± 80 (occasionally spike outside 100–500)
- Uses a simple sine wave + Gaussian noise function for natural drift simulation
- POSTs JSON payload to http://localhost:8080/api/v1/lines/{lineId}/readings:
  { "sensorId": 1, "pH": 7.8, "turbidity": 30.0, "conductivity": 230.0 }
- Prints to console: timestamp, line, sensor, values sent, HTTP response code
- Compile instructions in README.md:
  gcc main.c -o simulator -lcurl
  ./simulator

Also create Makefile with targets: build, run, clean.

═══════════════════════════════════════════════
 PROJECT STRUCTURE
═══════════════════════════════════════════════
/water-quality-monitor
  /backend                    ← Spring Boot Maven project
    /src/main/java/com/wqm
      /entity
      /repository
      /service
      /controller
      /dto
      /exception
    /src/main/resources
      application.properties
      data.sql                ← seed data
  /frontend                   ← Angular project
    /src/app
      /components
      /services
      /models
    styles.scss
  /sensor-simulator
    main.c
    Makefile
    README.md
  docker-compose.yml          ← MySQL + phpMyAdmin
  README.md                   ← full setup instructions

═══════════════════════════════════════════════
 DOCKER COMPOSE
═══════════════════════════════════════════════
Create docker-compose.yml:
- mysql:8 service, DB name=wqm, user=wqm, password=wqm, root password=root, port 3306
- phpmyadmin service on port 5050 (connected to mysql service)
- .env file for credentials

═══════════════════════════════════════════════
 README (root)
═══════════════════════════════════════════════
Include step-by-step instructions:
1. docker-compose up -d (start DB)
2. cd backend && mvn spring-boot:run
3. cd frontend && npm install && ng serve
4. cd sensor-simulator && make build && make run
5. Open http://localhost:4200

═══════════════════════════════════════════════
 IMPORTANT CONSTRAINTS
═══════════════════════════════════════════════
- All code must be complete and runnable — no placeholder TODOs
- Backend must start cleanly and auto-create tables via JPA
- Frontend must compile with ng build --configuration production
- CORS must be enabled on Spring Boot for localhost:4200
- All Angular components must use OnPush change detection where appropriate
- Incident auto-creation from QualityService must work end-to-end when simulator posts out-of-range readings
- Chart must render correctly with real API data, not mock data
- The UI color scheme, layout, and component structure must exactly match the design described above


How to use it: Paste the entire block above into GitHub Copilot Chat (or Copilot Workspace). It’s structured so Copilot can scaffold the full project tree in one pass. If Copilot truncates, follow up with “Continue from the [section name]” and it will resume exactly where it left off.​​​​​​​​​​​​​​​​