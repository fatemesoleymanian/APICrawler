package org.example;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.controller.Crawler;
import org.example.model.Post;
import org.example.repository.DataBaseManager;

import java.net.http.HttpClient;
import java.sql.SQLException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class MultiThread {

    public static void main(String[] args) throws SQLException, ClassNotFoundException, InterruptedException {

        DataBaseManager db = new DataBaseManager();
        db.initializeDataBase();
        System.out.println("DB initialized");

        HttpClient client = HttpClient.newHttpClient();
        ObjectMapper mapper = new ObjectMapper();
        Crawler crawler = new Crawler(client, mapper);

        //pool of 10 threads
        ExecutorService threads = Executors.newFixedThreadPool(10);

        for (int i=1; i<= 100; i++){
            final int postId = i;

            Runnable task = () -> {
                try {
                    CrawlResults result = crawler.fetchPost(postId);
                    switch (result){
                        case CrawlResults.Success s ->{
                            db.savePost(s.post()); // This is now thread-safe!
                            System.out.println("Saved post " + postId);
                        }
                        case CrawlResults.NotFound nf ->{
                            System.out.println("Post " + nf.id() + " not found.");
                        }
                        case CrawlResults.Failure f ->{
                            System.err.println("Failed post " + f.id() + ": " + f.error());
                        }
                    }

                }catch (Exception e){
                    System.err.println("Failed to get post " + postId + ": " + e.getMessage());
                }
            };
            threads.submit(task);
        }
        // Tell the pool we are done adding tasks
        threads.shutdown();
        // Wait for all tasks to finish
        threads.awaitTermination(1, TimeUnit.MINUTES);

        System.out.println("All tasks finished");
        db.getAll();

    }
}
