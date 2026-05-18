import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class PythonChickenRunner {

    private final String scriptPath = "scripts/Chicken.py";

    public String runChickenScript(int money, int betVal, String hardness, String election, double currentMult, String path) throws IOException, InterruptedException {
        ProcessBuilder pb = new ProcessBuilder(
                "python",
                scriptPath,
                String.valueOf(money),
                String.valueOf(betVal),
                hardness,
                election,
                String.valueOf(currentMult),
                path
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