import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.File;
import java.io.BufferedWriter;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.List;

public class PythonMinesweeperRunner {
    private Process process;
    private BufferedWriter writer;
    private BufferedReader reader;

    private final String scriptPath = "scripts/Minesweeper.py";

    public PythonMinesweeperRunner() throws IOException {
        String workingDir = System.getProperty("user.dir");
        File scriptFile = null;


        File file = new File(scriptPath);
        if (file.exists()) {
            scriptFile = file;
        }
        file = new File(workingDir, scriptPath);
        if (file.exists()) {
            scriptFile = file;
        }
    

        if (scriptFile == null) {
            throw new IOException("Script no encontrado. Busqué: " + scriptPath + " desde " + workingDir);
        }

        String absoluteScriptPath = scriptFile.getAbsolutePath();
        String[] pythonCandidates = {"python3", "python"};
        IOException lastIoEx = null;

        for (String pythonCmd : pythonCandidates) {
            ProcessBuilder pb = new ProcessBuilder(pythonCmd, absoluteScriptPath);
            pb.redirectErrorStream(true);
            try {
                process = pb.start();
                writer = new BufferedWriter(new OutputStreamWriter(process.getOutputStream()));
                reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
                return; // Success, exit the loop
            } catch (IOException e) {
                lastIoEx = e;
                // try next candidate
            }
        }

        throw new IOException("Unable to start Python interpreter. Tried: python3, python. Last error: " + (lastIoEx != null ? lastIoEx.getMessage() : "unknown"), lastIoEx);
    }

    public List<String> enviarComando(String comando) throws IOException {
        writer.write(comando + "\n");
        writer.flush(); 

        List<String> respuesta = new ArrayList<>();
        String line;
        while ((line = reader.readLine()) != null) {
            if (line.equals("FIN_TURNO")) {
                return respuesta;
            }
            respuesta.add(line);
        }

        throw new IOException("El proceso Python terminó antes de completar la respuesta. Salida parcial: " + String.join("\n", respuesta));
    }
    
    public void cerrarProceso() {
        if (process != null) {
            process.destroy();
        }
    }
}

