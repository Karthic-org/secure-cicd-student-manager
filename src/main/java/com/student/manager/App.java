
package com.student.manager;

import static spark.Spark.*;
import com.google.gson.Gson;
import java.util.ArrayList;
import java.util.List;
import io.prometheus.client.Counter;
import io.prometheus.client.exporter.HTTPServer;

public class App {

    static class Task {
        int id;
        String name;
        boolean completed;

        Task(int id, String name) {
            this.id = id;
            this.name = name;
            this.completed = false;
        }
    }

    static List<Task> tasks = new ArrayList<>();
    static Gson gson = new Gson();
    static final Counter REQUESTS = Counter.build()
    .name("student_manager_requests_total")
    .help("Total number of requests to Student Task Manager")
    .register();

    public static void main(String[] args) {

        port(4567);
        try {
    new HTTPServer(9400);
    System.out.println("Prometheus metrics available on port 9400");
} catch (Exception e) {
    throw new RuntimeException(e);
}

        get("/", (req, res) -> {
            REQUESTS.inc();
            res.type("text/html");
            return """
                <html>
                <head>
                    <title>Student Task Manager</title>
                    <style>
                        body {
                            font-family: Arial;
                            background: #eef2f7;
                            text-align: center;
                            padding: 40px;
                        }
                        .container {
                            background: white;
                            padding: 25px;
                            margin: auto;
                            width: 400px;
                            border-radius: 12px;
                        }
                        input, button {
                            padding: 10px;
                            margin: 5px;
                        }
                        button {
                            background: #2563eb;
                            color: white;
                            border: none;
                            cursor: pointer;
                        }
                    </style>
                </head>
                <body>
                    <div class="container">
                        <h1>Student Task Manager</h1>
                        <input id="task" placeholder="Enter a task">
                        <button onclick="addTask()">Add Task</button>
                        <ul id="tasks"></ul>
                    </div>

                    <script>
                        async function loadTasks() {
                            let response = await fetch('/tasks');
                            let tasks = await response.json();

                            document.getElementById('tasks').innerHTML = '';

                            tasks.forEach(task => {
                                let li = document.createElement('li');
                                li.textContent = task.name +
                                    (task.completed ? ' (Completed)' : '');

                                let done = document.createElement('button');
                                done.textContent = 'Complete';
                                done.onclick = () => completeTask(task.id);

                                let del = document.createElement('button');
                                del.textContent = 'Delete';
                                del.onclick = () => deleteTask(task.id);

                                li.appendChild(done);
                                li.appendChild(del);
                                document.getElementById('tasks').appendChild(li);
                            });
                        }

                        async function addTask() {
                            let name = document.getElementById('task').value.trim();
                            if (!name) return;

                            await fetch('/tasks', {
                                method: 'POST',
                                headers: {'Content-Type': 'application/json'},
                                body: JSON.stringify({name: name})
                            });

                            document.getElementById('task').value = '';
                            loadTasks();
                        }

                        async function completeTask(id) {
                            await fetch('/tasks/' + id, {method: 'PUT'});
                            loadTasks();
                        }

                        async function deleteTask(id) {
                            await fetch('/tasks/' + id, {method: 'DELETE'});
                            loadTasks();
                        }

                        loadTasks();
                    </script>
                </body>
                </html>
                """;
        });

        get("/tasks", (req, res) -> {
            REQUESTS.inc();
            res.type("application/json");
            return gson.toJson(tasks);
        });

        post("/tasks", (req, res) -> {
            REQUESTS.inc();
            TaskData data = gson.fromJson(req.body(), TaskData.class);

            if (data == null || data.name == null || data.name.isBlank()) {
                res.status(400);
                return "Task name is required";
            }

            tasks.add(new Task(tasks.size() + 1, data.name));
            res.status(201);
            return "Task added";
        });

        put("/tasks/:id", (req, res) -> {
            REQUESTS.inc();
            int id = Integer.parseInt(req.params(":id"));

            for (Task task : tasks) {
                if (task.id == id) {
                    task.completed = true;
                    return "Task completed";
                }
            }

            res.status(404);
            return "Task not found";
        });

        delete("/tasks/:id", (req, res) -> {
            REQUESTS.inc();
            int id = Integer.parseInt(req.params(":id"));

            boolean removed = tasks.removeIf(task -> task.id == id);

            if (!removed) {
                res.status(404);
                return "Task not found";
            }

            return "Task deleted";
        });

        System.out.println("Student Task Manager started!");
    }

    static class TaskData {
        String name;
    }
}
