package pharmacyprescription;

/**
 * One clinical prescription stored in the array-based priority queue.
 * Urgency is numeric: 3 = High/Emergency, 2 = Medium, 1 = Low.
 */
public class Prescription {

    private final String prescriptionId;
    private final String prescriberName;
    private final String prescriberLicense;
    private final String patientName;
    private final String patientAgeSex;
    private final String patientContact;
    private final String dateWritten;
    private final String medication;
    private final String strength;
    private final String dosageForm;
    private final String quantity;
    private final String directions;
    private final String refillInstructions;
    private final String electronicSignature;
    private final int urgencyLevel;

    public Prescription(
            String prescriptionId,
            String prescriberName,
            String prescriberLicense,
            String patientName,
            String patientAgeSex,
            String patientContact,
            String dateWritten,
            String medication,
            String strength,
            String dosageForm,
            String quantity,
            String directions,
            String refillInstructions,
            String electronicSignature,
            int urgencyLevel) {
        this.prescriptionId = prescriptionId;
        this.prescriberName = prescriberName;
        this.prescriberLicense = prescriberLicense;
        this.patientName = patientName;
        this.patientAgeSex = patientAgeSex;
        this.patientContact = patientContact;
        this.dateWritten = dateWritten;
        this.medication = medication;
        this.strength = strength;
        this.dosageForm = dosageForm;
        this.quantity = quantity;
        this.directions = directions;
        this.refillInstructions = refillInstructions;
        this.electronicSignature = electronicSignature;
        this.urgencyLevel = urgencyLevel;
    }

    public String getPrescriptionId() {
        return prescriptionId;
    }

    public String getPatientName() {
        return patientName;
    }

    public String getMedication() {
        return medication;
    }

    public int getUrgencyLevel() {
        return urgencyLevel;
    }

    public String getUrgencyLabel() {
        if (urgencyLevel >= 3) {
            return "3 - High/Emergency";
        }
        if (urgencyLevel == 2) {
            return "2 - Medium";
        }
        return "1 - Low";
    }

    /**
     * Confirms the medication name, strength, and directions can actually be read.
     * Returns null when the order is safe to store, or a message describing what failed.
     */
    public static String safetyCheck(String medication, String strength, String directions) {
        StringBuilder problems = new StringBuilder();
        if (!isReadableMedication(medication)) {
            problems.append("- Medication name must contain readable letters (not blank or symbols only).\n");
        }
        if (!isReadableStrength(strength)) {
            problems.append("- Strength must include a number and a unit, such as 500 mg.\n");
        }
        if (!isReadableDirections(directions)) {
            problems.append("- Directions (Sig) must be readable words, not blank or symbols only.\n");
        }
        if (problems.length() == 0) {
            return null;
        }
        return "Safety check failed. Confirm a readable medication name, strength, and directions:\n\n"
                + problems;
    }

    public static boolean isReadableMedication(String value) {
        return countLetters(value) >= 3 && letterRatio(value) >= 0.5;
    }

    public static boolean isReadableStrength(String value) {
        if (value == null) {
            return false;
        }
        String trimmed = value.trim();
        boolean digit = false;
        boolean letter = false;
        for (int i = 0; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);
            if (Character.isDigit(c)) {
                digit = true;
            } else if (Character.isLetter(c)) {
                letter = true;
            } else if (c != ' ' && c != '.' && c != '/' && c != '-') {
                return false;
            }
        }
        return digit && letter;
    }

    public static boolean isReadableDirections(String value) {
        if (value == null) {
            return false;
        }
        String trimmed = value.trim();
        return trimmed.indexOf(' ') > 0 && countLetters(trimmed) >= 8 && letterRatio(trimmed) >= 0.4;
    }

    public static boolean isFullName(String value) {
        if (value == null) {
            return false;
        }
        String trimmed = value.trim();
        int space = trimmed.indexOf(' ');
        if (space <= 0) {
            return false;
        }
        String rest = trimmed.substring(space).trim();
        return countLetters(trimmed.substring(0, space)) >= 1 && countLetters(rest) >= 1;
    }

    public String toSheet() {
        StringBuilder sheet = new StringBuilder();
        sheet.append("================================================\n");
        sheet.append("           PHARMACY PRESCRIPTION SHEET\n");
        sheet.append("================================================\n");
        sheet.append(line("Prescription ID", prescriptionId));
        sheet.append(line("Date written", dateWritten));
        sheet.append(line("Urgency", getUrgencyLabel()));
        sheet.append('\n');
        sheet.append("PRESCRIBER\n");
        sheet.append(line("Full name", prescriberName));
        sheet.append(line("License / Reg #", prescriberLicense));
        sheet.append(line("E-signature", "Verified - " + electronicSignature));
        sheet.append('\n');
        sheet.append("PATIENT\n");
        sheet.append(line("Full name", patientName));
        sheet.append(line("Age / Sex", patientAgeSex));
        sheet.append(line("Contact", patientContact));
        sheet.append('\n');
        sheet.append("MEDICATION ORDER\n");
        sheet.append(line("Generic name", medication));
        sheet.append(line("Strength", strength));
        sheet.append(line("Dosage form", dosageForm));
        sheet.append(line("Quantity", quantity));
        sheet.append('\n');
        sheet.append("DIRECTIONS FOR USE (SIG)\n");
        sheet.append(directions).append("\n\n");
        sheet.append("REFILL INSTRUCTIONS\n");
        sheet.append(refillInstructions).append("\n\n");
        sheet.append("SAFETY CHECK\n");
        sheet.append("Medication name, strength, and directions: Readable\n");
        sheet.append("================================================\n");
        return sheet.toString();
    }

    @Override
    public String toString() {
        return toSheet();
    }

    private static String line(String label, String value) {
        StringBuilder padded = new StringBuilder(label);
        while (padded.length() < 16) {
            padded.append(' ');
        }
        padded.append(": ");
        padded.append(value == null ? "" : value);
        padded.append('\n');
        return padded.toString();
    }

    private static int countLetters(String value) {
        if (value == null) {
            return 0;
        }
        int count = 0;
        for (int i = 0; i < value.length(); i++) {
            if (Character.isLetter(value.charAt(i))) {
                count++;
            }
        }
        return count;
    }

    private static double letterRatio(String value) {
        if (value == null) {
            return 0;
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            return 0;
        }
        return (double) countLetters(trimmed) / trimmed.length();
    }
}
