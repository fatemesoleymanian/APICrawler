package org.example.repository;

import org.example.model.Post;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

public class DataBaseManager implements AutoCloseable{
    Connection connection;
    private final ReentrantLock dbLock = new ReentrantLock();
//    PreparedStatement statement; not thread-safe

    public void initializeDataBase() throws SQLException, ClassNotFoundException {
        Class.forName("org.h2.Driver");
        connection = DriverManager.getConnection("jdbc:h2:mem:api_crawler;DB_CLOSE_DELAY=-1","sa","");

        String query = "create table if not exists posts(id INT PRIMARY KEY ,userId INT,title VARCHAR(255),body TEXT)";
        try(Statement statement1 = connection.createStatement()){
            statement1.execute(query);
        }
    }
    public void savePost(Post post) throws SQLException {
        String query = "insert into posts(id,userId,title,body) values (?,?,?,?)";

        dbLock.lock();
        try(PreparedStatement stm = connection.prepareStatement(query)) {

            stm.setInt(1, post.id());
            stm.setInt(2, post.userId());
            stm.setString(3, post.title());
            stm.setString(4, post.body());
            stm.executeUpdate();
        }finally {
            dbLock.unlock();
        }
    }

    public void getAll() throws SQLException {
//        List<Post> posts = new ArrayList<>();

        try(PreparedStatement statement = connection.prepareStatement("select * from posts")){
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()){
                Post post = new Post(resultSet.getInt("userId"),
                        resultSet.getInt("id"),
                        resultSet.getString("title"),
                        resultSet.getString("body"));

//                posts.add(post);
                System.out.println("id: "+ post.id());
                System.out.println("user id: "+ post.userId());
                System.out.println("title: "+ post.title());
                System.out.println("body: "+ post.body());
                System.out.println("//////////////////\n");
            }
        }
//        return posts;
    }

    @Override
    public void close() throws Exception {
        if (connection != null) {
            connection.close();
        }
    }
}
