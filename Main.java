import java.util.Scanner;
import java.util.ArrayList;
import java.io.*;

// =====================================================
// Parent class: Media
// =====================================================
abstract class Media {
    String title, type;
    int year;
    double rating;

    public Media(String title, int year, double rating, String type) {
        this.title = title;
        this.year = year;
        this.rating = rating;
        this.type = type;
    }

    public abstract void displayInfo();
    public abstract String toCsvRow(); // CSV 저장을 위한 추상 메서드
}

interface Reportable {
    String generateReport();
}

// =====================================================
// Child class 1: Movie
// =====================================================
class Movie extends Media implements Reportable {
    String director, genre;

    public Movie(String title, int year, double rating, String director, String genre) {
        super(title, year, rating, "Movie");
        this.director = director;
        this.genre = genre;
    }

    @Override
    public void displayInfo() {
        System.out.printf("%-12s %-25s %4d %8.1f %-20s %-15s%n",
                "[Movie]", title, year, rating, director, genre);
    }

    @Override
    public String generateReport() {
        return "[Movie Report] " + title + " | Rating: " + rating + " | Director: " + director;
    }

    @Override
    public String toCsvRow() {
        return String.format("Movie,%s,%d,%.1f,%s,%s", title, year, rating, director, genre);
    }

    public static Movie fromCSV(String line) {
        String[] p = line.split(",");
        return new Movie(p[1].trim(), Integer.parseInt(p[2].trim()),
                Double.parseDouble(p[3].trim()), p[4].trim(), p[5].trim());
    }
}

// =====================================================
// Child class 2: KDrama
// =====================================================
class KDrama extends Media implements Reportable {
    int episodes;
    String network;

    public KDrama(String title, int year, double rating, int episodes, String network) {
        super(title, year, rating, "K-Drama");
        this.episodes = episodes;
        this.network = network;
    }

    @Override
    public void displayInfo() {
        System.out.printf("%-12s %-25s %4d %6.1f %-20s %-15s%n",
                "[K-Drama]", title, year, rating, episodes + " eps", network);
    }

    @Override
    public String generateReport() {
        return "[K-Drama Report] " + title + " | Rating: " + rating + " | Eps: " + episodes;
    }

    @Override
    public String toCsvRow() {
        return String.format("KDrama,%s,%d,%.1f,%d,%s", title, year, rating, episodes, network);
    }

    public static KDrama fromCSV(String line) {
        String[] p = line.split(",");
        return new KDrama(p[1].trim(), Integer.parseInt(p[2].trim()),
                Double.parseDouble(p[3].trim()), Integer.parseInt(p[4].trim()), p[5].trim());
    }
}

// =====================================================
// Main Program
// =====================================================
public class Main {
    static String filePath = "media.csv";

    // 1. 목록 출력 (기존 addNewMedia 이름 수정)
    public static void printCatalog(ArrayList<Media> catalog, int option) {
        System.out.println("\n=== MEDIA CATALOG ===");
        System.out.printf("%-12s %-25s %4s %6s %-20s %-15s%n", "Type", "Title", "Year", "Rate", "Info 1", "Info 2");
        System.out.println("-".repeat(95));
        for (Media m : catalog) {
            if (option == 2 && !(m instanceof Movie)) continue;
            if (option == 3 && !(m instanceof KDrama)) continue;
            m.displayInfo();
        }
    }

    // 2. 새로운 데이터 추가
    public static void addNewMedia(ArrayList<Media> catalog, Scanner sc) {
        System.out.print("Type (1: Movie, 2: KDrama): ");
        int type = Integer.parseInt(sc.nextLine());
        System.out.print("Title: "); String title = sc.nextLine();
        System.out.print("Year: "); int year = Integer.parseInt(sc.nextLine());
        System.out.print("Rating: "); double rate = Double.parseDouble(sc.nextLine());

        if (type == 1) {
            System.out.print("Director: "); String dir = sc.nextLine();
            System.out.print("Genre: "); String gen = sc.nextLine();
            catalog.add(new Movie(title, year, rate, dir, gen));
        } else {
            System.out.print("Episodes: "); int eps = Integer.parseInt(sc.nextLine());
            System.out.print("Network: "); String net = sc.nextLine();
            catalog.add(new KDrama(title, year, rate, eps, net));
        }
        System.out.println(">> Added to list!");
    }

    // 3. 검색
    public static void searchMedia(ArrayList<Media> catalog, Scanner sc) {
        System.out.print("Enter keyword to search: ");
        String keyword = sc.nextLine().toLowerCase();
        for (Media m : catalog) {
            if (m.title.toLowerCase().contains(keyword)) m.displayInfo();
        }
    }

    // 4. 수정
    public static void editMedia(ArrayList<Media> catalog, Scanner sc) {
        if (catalog.isEmpty()) {
            System.out.println(">> No media data available to edit.");
            return;
        }

        // --- (1단계) 전체 목록 출력 ---
        System.out.println("\n[Current Media Catalog]");
        printCatalog(catalog, 1); // 전체 목록 출력 메서드 호출

        System.out.println("\n");

        // --- (2단계) 수정할 대상 입력 ---
        System.out.print("Enter the title of the media to edit: ");
        String target = sc.nextLine();
        Media found = null;

        for (Media m : catalog) {
            if (m.title.equalsIgnoreCase(target)) {
                found = m;
                break;
            }
        }

        if (found == null) {
            System.out.println(">> [Error] Cannot find the title '\" + target + \"'. Please check for typos.");
            return;
        }

        // --- (3단계) 선택된 데이터 상세 확인 ---
        System.out.println("\n[Selected Media Information]");
        System.out.println("-".repeat(95));
        found.displayInfo();
        System.out.println("-".repeat(95));

        // --- (4단계) 수정 작업 진행 ---
        System.out.println("Edit Options:");
        System.out.println("1. Year");
        System.out.println("2. Rating");
        System.out.println("3. Additional Information (Director / Episodes)");
        System.out.println("0. Cancel");
        System.out.print("Select: ");
        int choice = Integer.parseInt(sc.nextLine());

        switch (choice) {
            case 1 -> {
                System.out.print("Enter new year: ");
                found.year = Integer.parseInt(sc.nextLine());
            }
            case 2 -> {
                System.out.print("Enter new rating: ");
                found.rating = Double.parseDouble(sc.nextLine());
            }
            case 3 -> {
                if (found instanceof Movie mov) {
                    System.out.print("Enter new director name: "); mov.director = sc.nextLine();
                } else if (found instanceof KDrama dra) {
                    System.out.print("Enter new number of episodes: "); dra.episodes = Integer.parseInt(sc.nextLine());
                }
            }
            case 0 -> { return; }
        }
        System.out.println(">> Media information updated successfully!");
    }

    // 5. 삭제
    public static void deleteMedia(ArrayList<Media> catalog, Scanner sc) {
        if (catalog.isEmpty()) {
            System.out.println(">> No media data available to delete.");
            return;
        }

        System.out.println("\n[Current Media Catalog]");
        printCatalog(catalog, 1);

        System.out.println("\n");

        System.out.print("Enter the title of the media to delete:  ");
        String target = sc.nextLine();
        Media found = null;

        for (Media m : catalog) {
            if (m.title.equalsIgnoreCase(target)) {
                found = m;
                break;
            }
        }

        if (found == null) {
            System.out.println(">> [Error] Title not found.");
            return;
        }

        System.out.println("\n[Media to be Deleted]");
        found.displayInfo();
        System.out.print("Are you sure you want to delete this media? (Y/N):  ");
        if (sc.nextLine().equalsIgnoreCase("Y")) {
            catalog.remove(found);
            System.out.println(">> Media deleted successfully!");
        } else {
            System.out.println(">> Deletion cancelled.");
        }
    }

    // 6. 영화 요약 (Summary)
    public static void printMovieSummary(ArrayList<Media> catalog) {
        int count = 0; double sum = 0;
        for (Media m : catalog) {
            if (m instanceof Movie mov) {
                count++; sum += mov.rating;
            }
        }
        if (count > 0) System.out.printf("Total Movies: %d, Average Rating: %.2f%n", count, sum / count);
    }

    // 7. 파일 저장
    public static void saveToFile(ArrayList<Media> catalog) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filePath))) {
            pw.println("Type,Title,Year,Rating,Info1,Info2");
            for (Media m : catalog) pw.println(m.toCsvRow());
            System.out.println(">> CSV file saved successfully!");
        } catch (IOException e) {
            System.out.println("Save Error: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        ArrayList<Media> catalog = new ArrayList<>();

        // 초기 데이터 로드
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            br.readLine(); // 헤더 스킵
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split(",");
                if (p[0].trim().equals("Movie")) catalog.add(Movie.fromCSV(line));
                else if (p[0].trim().equals("KDrama")) catalog.add(KDrama.fromCSV(line));
            }
        } catch (Exception e) { System.out.println("Creating a new file..."); }

        while (true) {
            System.out.println("\n=== Media Management System ===");
            System.out.println("\n" +
                    "1.View only  | 2. Movies Only | 3.K-Dramas Only | 4.Movie Summary | 5.Export Report (CSV)");
            System.out.println("6.Add Media | 7.Search | 8.Edit | 9.Delete Media | 0.Save & Exit");
            System.out.print("Select: ");

            int op = Integer.parseInt(sc.nextLine());

            if (op == 0) {
                saveToFile(catalog);
                break;
            }

            switch (op) {
                case 1, 2, 3 -> printCatalog(catalog, op);
                case 4 -> printMovieSummary(catalog);
                case 5 -> {
                    try (PrintWriter pw = new PrintWriter("report.txt")) {
                        for (Media m : catalog) {
                            if (m instanceof Reportable r) pw.println(r.generateReport());
                        }
                        System.out.println(">> report.txt has been created successfully!");
                    } catch (IOException e) { e.printStackTrace(); }
                }
                case 6 -> addNewMedia(catalog, sc);
                case 7 -> searchMedia(catalog, sc);
                case 8 -> editMedia(catalog, sc);
                case 9 -> deleteMedia(catalog, sc);
                default -> System.out.println("Invalid selection.");
            }
        }
        sc.close();
    }
}