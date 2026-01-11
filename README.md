# Smart Home – Documentation



## 1) User guide

### 1.1 What the application does
The application simulates a smart household (a house with floors and rooms) where:

- household members move between rooms,
- they use appliances or sports equipment,
- random events happen during the day (e.g., power outage, strong wind, empty fridge),
- at the end of the run the app generates text reports into the reports/ folder.

### 1.2 Prerequisites
- Java 21+
- Maven
- Any IDE

### 1.3 Running the project
In root package with command line:
```bash
mvn -DskipTests compile
java -cp target/classes cz.cvut.fel.omo.Main
```


### 1.4 Demo house configuration (demo_config.json)
A ready-to-run demo configuration is included in the project. It defines:

- house layout (floors, rooms, outdoor area),
- people and their permissions,
- devices and where they are located,
- sports equipment.

You can tweak the configuration (add rooms, devices, permissions, etc.) and rerun the simulation.

### 1.5 Controlling appliances through the API (quick overview)
Interaction with devices is exposed through the public API (SmartHomeAPI). Typical operations:

- turn a device on/off (turnOnDevice, turnOffDevice),
- perform an action on a device (performAction),
- generate reports (generateReports / report methods).

Most actions are initiated by a person (a household member). Some actions are system-driven via automations (e.g., wind alert → close windows, power outage → shut down non-essential devices).

### 1.6 Where to find the outputs (reports)
After the simulation ends, the application creates the reports/ directory (if it does not exist yet) and writes the reports there.

By default, you will see:


HouseConfigurationReport.txt
EventReport.txt
ActivityAndUsageReport.txt
ConsumptionReport.txt


### 1.7 What is inside the reports

**HouseConfigurationReport.txt**
- house hierarchy: House → Floor → Room
- for each room: list of people and devices
- for each device: kind, state, and (when relevant) content
  (e.g., the fridge shows its current stock)

**EventReport.txt**
- events grouped by: type → source → handled by (who/what resolved the event)
- if an event has no handler in the current configuration, it is marked as UNHANDLED

**ActivityAndUsageReport.txt**
- how many times each person used each device
  (only actual API actions are counted, not “waiting”)

**ConsumptionReport.txt**
- total accumulated consumption for each device
- consumption is tracked by profile (typically ELECTRICITY or WATER;)

## 2) Technical documentation

### 2.2 Domain model (short)

#### House layout
The model follows a simple hierarchy:

- House contains floors
- a floor contains rooms
- rooms contain people and devices

Each entity keeps a reference to its current room (for people) or assigned room (for devices).

#### People and permissions
Each person has a predefined access policy (what they can do and with which device kinds). Permission checks are enforced at runtime via SecuredInteractionProxy.

#### Devices
Every device has:
- a kind (DeviceKind – at least 8 appliance types),
- power state (poweredOn) and a behavioral state (DeviceState),
- a consumption profile (ConsumptionProfile – type, unit, per-tick value),
- optional content (e.g., the fridge stores stock and supports RESTOCK/CONSUME).

Consumption is measured via MeteringDecorator so devices do not need to implement measurement logic themselves.

#### Sports equipment
Sports equipment is managed as a shared resource via SportEquipmentPool:

- a person tries to acquire an item,
- if nothing is available, they do nothing in that tick (they “wait”).

### 2.3 Simulation flow
High-level flow:

- Main calls SimulationEngine.runOneDay()
- the engine runs a loop (1440 ticks):
    1) generates random events (RandomEventGenerator)
    2) lets each person choose between “home activity” and sport (~50/50 via randomness)
    3) performs actions through SmartHomeAPI
    4) aggregates consumption (devices consume only when powered on)

### 2.4 Events and automations
Events are represented by Event and originate either:
- system-wide (EventSource.system(...)), or
- from a device (EventSource.device(...)).

Distribution goes through EventBus. The demo configuration wires several listeners (automations), for example:
- WindAutoCloser – on WIND_ALERT closes windows / retracts blinds (depending on config)
- PowerOutageShutdown – on POWER_OUTAGE turns off non-essential devices
- RestockListener – on “empty fridge” triggers restocking logic

### 2.5 Reports (Visitor)
Reports are generated via a visitor over the house hierarchy:

- the report service traverses the tree (house → floors → rooms → devices/people),
- each report collects its own view of the same structure (configuration, events, usage, consumption).


## 3) Mapping to assignment requirements

- **At least 8 appliance types**: DeviceKind defines 8 kinds (TV, DISHWASHER, WINDOW, WIND_SENSOR, HUMIDITY_SENSOR, FRIDGE, VACUUM_CLEANER, AIR_PURIFIER, IRRIGATION_SYSTEM).
- **Each device placed in a room on a floor (or outdoor)**: loaded from demo_config.json into the hierarchy House → Floor → Room.
- **Interaction through API**: SmartHomeAPI (turnOnDevice, performAction, repairDevice, report generation).
- **System-level control**: listeners in cz.cvut.fel.omo.automation (wind, power outage, restocking).
- **Device state affects future actions**: devices use DeviceState and poweredOn; actions can be blocked by state.
- **Device content**: fridge stock (Fridge.stock) and actions CONSUME/RESTOCK.
- **Member permissions**: AccessPolicy + SecuredInteractionProxy (role-based checks).
- **~50/50 home vs sport + waiting when unavailable**: decision logic in SimulationEngine, shared SportEquipmentPool.
- **Consumption per device via API**: ConsumptionProfile + MeteringDecorator; reported in **ConsumptionReport.txt**.
- **Each entity is in exactly one room at a time**: people move between rooms; devices have an assigned room.
- **Random events + alerts and handling**: RandomEventGenerator + EventBus; exported in **EventReport.txt**.
- **Required reports**: 4 reports matching the assignment (ReportType).

### Prepared demo configuration (minimums from the assignment)
The included demo_config.json contains:
- 6 people
- 20 devices (8 kinds)
- 5 sports equipment items
- 6 rooms + outdoor space


## 4) Design patterns used

- **Facade** – SmartHomeFacade provides a single entry point (SmartHomeAPI) and hides wiring/configuration details.
- **Factory** – DefaultDeviceFactory creates devices with default consumption profiles and baseline setup.
- **Decorator** – DeviceDecorator / MeteringDecorator adds measurement (and other cross-cutting behavior) without changing device classes.
- **Proxy** – SecuredInteractionProxy enforces permissions before forwarding calls to the real device interaction.
- **Observer / Publish–Subscribe** – EventBus, EventListener, and listeners (automations) react to emitted events.
- **State** – DeviceState (e.g., IdleState, CleaningState, DockingState) drives device behavior and allowed transitions.
- **Visitor** – report generation via HouseVisitor over the house hierarchy.
- **Iterator** – HouseIterator provides a safe traversal over the home structure (floors → rooms → devices) without exposing internal collections.
