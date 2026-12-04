package ca.uregina.library;

import ca.uregina.library.controller.LibraryController;
import ca.uregina.library.model.EligibilityChecker;
import ca.uregina.library.model.FileLibraryRepository;
import ca.uregina.library.model.FineCalculator;
import ca.uregina.library.model.LoanService;
import ca.uregina.library.model.PinAuthenticator;
import ca.uregina.library.view.ConsoleView;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Clock;
import java.util.Scanner;

/**
 * Entry point. Wires the Model, View and Controller together and starts the menu.
 * Data is stored in the "data" folder next to where the program is run.
 */
public class Main {

    /** PIN used the first time the program runs, before a PIN file exists. */
    static final String DEFAULT_PIN = "1234";

    public static void main(String[] args) throws IOException {
        Path dataDir = Paths.get("data");
        if (args.length == 2 && args[0].equals("--set-pin")) {
            setPin(dataDir, args[1]);
            return;
        }
        FileLibraryRepository repo = new FileLibraryRepository(dataDir);
        PinAuthenticator auth = new PinAuthenticator(loadPinHash(dataDir));
        LoanService loans = new LoanService(repo, Clock.systemDefaultZone(),
                new EligibilityChecker(), new FineCalculator());
        ConsoleView view = new ConsoleView(new Scanner(System.in, StandardCharsets.UTF_8), System.out);
        new LibraryController(view, loans, repo, auth).run();
    }

    /** Replaces the librarian PIN. Only the hash of the new PIN is saved. */
    private static void setPin(Path dataDir, String newPin) throws IOException {
        if (!newPin.matches("\\d{4,8}")) {
            System.out.println("ERROR: PIN must be 4 to 8 digits");
            return;
        }
        Files.createDirectories(dataDir);
        Files.writeString(dataDir.resolve("librarian.pin"), PinAuthenticator.hash(newPin));
        System.out.println("OK: Librarian PIN changed");
    }

    /** Reads the stored PIN hash, creating it from the default PIN on first run. */
    private static String loadPinHash(Path dataDir) throws IOException {
        Path pinFile = dataDir.resolve("librarian.pin");
        if (!Files.exists(pinFile)) {
            Files.writeString(pinFile, PinAuthenticator.hash(DEFAULT_PIN));
            System.out.println("First run: librarian PIN set to " + DEFAULT_PIN
                    + ". Change it with: java -cp target/classes ca.uregina.library.Main --set-pin NEWPIN");
        }
        return Files.readString(pinFile).trim();
    }
}
