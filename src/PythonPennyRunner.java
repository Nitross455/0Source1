import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;

public class PythonPennyRunner {

    private final String scriptPath = "scripts/Penny.py";

    public String runPennyScript(int money, int betVal, int userNum) throws IOException, InterruptedException {
        String[] candidates = {"python3", "python"};
        IOException lastIoEx = null;

        for (String pythonCmd : candidates) {
            ProcessBuilder pb = new ProcessBuilder(
                    pythonCmd,
                    scriptPath,
                    String.valueOf(money),
                    String.valueOf(betVal),
                    String.valueOf(userNum)
            );
            pb.redirectErrorStream(true); 
            try {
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
            } catch (IOException e) {
                lastIoEx = e;
            }
        }

        throw new IOException("Unable to start Python interpreter. Tried: python3, python. Last error: " + (lastIoEx != null ? lastIoEx.getMessage() : "unknown"), lastIoEx);
    }
}