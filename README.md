# 🚀 Multi-Threaded API Crawler

This is a simple Java project that demonstrates how to build a high-performance, multi-threaded application. It crawls 100 posts from the public `https://jsonplaceholder.typicode.com` API concurrently and saves the results to an in-memory H2 database.

The primary goal of this project is to be a hands-on exercise for practicing and integrating modern Java features (Java 17+) with core concurrency concepts.

## 🛠️ Technologies Used

* **Java 17**
    * `Records` (for immutable data models)
    * `Sealed Classes` (for pattern matching on results)
* **Java Concurrency**
    * `ExecutorService` (for a fixed thread pool)
    * `CompletableFuture` (for creating an asynchronous pipeline)
* **Standard Libraries**
    * `java.net.http.HttpClient` (Java 11+ client for making HTTP requests)
    * `java.sql.JDBC` (for database connectivity)
* **Third-Party Libraries**
    * **Jackson:** For fast and easy JSON to Java Record parsing.
    * **H2 Database:** A lightweight, in-memory SQL database.
* **Build**
    * **Maven:** For managing dependencies.

---

## ⚙️ How It Works

The application logic is contained in the `AsynchronousWay.java` class:

1.  **Initialization:** An `ExecutorService` is created with a fixed pool of 10 threads. This prevents the application from overwhelming the system.
2.  **Task Generation:** An `IntStream` is used to generate the numbers 1 through 100.
3.  **Async Pipeline:** For each number, `mapToObj` is used to create a `CompletableFuture` pipeline. This pipeline is the core of the project:
    * `supplyAsync(...)`: Tells a thread from the pool to execute the `crawler.asyncFetchPost` method. This makes the network call non-blocking.
    * `thenAccept(...)`: Chains a *new* task to be run *after* the fetch is complete. This task (saving to the database) runs on one of the threads.
    * `exceptionally(...)`: A global error handler for the pipeline. If the fetch *or* save fails, this logs the error.
4.  **Result Handling:** The `asyncFetchPost` method itself uses a **`Sealed Interface`** (`CrawlResults`) to return one of three states:
    * `CrawlResults.Success`: Contains the `Post` object if the fetch was successful.
    * `CrawlResults.NotFound`: Contains the ID if the server returned a 404.
    * `CrawlResults.Failure`: Contains an error message for any other failure.
5.  **Synchronization:** The `main` thread calls `CompletableFuture.allOf(...).join()`, which tells it to **wait** at that line until all 100 `CompletableFuture` tasks have been completed.
6.  **Shutdown:** The `ExecutorService` is shut down gracefully.

---

## 🎓 Core Concepts Demonstrated

This project is a practical guide to how several modern Java features work together.

### 1. `Records` (Java 14+)
* **Files:** `model/Post.java`, `CrawlResults.java`
* **Why:** Records are used to create simple, immutable data carriers. This is perfect for modeling the API's JSON response (`Post`) and the different states of our `CrawlResults`. It removes all boilerplate code (constructors, getters, `equals`, `hashCode`).

### 2. `Sealed Classes` (Java 17)
* **File:** `CrawlResults.java`
* **Why:** This interface `permits` only three specific `record` implementations (`Success`, `NotFound`, `Failure`). This gives us a powerful, clean way to handle task outcomes. It allows the `switch` statement in `AsynchronousWay.java` to use pattern matching and be certain that all possible results are handled.

### 3. `CompletableFuture` & `Streams`
* **File:** `AsynchronousWay.java`
* **Why:** This is the heart of the asynchronous logic. We built a non-blocking "pipeline" for each ID. This is far superior to simple `ExecutorService.submit(Runnable)` because it allows us to:
    * **Chain** dependent actions (`thenAccept`).
    * **Pass data** from one step to the next (the `result`).
    * **Handle errors** cleanly (`exceptionally`).
    * **Wait** for all tasks to finish (`allOf`).

### 4. `ExecutorService`
* **File:** `AsynchronousWay.java`
* **Why:** This is the "engine" that runs the tasks. `CompletableFuture` is the "plan," but the `ExecutorService` provides the "workers" (threads). By creating a `newFixedThreadPool(10)`, we ensure that we only ever make 10 concurrent API calls, which is efficient and respectful to the API.

---

## 🚀 How to Run

1.  Make sure you have **Java 17+** and **Maven** installed.
2.  Clone this repository.
3.  Your IDE (like IntelliJ) should automatically detect the `pom.xml` and install dependencies.
4.  Navigate to `src/main/java/org/example/AsynchronousWay.java`.
5.  Run the `main()` method.
6.  Watch the console! You will see posts being saved out of order as the threads race to complete their tasks.