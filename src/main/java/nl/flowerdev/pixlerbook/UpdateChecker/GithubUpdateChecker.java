
package nl.flowerdev.pixlerbook.UpdateChecker;

import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class GithubUpdateChecker {

    private static final String apiUrl =
            "https://api.github.com/repos/Pixler-Studios/PixlerBook/releases/latest";

    public static String isUpdateAvailable(String currentVersion) {
        try {
            HttpURLConnection connection =
                    (HttpURLConnection) new URL(apiUrl).openConnection();

            connection.setRequestMethod("GET");
            connection.setRequestProperty("Accept", "application/vnd.github+json");
            connection.setRequestProperty("User-Agent", "PixlerBook-UpdateChecker");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);

            int responseCode = connection.getResponseCode();

            if (responseCode != 200) {
                connection.disconnect();
                return "false";
            }

            JSONParser parser = new JSONParser();

            JSONObject response = (JSONObject) parser.parse(
                    new InputStreamReader(
                            connection.getInputStream(),
                            StandardCharsets.UTF_8
                    )
            );

            connection.disconnect();

            String latestVersion = (String) response.get("tag_name");

            if (latestVersion != null && latestVersion.startsWith("v")) { // Strip v from tag. Tags are v{VERSION} plugin versions just {VERSION}
                latestVersion = latestVersion.substring(1);
            }

            if (latestVersion == null || latestVersion.isEmpty()) {
                return "false";
            }

            return !currentVersion.equals(latestVersion)
                    ? latestVersion
                    : "false";

        } catch (Exception e) {
            e.printStackTrace();
            return "false";
        }
    }
}
