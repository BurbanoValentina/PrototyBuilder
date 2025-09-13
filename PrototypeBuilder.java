import java.util.*;

public class PrototypeBuilder {

    // Code with prototype
    public static abstract class VehiclePlan implements Cloneable {
        protected String name;
        protected String structure;
        protected String engine;
        protected List<String> sensors;
        protected String software;
        protected String payload;
        protected String shape;   

        public VehiclePlan(String name) {
            this.name = name;
            this.sensors = new ArrayList<>();
        }

        public VehiclePlan(VehiclePlan other) {
            this.name = other.name;
            this.structure = other.structure;
            this.engine = other.engine;
            this.sensors = new ArrayList<>(other.sensors);
            this.software = other.software;
            this.payload = other.payload;
            this.shape = other.shape;   
        }

        @Override
        public VehiclePlan clone() {
            try {
                VehiclePlan copy = (VehiclePlan) super.clone();
                copy.sensors = new ArrayList<>(this.sensors);
                return copy;
            } catch (CloneNotSupportedException e) {
                throw new AssertionError(e);
            }
        }

        public String getName() { return name; }
        public String getStructure() { return structure; }
        public String getEngine() { return engine; }
        public List<String> getSensors() { return Collections.unmodifiableList(sensors); }
        public String getSoftware() { return software; }
        public String getPayload() { return payload; }
        public String getShape() { return shape; }   

        public void setName(String name) { this.name = name; }
        public void setStructure(String structure) { this.structure = structure; }
        public void setEngine(String engine) { this.engine = engine; }
        public void addSensor(String sensor) { this.sensors.add(sensor); }
        public void setSoftware(String software) { this.software = software; }
        public void setPayload(String payload) { this.payload = payload; }
        public void setShape(String shape) { this.shape = shape; }   // <-- SETTER

        public abstract String type();

        @Override
        public String toString() {
            return String.format(Locale.US,
                    "[%s] %s\n  - Shape: %s\n  - Structure: %s\n  - Engine: %s\n  - Sensors: %s\n  - Software: %s\n  - Payload: %s\n",
                    type(), name, shape, structure, engine, sensors, software, payload);
        }
    }

    public static class SatellitePlan extends VehiclePlan {
        public SatellitePlan(String name) { super(name); }
        public SatellitePlan(SatellitePlan other) { super(other); }
        @Override public String type() { return "Satellite"; }
        @Override public SatellitePlan clone() { return (SatellitePlan) super.clone(); }
    }

    public static class DronePlan extends VehiclePlan {
        public DronePlan(String name) { super(name); }
        public DronePlan(DronePlan other) { super(other); }
        @Override public String type() { return "Drone"; }
        @Override public DronePlan clone() { return (DronePlan) super.clone(); }
    }

    public static class PrototypeRegistry {
        private final Map<String, VehiclePlan> registry = new HashMap<>();

        public void register(String key, VehiclePlan plan) {
            registry.put(key, plan);
        }

        public VehiclePlan cloneOf(String key) {
            VehiclePlan plan = registry.get(key);
            if (plan == null) throw new IllegalArgumentException("Prototype not found: " + key);
            return plan.clone();
        }

        public Set<String> keys() { return registry.keySet(); }
    }

    // Builder interface
    public interface VehicleBuilder<T extends VehiclePlan> {
        VehicleBuilder<T> reset(String name);
        VehicleBuilder<T> withStructure(String structure);
        VehicleBuilder<T> withEngine(String engine);
        VehicleBuilder<T> addSensor(String sensor);
        VehicleBuilder<T> withSoftware(String software);
        VehicleBuilder<T> withPayload(String payload);
        VehicleBuilder<T> withShape(String shape);   
        T build();
    }

    // SatelliteBuilder
    public static class SatelliteBuilder implements VehicleBuilder<SatellitePlan> {
        private SatellitePlan current;

        @Override
        public SatelliteBuilder reset(String name) {
            this.current = new SatellitePlan(name);
            return this;
        }

        @Override public SatelliteBuilder withStructure(String structure) { current.setStructure(structure); return this; }
        @Override public SatelliteBuilder withEngine(String engine) { current.setEngine(engine); return this; }
        @Override public SatelliteBuilder addSensor(String sensor) { current.addSensor(sensor); return this; }
        @Override public SatelliteBuilder withSoftware(String software) { current.setSoftware(software); return this; }
        @Override public SatelliteBuilder withPayload(String payload) { current.setPayload(payload); return this; }
        @Override public SatelliteBuilder withShape(String shape) { current.setShape(shape); return this; }

        @Override
        public SatellitePlan build() {
            Objects.requireNonNull(current.getStructure(), "Structure required");
            Objects.requireNonNull(current.getEngine(), "Engine required");
            Objects.requireNonNull(current.getSoftware(), "Software required");
            return current;
        }
    }

    // DroneBuilder
    public static class DroneBuilder implements VehicleBuilder<DronePlan> {
        private DronePlan current;

        @Override
        public DroneBuilder reset(String name) {
            this.current = new DronePlan(name);
            return this;
        }

        @Override public DroneBuilder withStructure(String structure) { current.setStructure(structure); return this; }
        @Override public DroneBuilder withEngine(String engine) { current.setEngine(engine); return this; }
        @Override public DroneBuilder addSensor(String sensor) { current.addSensor(sensor); return this; }
        @Override public DroneBuilder withSoftware(String software) { current.setSoftware(software); return this; }
        @Override public DroneBuilder withPayload(String payload) { current.setPayload(payload); return this; }
        @Override public DroneBuilder withShape(String shape) { current.setShape(shape); return this; }

        @Override
        public DronePlan build() {
            Objects.requireNonNull(current.getStructure(), "Structure required");
            Objects.requireNonNull(current.getEngine(), "Engine required");
            Objects.requireNonNull(current.getSoftware(), "Software required");
            return current;
        }
    }

    public static class MissionDirector {
        public SatellitePlan buildEarthObservationCubeSat(SatelliteBuilder b, String name) {
            return b.reset(name)
                    .withShape("Cube")   // <-- USANDO SHAPE
                    .withStructure("6U Cube Aluminum 6061 + CFRP")
                    .withEngine("Micro-ion propulsion 5 mN")
                    .addSensor("Multispectral Camera (VIS/NIR)")
                    .addSensor("GPS + Star Tracker")
                    .withSoftware("RTOS v3.2 + ADCS")
                    .withPayload("X-Band Downlink 20W")
                    .build();
        }

        public DronePlan buildInspectionUAV(DroneBuilder b, String name) {
            return b.reset(name)
                    .withShape("Quadcopter")   // <-- USANDO SHAPE
                    .withStructure("Quadcopter CFRP 450mm")
                    .withEngine("Brushless motors 2212 + ESC 30A")
                    .addSensor("Lidar 16 channels")
                    .addSensor("IMU + GPS RTK")
                    .withSoftware("PX4 Autopilot 1.14")
                    .withPayload("4K Camera gimbal 3-axis")
                    .build();
        }
    }

    // MAIN
    public static void main(String[] args) {
        PrototypeRegistry registry = new PrototypeRegistry();

        SatellitePlan cubeSatStd = new SatellitePlan("CubeSat-EO-Std");
        cubeSatStd.setShape("Cube"); 
        cubeSatStd.setStructure("6U Cube Aluminum 6061 + CFRP");
        cubeSatStd.setEngine("Micro-ion propulsion 5 mN");
        cubeSatStd.addSensor("Multispectral Camera (VIS/NIR)");
        cubeSatStd.addSensor("Star Tracker");
        cubeSatStd.setSoftware("RTOS v3.2 + ADCS");
        cubeSatStd.setPayload("X-Band Downlink 20W");
        registry.register("CUBESAT_STD", cubeSatStd);

        DronePlan uavStd = new DronePlan("UAV-Inspection-Std");
        uavStd.setShape("Quadcopter");  
        uavStd.setStructure("Quadcopter CFRP 450mm");
        uavStd.setEngine("Brushless motors 2212 + ESC 30A");
        uavStd.addSensor("IMU + GPS");
        uavStd.addSensor("FPV Camera");
        uavStd.setSoftware("PX4 Autopilot 1.13");
        uavStd.setPayload("2-axis Gimbal");
        registry.register("UAV_STD", uavStd);

        SatellitePlan satClone = (SatellitePlan) registry.cloneOf("CUBESAT_STD");
        satClone.setName("NASA-CLONE-EO-01");
        satClone.addSensor("Thermal LWIR");

        DronePlan droneClone = (DronePlan) registry.cloneOf("UAV_STD");
        droneClone.setName("NASA-CLONE-UAV-01");
        droneClone.setPayload("4K Camera + 3-axis Gimbal");

        SatelliteBuilder satBuilder = new SatelliteBuilder();
        DroneBuilder droneBuilder = new DroneBuilder();
        MissionDirector director = new MissionDirector();

        SatellitePlan customSat = satBuilder
                .reset("AQUILA-1")
                .withShape("Bus")   
                .withStructure("12U Bus Aluminum + CFRP + deployable panels")
                .withEngine("Hall electric propulsion 50 mN")
                .addSensor("X-band SAR")
                .addSensor("Microwave Radiometer")
                .withSoftware("RTOS v4.0 + Onboard Autonomy + Advanced ADCS")
                .withPayload("Ka-Band Link 60W + onboard compression")
                .build();

        SatellitePlan cubeSatRecipe = director.buildEarthObservationCubeSat(satBuilder, "GAIA-EO");
        DronePlan inspectionUAV = director.buildInspectionUAV(droneBuilder, "ARGUS-UAV");

        // Output
        System.out.println(" PROTOTYPE (cloned) ");
        System.out.println(satClone);
        System.out.println(droneClone);

        System.out.println(" BUILDER (custom) ");
        System.out.println(customSat);
        System.out.println(cubeSatRecipe);
        System.out.println(inspectionUAV);
    }
}

