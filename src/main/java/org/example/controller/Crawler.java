package org.example.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.CrawlResults;
import org.example.model.Post;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

public class Crawler {

    private final String baseUrl = "https://jsonplaceholder.typicode.com/posts/";
    private final HttpClient client;
    private final ObjectMapper mapper;

    public Crawler(HttpClient client, ObjectMapper mapper){
        this.client = client;
        this.mapper = mapper;
    }


    public CrawlResults fetchPost(int id) throws IOException, InterruptedException {
        String fullUrl = baseUrl + id;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(fullUrl))
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 404){
            return new CrawlResults.NotFound(id);

        } else if (response.statusCode() == 200) {
            String jsonBody = response.body();
            Post post = mapper.readValue(jsonBody, Post.class);

            return new CrawlResults.Success(post);
        }else{
            return new CrawlResults.Failure(id, "Status: " + response.statusCode());
        }
    }

    public CompletableFuture<CrawlResults> asyncFetchPost(int id, ExecutorService executor){
        return CompletableFuture.supplyAsync(() -> {

            try {
                return fetchPost(id);
            }catch (Exception e){
                throw new RuntimeException(e);
            }
        },executor);
    }
}
