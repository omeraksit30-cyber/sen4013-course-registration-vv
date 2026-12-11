package edu.sen4013.crs;

import edu.sen4013.crs.demo.SampleData;
import edu.sen4013.crs.domain.Student;
import edu.sen4013.crs.service.RegistrationResult;
import edu.sen4013.crs.service.RegistrationService;
import java.io.PrintStream;
import java.util.Locale;

/** CLI entry point: {@code java -jar target/crs.jar demo | help}. */
public final class Main {
    private Main() { }

    public static void main(String[] args) {
        String command = args.length == 0 ? "help" : args[0].toLowerCase(Locale.ROOT);
        PrintStream out = System.out;
        switch (command) {
            case "demo" -> runDemo(out);
            case "help", "-h", "--help" -> printHelp(out);
            default -> {
                out.println("Unknown command: " + args[0]);
                printHelp(out);
                System.exit(2);
            }
        }
    }

    static void printHelp(PrintStream out) {
        out.println("CRS - Course Registration System (SEN4013 V&V project)");
        out.println("Usage: java -jar target/crs.jar <command>");
        out.println("  demo   run the scripted registration story with fictional sample data");
        out.println("  help   show this help");
    }

    static void runDemo(PrintStream out) {
        SampleData data = new SampleData();
        RegistrationService service = data.newService(SampleData.demoClock());
        out.println("CRS demo - clock fixed at " + SampleData.DEMO_NOW + " (Europe/Istanbul)");
        out.println("Registration " + SampleData.OPEN_AT + " .. " + SampleData.CLOSE_AT
                + ", drop deadline " + SampleData.DROP_DEADLINE);
        out.println();
        String format = "%-4s %-8s %-15s %-12s %-10s %-22s %-3s %-9s %s%n";
        out.printf(format, "Step", "Action", "Student", "Section", "Outcome", "Reason", "WL", "Promoted", "Note");
        out.println("-".repeat(130));
        int step = 1;
        for (SampleData.Step s : SampleData.story()) {
            RegistrationResult r = "drop".equals(s.action())
                    ? service.drop(s.studentId(), s.sectionId())
                    : service.register(s.studentId(), s.sectionId());
            out.printf(format, step++, s.action(), name(data, s.studentId()), s.sectionId(), r.outcome(),
                    r.reason() == null ? "-" : r.reason(),
                    r.waitlistPosition() == 0 ? "-" : String.valueOf(r.waitlistPosition()),
                    r.promotedStudentId().map(id -> name(data, id).split(" ")[0]).orElse("-"), s.note());
        }
        out.println();
        out.println("Final state per student");
        String f2 = "%-15s %-12s %-6s %-11s %-6s %-8s %12s  %s%n";
        out.printf(f2, "Student", "Standing", "GPA", "Scholarship", "Limit", "Credits", "Tuition", "Active entries");
        out.println("-".repeat(130));
        for (Student st : data.students.findAll()) {
            out.printf(f2, st.fullName(), service.standingOf(st.id()),
                    service.gpaOf(st.id()).map(Object::toString).orElse("-"), st.scholarshipPercent() + "%",
                    service.creditLimitOf(st.id()), service.enrolledCredits(st.id()), service.tuitionOf(st.id()),
                    service.enrollmentsOf(st.id()));
        }
    }

    private static String name(SampleData data, String id) {
        return data.students.findById(id).map(Student::fullName).orElse(id);
    }
}
