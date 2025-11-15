package org.example;

import org.example.model.Post;

public sealed interface CrawlResults {
    record Success(Post post) implements CrawlResults{}
    record NotFound(int id) implements CrawlResults{}
    record Failure(int id, String error) implements CrawlResults{}
}
