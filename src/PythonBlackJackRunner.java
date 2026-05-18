import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class PythonBlackJackRunner {

    private final String scriptPath = "scripts/BlackJack.py";

    public String runBlackjackStart(int money, int bet) throws IOException, InterruptedException {
        ProcessBuilder pb = new ProcessBuilder(
                "python",
                scriptPath,
                "start",
                String.valueOf(money),
                String.valueOf(bet)
        );
        pb.redirectErrorStream(true);
        Process process = pb.start();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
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

    public String runBlackjackStep(String sessionId, String action) throws IOException, InterruptedException {
        ProcessBuilder pb = new ProcessBuilder(
                "python",
                scriptPath,
                "step",
                sessionId,
                action
        );
        pb.redirectErrorStream(true);
        Process process = pb.start();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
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
