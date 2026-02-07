package p1;

import java.io.*;
import java.util.Scanner;

class Player {
    int id;
    String name;
    int matchesPlayed;
    int totalScore;

    Player(int id, String name) {
        this.id = id;
        this.name = name;
        this.matchesPlayed = 0;
        this.totalScore = 0;
    }

    void addScore(int score) {
        totalScore += score;
        matchesPlayed++;
    }

    double getAverageScore() {
        if (matchesPlayed == 0) return 0;
        return (double) totalScore / matchesPlayed;
    }
}

public class ScoreboardApp {

    static Player[] players = new Player[50];
    static int count = 0;
    static Scanner sc = new Scanner(System.in);
    static final String FILE_NAME = "scoreboard.txt";

    public static void main(String[] args) {

        loadFromFile();

        int choice;

        do {
            System.out.println("\n--- SMART SPORTS SCOREBOARD ---");
            System.out.println("1. Register Player");
            System.out.println("2. Enter Score");
            System.out.println("3. Show Live Leaderboard");
            System.out.println("4. Performance Analytics");
            System.out.println("5. Score Summary Report");
            System.out.println("6. Save & Exit");
            System.out.print("Enter choice: ");

            try {
                choice = sc.nextInt();
            } catch (Exception e) {
                System.out.println("Invalid input!");
                sc.nextLine();
                choice = 0;
            }

            switch (choice) {
                case 1:
                    registerPlayer();
                    break;
                case 2:
                    enterScore();
                    break;
                case 3:
                    showLeaderboard();
                    break;
                case 4:
                    performanceAnalytics();
                    break;
                case 5:
                    summaryReport();
                    break;
                case 6:
                    saveToFile();
                    System.out.println("Data saved. Exiting...");
                    break;
                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 6);
    }

    static void registerPlayer() {
        try {
            if (count >= players.length) {
                System.out.println("Player limit reached!");
                return;
            }

            System.out.print("Enter Player ID: ");
            int id = sc.nextInt();
            sc.nextLine();

            if (searchPlayer(id) != null) {
                System.out.println("Player ID already exists!");
                return;
            }

            System.out.print("Enter Player Name: ");
            String name = sc.nextLine();

            players[count] = new Player(id, name);
            count++;

            System.out.println("Player registered successfully!");
        } catch (Exception e) {
            System.out.println("Invalid input!");
            sc.nextLine();
        }
    }

    static void enterScore() {
        try {
            System.out.print("Enter Player ID: ");
            int id = sc.nextInt();

            Player p = searchPlayer(id);

            if (p == null) {
                System.out.println("Player not found!");
                return;
            }

            System.out.print("Enter Score: ");
            int score = sc.nextInt();

            if (score < 0) {
                System.out.println("Score cannot be negative!");
                return;
            }

            p.addScore(score);
            System.out.println("Score updated successfully!");
        } catch (Exception e) {
            System.out.println("Invalid input!");
            sc.nextLine();
        }
    }

    static Player searchPlayer(int id) {
        for (int i = 0; i < count; i++) {
            if (players[i].id == id) {
                return players[i];
            }
        }
        return null;
    }

    static void showLeaderboard() {
        if (count == 0) {
            System.out.println("No players registered!");
            return;
        }

        sortByScore();

        System.out.println("\n--- LIVE LEADERBOARD ---");
        System.out.printf("%-10s %-20s %-10s\n", "ID", "NAME", "SCORE");

        for (int i = 0; i < count; i++) {
            System.out.printf("%-10d %-20s %-10d\n",
                    players[i].id,
                    players[i].name,
                    players[i].totalScore);
        }
    }

    static void sortByScore() {
        for (int i = 0; i < count - 1; i++) {
            for (int j = i + 1; j < count; j++) {
                if (players[i].totalScore < players[j].totalScore) {
                    Player temp = players[i];
                    players[i] = players[j];
                    players[j] = temp;
                }
            }
        }
    }

    static void performanceAnalytics() {
        if (count == 0) {
            System.out.println("No players registered!");
            return;
        }

        System.out.println("\n--- PERFORMANCE ANALYTICS ---");

        for (int i = 0; i < count; i++) {
            System.out.println("Player: " + players[i].name);
            System.out.println("Matches Played: " + players[i].matchesPlayed);
            System.out.println("Total Score: " + players[i].totalScore);
            System.out.println("Average Score: " + players[i].getAverageScore());
            System.out.println("-----------------------------");
        }
    }

    static void summaryReport() {
        if (count == 0) {
            System.out.println("No players registered!");
            return;
        }

        int highest = players[0].totalScore;
        String topPlayer = players[0].name;

        for (int i = 1; i < count; i++) {
            if (players[i].totalScore > highest) {
                highest = players[i].totalScore;
                topPlayer = players[i].name;
            }
        }

        System.out.println("\n--- SCORE SUMMARY REPORT ---");
        System.out.println("Total Players: " + count);
        System.out.println("Top Performer: " + topPlayer);
        System.out.println("Highest Score: " + highest);
    }

    static void saveToFile() {
        try (FileWriter fw = new FileWriter(FILE_NAME)) {

            fw.write(count + "\n");

            for (int i = 0; i < count; i++) {
                fw.write(players[i].id + "," +
                        players[i].name + "," +
                        players[i].matchesPlayed + "," +
                        players[i].totalScore + "\n");
            }

        } catch (IOException e) {
            System.out.println("Error saving data!");
        }
    }

    static void loadFromFile() {
        File file = new File(FILE_NAME);

        if (!file.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {

            String line = br.readLine();
            if (line == null) return;

            count = Integer.parseInt(line);

            for (int i = 0; i < count; i++) {
                line = br.readLine();
                if (line == null) break;

                String[] parts = line.split(",");

                int id = Integer.parseInt(parts[0]);
                String name = parts[1];
                int matches = Integer.parseInt(parts[2]);
                int score = Integer.parseInt(parts[3]);

                players[i] = new Player(id, name);
                players[i].matchesPlayed = matches;
                players[i].totalScore = score;
            }

        } catch (Exception e) {
            System.out.println("Error loading file data!");
            count = 0;
        }
    }
}
