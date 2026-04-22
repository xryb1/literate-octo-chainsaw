import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class WeatherService {
    // Simple public API that doesn't require a key
    private static final String API_URL = "https://wttr.in/?format=j1";

    public static class WeatherData {
        public int temp;
        public String condition;
        
        public WeatherData(int temp, String condition) {
            this.temp = temp;
            this.condition = condition;
        }
    }

    public static CompletableFuture<WeatherData> fetchWeather() {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .header("User-Agent", "Mozilla/5.0")
                .build();

        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    String body = response.body();
                    // Basic parsing (Real apps would use Jackson/Gson, but we'll use Regex for zero-dependency simplicity)
                    int temp = parseTemp(body);
                    String condition = parseCondition(body);
                    return new WeatherData(temp, condition);
                });
    }

    private static int parseTemp(String json) {
        Pattern p = Pattern.compile("\"temp_C\": \"(\\d+)\"");
        Matcher m = p.matcher(json);
        if (m.find()) return Integer.parseInt(m.group(1));
        return 20; // fallback
    }

    private static String parseCondition(String json) {
        Pattern p = Pattern.compile("\"weatherDesc\": \\[\\s+\\{\\s+\"value\": \"([^\"]+)\"");
        Matcher m = p.matcher(json);
        if (m.find()) return m.group(1);
        return "Unknown";
    }
}
