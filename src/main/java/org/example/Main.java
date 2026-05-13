package org.example;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

// Examples of how to make quick and easy HTTP requests in Java using https://httpbin.org/#/ APIs.
public class Main {
    public static final String GET_SAMPLE_URL = "https://httpbin.org/get";
    public static final String STATUS_200_URL = "https://httpbin.org/status/200";
    public static final String STATUS_404_URL = "https://httpbin.org/status/404";
    public static final String GET_IMAGE_SAMPLE_URL = "https://httpbin.org/image/png";

    public static final String POST_SAMPLE_URL = "https://httpbin.org/post";

    public static final String PUT_SAMPLE_URL = "https://httpbin.org/put";
    public static final String DELETE_SAMPLE_URL = "https://httpbin.org/delete";

    public static HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(30))
            .build();

    // GET request has no JSON body
    private static String getRequestToJSON(String url) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json") // Not needed since there is no body.
                .header("Accept", "application/json")
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        int statusCode = response.statusCode();

        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new RuntimeException("Request failed");
        }

        return response.body();
    }

    private static int getStatusCode(String url) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());

        return response.statusCode();
    }

    private static byte[] getRequestToImage(String url) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json") // Not needed since there is no body.
                .header("Accept", "application/json")
                .build();

        HttpResponse<byte[]> response = client.send(request, HttpResponse.BodyHandlers.ofByteArray());
        int statusCode = response.statusCode();

        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new RuntimeException("Request failed");
        }
        return response.body();
    }

    private static String postRequestWithJSON(String url, String jsonBody)
            throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json") // Needed since there is a body.
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());

        int statusCode = response.statusCode();

        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new RuntimeException("Request failed");
        }

        return response.body();
    }

    private static String putRequestWithJSON(String url, String jsonBody)
            throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new RuntimeException("PUT failed with status code: " + response.statusCode());
        }

        return response.body();
    }

    private static String deleteRequest(String url)
            throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Accept", "application/json")
                .DELETE()
                .build();

        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new RuntimeException("DELETE failed with status code: " + response.statusCode());
        }

        return response.body();
    }

    public static void main() throws IOException, InterruptedException {
        // Test get url JSON receipt.
        System.out.println(getRequestToJSON(GET_SAMPLE_URL));

        // Test status code retrieval
        System.out.println("Status 200 test: " + getStatusCode(STATUS_200_URL));
        System.out.println("Status 404 test: " + getStatusCode(STATUS_404_URL));

        // Test get url to retrieve an image
        byte[] imageData = getRequestToImage(GET_IMAGE_SAMPLE_URL);
        Files.write(Path.of("image.png"), imageData);

        // Test post url to receive JSON
        String jsonBody = """
        {
            "name": "John",
            "email": "john@example.com",
            "age": 25
        }
        """;
        String postResponse = postRequestWithJSON(POST_SAMPLE_URL, jsonBody);
        System.out.println(postResponse);

        // Test put url to update resource
        String putBody = """
        {
            "id": 123,
            "name": "Updated John",
            "email": "updated-john@example.com"
        }
        """;
        System.out.println(putRequestWithJSON(PUT_SAMPLE_URL, putBody));

        // Test delete url to remove resource
        System.out.println(deleteRequest(DELETE_SAMPLE_URL));
    }
}
