package org.example;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.controller.Crawler;
import org.example.repository.DataBaseManager;

import java.net.http.HttpClient;
import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

public class AsynchronousWay {

    public static void main(String[] args) throws SQLException, ClassNotFoundException {
        DataBaseManager db = new DataBaseManager();
        db.initializeDataBase();
        System.out.println("DB initialized");

        HttpClient client = HttpClient.newHttpClient();
        ObjectMapper mapper = new ObjectMapper();
        Crawler crawler = new Crawler(client, mapper);

        ExecutorService threads = Executors.newFixedThreadPool(10);

        List<CompletableFuture<Void>> allTasks = IntStream.rangeClosed(1,101)
                .mapToObj(id ->
                        crawler.asyncFetchPost(id,threads)
                                .thenAccept(result -> {

                                    switch (result){
                                        case CrawlResults.Success s -> {
                                            try {
                                                db.savePost(s.post());
                                            } catch (SQLException e) {
                                                throw new RuntimeException(e);
                                            }
                                            System.out.println("Saved post " + s.post().id());
                                        }
                                        case CrawlResults.NotFound nf ->{
                                            System.out.println("Post " + nf.id() + " not found.");
                                        }
                                        case CrawlResults.Failure f -> {
                                            System.err.println("Failed post " + f.id() + ": " + f.error());
                                        }
                                    }
                                })
                                .exceptionally(ex -> {
                                    System.err.println("Error for post: " + ex.getMessage());
                                    return null;
                                })).toList();

        // Now, wait for ALL of them to complete
        CompletableFuture.allOf(allTasks.toArray(new CompletableFuture[0])).join();

        threads.shutdown();
        System.out.println("All tasks finished (CompletableFuture way)!");
        db.getAll();
    }
}
