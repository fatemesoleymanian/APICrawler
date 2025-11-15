package org.example;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.controller.Crawler;
import org.example.repository.DataBaseManager;

import java.net.http.HttpClient;

public class SingleThread {
    public static void main(String[] args) {

        HttpClient client = HttpClient.newHttpClient();
        ObjectMapper mapper = new ObjectMapper();
        Crawler crawler = new Crawler(client, mapper);

        try(DataBaseManager db = new DataBaseManager()){
            db.initializeDataBase();
            System.out.println("DB initialized");

            for (int i = 1; i <= 10;  i++){
                try {
                    System.out.println("fetching post id:" + i);
                    CrawlResults result = crawler.fetchPost(i);

                    switch (result){
                        case CrawlResults.Success s ->{
                            db.savePost(s.post()); // This is now thread-safe!
                            System.out.println("Saved post " + i);
                        }
                        case CrawlResults.NotFound nf ->{
                            System.out.println("Post " + nf.id() + " not found.");
                        }
                        case CrawlResults.Failure f ->{
                            System.err.println("Failed post " + f.id() + ": " + f.error());
                        }
                    }

                }catch (Exception e){
                    System.err.println("   -> Failed to process post " + i + ": " + e.getMessage());                }
            }
            db.getAll();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }


    }
}