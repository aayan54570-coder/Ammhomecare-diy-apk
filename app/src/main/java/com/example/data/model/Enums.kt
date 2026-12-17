package com.example.data.model

enum class WorkspaceMode {
    CUSTOMER,
    TECHNICIAN
}

data class ServiceOffering(
    val id: String,
    val title: String,
    val description: String,
    val priceInr: Double,
    val tag: String
)

enum class ApplianceCategory(
    val displayName: String,
    val shortLabel: String,
    val baseDiagnosticFee: Double,
    val sampleBrands: List<String>,
    val tagline: String
) {
    AC_REPAIR(
        displayName = "AC Service & Repair",
        shortLabel = "AC",
        baseDiagnosticFee = 499.0,
        sampleBrands = listOf(
            "Daikin Split Inverter 1.5T",
            "LG Dual Inverter 1.5T",
            "Voltas 5-Star Split AC",
            "O General Window / Split",
            "Mitsubishi Heavy Duty"
        ),
        tagline = "Foam-jet service, gas refill, PCB & cooling repair"
    ),
    FRIDGE_REPAIR(
        displayName = "Fridge & Refrigerator",
        shortLabel = "Fridge",
        baseDiagnosticFee = 499.0,
        sampleBrands = listOf(
            "LG Side-by-Side Inverter",
            "Samsung Convertible Frost-Free",
            "Whirlpool Intellifresh",
            "Bosch Double-Door",
            "Sub-Zero Built-In"
        ),
        tagline = "Gas charging, compressor, defrost & gasket repair"
    ),
    WASHING_MACHINE(
        displayName = "Washing Machine",
        shortLabel = "Washing",
        baseDiagnosticFee = 499.0,
        sampleBrands = listOf(
            "LG Front Load Direct Drive",
            "Bosch Serie 6 Front Load",
            "IFB Senator Front Load",
            "Samsung EcoBubble",
            "Whirlpool Top Load"
        ),
        tagline = "Drum descale, motor, drain pump & PCB repair"
    ),
    WATER_PURIFIER(
        displayName = "RO & Water Purifier",
        shortLabel = "RO / Water",
        baseDiagnosticFee = 399.0,
        sampleBrands = listOf(
            "Kent Grand+ RO",
            "Aquaguard Marvel UV+RO",
            "Pureit Ultima",
            "Pentair Whole-Home"
        ),
        tagline = "Filter & membrane change, TDS check & leak fix"
    ),
    KITCHEN_APPLIANCES(
        displayName = "Microwave & Kitchen",
        shortLabel = "Kitchen",
        baseDiagnosticFee = 499.0,
        sampleBrands = listOf(
            "IFB Convection Microwave",
            "Samsung Solo / Grill",
            "Miele Built-In Coffee",
            "Faber Auto-Clean Chimney"
        ),
        tagline = "Magnetron, heating coil, chimney & espresso care"
    )
}

object ServiceOfferingCatalog {
    fun offeringsFor(category: ApplianceCategory): List<ServiceOffering> = when (category) {
        ApplianceCategory.AC_REPAIR -> listOf(
            ServiceOffering(
                id = "ac_foam_service",
                title = "Foam-Jet AC Deep Service",
                description = "Indoor & outdoor coil foam wash, filter scrub, drain flush & cooling check",
                priceInr = 599.0,
                tag = "BESTSELLER"
            ),
            ServiceOffering(
                id = "ac_gas_refill",
                title = "AC Gas Refill & Leak Test",
                description = "Nitrogen pressure leak check + full R32 / R410A refrigerant top-up",
                priceInr = 2499.0,
                tag = "WARRANTY 90D"
            ),
            ServiceOffering(
                id = "ac_repair_check",
                title = "AC Not Cooling / PCB & Repair",
                description = "Complete diagnostic for no cooling, compressor trip, capacitor or PCB error",
                priceInr = 499.0,
                tag = "INSPECTION"
            ),
            ServiceOffering(
                id = "ac_water_leak",
                title = "AC Water Leakage & Drain Fix",
                description = "High-pressure drain pipe clearing, tray alignment & insulation wrap",
                priceInr = 649.0,
                tag = "SAME DAY"
            ),
            ServiceOffering(
                id = "ac_install",
                title = "Split / Window AC Installation",
                description = "Wall mounting, copper piping connection, vacuuming & trial run",
                priceInr = 1499.0,
                tag = "SETUP"
            )
        )

        ApplianceCategory.FRIDGE_REPAIR -> listOf(
            ServiceOffering(
                id = "fridge_checkup",
                title = "Fridge Cooling & Diagnostic Visit",
                description = "Single, double-door or side-by-side cooling check & fault quote",
                priceInr = 499.0,
                tag = "INSPECTION"
            ),
            ServiceOffering(
                id = "fridge_gas",
                title = "Fridge Gas Charging & Seal",
                description = "Evaporator vacuuming, R600a/R134a gas charge & capillary flush",
                priceInr = 1899.0,
                tag = "WARRANTY 90D"
            ),
            ServiceOffering(
                id = "fridge_defrost",
                title = "Over-Freezing / Defrost Repair",
                description = "Bimetal thermostat, defrost heater, damper & fan motor testing",
                priceInr = 899.0,
                tag = "POPULAR"
            ),
            ServiceOffering(
                id = "fridge_compressor",
                title = "Compressor, Relay & PCB Service",
                description = "Inverter board, relay & overload protector testing and replacement",
                priceInr = 1450.0,
                tag = "EXPERT"
            ),
            ServiceOffering(
                id = "fridge_gasket",
                title = "Door Gasket & Alignment Fix",
                description = "Magnetic seal replacement and hinge leveling for zero air leak",
                priceInr = 799.0,
                tag = "SEAL FIX"
            )
        )

        ApplianceCategory.WASHING_MACHINE -> listOf(
            ServiceOffering(
                id = "wm_descale",
                title = "Full Drum Descale & Deep Service",
                description = "Limescale flush, detergent tray clean, inlet filter & spin balance",
                priceInr = 699.0,
                tag = "BESTSELLER"
            ),
            ServiceOffering(
                id = "wm_not_spinning",
                title = "Not Spinning / Motor Repair",
                description = "Front or top load drum motor, belt, clutch & carbon brush check",
                priceInr = 499.0,
                tag = "INSPECTION"
            ),
            ServiceOffering(
                id = "wm_drain_fix",
                title = "Water Drain & Inlet Valve Repair",
                description = "Drain pump clog removal, solenoid valve & hose leak repair",
                priceInr = 849.0,
                tag = "SAME DAY"
            ),
            ServiceOffering(
                id = "wm_vibration",
                title = "Heavy Noise & Shock Absorber Fix",
                description = "Drum bearing inspection, damper struts & leveling calibration",
                priceInr = 1199.0,
                tag = "NOISE FIX"
            ),
            ServiceOffering(
                id = "wm_pcb",
                title = "Error Code & PCB Board Repair",
                description = "Digital display, door lock switch & main control board repair",
                priceInr = 1299.0,
                tag = "WARRANTY 90D"
            )
        )

        ApplianceCategory.WATER_PURIFIER -> listOf(
            ServiceOffering(
                id = "ro_service",
                title = "RO Full Filter Kit & TDS Tune",
                description = "Sediment, carbon & post-carbon filter service + TDS calibration",
                priceInr = 1499.0,
                tag = "POPULAR"
            ),
            ServiceOffering(
                id = "ro_repair",
                title = "RO Low Flow / Leak Inspection",
                description = "Booster pump pressure check, float valve & membrane audit",
                priceInr = 399.0,
                tag = "INSPECTION"
            )
        )

        ApplianceCategory.KITCHEN_APPLIANCES -> listOf(
            ServiceOffering(
                id = "kitchen_microwave",
                title = "Microwave Heating & Magnetron Fix",
                description = "High-voltage diode, capacitor, touch pad & turntable repair",
                priceInr = 499.0,
                tag = "INSPECTION"
            ),
            ServiceOffering(
                id = "kitchen_chimney",
                title = "Chimney Deep Degrease & Motor Care",
                description = "Baffle filter thermal wash, blower degrease & suction check",
                priceInr = 899.0,
                tag = "DEEP CLEAN"
            )
        )
    }
}

enum class JobStatus(
    val label: String,
    val stepIndex: Int
) {
    BOOKED("Booking Confirmed", 0),
    ASSIGNED("Technician Assigned", 1),
    EN_ROUTE("En Route", 2),
    ON_SITE("On Site", 3),
    DIAGNOSING("Diagnosing", 4),
    IN_PROGRESS("Repair In Progress", 5),
    COMPLETED("Service Completed", 6);

    fun nextStatus(): JobStatus? = when (this) {
        BOOKED -> ASSIGNED
        ASSIGNED -> EN_ROUTE
        EN_ROUTE -> ON_SITE
        ON_SITE -> DIAGNOSING
        DIAGNOSING -> IN_PROGRESS
        IN_PROGRESS -> COMPLETED
        COMPLETED -> null
    }
}

enum class PaymentStatus(val label: String) {
    PENDING("Pending Service"),
    INVOICE_READY("Invoice Ready"),
    PAID("Settled")
}

enum class PaymentMethod(val displayName: String, val subtitle: String) {
    GOOGLE_PAY("UPI / Google Pay", "Instant UPI & biometric checkout"),
    CONCIERGE_CARD("Amex / HDFC Infinia •••• 1004", "Preferred residence card"),
    ESTATE_BILLING("Private Estate Ledger", "Consolidated monthly INR statement")
}

data class ChecklistTemplateItem(
    val title: String,
    val specification: String,
    val defaultReading: String
)

object ApplianceChecklistCatalog {
    fun templatesFor(category: ApplianceCategory): List<ChecklistTemplateItem> = when (category) {
        ApplianceCategory.AC_REPAIR -> listOf(
            ChecklistTemplateItem("Indoor Evaporator & Blower Wash", "Foam-jet coil & blower fin sanitation", "Cleaned"),
            ChecklistTemplateItem("Outdoor Condenser & Fan Flush", "Clear condenser fins & verify airflow", "Optimal"),
            ChecklistTemplateItem("Refrigerant Pressure (R32/R410A)", "Target suction 115–135 PSI", "124 PSI"),
            ChecklistTemplateItem("Drain Line Flush & Insulation", "Pressurized drain clear & zero drip", "Cleared"),
            ChecklistTemplateItem("Grill Air Temp Drop Check", "Target 12°C–16°C ambient delta", "14.2°C Drop")
        )
        ApplianceCategory.FRIDGE_REPAIR -> listOf(
            ChecklistTemplateItem("Compressor Amp Draw & Relay", "Nominal load 0.9A – 1.6A", "1.22 A"),
            ChecklistTemplateItem("Condenser Coil Dust Extraction", "Clear rear coil & cooling fan", "Clear"),
            ChecklistTemplateItem("Freezer & Fresh Zone Calibration", "Target -18°C / +3°C", "-18°C / 3°C"),
            ChecklistTemplateItem("Defrost Heater & Bimetal Check", "Continuity & drain pan clear", "Verified"),
            ChecklistTemplateItem("Magnetic Door Gasket Seal Test", "Full 4-side vacuum seal hold", "Tight Seal")
        )
        ApplianceCategory.WASHING_MACHINE -> listOf(
            ChecklistTemplateItem("Inlet Solenoid & Mesh Filter", "Static water pressure 45–65 PSI", "54 PSI"),
            ChecklistTemplateItem("Drain Pump & Coin Trap Clear", "Impeller spin & hose flow test", "Cleared"),
            ChecklistTemplateItem("Drum Descale & Spider Balance", "Zero radial play at 1200 RPM", "Smooth"),
            ChecklistTemplateItem("Heating Element & NTC Sensor", "Target coil resistance 24–28 Ω", "26.4 Ω"),
            ChecklistTemplateItem("Spin Vibration & Door Lock Check", "Shock absorbers & interlock verified", "Balanced")
        )
        ApplianceCategory.WATER_PURIFIER -> listOf(
            ChecklistTemplateItem("Raw vs Pure TDS Reading", "Target output 45–85 ppm TDS", "62 ppm"),
            ChecklistTemplateItem("Booster Pump Output Pressure", "Target 70–85 PSI pre-membrane", "78 PSI"),
            ChecklistTemplateItem("Sediment & Carbon Block Flush", "Zero black carbon bleed", "Flushed"),
            ChecklistTemplateItem("UV Chamber & Auto-Shutoff Test", "Float switch & tank cutoff active", "Verified"),
            ChecklistTemplateItem("Pipe Joints & Elbow Leak Audit", "Dry test under full tank pressure", "Zero Leak")
        )
        ApplianceCategory.KITCHEN_APPLIANCES -> listOf(
            ChecklistTemplateItem("Power Supply & Thermal Fuse", "Steady voltage & continuity check", "230V OK"),
            ChecklistTemplateItem("Heating / Magnetron Output Test", "Verify full thermal cycle response", "Nominal"),
            ChecklistTemplateItem("Filter / Fan & Exhaust Airflow", "Clear grease & verify RPM", "Cleared"),
            ChecklistTemplateItem("Door Interlock & Control Panel", "All touch/tactile keys responsive", "Verified"),
            ChecklistTemplateItem("Safety Earthing & Insulation", "Megger insulation > 50 MΩ", "Passed")
        )
    }
}
