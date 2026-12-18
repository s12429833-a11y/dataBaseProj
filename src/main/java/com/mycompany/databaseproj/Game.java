
package com.mycompany.databaseproj;

public class Game {

    int gameId;
    String name;
    GameGenre genre;
    String age;
    String rating;
    String imagePath;
    String description;

    public Game(
            int gameId,
            String name,
            GameGenre genre,
            String age,
            String rating,
            String imagePath,
            String description) {

        this.gameId = gameId;
        this.name = name;
        this.genre = genre;
        this.age = age;
        this.rating = rating;
        this.imagePath = imagePath;
        this.description = description;
    }
}
