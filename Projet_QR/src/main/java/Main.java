import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.qrcode.QRCodeWriter;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

public class Main {

    private static final String DEFAULT_API_URL =
            "http://localhost:8080/test_framework/api/patients";
    private static final String DEFAULT_PATIENT_DETAIL_URL =
            "http://localhost:8080/test_framework/patient";
    private static final Path QR_OUTPUT_DIRECTORY =
            Path.of("/usr/local/cdn/patient");
    private static final int QR_SIZE = 300;

    public static void main(String[] args)
            throws IOException, InterruptedException, WriterException {
        String apiUrl = environmentOrDefault(
                "PATIENTS_API_URL",
                DEFAULT_API_URL
        );
        String patientDetailUrl = environmentOrDefault(
                "PATIENT_DETAIL_URL_BASE",
                DEFAULT_PATIENT_DETAIL_URL
        );

        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(apiUrl))
                .timeout(Duration.ofSeconds(20))
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );
        if (response.statusCode() != 200) {
            throw new IOException(
                    "L'API patients a répondu avec le statut HTTP "
                            + response.statusCode()
            );
        }

        JsonArray patients;
        try {
            JsonElement json = JsonParser.parseString(response.body());
            if (!json.isJsonArray()) {
                throw new IOException(
                        "La réponse de l'API n'est pas une liste JSON."
                );
            }
            patients = json.getAsJsonArray();
        } catch (JsonParseException e) {
            throw new IOException("La réponse de l'API n'est pas du JSON valide.", e);
        }

        int generated = 0;
        for (int index = 0; index < patients.size(); index++) {
            JsonElement patient = patients.get(index);
            if (!patient.isJsonObject()
                    || !patient.getAsJsonObject().has("id")
                    || !patient.getAsJsonObject().get("id").isJsonPrimitive()) {
                throw new IOException(
                        "Le patient à la position " + index + " n'a pas d'identifiant valide."
                );
            }

            long id;
            try {
                id = patient.getAsJsonObject().get("id").getAsLong();
            } catch (NumberFormatException e) {
                throw new IOException(
                        "L'identifiant du patient à la position " + index + " est invalide.",
                        e
                );
            }
            if (id <= 0) {
                throw new IOException(
                        "L'identifiant du patient à la position " + index + " doit être positif."
                );
            }

            String patientUrl = patientDetailUrl + "?id=" + id;
            Path patientDirectory =
                    QR_OUTPUT_DIRECTORY.resolve(Long.toString(id));
            Files.createDirectories(patientDirectory);

            Path qrCodeFile = patientDirectory.resolve("qrcode.png");
            var matrix = new QRCodeWriter().encode(
                    patientUrl,
                    BarcodeFormat.QR_CODE,
                    QR_SIZE,
                    QR_SIZE
            );
            MatrixToImageWriter.writeToPath(matrix, "PNG", qrCodeFile);

            System.out.println("QR créé : " + qrCodeFile + " -> " + patientUrl);
            generated++;
        }

        System.out.println(generated + " QR code(s) généré(s).");
    }

    private static String environmentOrDefault(String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
