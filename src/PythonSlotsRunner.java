import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class PythonSlotsRunner {
    private final String scriptPath = "scripts/Slots.py";

    public String runSlotsScript(int money, int betVal) throws IOException, InterruptedException {
        ProcessBuilder pb = new ProcessBuilder(
                "python",
                scriptPath,
                String.valueOf(money),
                String.valueOf(betVal)
        );
        pb.redirectErrorStream(true); 
        Process process = pb.start();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            StringBuilder out = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                out.append(line);
            }
            int exitCode = process.waitFor();
            if (exitCode != 0) {
                throw new IOException("Python script exited with code " + exitCode + ". Output: " + out.toString());
            }
            return out.toString().trim();
        }
    }
}
