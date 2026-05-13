package org.example;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

// Examples of how to manipulate JSON in Java using Jackson TreeModel
public class MainJSON {
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final String SAMPLE_JSON_FILE = "src/main/resources/sample-dashboard.json";

    public static void main(String[] args) throws Exception {
        String rawJson = readFile(SAMPLE_JSON_FILE);

        // readTree provides a generic JSON tree.
        JsonNode root = MAPPER.readTree(rawJson);

        String teamName = root.path("team").path("name").asText();
        boolean emailEnabled = root.path("settings").path("notifications").path("email").asBoolean();

        System.out.println("Team name: " + teamName);
        System.out.println("Email enabled: " + emailEnabled);

        // 2. Read an array of objects.
        JsonNode membersNode = root.path("team").path("members");
        for (JsonNode memberNode : membersNode) {
            int id = memberNode.path("id").asInt();
            String name = memberNode.path("name").asText();
            System.out.println("Member " + id + ": " + name);
        }

        // 3. Convert one section into a small typed Java list.
        List<Task> tasks = extractTasks(root.path("tasks"));
        for (Task task : tasks) {
            System.out.println(task);
        }

        // 4. Mutate the JSON tree in-place.
        ObjectNode rootObject = (ObjectNode) root;
        rootObject.path("team");

        // Append to existing JSON structure
        ((ObjectNode) root.path("team")).put("timezone", "America/Los_Angeles");

        ArrayNode tasksArray = (ArrayNode) root.path("tasks");
        tasksArray.add(buildTaskNode("task-3", "open", 3));

        ((ObjectNode) root.path("settings").path("notifications")).put("sms", true);

        // 5. Serialize the updated tree back into JSON text.
        String updatedJson = MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(root);
        System.out.println(updatedJson);
    }

    /**
     * Small helper for reading a local JSON file into a String. Gives raw text to use with Jackson later.
     */
    private static String readFile(String filePath) throws IOException {
        return Files.readString(Path.of(filePath));
    }

    /**
     * Convert a JSON array of task objects into normal Java objects.
     *
     * Use this pattern when one subsection benefits from stronger typing,
     * but you still want to keep the rest of the payload as a generic JSON tree.
     */
    private static List<Task> extractTasks(JsonNode tasksNode) {
        List<Task> tasks = new ArrayList<>();

        for (JsonNode taskNode : tasksNode) {
            tasks.add(new Task(
                    taskNode.path("taskId").asText(),
                    taskNode.path("status").asText(),
                    taskNode.path("priority").asInt()
            ));
        }

        return tasks;
    }

    /**
     * Build one JSON object node from Java values.
     *
     * Use this pattern when you need to append a new object to an existing JSON array.
     */
    private static ObjectNode buildTaskNode(String taskId, String status, int priority) {
        ObjectNode taskNode = MAPPER.createObjectNode();
        taskNode.put("taskId", taskId);
        taskNode.put("status", status);
        taskNode.put("priority", priority);
        return taskNode;
    }

    /**
     * Tiny typed model used just for demonstration.
     */
    private static class Task {
        private final String taskId;
        private final String status;
        private final int priority;

        private Task(String taskId, String status, int priority) {
            this.taskId = taskId;
            this.status = status;
            this.priority = priority;
        }

        @Override
        public String toString() {
            return "Task{taskId='" + taskId + "', status='" + status + "', priority=" + priority + "}";
        }
    }
}
