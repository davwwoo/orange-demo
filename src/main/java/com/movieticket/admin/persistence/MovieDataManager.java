package com.movieticket.admin.persistence;

import com.movieticket.admin.model.Movie;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class MovieDataManager {

    private static final String DATA_FILE = "data/movies.dat";

    public MovieDataManager() {
        // 确保数据文件所在的目录存在
        File dataDir = new File("data");
        if (!dataDir.exists()) {
            dataDir.mkdirs(); // 如果目录不存在，则创建
        }
    }

    public List<Movie> loadMovies() {
        List<Movie> movies = new ArrayList<>();
        File file = new File(DATA_FILE);
        if (!file.exists() || file.length() == 0) {
            return movies; // 如果文件不存在或为空，则返回空列表
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            movies = (List<Movie>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading movies: " + e.getMessage());
            // 可以选择在这里清空文件或进行其他错误处理
        }
        return movies;
    }

    public void saveMovies(List<Movie> movies) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(movies);
        } catch (IOException e) {
            System.err.println("Error saving movies: " + e.getMessage());
        }
    }
}
