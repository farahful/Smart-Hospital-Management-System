# Smart Hospital Management System

A desktop **Smart Hospital Management System** built with **Java** and **JavaFX** (styled with a custom Midnight Orchid CSS theme) using local **CSV file persistence**. It connects the entire hospital workflow in one unified application—staff & role management, patient registration, doctor schedules & departments, appointment booking, check-in & live priority waiting queue, clinical consultations with vital signs, allergy-checked prescriptions, pharmacy inventory & dispensing, multi-method billing & payments, live dashboard metrics, and formatted operational reports.

All operations are gated by **Role-Based Access Control (RBAC)** across five hospital roles, and every write is protected by atomic `.tmp`/`.bak` file staging, in-memory rollback, and multi-file undo logic so interrupted operations never corrupt saved records.

---

## Core Modules & Roles

| Role | Accessible Screens |
| --- | --- |
| **Administrator** | Full access to all 13 screens (Dashboard, Staff & Workers, Patients, Doctors & Depts, Appointments, Check-In, Waiting Queue, Consultations, Patient Directory, Prescriptions, Pharmacy Stock, Billing & Payments, Reports) |
| **Receptionist** | Patients, Appointments, Check-In, Waiting Queue, Patient Directory |
| **Doctor** | Waiting Queue, Consultations, Prescriptions, Patient Directory, Dashboard |
| **Pharmacist** | Pharmacy Stock & Dispensing, Patient Directory |
| **Accountant** | Billing & Payments, Reports, Dashboard |

---

## Project Structure

The source tree uses a **Layer → Domain** package organization so every architectural layer (`model`, `service`, `gui`, `pattern`, `io`, `util`, `exception`) cleanly separates responsibilities across hospital domains:

```text
Smart Hospital Management System/
├── src/
│   ├── HospitalApp.java              # JavaFX entry point, repo loading, DI wiring & global error handler
│   ├── model/                        # Domain entities, value objects, and lifecycle enums
│   │   ├── Identifiable.java         # Common ID + CSV serialization contract
│   │   ├── people/                   # Person (abstract), Patient, Department
│   │   ├── staff/                    # Worker (abstract), Role, Administrator, Receptionist, Doctor, Pharmacist, Accountant
│   │   ├── clinic/                   # Appointment, AppointmentStatus, Consultation, VitalSigns (+ Builder), QueueTicket, TicketStatus, Priority
│   │   ├── pharmacy/                 # Medicine, Prescription, PrescriptionItem, PrescriptionStatus
│   │   └── billing/                  # Bill, BillItem, Payment, PaymentStatus
│   ├── service/                      # Business rules, RBAC enforcement & multi-file coordination
│   │   ├── people/                   # AuthService, WorkerService, PatientService, DoctorService, DepartmentService
│   │   ├── clinic/                   # AppointmentService, CheckInService, QueueManager, ConsultationService, PatientDirectory
│   │   ├── pharmacy/                 # InventoryService, PrescriptionService, PharmacyService, DashboardService, ReportService
│   │   └── billing/                  # BillingService
│   ├── gui/                          # Pure JavaFX screens & unified Midnight Orchid styling
│   │   ├── core/                     # MainFrame (BorderPane shell), Theme, Refreshable, theme.css
│   │   ├── people/                   # LoginPanel, WorkerPanel, PatientPanel, DoctorDepartmentPanel
│   │   ├── clinic/                   # AppointmentPanel, CheckInPanel, QueueDisplayPanel, ConsultationPanel, DirectoryPanel
│   │   ├── pharmacy/                 # PrescriptionPanel, PharmacyPanel, DashboardPanel, ReportsPanel
│   │   └── billing/                  # BillingPanel
│   ├── pattern/                      # Gang of Four (GoF) design pattern implementations
│   │   ├── factory/                  # WorkerFactory (Factory Method)
│   │   ├── facade/                   # HospitalFacade (Facade)
│   │   ├── decorator/                # IReport, ReportDecorator, TitledReportDecorator, TotalsReportDecorator + 4 concrete reports
│   │   ├── observer/                 # IQueueObserver (Observer)
│   │   ├── payment/                  # IPaymentStrategy, CashPayment, CardPayment, InsurancePayment (Strategy)
│   │   └── state/                    # PrescriptionState, AbstractPrescriptionState + 4 concrete states (State)
│   ├── io/                           # Generic CSV persistence & fault-tolerant file I/O
│   │   ├── Repository.java           # Generic CRUD interface (Repository<T extends Identifiable>)
│   │   ├── FileRepository.java       # CSV-backed repository with in-memory rollback & .bak recovery
│   │   └── FileHandler.java          # Atomic .tmp -> .bak -> move file writer & log appender
│   ├── util/                         # IdGenerator, Validator
│   └── exception/                    # HospitalException base + 9 domain-specific checked exceptions
├── data/                             # Auto-created runtime CSV storage (*.csv, *.bak, error.log; gitignored)
└── docs/
    ├── report/
    │   └── Technical_Report.pdf      # Complete academic technical report
    └── UML/                          # Complete UML 2.5 design suite (11 diagrams)
        ├── UseCases/                 # Use Case Diagrams (Admin/Reception, Clinic/Queue, Pharmacy/Billing)
        ├── Class/                    # Full System Class Diagram (UML_ClassDiagram.png + .drawio)
        ├── Sequence/                 # Sequence Diagrams (Prescribe & Dispense; Payment & Undo Rollback)
        ├── Activity/                 # End-to-End Patient Journey swimlane Activity Diagram
        ├── State/                    # Appointment & Queue Ticket State Machine Diagrams
        └── Bonus/                    # Communication, Object Snapshot, and Package Diagrams
```

---

## Architecture & Design Highlights

- **7 GoF Design Patterns**: Factory Method (`WorkerFactory`), Builder (`VitalSigns.Builder`), Facade (`HospitalFacade`), Decorator (`ReportDecorator` + `TitledReportDecorator` / `TotalsReportDecorator`), Observer (`QueueManager` + `IQueueObserver`), Strategy (`IPaymentStrategy` for Cash, Card, and Insurance), and State (`PrescriptionState` lifecycle).
- **Fault-Tolerant CSV Storage**: `FileHandler` stages writes to `.tmp`, backs up the existing file to `.bak`, and replaces the target atomically. On startup, `FileRepository` automatically restores from `.bak` if a file is unreadable or fully corrupted, skips malformed lines safely, and reports skipped counts.
- **All-or-Nothing Multi-File Operations**: Recording a payment (`BillingService.pay`) and dispensing prescriptions (`PharmacyService.dispense` / `dispensePartial`) automatically undo earlier repository writes if a downstream step fails.

---

## Prerequisites

- **Java Development Kit (JDK) 17 or newer** (developed and tested on OpenJDK 27).
- **JavaFX SDK** matching your installed JDK version (download from [Gluon OpenJFX](https://gluonhq.com/products/javafx/)).
- No build tool (Maven/Gradle) or external database server is required.

---

## Setup & Run Instructions

Run all commands from the repository root folder (`Smart Hospital Management System`).

### 1. Clone the repository

```bash
git clone https://github.com/farahful/Smart-Hospital-Management-System.git
cd Smart-Hospital-Management-System
```

### 2. Compile & run from the terminal

**Windows (PowerShell):**

```powershell
$JAVAFX_LIB = "C:\path\to\javafx-sdk\lib"
New-Item -ItemType Directory -Force -Path out | Out-Null
$sources = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac --module-path $JAVAFX_LIB --add-modules javafx.controls,javafx.graphics,javafx.fxml -d out $sources
Copy-Item -Force src\gui\core\theme.css out\gui\core\theme.css
java --module-path $JAVAFX_LIB --add-modules javafx.controls,javafx.graphics,javafx.fxml -cp out HospitalApp
```

**macOS / Linux:**

```bash
JAVAFX_LIB="/path/to/javafx-sdk/lib"
mkdir -p out
javac --module-path "$JAVAFX_LIB" --add-modules javafx.controls,javafx.graphics,javafx.fxml -d out $(find src -name "*.java")
cp src/gui/core/theme.css out/gui/core/theme.css
java --module-path "$JAVAFX_LIB" --add-modules javafx.controls,javafx.graphics,javafx.fxml -cp out HospitalApp
```

### 3. Run in IntelliJ IDEA

1. Mark `src` as **Sources Root** and add the JavaFX SDK `lib` folder as a project library.
2. Create an Application run configuration for main class `HospitalApp` with VM options:
   ```text
   --module-path /path/to/javafx-sdk/lib --add-modules javafx.controls,javafx.graphics,javafx.fxml
   ```

---

## Default Login & Data Storage

On first launch (when `data/workers.csv` is empty or missing), `WorkerService` automatically seeds a default **Administrator** account:

- **Username:** `admin`
- **Password:** `admin123`

From the **Staff & Workers** panel, the Administrator can create accounts for Receptionists, Doctors, Pharmacists, and Accountants, as well as unlock accounts locked after 3 failed login attempts.

All runtime data is saved as UTF-8 CSV files under `data/` (`departments.csv`, `workers.csv`, `patients.csv`, `medicines.csv`, `appointments.csv`, `queue.csv`, `consultations.csv`, `prescriptions.csv`, `bills.csv`, `payments.csv`, and `error.log`). Delete the `data/` directory at any time to start with a clean state.

---

## Documentation & Deliverables

- **Technical Report (PDF):** [`docs/report/Technical_Report.pdf`](docs/report/Technical_Report.pdf)
- **UML Diagrams (`docs/UML/`):**
  - Use Cases: [`UseCase1.jpeg`](docs/UML/UseCases/UseCase1.jpeg) · [`UML_UseCase2-2.drawio.png`](docs/UML/UseCases/UML_UseCase2-2.drawio.png) · [`UML_UseCase3.drawio.png`](docs/UML/UseCases/UML_UseCase3.drawio.png)
  - Class Diagram: [`UML_ClassDiagram.png`](docs/UML/Class/UML_ClassDiagram.png)
  - Sequence Diagrams: [`UML_Sequence1.drawio.png`](docs/UML/Sequence/UML_Sequence1.drawio.png) · [`UML_Sequence2.png`](docs/UML/Sequence/UML_Sequence2.png)
  - Activity & State Diagrams: [`Activity.jpeg`](docs/UML/Activity/Activity.jpeg) · [`UML_State-2.drawio.png`](docs/UML/State/UML_State-2.drawio.png)
  - Bonus Diagrams: [`Communication.png`](docs/UML/Bonus/Communication.png) · [`Object.png`](docs/UML/Bonus/Object.png) · [`Package.png`](docs/UML/Bonus/Package.png)
- **GUI Screenshots & Sample Runs:** [Google Drive Folder](https://drive.google.com/drive/folders/1rX56WyZylaCYqowrMamf-sHp5kuqC9B8?usp=sharing)
